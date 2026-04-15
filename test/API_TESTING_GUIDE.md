# ClubCycle API - Complete Testing Guide

## Overview

This guide provides step-by-step instructions to test all ClubCycle API endpoints and verify authentication is working correctly.

## Prerequisites

- Server is running on http://localhost:8080
- REST Client installed (VS Code REST Client extension or Postman)
- Use the `users.http` file for testing

## Testing Flow

### STEP 1: Health Check (No Auth Required)

**Endpoint:** `GET /`
**Expected Response:** 200 OK with "Welcome to ClubCycle!" message

```
Status: 200 OK
Body: Welcome to ClubCycle! Database connection: OK
```

Tests that the server is running and database is connected.

---

### STEP 2: User Registration (No Auth Required)

#### 2a. Register Basic User

**Endpoint:** `POST /api/users/create`
**Request Body:**

```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Expected Response:** 201 Created

```json
{
  "id": "uuid-here",
  "username": "johndoe",
  "email": "john@example.com"
}
```

Basic user gets `USER` role by default

#### 2b. Register Club Administrator

**Endpoint:** `POST /api/users/create`
**Request Body:**

```json
{
  "username": "clubadmin",
  "email": "admin@example.com",
  "password": "password123",
  "role": "CLUB_ADMIN"
}
```

**Expected Response:** 201 Created with CLUB_ADMIN role
User can request CLUB_ADMIN role during registration

#### 2c. Error Test - Duplicate Email

**Expected Response:** 409 Conflict

```json
{
  "status": 409,
  "errorCode": "CONFLICT",
  "message": "User already exists with this email or username",
  "timestamp": "2026-04-15 10:30:45",
  "path": "/api/users/create"
}
```

#### 2d. Error Test - Invalid Email Format

**Expected Response:** 400 Bad Request

```json
{
  "status": 400,
  "errorCode": "VALIDATION_FAILED",
  "message": "Validation failed",
  "errors": ["email: Email should be valid"]
}
```

#### 2e. Error Test - Short Password (< 8 chars)

**Expected Response:** 400 Bad Request

```json
{
  "status": 400,
  "errorCode": "VALIDATION_FAILED",
  "message": "Validation failed",
  "errors": ["password: Password must be at least 8 characters"]
}
```

---

### STEP 3: Authentication - Login (No Auth Required)

#### 3a. Login Basic User

**Endpoint:** `POST /api/auth/login`
**Request Body:**

```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Expected Response:** 200 OK

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "refresh_token_here",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

**IMPORTANT:** Copy both tokens for subsequent requests

- Add `accessToken` to `@token` variable
- Add `refreshToken` to `@refreshToken` variable

#### 3b. Login with Wrong Password

**Expected Response:** 400 Bad Request

```json
{
  "status": 400,
  "errorCode": "BAD_REQUEST",
  "message": "Invalid email or password",
  "timestamp": "2026-04-15 10:30:45",
  "path": "/api/auth/login"
}
```

#### 3c. Login Non-existent User

**Expected Response:** 400 Bad Request with "Invalid email or password"

---

### STEP 4: User Existence Check (No Auth Required)

#### 4a. Check Email Exists - True

**Endpoint:** `GET /api/users/exists/email?email=john@example.com`
**Expected Response:** 200 OK

```json
true
```

#### 4b. Check Email Exists - False

**Endpoint:** `GET /api/users/exists/email?email=notfound@example.com`
**Expected Response:** 200 OK

```json
false
```

#### 4c. Check Username Exists

**Endpoint:** `GET /api/users/exists/username?username=johndoe`
**Expected Response:** 200 OK

```json
true
```

---

### STEP 5: Protected User Endpoints (Requires Auth Token)

#### 5a. Get All Users

**Endpoint:** `GET /api/users/all`
**Headers:** `Authorization: Bearer {{token}}`
**Expected Response:** 200 OK

```json
[
  {
    "id": "...",
    "username": "johndoe",
    "email": "john@example.com"
  },
  ...
]
```

Tests authorization - must include valid Bearer token

#### 5b. Get User by ID

**Endpoint:** `GET /api/users/{{userId}}`
**Headers:** `Authorization: Bearer {{token}}`
**Expected Response:** 200 OK

```json
{
  "id": "uuid-here",
  "username": "johndoe",
  "email": "john@example.com"
}
```

#### 5c. Get User by Email

**Endpoint:** `GET /api/users/email?email=john@example.com`
**Headers:** `Authorization: Bearer {{token}}`
**Expected Response:** 200 OK

#### 5d. Get User by Username

**Endpoint:** `GET /api/users/username?username=johndoe`
**Headers:** `Authorization: Bearer {{token}}`
**Expected Response:** 200 OK

#### 5e. Update User Profile

**Endpoint:** `PUT /api/users/{{userId}}`
**Headers:**

```
Authorization: Bearer {{token}}
Content-Type: application/json
```

**Request Body:**

```json
{
  "username": "johndoe_updated",
  "email": "john_updated@example.com",
  "password": "newpassword456"
}
```

**Expected Response:** 200 OK with updated user data
Tests update functionality

#### 5f. Delete User (Admin Only)

**Endpoint:** `DELETE /api/users/{{userId}}`
**Headers:** `Authorization: Bearer {{token}}`
**Expected Response (if Admin):** 204 No Content
**Expected Response (if not Admin):** 403 Forbidden

```json
{
  "status": 403,
  "errorCode": "FORBIDDEN",
  "message": "Access is denied"
}
```

---

