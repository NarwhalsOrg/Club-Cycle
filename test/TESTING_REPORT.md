# API Testing Report - ClubCycle

**Test Date:** ******\_\_\_******`</br>`
**Tester:** ******\_\_\_******`</br>`
**Environment:** `</br>`
**Build Version:**`</br>`

---

## Test Results Summary

| Phase                        | Status            | Issues | Notes |
| ---------------------------- | ----------------- | ------ | ----- |
| Phase 1: Public Endpoints    | [ ] PASS [ ] FAIL |        |       |
| Phase 2: Protected Endpoints | [ ] PASS [ ] FAIL |        |       |
| Phase 3: Token Management    | [ ] PASS [ ] FAIL |        |       |
| Phase 4: Error Handling      | [ ] PASS [ ] FAIL |        |       |
| **Overall**            | [ ] PASS [ ] FAIL |        |       |

---

## Phase 1: Public Endpoints Testing

### 1.1 Health Check

**Endpoint:** `GET /`**Expected:** 200 OK with database connection status

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Response Time: \_\_\_\_ms
- Database Connection: [ ] OK [ ] FAILED
- Notes: ****************\_****************

### 1.2 User Registration - Basic User

**Endpoint:** `POST /api/users/create`**Input:** {username: "johndoe", email: "john@example.com", password: "password123"}

- Status Code: [ ] 201 [ ] Other: \_\_\_\_
- User ID Returned: ************\_\_\_************
- Role Assigned: [ ] USER [ ] Other: \_\_\_\_
- Response Time: \_\_\_\_ms
- Notes: ****************\_****************

### 1.3 User Registration - Club Admin

**Endpoint:** `POST /api/users/create`**Input:** {username: "clubadmin", email: "admin@example.com", password: "password123", role: "CLUB_ADMIN"}

- Status Code: [ ] 201 [ ] Other: \_\_\_\_
- User ID Returned: ************\_\_\_************
- Role Assigned: [ ] CLUB_ADMIN [ ] Other: \_\_\_\_
- Response Time: \_\_\_\_ms
- Notes: ****************\_****************

### 1.4 Error Test - Duplicate Email

**Endpoint:** `POST /api/users/create` (same email as 1.2)

- Status Code: [ ] 409 [ ] Other: \_\_\_\_
- Error Code: [ ] CONFLICT [ ] Other: \_\_\_\_
- Message Includes "already exists": [ ] YES [ ] NO
- Notes: ****************\_****************

### 1.5 Error Test - Invalid Email

**Input:** {email: "not-an-email"}

- Status Code: [ ] 400 [ ] Other: \_\_\_\_
- Error Code: [ ] VALIDATION_FAILED [ ] Other: \_\_\_\_
- Specific Field Error Shown: [ ] YES [ ] NO
- Notes: ****************\_****************

### 1.6 Error Test - Short Password

**Input:** {password: "short1"}

- Status Code: [ ] 400 [ ] Other: \_\_\_\_
- Error Specifies 8 Character Minimum: [ ] YES [ ] NO
- Notes: ****************\_****************

### 1.7 Login - Basic User

**Endpoint:** `POST /api/auth/login`**Input:** {email: "john@example.com", password: "password123"}

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Access Token Returned: [ ] YES [ ] NO
- Refresh Token Returned: [ ] YES [ ] NO
- Token Type: [ ] Bearer [ ] Other: \_\_\_\_
- Expires In: **\_\_** seconds
- Response Time: \_\_\_\_ms
- **COPY accessToken to @token and refreshToken to @refreshToken**
- Notes: ****************\_****************

### 1.8 Login - Club Admin

**Endpoint:** `POST /api/auth/login`**Input:** {email: "admin@example.com", password: "password123"}

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Access Token Returned: [ ] YES [ ] NO
- Refresh Token Returned: [ ] YES [ ] NO
- Notes: ****************\_****************

### 1.9 Error Test - Wrong Password

**Endpoint:** `POST /api/auth/login`**Input:** {email: "john@example.com", password: "wrongpassword"}

- Status Code: [ ] 400 [ ] Other: \_\_\_\_
- Error Code: [ ] BAD_REQUEST ☐ Other: \_\_\_\_
- Message: "Invalid email or password": [ ] YES [ ] NO
- Notes: ****************\_****************

### 1.10 Error Test - Non-existent User

**Endpoint:** `POST /api/auth/login`**Input:** {email: "nonexistent@example.com", password: "password123"}

- Status Code: [ ] 400 [ ] Other: \_\_\_\_
- Notes: ****************\_****************

### 1.11 Check Email Exists - True

**Endpoint:** `GET /api/users/exists/email?email=john@example.com`

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Response: [ ] true [ ] false [ ] Other: \_\_\_\_
- Notes: ****************\_****************

