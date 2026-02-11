# 🧪 Testing Guide

Complete testing documentation for the Chat Application.

---

## Quick Start Testing

### Automated Test Script

```bash
# Start the system
./start.sh

# Wait 2-3 minutes, then run tests
./test-system.sh
```

The script will:
- Test all health endpoints
- Create 3 test users (Alice, Bob, Charlie)
- Test authentication (register, login, token refresh)
- Create user profiles
- Test user operations (get, update, search)
- Create direct and group chats
- Verify unauthorized access is blocked
- Check database persistence
- Provide summary with IDs and tokens

---

## Manual Testing

### 1. Test Authentication Flow

#### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

Save `accessToken` and `userId` from response.

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

#### Refresh Token
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "your-refresh-token"
  }'
```

---

### 2. Test User Operations

#### Create Profile
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "your-user-id",
    "username": "testuser",
    "email": "test@example.com"
  }'
```

#### Get Profile
```bash
curl -X GET http://localhost:8080/api/users/{userId} \
  -H "Authorization: Bearer {accessToken}"
```

#### Update Profile
```bash
curl -X PUT http://localhost:8080/api/users/{userId} \
  -H "Authorization: Bearer {accessToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "Available",
    "avatarUrl": "https://example.com/avatar.jpg"
  }'
```

#### Search Users
```bash
curl -X GET "http://localhost:8080/api/users/search?q=test" \
  -H "Authorization: Bearer {accessToken}"
```

---

### 3. Test Chat Operations

#### Create Direct Chat
```bash
curl -X POST http://localhost:8080/api/chats \
  -H "Authorization: Bearer {accessToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DIRECT",
    "memberIds": ["user-id-1", "user-id-2"]
  }'
```

#### Create Group Chat
```bash
curl -X POST http://localhost:8080/api/chats \
  -H "Authorization: Bearer {accessToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "GROUP",
    "name": "My Group",
    "memberIds": ["user-id-1", "user-id-2", "user-id-3"]
  }'
```

#### Get User's Chats
```bash
curl -X GET http://localhost:8080/api/chats \
  -H "Authorization: Bearer {accessToken}"
```

#### Get Chat Messages
```bash
curl -X GET "http://localhost:8080/api/chats/{chatId}/messages?page=0&size=50" \
  -H "Authorization: Bearer {accessToken}"
```

---

### 4. Test WebSocket Messaging

1. Open `http://localhost:8083/test-chat.html` in browser
2. Enter User ID from registration
3. Click "Connect"
4. Enter Chat ID
5. Click "Subscribe to Chat"
6. Type and send messages

**For real-time testing:**
- Open two browser windows
- Connect with different User IDs
- Subscribe to same Chat ID
- Send messages - should appear in both windows instantly!

---

## Testing Edge Cases

### 1. Invalid Authentication

```bash
# No token
curl -X GET http://localhost:8080/api/users/{userId}
# Expected: 401 Unauthorized

# Invalid token
curl -X GET http://localhost:8080/api/users/{userId} \
  -H "Authorization: Bearer invalid-token"
# Expected: 401 Unauthorized

# Expired token (wait 15 minutes after getting token)
# Expected: 401 Unauthorized
```

---

### 2. Validation Errors

```bash
# Invalid email
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "email": "not-an-email",
    "password": "password123"
  }'
# Expected: 400 Bad Request

# Short password
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "email": "test@example.com",
    "password": "123"
  }'
# Expected: 400 Bad Request

# Duplicate email
# Register same email twice
# Expected: 400 Bad Request
```

---

### 3. Authorization Checks

```bash
# User A tries to update User B's profile
curl -X PUT http://localhost:8080/api/users/{userB-id} \
  -H "Authorization: Bearer {userA-token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "Hacked"
  }'
# Currently allowed - TODO: Add ownership check

# User tries to access chat they're not member of
curl -X GET http://localhost:8080/api/chats/{other-chat-id} \
  -H "Authorization: Bearer {token}"
# Expected: 403 Forbidden
```

---

## Database Testing

### PostgreSQL Queries

```bash
# Auth Database
docker exec chat-application-auth-postgres-1 psql -U postgres -d auth_db

\dt  # List tables
SELECT * FROM auth_users;
SELECT * FROM refresh_tokens;

# User Database
docker exec chat-application-user-postgres-1 psql -U postgres -d user_db

SELECT * FROM users;
SELECT * FROM users WHERE online = true;

# Chat Database
docker exec chat-application-chat-postgres-1 psql -U postgres -d chat_db

SELECT * FROM chats;
SELECT * FROM chat_members;
SELECT c.id, c.type, COUNT(cm.user_id) as member_count 
FROM chats c 
JOIN chat_members cm ON c.id = cm.chat_id 
GROUP BY c.id, c.type;
```

