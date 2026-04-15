# API Testing Checklist - Quick Reference

## Testing Order

### Phase 1: Public Endpoints (No Auth Required)

```bash
1. Health Check
   - GET /
   - Expected: 200 OK with connection status

2. User Registration
   - POST /api/users/create (Basic User)
   - POST /api/users/create (Club Admin)
   - Expected: 201 Created

3. Authentication - Login
   - POST /api/auth/login (with john@example.com)
   - POST /api/auth/login (with admin@example.com)
   - Expected: 200 OK with access + refresh tokens

4. User Existence Checks
   - GET /api/users/exists/email?email=...
   - GET /api/users/exists/username?username=...
   - Expected: 200 OK with true/false

5. Get All Roles
   - GET /api/roles/all
   - Expected: 200 OK with role list
```

### Phase 2: Protected Endpoints (Requires Access Token)

```bash
1. Get All Users
   - GET /api/users/all
   - Header: Authorization: Bearer {{token}}
   - Expected: 200 OK with user list

2. Get User by ID
   - GET /api/users/{{userId}}
   - Expected: 200 OK with user details

3. Get User by Email
   - GET /api/users/email?email=john@example.com
   - Expected: 200 OK

4. Get User by Username
   - GET /api/users/username?username=johndoe
   - Expected: 200 OK

5. Update User
   - PUT /api/users/{{userId}}
   - Expected: 200 OK with updated data

6. Delete User (Admin Only)
   - DELETE /api/users/{{userId}}
   - Expected: 204 No Content (if admin) or 403 Forbidden
```

### Phase 3: Token Management (Refresh/Logout)

```bash
1. Refresh Access Token
   - POST /api/auth/refresh
   - Body: { "refreshToken": "{{refreshToken}}" }
   - Expected: 200 OK with new access token

2. Logout
   - POST /api/auth/logout
   - Body: { "refreshToken": "{{refreshToken}}" }
   - Expected: 200 OK with success message

3. Try Refresh After Logout
   - POST /api/auth/refresh (same refreshToken as before)
   - Expected: 400 Bad Request (token revoked)
```

### Phase 4: Error/Edge Cases

```bash
1. Duplicate Email Registration
   - Expected: 409 Conflict

2. Invalid Password Format
   - Expected: 400 Bad Request

3. Missing Authorization Header
   - Expected: 403/401 Forbidden

4. Invalid Token Format
   - Expected: 403 Forbidden

5. Wrong Password Login
   - Expected: 400 Bad Request

6. Invalid Refresh Token
   - Expected: 400 Bad Request
```

---

## Variable Tracking

Update these in `users.http` file as you progress:

```bash
@url = http://localhost:8080

# After registering users:
@basicUserId = [copy from registration response]
@clubAdminId = [copy from registration response]

# After login (REQUIRED for Phase 2):
@token = [copy accessToken from login response]
@refreshToken = [copy refreshToken from login response]

# Emails for testing:
@basicUserEmail = john@example.com
@clubAdminEmail = admin@example.com
```

---

## Success Indicators

### Authentication is Working

- [ ] Access token obtained from login
- [ ] Refresh token obtained from login
- [ ] Can access protected endpoints with token
- [ ] Token refresh returns new access token
- [ ] 403 error when token is missing/invalid
- [ ] Logout revokes refresh token

### Authorization is Working

- [ ] Basic user cannot delete other users (403)
- [ ] Basic user cannot assign roles (403)
- [ ] Duplicate email returns 409 Conflict
- [ ] Invalid credentials return 400 Bad Request
- [ ] Role-based endpoints enforce permissions

### Error Handling is Working

- [ ] All errors return proper HTTP status codes
- [ ] Error responses include errorCode, message, timestamp
- [ ] Validation errors list specific field failures
- [ ] Consistent error response format across all endpoints

---

## Testing with REST Client (VS Code)

### Steps:

1. Open `users.http` in VS Code
2. Install "REST Client" extension
3. Click "Send Request" above each endpoint
4. Check response status and body
5. Update @variables with response values
6. Proceed to next test

### Tips:

- Use "Send and Download" if response is large
- Check "Response" tab for headers and status
- Use Variables tab to see/edit @variables
- Can save common responses for comparison

---

## Testing with cURL

### Example Commands:

```bash
# Health Check
curl http://localhost:8080/

# Register User
curl -X POST http://localhost:8080/api/users/create \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@example.com","password":"password123"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'

# Protected Endpoint (with token)
curl http://localhost:8080/api/users/all \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

---

## Common Issues & Solutions

| Issue                       | Solution                                       |
| --------------------------- | ---------------------------------------------- |
| 403 Forbidden on login      | Server running? Port 8080 open?                |
| Token expired               | Get new token using refresh endpoint           |
| "User already exists"       | Use different email/username                   |
| Can't access /api/users/all | Add Authorization header with Bearer token     |
| "Invalid token"             | Token format must be "Bearer YOUR_TOKEN"       |
| Refresh token not working   | Make sure token hasn't been revoked via logout |

---

## Response Format Examples

### Success Response (200)

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "johndoe",
  "email": "john@example.com"
}
```

### Login Response (200)

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "refresh_token_string_here",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

### Error Response (4xx/5xx)

```json
{
  "status": 409,
  "errorCode": "CONFLICT",
  "message": "User already exists with this email or username",
  "timestamp": "2026-04-15 10:30:45",
  "path": "/api/users/create"
}
```

### Validation Error Response (400)

```json
{
  "status": 400,
  "errorCode": "VALIDATION_FAILED",
  "message": "Validation failed",
  "timestamp": "2026-04-15 10:30:45",
  "path": "/api/users/create",
  "errors": [
    "password: Password must be at least 8 characters",
    "email: Email should be valid"
  ]
}
```

---

## Next Steps After Testing

1. Verify all endpoints return correct status codes
2. Verify error messages are clear and helpful
3. Verify authentication/authorization works as expected
4. Document any issues found
5. Verify response times are acceptable
6. Test with different user roles
7. Load test if needed
8. Security test (SQL injection, XSS, etc.)