### 1.12 Check Email Exists - False

**Endpoint:** `GET /api/users/exists/email?email=notfound@example.com`

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Response: [ ] true [ ] false [ ] Other: \_\_\_\_
- Notes: ****************\_****************

### 1.13 Check Username Exists - True

**Endpoint:** `GET /api/users/exists/username?username=johndoe`

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Response: [ ] true [ ] false [ ] Other: \_\_\_\_
- Notes: ****************\_****************

### 1.14 Get All Roles

**Endpoint:** `GET /api/roles/all`

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Roles Returned: [ ] YES [ ] NO
- Role Count: \_\_\_\_
- Roles Include: [ ] ADMIN [ ] CLUB_ADMIN [ ] USER [ ] Other: \_\_\_\_
- Notes: ****************\_****************

**Phase 1 Summary:** [ ] ALL PASS [ ] SOME FAIL
**Issues Found:** ****************\_****************

---

## Phase 2: Protected Endpoints Testing

### Prerequisites

- Login completed from Phase 1.7
- @token = [accessToken from login]
- @userId = [user ID from registration]

### 2.1 Get All Users

**Endpoint:** `GET /api/users/all`**Headers:** `Authorization: Bearer {{token}}`

- Status Code: [ ] 200 [ ] 401 [ ] 403 [] Other: \_\_\_\_
- User List Returned: [ ] YES [ ] NO
- Contains john@example.com: [ ] YES [ ] NO
- Response Time: \_\_\_\_ms
- Notes: ****************\_****************

### 2.2 Get User by ID

**Endpoint:** `GET /api/users/{{userId}}`

- Status Code: [ ] 200 [ ] 404 [ ] Other: \_\_\_\_
- Correct User Data: [ ] YES [ ] NO
- Notes: ****************\_****************

### 2.3 Get User by Email

**Endpoint:** `GET /api/users/email?email=john@example.com`

- Status Code: [ ] 200 [ ] 404 [ ] Other: \_\_\_\_
- Correct User Returned: [ ] YES [ ] NO
- Notes: ****************\_****************

### 2.4 Get User by Username

**Endpoint:** `GET /api/users/username?username=johndoe`

- Status Code: [ ] 200 [ ] 404 [ ] Other: \_\_\_\_
- Correct User Returned: [ ] YES [ ] NO
- Notes: ****************\_****************

### 2.5 Update User Profile

**Endpoint:** `PUT /api/users/{{userId}}`**Input:** {username: "johndoe_updated", email: "john_updated@example.com", password: "newpassword456"}

- Status Code: [ ] 200 [ ] 404 [ ] Other: \_\_\_\_
- Updated Data Returned: [ ] YES [ ] NO
- Response Time: \_\_\_\_ms
- Notes: ****************\_****************

### 2.6 Delete User (Testing with non-admin token)

**Endpoint:** `DELETE /api/users/{{userId}}`

- Status Code: [ ] 204 [ ] 403 [ ] Other: \_\_\_\_
- If 403 (Expected): [ ] YES [ ] NO
- Error Code: [ ] FORBIDDEN [ ] Other: \_\_\_\_
- Notes: ****************\_****************

### 2.7 Error Test - Missing Token

**Endpoint:** `GET /api/users/all` (WITHOUT Authorization header)

- Status Code: [ ] 401 [ ] 403 [ ] Other: \_\_\_\_
- Error Code: [ ] FORBIDDEN [ ] UNAUTHORIZED [ ] Other: \_\_\_\_
- Notes: ****************\_****************

### 2.8 Error Test - Invalid Token

**Endpoint:** `GET /api/users/all`**Headers:** `Authorization: Bearer invalid_token_here`

- Status Code: [ ] 401 [ ] 403 [ ] Other: \_\_\_\_
- Notes: ****************\_****************

**Phase 2 Summary:** [ ] ALL PASS [ ] SOME FAIL
**Issues Found:** ****************\_****************

---

## Phase 3: Token Management Testing

### 3.1 Refresh Access Token

**Endpoint:** `POST /api/auth/refresh`**Input:** {refreshToken: "{{refreshToken}}"}

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- New Access Token Returned: [ ] YES [ ] NO
- Same Refresh Token Returned: [ ] YES [ ] NO
- Old Access Token Still Valid: [ ] YES [ ] NO
- Response Time: \_\_\_\_ms
- Notes: ****************\_****************

### 3.2 Error Test - Invalid Refresh Token

**Endpoint:** `POST /api/auth/refresh`**Input:** {refreshToken: "invalid_refresh_token"}

- Status Code: [ ] 400 [ ] Other: \_\_\_\_
- Error Code: [ ] BAD_REQUEST [ ] Other: \_\_\_\_
- Message Mentions "Invalid or expired": [ ] YES [ ] NO
- Notes: ****************\_****************

