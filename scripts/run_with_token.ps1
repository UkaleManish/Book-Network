param(
    [Parameter(Mandatory=$true)][string]$token,
    [switch]$skipRegister
)

$env:TEST_TOKEN = $token
if ($skipRegister) { $env:SKIP_REGISTER = '1' }

& "$PSScriptRoot/test_endpoints.ps1"
