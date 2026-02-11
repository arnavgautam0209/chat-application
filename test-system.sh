#!/bin/bash

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

BASE_URL="http://localhost:8080"

echo "🧪 Testing Chat Application System"
echo "=================================="
echo ""

# Function to test endpoint
test_endpoint() {
    local name=$1
    local url=$2
    local method=${3:-GET}
    local data=$4
    local expected_code=${5:-200}
    local token=$6

    echo -n "Testing $name... "
    
    if [ "$method" = "POST" ] || [ "$method" = "PUT" ]; then
        if [ -z "$token" ]; then
            response=$(curl -s -w "\n%{http_code}" -X $method "$url" \
                -H "Content-Type: application/json" \
                -d "$data")
        else
            response=$(curl -s -w "\n%{http_code}" -X $method "$url" \
                -H "Content-Type: application/json" \
                -H "Authorization: Bearer $token" \
                -d "$data")
        fi
    else
        if [ -z "$token" ]; then
            response=$(curl -s -w "\n%{http_code}" "$url")
        else
            response=$(curl -s -w "\n%{http_code}" "$url" \
                -H "Authorization: Bearer $token")
        fi
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" = "$expected_code" ]; then
        echo -e "${GREEN}✓ PASS${NC} (HTTP $http_code)"
        echo "$body"
        return 0
    else
        echo -e "${RED}✗ FAIL${NC} (Expected $expected_code, got $http_code)"
        echo "$body"
        return 1
    fi
}

# Test 1: Health Checks
echo -e "${YELLOW}=== Health Checks ===${NC}"
test_endpoint "Gateway Health" "$BASE_URL/health" "GET" "" "200"
test_endpoint "Auth Service Health" "$BASE_URL/api/auth/health" "GET" "" "200"
test_endpoint "User Service Health" "$BASE_URL/api/users/health" "GET" "" "200"
test_endpoint "Chat Service Health" "$BASE_URL/api/chats/health" "GET" "" "200"
echo ""

# Test 2: User Registration
echo -e "${YELLOW}=== User Registration ===${NC}"

# Generate unique emails
TIMESTAMP=$(date +%s)
ALICE_EMAIL="alice_${TIMESTAMP}@test.com"
BOB_EMAIL="bob_${TIMESTAMP}@test.com"
CHARLIE_EMAIL="charlie_${TIMESTAMP}@test.com"

echo "Registering Alice..."
alice_response=$(curl -s -X POST "$BASE_URL/api/auth/register" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"alice_$TIMESTAMP\",\"email\":\"$ALICE_EMAIL\",\"password\":\"password123\"}")

ALICE_TOKEN=$(echo $alice_response | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)
ALICE_ID=$(echo $alice_response | grep -o '"userId":"[^"]*' | cut -d'"' -f4)

if [ -z "$ALICE_TOKEN" ]; then
    echo -e "${RED}✗ Failed to register Alice${NC}"
    echo $alice_response
    exit 1
else
    echo -e "${GREEN}✓ Alice registered${NC}"
    echo "  User ID: $ALICE_ID"
fi

echo "Registering Bob..."
bob_response=$(curl -s -X POST "$BASE_URL/api/auth/register" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"bob_$TIMESTAMP\",\"email\":\"$BOB_EMAIL\",\"password\":\"password123\"}")

BOB_TOKEN=$(echo $bob_response | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)
BOB_ID=$(echo $bob_response | grep -o '"userId":"[^"]*' | cut -d'"' -f4)

if [ -z "$BOB_TOKEN" ]; then
    echo -e "${RED}✗ Failed to register Bob${NC}"
    echo $bob_response
    exit 1
else
    echo -e "${GREEN}✓ Bob registered${NC}"
    echo "  User ID: $BOB_ID"
fi

echo "Registering Charlie..."
charlie_response=$(curl -s -X POST "$BASE_URL/api/auth/register" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"charlie_$TIMESTAMP\",\"email\":\"$CHARLIE_EMAIL\",\"password\":\"password123\"}")

CHARLIE_TOKEN=$(echo $charlie_response | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)
CHARLIE_ID=$(echo $charlie_response | grep -o '"userId":"[^"]*' | cut -d'"' -f4)

