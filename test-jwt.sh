#!/bin/bash

BASE_URL="http://localhost:8080/api"

echo "===== JWT Token Tests ====="

# Create a new user
echo -e "\n1. CREATE A NEW USER"
CREATE_RESPONSE=$(curl -s -X POST "$BASE_URL/users/create" \
  -H "Content-Type: application/json" \
  -d '{
    "username":"jwtuser",
    "email":"jwtuser@example.com",
    "password":"password123"
  }')

echo "$CREATE_RESPONSE" | jq .

# Login and get JWT token
echo -e "\n2. LOGIN AND GET JWT TOKEN"
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"jwtuser@example.com",
    "password":"password123"
  }')

echo "$LOGIN_RESPONSE" | jq .

# Extract token from response
JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.token')

echo -e "\n3. TOKEN OBTAINED:"
echo "Token: $JWT_TOKEN"

# Use token to access protected endpoint
echo -e "\n4. USE TOKEN TO ACCESS PROTECTED ENDPOINT"
echo "Authorization: Bearer $JWT_TOKEN"

# Test with header
echo -e "\n5. GET ALL USERS WITH TOKEN"
curl -s -X GET "$BASE_URL/users/all" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -H "Content-Type: application/json" | jq .

echo -e "\n===== Tests Completed ====="