### 3.3 Logout

**Endpoint:** `POST /api/auth/logout`**Input:** {refreshToken: "{{refreshToken}}"}

- Status Code: [ ] 200 [ ] Other: \_\_\_\_
- Success Message: [ ] YES [ ] NO
- Response Time: \_\_\_\_ms
- Notes: ****************\_****************

### 3.4 Refresh After Logout

**Endpoint:** `POST /api/auth/refresh`**Input:** {refreshToken: "[same token from 3.3]"}

- Status Code: [ ] 400 [ ] Other: \_\_\_\_
- Error Message: "Invalid or expired refresh token": [ ] YES [ ] NO
- Notes: ****************\_****************

**Phase 3 Summary:** [ ] ALL PASS [ ] SOME FAIL
**Issues Found:** ****************\_****************

---

## Phase 4: Additional Validation Tests

### 4.1 Response Format Consistency

All error responses include:

- ☐ status (HTTP code)
- ☐ errorCode (application-specific code)
- ☐ message (human-readable)
- ☐ timestamp (when error occurred)
- ☐ path (request path)
- Notes: ****************\_****************

### 4.2 Token Contains User Info

Decode JWT access token and verify it contains:

- ☐ username
- ☐ email
- ☐ expiration time
- ☐ issue time
- Notes: ****************\_****************

### 4.3 Session Creation on Login

- ☐ Session record created in database
- ☐ Session has access token
- ☐ Session has refresh token
- ☐ Session has expiration date
- Notes: ****************\_****************

### 4.4 Session Revocation on Logout

- ☐ Is_revoked flag set to true
- ☐ Refresh token no longer works
- ☐ Old access token still works (until expiration)
- Notes: ****************\_****************

**Phase 4 Summary:** ☐ ALL PASS ☐ SOME FAIL
**Issues Found:** ****************\_****************

---

## Authentication & Authorization Verification

### Authentication Status

Users can register

- ☐ Users can login
- ☐ Access token grants access to protected endpoints
- ☐ Using token in Authorization header works
- ☐ Refresh token creates new access token
- ☐ Logout revokes refresh token
- ☐ Token format is JWT with Bearer prefix

**Authentication Status:**

- [ ] WORKING
- [ ] NOT WORKING

### Authorization Status

- [ ] Basic user cannot delete other users
- [ ] Basic user cannot assign roles
- [ ] Admin endpoints return 403 for non-admin users
- [ ] Role-based permissions are enforced

**Authorization Status:**

- [ ] WORKING
- [ ] NOT WORKING

### Error Handling Status

- [ ] All endpoints return proper HTTP status codes
- [ ] Error responses have consistent format
- [ ] Validation errors list specific fields
- [ ] Error messages are descriptive
- [ ] No stack traces in responses

**Error Handling Status:**

- [ ] WORKING
- [ ] NOT WORKING

---

## Performance Metrics

| Endpoint      | Response Time | Status        | Notes |
| ------------- | ------------- | ------------- | ----- |
| Health Check  | \_\_\_ms      | ☐ OK ☐ SLOW |       |
| Register User | \_\_\_ms      | ☐ OK ☐ SLOW |       |
| Login         | \_\_\_ms      | ☐ OK ☐ SLOW |       |
| Get All Users | \_\_\_ms      | ☐ OK ☐ SLOW |       |
| Refresh Token | \_\_\_ms      | ☐ OK ☐ SLOW |       |

**Acceptable Response Time:** < 500ms
**Slow Threshold:** > 1000ms

---

## Issues Found

### Issues List

| # | Endpoint | Issue | Severity                                 | Status             |
| - | -------- | ----- | ---------------------------------------- | ------------------ |
| 1 |          |       | [ ] Critical [ ] High [ ] Medium [ ] Low | [ ] Open [ ] Fixed |
| 2 |          |       | [ ] Critical [ ] High [ ] Medium [ ] Low | [ ] Open [ ] Fixed |
| 3 |          |       | [ ] Critical [ ] High [ ] Medium [ ] Low | [ ] Open [ ] Fixed |

**Total Issues:** \_**\_`</br>`
**Critical Issues:** \_\_**`</br>`
**Blockers:** \_\_\_\_`</br>`

---

## Recommendations

1. ---
2. ---
3. ---
4. ---
5. ---

---

## Sign Off

**Tested By:** **********\_\_\_\_**********`</br>`
**Date:** **********\_\_\_\_**********`</br>`
**Status:** [ ] READY FOR DEPLOYMENT [ ] ISSUES FOUND - NEEDS FIXING

**Overall Assessment:**

- [ ] All endpoints working as expected
- [ ] Authentication & Authorization verified
- [ ] Error handling consistent
- [ ] Response times acceptable
- [ ] Ready for production