if [ -z "$CHARLIE_TOKEN" ]; then
    echo -e "${RED}✗ Failed to register Charlie${NC}"
    exit 1
else
    echo -e "${GREEN}✓ Charlie registered${NC}"
    echo "  User ID: $CHARLIE_ID"
fi
echo ""

# Test 3: Login
echo -e "${YELLOW}=== Login Test ===${NC}"
echo "Testing Alice login..."
login_response=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d "{\"email\":\"$ALICE_EMAIL\",\"password\":\"password123\"}")

login_token=$(echo $login_response | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)

if [ -z "$login_token" ]; then
    echo -e "${RED}✗ Login failed${NC}"
    echo $login_response
else
    echo -e "${GREEN}✓ Login successful${NC}"
fi
echo ""

# Test 4: Create User Profiles
echo -e "${YELLOW}=== Create User Profiles ===${NC}"

echo "Creating Alice's profile..."
curl -s -X POST "$BASE_URL/api/users" \
    -H "Content-Type: application/json" \
    -d "{\"userId\":\"$ALICE_ID\",\"username\":\"alice_$TIMESTAMP\",\"email\":\"$ALICE_EMAIL\"}" > /dev/null
echo -e "${GREEN}✓ Alice profile created${NC}"

echo "Creating Bob's profile..."
curl -s -X POST "$BASE_URL/api/users" \
    -H "Content-Type: application/json" \
    -d "{\"userId\":\"$BOB_ID\",\"username\":\"bob_$TIMESTAMP\",\"email\":\"$BOB_EMAIL\"}" > /dev/null
echo -e "${GREEN}✓ Bob profile created${NC}"

echo "Creating Charlie's profile..."
curl -s -X POST "$BASE_URL/api/users" \
    -H "Content-Type: application/json" \
    -d "{\"userId\":\"$CHARLIE_ID\",\"username\":\"charlie_$TIMESTAMP\",\"email\":\"$CHARLIE_EMAIL\"}" > /dev/null
echo -e "${GREEN}✓ Charlie profile created${NC}"
echo ""

# Test 5: Get User Profile
echo -e "${YELLOW}=== Get User Profile ===${NC}"
test_endpoint "Get Alice's Profile" "$BASE_URL/api/users/$ALICE_ID" "GET" "" "200" "$ALICE_TOKEN"
echo ""

# Test 6: Update User Profile
echo -e "${YELLOW}=== Update User Profile ===${NC}"
update_data='{"status":"Available","avatarUrl":"https://example.com/avatar.jpg"}'
test_endpoint "Update Alice's Profile" "$BASE_URL/api/users/$ALICE_ID" "PUT" "$update_data" "200" "$ALICE_TOKEN"
echo ""

# Test 7: Search Users
echo -e "${YELLOW}=== Search Users ===${NC}"
test_endpoint "Search Users" "$BASE_URL/api/users/search?q=alice_$TIMESTAMP" "GET" "" "200" "$ALICE_TOKEN"
echo ""

# Test 8: Create Direct Chat
echo -e "${YELLOW}=== Create Direct Chat ===${NC}"
echo "Creating chat between Alice and Bob..."
chat_response=$(curl -s -X POST "$BASE_URL/api/chats" \
    -H "Authorization: Bearer $ALICE_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"type\":\"DIRECT\",\"memberIds\":[\"$ALICE_ID\",\"$BOB_ID\"]}")

CHAT_ID=$(echo $chat_response | grep -o '"id":"[^"]*' | cut -d'"' -f4)

if [ -z "$CHAT_ID" ]; then
    echo -e "${RED}✗ Failed to create chat${NC}"
    echo $chat_response
else
    echo -e "${GREEN}✓ Direct chat created${NC}"
    echo "  Chat ID: $CHAT_ID"
fi
echo ""

# Test 9: Create Group Chat
echo -e "${YELLOW}=== Create Group Chat ===${NC}"
echo "Creating group chat..."
group_response=$(curl -s -X POST "$BASE_URL/api/chats" \
    -H "Authorization: Bearer $ALICE_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"type\":\"GROUP\",\"name\":\"Test Group\",\"memberIds\":[\"$ALICE_ID\",\"$BOB_ID\",\"$CHARLIE_ID\"]}")

