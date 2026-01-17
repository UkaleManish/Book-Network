API Endpoint Testing Guide ---
==========================

This document describes manual testing steps for the Book Network backend API (sequential, start → register → authenticate → test books & feedbacks).

Base URL
--------
- http://localhost:8088/api/v1

Prerequisites
-------------
- Application running (dev profile).
- If using `application-dev.yml`, PostgreSQL should be available or the app must be configured for an alternate DB.
- `curl` recommended for multipart file upload tests.

Sequence (step-by-step)
-----------------------
1) Register (create account)
   - POST /auth/register
   - Body (JSON):
     {
       "firstname":"Test",
       "lastname":"User",
       "email":"testuser1@gmail.com",
       "password":"testuser1@123"
     }
   - Example:
     curl -X POST http://localhost:8088/api/v1/auth/register -H "Content-Type: application/json" -d '{"firstname":"Test","lastname":"User","email":"testuser1@gmail.com","password":"testuser1@123"}'

2) Activate account (if applicable)
   - Some setups send an activation token via email. If required:
     GET /auth/activate-account?token=THE_TOKEN
   - Example:
     curl "http://localhost:8088/api/v1/auth/activate-account?token=THE_TOKEN"

3) Authenticate (obtain JWT)
   - POST /auth/authenticate
   - Body:
     { "email":"testuser1@gmail.com", "password":"testuser1@123" }
   - Example:
     curl -X POST http://localhost:8088/api/v1/auth/authenticate -H "Content-Type: application/json" -d '{"email":"testuser1@gmail.com","password":"testuser1@123"}'
   - For these instructions use the following token (you provided):
     `eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU`
   - Use it in the `Authorization` header as `Authorization: Bearer <token>` for protected endpoints.

4) Books endpoints (use saved JWT)
   - Create book: POST /books
     Body:
       {"title":"Sample Book","authorName":"Author","isbn":"ISBN-123","synopsis":"...","shareable":true}
    Example:
      curl -X POST http://localhost:8088/api/v1/books -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" -H "Content-Type: application/json" -d '{"title":"Sample Book","authorName":"Author","isbn":"ISBN-123","synopsis":"...","shareable":true}'

   - Get book by id: GET /books/{book-id}
    Example: curl -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" http://localhost:8088/api/v1/books/1

   - List books: GET /books?page=0&size=10
   - List owner books: GET /books/owner?page=0&size=10
   - List borrowed: GET /books/borrowed?page=0&size=10
   - List returned: GET /books/returned?page=0&size=10

   - Toggle shareable: PATCH /books/shareable/{book-id}
    Example: curl -X PATCH -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" http://localhost:8088/api/v1/books/shareable/1

   - Toggle archived: PATCH /books/archived/{book-id}
   - Borrow: POST /books/borrow/{book-id}
   - Return borrow: PATCH /books/borrow/return/{book-id}
   - Approve return: PATCH /books/borrow/return/approve/{book-id}

5) Upload book cover (multipart)
   - POST /books/cover/{book-id} (consumes multipart/form-data)
   - Use `curl -F` to set correct multipart boundaries:
    curl -X POST -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" -F "file=@/path/to/cover.jpg" http://localhost:8088/api/v1/books/cover/1
   - Note: PowerShell `Invoke-RestMethod` multipart handling can be fragile; prefer `curl` or Postman.

6) Feedback endpoints
   - Create feedback: POST /feedbacks
     Body: {"note":4, "comment":"Nice book", "bookId":1}
     Example:
       curl -X POST -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" -H "Content-Type: application/json" -d '{"note":4,"comment":"Nice book","bookId":1}' http://localhost:8088/api/v1/feedbacks

   - List feedback by book: GET /feedbacks/book/{book-id}?page=0&size=10
    Example: curl -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" "http://localhost:8088/api/v1/feedbacks/book/1?page=0&size=10"

Helper scripts
--------------
-- `scripts/test_endpoints.ps1` — scripted sequence (PowerShell). Use `scripts/run_with_token.ps1 -token "eyJhbGciOiJIUzI1NiJ9.eyJGdWxsTmFtZSI6InRlc3R1c2VyMWYgdGVzdHVzZXIxbCIsInN1YiI6InRlc3R1c2VyMUBnbWFpbC5jb20iLCJpYXQiOjE3Njc4MDQ1MTYsImV4cCI6MTc2Nzg5MDkxNiwicm9sZXMiOlsiVVNFUiJdfQ.L7R2tQD5NkRyoyyjsiTy7q0iyZbl4UldVQbdmJkZSDU" -skipRegister` to run with an existing token.

Troubleshooting
---------------
- 401 Unauthorized / account disabled: ensure the account is activated and credentials are correct.
- 403 Forbidden: missing or invalid JWT or insufficient role.
- 500 errors referencing `connectedUser` null: you called a protected endpoint without an authenticated token.
- Multipart upload errors: use `curl -F` or Postman; verify file exists and correct Content-Type.

Notes
-----
- All endpoints are prefixed with `/api/v1` (context path set in `application.yml`).
- Pagination defaults: `page=0`, `size=10` when not provided.

If you want, I can export a Postman collection with all requests pre-filled — tell me and I will create it.