### STEP 6: Authentication Error Tests

#### 6a. Missing Authorization Header

**Endpoint:** `GET /api/users/all`
(No Authorization header)
**Expected Response:** 403 Forbidden or 401 Unauthorized

```json
{
  "status": 403,
  "errorCode": "FORBIDDEN",
  "message": "Access is denied"
}
```

#### 6b. Invalid Token Format

**Endpoint:** `GET /api/users/all`
**Headers:** `Authorization: Bearer invalid_token_here`
**Expected Response:** 403 Forbidden

#### 6c. Malformed Bearer Header

**Endpoint:** `GET /api/users/all`
**Headers:** `Authorization: invalid_format_token`
**Expected Response:** 403 Forbidden

---

### STEP 7: Token Refresh

#### 7a. Refresh Access Token

**Endpoint:** `POST /api/auth/refresh`
**Request Body:**

```json
{
  "refreshToken": "{{refreshToken}}"
}
```

**Expected Response:** 200 OK

```json
{
  "accessToken": "new_access_token_here",
  "refreshToken": "{{refreshToken}}",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

Gets new access token using refresh token
Refresh token remains the same

#### 7b. Refresh with Invalid Token

**Request Body:**

```json
{
  "refreshToken": "invalid_refresh_token"
}
```

**Expected Response:** 400 Bad Request

```json
{
  "status": 400,
  "errorCode": "BAD_REQUEST",
  "message": "Invalid or expired refresh token"
}
```

---

### STEP 8: Logout

#### 8a. Logout User

**Endpoint:** `POST /api/auth/logout`
**Request Body:**

```json
{
  "refreshToken": "{{refreshToken}}"
}
```

**Expected Response:** 200 OK

```json
{
  "message": "Logged out successfully"
}
```

Revokes the refresh token

#### 8b. Try to Refresh After Logout

**Use the same refreshToken from before logout**
**Expected Response:** 400 Bad Request

```json
{
  "status": 400,
  "errorCode": "BAD_REQUEST",
  "message": "Invalid or expired refresh token"
}
```

Confirms refresh token was revoked

---

### STEP 9: Role Management (Admin Only)

#### 9a. Get All Available Roles

**Endpoint:** `GET /api/roles/all`
(No auth required)
**Expected Response:** 200 OK

```json
[
  {
    "id": "...",
    "name": "ADMIN",
    "displayName": "System Administrator"
  },
  {
    "id": "...",
    "name": "CLUB_ADMIN",
    "displayName": "Club Administrator"
  },
  {
    "id": "...",
    "name": "USER",
    "displayName": "Basic User"
  }
]
```

#### 9b. Assign Role to User (Admin Only)

**Endpoint:** `POST /api/roles/assign?userId={{userId}}&roleEnum=CLUB_ADMIN`
**Headers:** `Authorization: Bearer {{admin_token}}`
**Expected Response:** 200 OK

```json
{
  "message": "Role assigned successfully"
}
```

#### 9c. Remove Role from User (Admin Only)

**Endpoint:** `DELETE /api/roles/remove?userId={{userId}}&roleEnum=CLUB_ADMIN`
**Headers:** `Authorization: Bearer {{admin_token}}`
**Expected Response:** 200 OK

```json
{
  "message": "Role removed successfully"
}
```

---

## Authentication Verification Checklist

### Authentication Working Tests

- [ ] 
- [ ] 
- [ ] 
- [ ] 
- [ ] 
- [ ] 
- [ ] 
- [ ] 

### Authorization Working Tests

- [ ] 
- [ ] 
- [ ] 
- [ ] 

---

## Quick Testing Sequence

1. **Run Health Check** → Verify server is up
2. **Register 2 users** → Basic User + Club Admin
3. **Login with both** → Extract accessToken and refreshToken
4. **Test Protected Endpoints** → Use token to access /api/users/all
5. **Test Token Refresh** → Refresh the access token
6. **Test Logout** → Revoke refresh token
7. **Verify Logout** → Try refresh after logout (should fail)
8. **Test Error Cases** → Duplicate email, invalid password, etc.
9. **Test Role Endpoints** → Get roles, assign/remove (if admin)

---

## Expected Error Responses

| Scenario              | Status | Error Code         | Message                                |
| --------------------- | ------ | ------------------ | -------------------------------------- |
| Duplicate email       | 409    | CONFLICT           | User already exists                    |
| Invalid email format  | 400    | VALIDATION_FAILED  | Email should be valid                  |
| Password < 8 chars    | 400    | VALIDATION_FAILED  | Password must be at least 8 characters |
| Wrong password        | 400    | BAD_REQUEST        | Invalid email or password              |
| Non-existent user     | 400    | BAD_REQUEST        | Invalid email or password              |
| Missing token         | 403    | FORBIDDEN          | Access is denied                       |
| Invalid token         | 403    | FORBIDDEN          | Access is denied                       |
| Invalid refresh token | 400    | BAD_REQUEST        | Invalid or expired refresh token       |
| User not found        | 404    | RESOURCE_NOT_FOUND | User not found with id: ...            |
| Unauthorized action   | 403    | FORBIDDEN          | Access is denied                       |

---

## Notes

- **Access Token Expiration:** 1 hour (3600 seconds)
- **Refresh Token Expiration:** 7 days
- **Default User Role:** USER (basic user)
- **Self-assignable Roles:** USER, CLUB_ADMIN
- **Admin-only Roles:** ADMIN, TEAM
- **All responses:** Include timestamp and request path for debugging