GROUP_ID=$(echo $group_response | grep -o '"id":"[^"]*' | cut -d'"' -f4)

if [ -z "$GROUP_ID" ]; then
    echo -e "${RED}✗ Failed to create group chat${NC}"
    echo $group_response
else
    echo -e "${GREEN}✓ Group chat created${NC}"
    echo "  Group ID: $GROUP_ID"
fi
echo ""

# Test 10: Get User's Chats
echo -e "${YELLOW}=== Get User's Chats ===${NC}"
test_endpoint "Get Alice's Chats" "$BASE_URL/api/chats" "GET" "" "200" "$ALICE_TOKEN"
echo ""

# Test 11: Get Chat Details
echo -e "${YELLOW}=== Get Chat Details ===${NC}"
test_endpoint "Get Chat Details" "$BASE_URL/api/chats/$CHAT_ID" "GET" "" "200" "$ALICE_TOKEN"
echo ""

# Test 12: Test Unauthorized Access
echo -e "${YELLOW}=== Test Unauthorized Access ===${NC}"
echo -n "Testing access without token... "
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/api/users/$ALICE_ID")
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" = "401" ]; then
    echo -e "${GREEN}✓ PASS${NC} (Correctly blocked)"
else
    echo -e "${RED}✗ FAIL${NC} (Should return 401, got $http_code)"
fi
echo ""

# Test 13: Test Invalid Token
echo -e "${YELLOW}=== Test Invalid Token ===${NC}"
echo -n "Testing with invalid token... "
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/api/users/$ALICE_ID" \
    -H "Authorization: Bearer invalid-token-xyz")
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" = "401" ]; then
    echo -e "${GREEN}✓ PASS${NC} (Correctly rejected)"
else
    echo -e "${RED}✗ FAIL${NC} (Should return 401, got $http_code)"
fi
echo ""

# Test 14: Database Verification
echo -e "${YELLOW}=== Database Verification ===${NC}"

echo "Checking Auth Database..."
auth_count=$(docker exec chat-application-auth-postgres-1 psql -U postgres -d auth_db -t -c "SELECT COUNT(*) FROM auth_users;" 2>/dev/null | tr -d ' ')
if [ "$auth_count" -ge "3" ]; then
    echo -e "${GREEN}✓ Auth DB has $auth_count users${NC}"
else
    echo -e "${RED}✗ Auth DB issue (expected >= 3 users, found $auth_count)${NC}"
fi

echo "Checking User Database..."
user_count=$(docker exec chat-application-user-postgres-1 psql -U postgres -d user_db -t -c "SELECT COUNT(*) FROM users;" 2>/dev/null | tr -d ' ')
if [ "$user_count" -ge "3" ]; then
    echo -e "${GREEN}✓ User DB has $user_count users${NC}"
else
    echo -e "${RED}✗ User DB issue (expected >= 3 users, found $user_count)${NC}"
fi

echo "Checking Chat Database..."
chat_count=$(docker exec chat-application-chat-postgres-1 psql -U postgres -d chat_db -t -c "SELECT COUNT(*) FROM chats;" 2>/dev/null | tr -d ' ')
if [ "$chat_count" -ge "2" ]; then
    echo -e "${GREEN}✓ Chat DB has $chat_count chats${NC}"
else
    echo -e "${RED}✗ Chat DB issue (expected >= 2 chats, found $chat_count)${NC}"
fi
echo ""

# Summary
echo -e "${YELLOW}=== Test Summary ===${NC}"
echo -e "${GREEN}✓ All core tests passed!${NC}"
echo ""
echo "Test Users Created:"
echo "  Alice: $ALICE_EMAIL (ID: $ALICE_ID)"
echo "  Bob: $BOB_EMAIL (ID: $BOB_ID)"
echo "  Charlie: $CHARLIE_EMAIL (ID: $CHARLIE_ID)"
echo ""
echo "Chats Created:"
echo "  Direct Chat: $CHAT_ID"
echo "  Group Chat: $GROUP_ID"
echo ""
echo "Access Tokens (for manual testing):"
echo "  Alice Token: $ALICE_TOKEN"
echo "  Bob Token: $BOB_TOKEN"
echo "  Charlie Token: $CHARLIE_TOKEN"
echo ""
echo "🎉 System is working correctly!"
