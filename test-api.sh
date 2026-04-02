#!/bin/bash

BASE_URL="http://localhost:8080/api/users"

echo "===== UserController API Tests ====="

# Create user 1
echo -e "\n1. CREATE USER 1"
curl -s -X POST "$BASE_URL/create" \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","email":"john@example.com","password":"password123"}' | jq .

# Create user 2
echo -e "\n2. CREATE USER 2"
curl -s -X POST "$BASE_URL/create" \
  -H "Content-Type: application/json" \
  -d '{"username":"jane_smith","email":"jane@example.com","password":"password456"}' | jq .

# Get all users
echo -e "\n3. GET ALL USERS"
curl -s -X GET "$BASE_URL/all" | jq .

# Get user by email
echo -e "\n4. GET USER BY EMAIL (john@example.com)"
curl -s -X GET "$BASE_URL/email?email=john@example.com" | jq .

# Get user by username
echo -e "\n5. GET USER BY USERNAME (jane_smith)"
curl -s -X GET "$BASE_URL/username?username=jane_smith" | jq .

# Check if email exists
echo -e "\n6. CHECK IF EMAIL EXISTS (john@example.com)"
curl -s -X GET "$BASE_URL/exists/email?email=john@example.com" | jq .

# Check if username exists
echo -e "\n7. CHECK IF USERNAME EXISTS (john_doe)"
curl -s -X GET "$BASE_URL/exists/username?username=john_doe" | jq .

# Check non-existent email
echo -e "\n8. CHECK NON-EXISTENT EMAIL"
curl -s -X GET "$BASE_URL/exists/email?email=notfound@example.com" | jq .

echo -e "\n===== Tests Completed ====="
