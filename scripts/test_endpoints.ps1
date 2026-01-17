$baseUrl = 'http://localhost:8088/api/v1'

# Wait for server readiness
Write-Host "Waiting for $($baseUrl) to become available..."
while (-not (Test-NetConnection -ComputerName 'localhost' -Port 8088).TcpTestSucceeded) {
    Start-Sleep -Seconds 1
}
Write-Host "Server appears up. Beginning tests..."

$global:results = New-Object System.Collections.ArrayList

function Record-Result($entry) {
    $null = $global:results.Add($entry)
    Write-Host ("[{0}] {1} -> {2}" -f $entry.method, $entry.path, $entry.status)
}

# Helper to run a request and capture response
function Run-Request($method, $path, $body=$null, $token=$null, $isMultipart=$false) {
    $uri = "$baseUrl$path"
    $headers = @{}
    if ($token) { $headers['Authorization'] = "Bearer $token" }

    try {
        if ($isMultipart) {
            # multipart upload: use curl for reliable multipart form encoding
            $filePath = Join-Path -Path (Get-Location) -ChildPath 'scripts/sample-upload.txt'
            if (-Not (Test-Path $filePath)) { "Sample upload file not found: $filePath" | Out-Null; throw "No sample file" }
            $authHeader = ''
            if ($token) { $authHeader = '-H "Authorization: Bearer ' + $token + '"' }
            $curlCmd = 'curl.exe -s -w "`n%{http_code}" -X ' + $method + ' ' + $authHeader + ' -F "file=@' + $filePath + '" "' + $uri + '"'
            $output = Invoke-Expression $curlCmd
            $lines = $output -split "`n"
            $statusLine = $lines[-1]
            $status = [int]$statusLine
            $body = ($lines[0..($lines.Length-2)] -join "`n")
            return @{ status = $status; body = $body }
        }
        else {
            if ($body -ne $null) { $bodyJson = $body | ConvertTo-Json -Depth 10 } else { $bodyJson = $null }
            $resp = Invoke-RestMethod -Uri $uri -Method $method -Body $bodyJson -ContentType 'application/json' -Headers $headers -ErrorAction Stop
        }
        return @{ status = 200; body = $resp }
    } catch {
        $err = $_.Exception.Response
        if ($err -ne $null) {
            try {
                $sr = New-Object System.IO.StreamReader($err.GetResponseStream())
                $text = $sr.ReadToEnd()
            } catch { $text = "(no body)" }
            $status = $err.StatusCode.value__
            return @{ status = $status; body = $text }
        } else {
            return @{ status = 0; body = $_.Exception.Message }
        }
    }
}

# Create a sample file for cover upload if missing
if (-not (Test-Path 'scripts/sample-upload.txt')) { "sample" | Out-File -FilePath 'scripts/sample-upload.txt' }

# Optionally skip registration if SKIP_REGISTER=1 is set
$skipReg = $false
if ($env:SKIP_REGISTER -and $env:SKIP_REGISTER -eq '1') { $skipReg = $true }

if (-not $skipReg) {
    # 1) Register user (default sample)
    $regPayload = @{ firstname = 'Test'; lastname = 'User'; email = 'test+1@example.com'; password = 'password123' }
    $regRes = Run-Request -method 'POST' -path '/auth/register' -body $regPayload
    Record-Result @{ method='POST'; path='/auth/register'; status=$regRes.status; body=$regRes.body }
}

# 2) Authenticate (or use provided token via TEST_TOKEN)
if ($env:TEST_TOKEN) {
    $token = $env:TEST_TOKEN
    Write-Host "Using token from TEST_TOKEN environment variable."
} else {
    $authPayload = @{ email = 'test+1@example.com'; password = 'password123' }
    $authRes = Run-Request -method 'POST' -path '/auth/authenticate' -body $authPayload
    if ($authRes.status -eq 200 -and $authRes.body.token) { $token = $authRes.body.token } else { $token = $null }
    Record-Result @{ method='POST'; path='/auth/authenticate'; status=$authRes.status; body=$authRes.body }
}

# 3) Activate account - optional, token not required, but activation uses a token query param

# Define endpoints to test sequentially (method, path, optional body, useAuth, isMultipart)
$endpoints = @(
    @{ method='POST'; path='/books'; body=@{ title='Sample Book'; authorName='Author'; isbn='ISBN-1234'; synopsis='Synopsis'; shareable=$true }; auth=$true; multipart=$false },
    @{ method='GET'; path='/books/1'; body=$null; auth=$true; multipart=$false },
    @{ method='GET'; path='/books'; body=$null; auth=$true; multipart=$false },
    @{ method='GET'; path='/books/owner'; body=$null; auth=$true; multipart=$false },
    @{ method='GET'; path='/books/borrowed'; body=$null; auth=$true; multipart=$false },
    @{ method='GET'; path='/books/returned'; body=$null; auth=$true; multipart=$false },
    @{ method='PATCH'; path='/books/shareable/1'; body=$null; auth=$true; multipart=$false },
    @{ method='PATCH'; path='/books/archived/1'; body=$null; auth=$true; multipart=$false },
    @{ method='POST'; path='/books/borrow/1'; body=$null; auth=$true; multipart=$false },
    @{ method='PATCH'; path='/books/borrow/return/1'; body=$null; auth=$true; multipart=$false },
    @{ method='PATCH'; path='/books/borrow/return/approve/1'; body=$null; auth=$true; multipart=$false },
    @{ method='POST'; path='/books/cover/1'; body=$null; auth=$true; multipart=$true },
    @{ method='POST'; path='/feedbacks'; body=@{ note=4; comment='Nice book'; bookId=1 }; auth=$true; multipart=$false },
    @{ method='GET'; path='/feedbacks/book/1?page=0&size=10'; body=$null; auth=$true; multipart=$false }
)

foreach ($e in $endpoints) {
    $tok = $null
    if ($e.auth -and $token) { $tok = $token }
    $res = Run-Request -method $e.method -path $e.path -body $e.body -token $tok -isMultipart $e.multipart
    Record-Result @{ method=$e.method; path=$e.path; status=$res.status; body=$res.body }
}

# Save results
$results | ConvertTo-Json -Depth 10 | Out-File -FilePath 'scripts/test_results.json'
Write-Host "Testing finished. Results saved to scripts/test_results.json"
