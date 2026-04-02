#!/bin/bash

BASE_URL="http://localhost:8080/api"

echo "===== JWT + Session Token Flow ====="

# 1. Create a new user
echo -e "\n1. CREATE A NEW USER"
curl -s -X POST "$BASE_URL/users/create" \
  -H "Content-Type: application/json" \
  -d '{
    "username":"sessionuser",
    "email":"sessionuser@example.com",
    "password":"password123"
  }' | jq .

# 2. Login and get access + refresh tokens
echo -e "\n2. LOGIN AND GET ACCESS + REFRESH TOKENS"
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"sessionuser@example.com",
    "password":"password123"
  }')

echo "$LOGIN_RESPONSE" | jq .

# Extract tokens
ACCESS_TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.accessToken')
REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.refreshToken')

echo -e "\n📝 TOKENS:"
echo "Access Token (15 min): $ACCESS_TOKEN"
echo "Refresh Token (7 days): $REFRESH_TOKEN"

# 3. Use access token
echo -e "\n3. USE ACCESS TOKEN TO ACCESS PROTECTED ENDPOINT"
curl -s -X GET "$BASE_URL/users/all" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "Content-Type: application/json" | jq .

# 4. Refresh access token
echo -e "\n4. REFRESH ACCESS TOKEN USING REFRESH TOKEN"
REFRESH_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/refresh" \
  -H "Content-Type: application/json" \
  -d "{
    \"refreshToken\":\"$REFRESH_TOKEN\"
  }")

echo "$REFRESH_RESPONSE" | jq .

NEW_ACCESS_TOKEN=$(echo "$REFRESH_RESPONSE" | jq -r '.accessToken')
echo -e "\n🔄 NEW ACCESS TOKEN: $NEW_ACCESS_TOKEN"

# 5. Use new access token
echo -e "\n5. USE NEW ACCESS TOKEN"
curl -s -X GET "$BASE_URL/users/all" \
  -H "Authorization: Bearer $NEW_ACCESS_TOKEN" \
  -H "Content-Type: application/json" | jq .

# 6. Logout (revoke refresh token)
echo -e "\n6. LOGOUT (REVOKE SESSION)"
curl -s -X POST "$BASE_URL/auth/logout" \
  -H "Content-Type: application/json" \
  -d "{
    \"refreshToken\":\"$REFRESH_TOKEN\"
  }" | jq .

# 7. Try to refresh with revoked token (should fail)
echo -e "\n7. TRY TO REFRESH WITH REVOKED REFRESH TOKEN (SHOULD FAIL)"
curl -s -X POST "$BASE_URL/auth/refresh" \
  -H "Content-Type: application/json" \
  -d "{
    \"refreshToken\":\"$REFRESH_TOKEN\"
  }" | jq .

echo -e "\n===== Test Completed ====="