---

### MongoDB Queries

```bash
docker exec -it chat-application-mongodb-1 mongosh

use chat_messages
db.messages.countDocuments()
db.messages.find().sort({createdAt: -1}).limit(10).pretty()
db.messages.find({chatId: "your-chat-id"}).sort({createdAt: -1})

# Check indexes
db.messages.getIndexes()
```

---

### Kafka Verification

```bash
# List topics
docker exec chat-application-kafka-1 kafka-topics \
  --list \
  --bootstrap-server localhost:9092

# Check topic details
docker exec chat-application-kafka-1 kafka-topics \
  --describe \
  --topic message.sent \
  --bootstrap-server localhost:9092

# Consume messages
docker exec chat-application-kafka-1 kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic message.sent \
  --from-beginning \
  --max-messages 10
```

---

## Performance Testing

### Load Testing with Apache Bench

```bash
# Install Apache Bench
# macOS: brew install httpd
# Ubuntu: sudo apt-get install apache2-utils

# Test login endpoint
ab -n 100 -c 10 \
  -p login-data.json \
  -T application/json \
  http://localhost:8080/api/auth/login

# login-data.json:
{
  "email": "test@example.com",
  "password": "password123"
}
```

---

### WebSocket Load Testing

Use tools like:
- Artillery.io
- K6
- JMeter with WebSocket plugin

---

## Monitoring Health

### Health Endpoints

```bash
# All services should return 200
curl http://localhost:8080/health
curl http://localhost:8081/api/auth/health
curl http://localhost:8082/api/users/health
curl http://localhost:8083/api/chats/health
```

---

### Docker Container Health

```bash
docker-compose ps

# All services should show "healthy" or "Up"
```

---

### View Logs

```bash
# All logs
docker-compose logs -f

# Specific service
docker-compose logs -f chat-service
docker-compose logs -f api-gateway

# Last 100 lines
docker-compose logs --tail=100 auth-service
```

---

## Troubleshooting

### Service Won't Start

```bash
# Check logs
docker-compose logs [service-name]

# Common issues:
# 1. Port already in use
# 2. Database not ready (wait longer)
# 3. Missing environment variables
```

---

### Database Connection Errors

```bash
# Check database is running
docker-compose ps postgres mongodb

# Check database logs
docker-compose logs auth-postgres
docker-compose logs mongodb

# Restart specific service
docker-compose restart auth-service
```

---

### WebSocket Connection Fails

```bash
# Check chat service logs
docker-compose logs chat-service

# Check if port 8083 is accessible
curl http://localhost:8083/api/chats/health

# Common issues:
# 1. Service not started
# 2. Firewall blocking WebSocket
# 3. Browser CORS issues (check browser console)
```

---

### Kafka Issues

```bash
# Check Kafka and Zookeeper
docker-compose ps kafka zookeeper

# Restart Kafka
docker-compose restart kafka

# Check Kafka logs
docker-compose logs kafka
```

---

## Test Coverage

### Current Coverage

- ✅ Authentication (register, login, refresh)
- ✅ User CRUD operations
- ✅ User search
- ✅ Chat creation (direct/group)
- ✅ Chat retrieval
- ✅ WebSocket messaging
- ✅ Message persistence
- ✅ Real-time broadcast
- ✅ Kafka event publishing
- ✅ JWT validation
- ✅ Unauthorized access blocking

### TODO: Add Tests For

- [ ] Token expiration handling
- [ ] Refresh token rotation
- [ ] Message editing/deletion
- [ ] User blocking
- [ ] File upload
- [ ] Message reactions
- [ ] Presence service integration
- [ ] Notification service integration

---

## CI/CD Testing

### GitHub Actions Example

```yaml
name: Test

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK 17
      uses: actions/setup-java@v2
      with:
        java-version: '17'
    
    - name: Start services
      run: |
        docker-compose up -d
        sleep 60
    
    - name: Run tests
      run: ./test-system.sh
    
    - name: Stop services
      run: docker-compose down
```

---

**Document Version**: 1.0  
**Last Updated**: 2026-02-11
