# 📡 API Documentation

Complete API reference for the Chat Application.

---

## Base URL

```
Production: https://api.chatapp.com (future)
Development: http://localhost:8080
```

---

## Authentication

All protected endpoints require a JWT token in the Authorization header:

```
Authorization: Bearer {accessToken}
```

Token expiry: 15 minutes  
Refresh token expiry: 7 days

---

## API Endpoints

### 🔐 Authentication APIs

#### 1. Register User

Creates a new user account.

**Endpoint**: `POST /api/auth/register`

**Request Body**:
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Validation**:
- `username`: 3-50 characters, required
- `email`: Valid email format, required, unique
- `password`: Minimum 8 characters, required

**Success Response** (201 Created):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john@example.com"
}
```

**Error Responses**:
```json
// 400 Bad Request - Email already exists
{
  "status": 400,
  "message": "Email already registered",
  "timestamp": "2026-02-11T10:30:00"
}

// 400 Bad Request - Username taken
{
  "status": 400,
  "message": "Username already taken",
  "timestamp": "2026-02-11T10:30:00"
}

// 400 Bad Request - Validation error
{
  "status": 400,
  "message": "Validation failed: {email=Email must be valid}",
  "timestamp": "2026-02-11T10:30:00"
}
```

---

#### 2. Login

Authenticates user and returns tokens.

**Endpoint**: `POST /api/auth/login`

**Request Body**:
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Success Response** (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john@example.com"
}
```

**Error Responses**:
```json
// 401 Unauthorized - Invalid credentials
{
  "status": 401,
  "message": "Invalid credentials",
  "timestamp": "2026-02-11T10:30:00"
}

// 403 Forbidden - Account disabled
{
  "status": 403,
  "message": "Account is disabled",
  "timestamp": "2026-02-11T10:30:00"
}
```

---

#### 3. Refresh Token

Gets new access token using refresh token.

**Endpoint**: `POST /api/auth/refresh`

**Request Body**:
```json
{
  "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**Success Response** (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john@example.com"
}
```

**Error Responses**:
```json
// 401 Unauthorized - Invalid token
{
  "status": 401,
  "message": "Invalid refresh token",
  "timestamp": "2026-02-11T10:30:00"
}

// 401 Unauthorized - Expired token
{
  "status": 401,
  "message": "Refresh token expired",
  "timestamp": "2026-02-11T10:30:00"
}
```

---

### 👤 User APIs

#### 4. Create User Profile

Creates user profile (typically called after registration).

**Endpoint**: `POST /api/users`

**Request Body**:
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "email": "john@example.com"
}
```

**Success Response** (201 Created):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "email": "john@example.com",
  "avatarUrl": null,
  "status": null,
  "online": false,
  "lastSeen": null,
  "createdAt": "2026-02-11T10:30:00"
}
```

---

#### 5. Get User Profile

Retrieves user profile by ID.

**Endpoint**: `GET /api/users/{userId}`

**Headers**: `Authorization: Bearer {token}`

**Success Response** (200 OK):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "email": "john@example.com",
  "avatarUrl": "https://example.com/avatar.jpg",
  "status": "Available",
  "online": true,
  "lastSeen": "2026-02-11T10:30:00",
  "createdAt": "2026-02-11T09:00:00"
}
```

---

#### 6. Update User Profile

Updates user profile information.

**Endpoint**: `PUT /api/users/{userId}`

**Headers**: `Authorization: Bearer {token}`

**Request Body**:
```json
{
  "username": "john_updated",
  "avatarUrl": "https://example.com/new-avatar.jpg",
  "status": "Busy - In a meeting"
}
```

**Success Response** (200 OK):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_updated",
  "email": "john@example.com",
  "avatarUrl": "https://example.com/new-avatar.jpg",
  "status": "Busy - In a meeting",
  "online": true,
  "lastSeen": "2026-02-11T10:30:00",
  "createdAt": "2026-02-11T09:00:00"
}
```

---

#### 7. Search Users

Searches users by username or email.

**Endpoint**: `GET /api/users/search?q={query}`

**Headers**: `Authorization: Bearer {token}`

**Query Parameters**:
- `q`: Search query (case-insensitive)

**Success Response** (200 OK):
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "john_doe",
    "email": "john@example.com",
    "avatarUrl": "https://example.com/avatar.jpg",
    "status": "Available",
    "online": true,
    "lastSeen": null,
    "createdAt": "2026-02-11T09:00:00"
  }
]
```

---

#### 8. Get Online Users

Retrieves list of currently online users.

**Endpoint**: `GET /api/users/online`

**Headers**: `Authorization: Bearer {token}`

**Success Response** (200 OK):
```json
[
  {
    "id": "user-id-1",
    "username": "alice",
    "online": true
  },
  {
    "id": "user-id-2",
    "username": "bob",
    "online": true
  }
]
```

---

### 💬 Chat APIs

#### 9. Create Chat

Creates a new direct or group chat.

**Endpoint**: `POST /api/chats`

**Headers**: `Authorization: Bearer {token}`

**Request Body (Direct Chat)**:
```json
{
  "type": "DIRECT",
  "memberIds": [
    "user-id-1",
    "user-id-2"
  ]
}
```

**Request Body (Group Chat)**:
```json
{
  "type": "GROUP",
  "name": "Team Chat",
  "memberIds": [
    "user-id-1",
    "user-id-2",
    "user-id-3"
  ]
}
```

**Success Response** (201 Created):
```json
{
  "id": "chat-id-123",
  "type": "GROUP",
  "name": "Team Chat",
  "memberIds": [
    "user-id-1",
    "user-id-2",
    "user-id-3"
  ],
  "lastMessage": null,
  "createdAt": "2026-02-11T10:30:00",
  "updatedAt": "2026-02-11T10:30:00"
}
```

---

#### 10. Get User's Chats

Retrieves all chats for the authenticated user.

**Endpoint**: `GET /api/chats`

**Headers**: `Authorization: Bearer {token}`

**Success Response** (200 OK):
```json
[
  {
    "id": "chat-id-1",
    "type": "DIRECT",
    "name": null,
    "memberIds": ["user-id-1", "user-id-2"],
    "lastMessage": {
      "id": "msg-id-123",
      "content": "Hello!",
      "senderId": "user-id-2",
      "createdAt": "2026-02-11T10:25:00",
      "status": "READ"
    },
    "createdAt": "2026-02-10T15:00:00",
    "updatedAt": "2026-02-11T10:25:00"
  },
  {
    "id": "chat-id-2",
    "type": "GROUP",
    "name": "Team Chat",
    "memberIds": ["user-id-1", "user-id-2", "user-id-3"],
    "lastMessage": null,
    "createdAt": "2026-02-11T10:30:00",
    "updatedAt": "2026-02-11T10:30:00"
  }
]
```

---

#### 11. Get Chat Details

Retrieves specific chat details.

**Endpoint**: `GET /api/chats/{chatId}`

**Headers**: `Authorization: Bearer {token}`

**Success Response** (200 OK):
```json
{
  "id": "chat-id-123",
  "type": "GROUP",
  "name": "Team Chat",
  "memberIds": [
    "user-id-1",
    "user-id-2",
    "user-id-3"
  ],
  "lastMessage": {
    "id": "msg-id-456",
    "content": "Meeting at 3 PM",
    "senderId": "user-id-2",
    "createdAt": "2026-02-11T14:00:00",
    "status": "DELIVERED"
  },
  "createdAt": "2026-02-11T10:30:00",
  "updatedAt": "2026-02-11T14:00:00"
}
```

---

#### 12. Get Chat Messages

Retrieves messages for a chat with pagination.

**Endpoint**: `GET /api/chats/{chatId}/messages?page={page}&size={size}`

**Headers**: `Authorization: Bearer {token}`

**Query Parameters**:
- `page`: Page number (default: 0)
- `size`: Page size (default: 50, max: 100)

**Success Response** (200 OK):
```json
{
  "content": [
    {
      "id": "msg-id-1",
      "chatId": "chat-id-123",
      "senderId": "user-id-2",
      "senderUsername": "alice",
      "content": "Hello everyone!",
      "type": "TEXT",
      "mediaUrl": null,
      "status": "READ",
      "createdAt": "2026-02-11T10:35:00"
    },
    {
      "id": "msg-id-2",
      "chatId": "chat-id-123",
      "senderId": "user-id-1",
      "senderUsername": "john_doe",
      "content": "Hi Alice!",
      "type": "TEXT",
      "mediaUrl": null,
      "status": "SENT",
      "createdAt": "2026-02-11T10:36:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 50
  },
  "totalElements": 2,
  "totalPages": 1,
  "last": true
}
```

---

### 🔌 WebSocket APIs

#### Connection

**Endpoint**: `ws://localhost:8083/ws` or `wss://api.chatapp.com/ws`

**Protocol**: STOMP over WebSocket with SockJS fallback

**JavaScript Example**:
```javascript
const socket = new SockJS('http://localhost:8083/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to chat
    stompClient.subscribe('/topic/chat/chat-id-123', function(message) {
        const msg = JSON.parse(message.body);
        console.log('New message:', msg);
    });
});
```

---

#### 13. Send Message

**Destination**: `/app/chat.send`

**Message Format**:
```json
{
  "chatId": "chat-id-123",
  "content": "Hello World!",
  "type": "TEXT",
  "mediaUrl": null
}
```

**Message Types**:
- `TEXT` - Plain text message
- `IMAGE` - Image message (mediaUrl required)
- `FILE` - File attachment (mediaUrl required)
- `AUDIO` - Voice message (mediaUrl required)
- `VIDEO` - Video message (mediaUrl required)

**Broadcast Destination**: `/topic/chat/{chatId}`

**Broadcast Format**:
```json
{
  "id": "msg-id-123",
  "chatId": "chat-id-123",
  "senderId": "user-id-1",
  "senderUsername": "john_doe",
  "content": "Hello World!",
  "type": "TEXT",
  "mediaUrl": null,
  "status": "SENT",
  "createdAt": "2026-02-11T10:40:00"
}
```

---

#### 14. Mark Message as Read

**Destination**: `/app/chat.read`

**Message Format**:
```json
{
  "chatId": "chat-id-123",
  "messageId": "msg-id-123"
}
```

**Broadcast Destination**: `/topic/chat/{chatId}/read`

**Broadcast Format**:
```json
{
  "messageId": "msg-id-123",
  "userId": "user-id-1"
}
```

---

#### 15. Typing Indicator

**Destination**: `/app/chat.typing`

**Message Format**:
```json
{
  "chatId": "chat-id-123",
  "typing": true
}
```

**Broadcast Destination**: `/topic/chat/{chatId}/typing`

**Broadcast Format**:
```json
{
  "userId": "user-id-1",
  "typing": true
}
```

---

## Error Responses

All error responses follow this format:

```json
{
  "status": 400,
  "message": "Error description",
  "timestamp": "2026-02-11T10:30:00"
}
```

### Common Status Codes

| Code | Meaning | Description |
|------|---------|-------------|
| 200 | OK | Successful request |
| 201 | Created | Resource created successfully |
| 400 | Bad Request | Invalid request data |
| 401 | Unauthorized | Missing or invalid token |
| 403 | Forbidden | No permission to access resource |
| 404 | Not Found | Resource not found |
| 500 | Internal Server Error | Server error |

---

## Rate Limiting (Future)

| Endpoint | Rate Limit |
|----------|------------|
| `/api/auth/login` | 5 requests / minute |
| `/api/auth/register` | 3 requests / hour |
| All other endpoints | 100 requests / minute |

---

## Postman Collection

Import this collection for easy testing:

```json
{
  "info": {
    "name": "Chat Application API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "auth": {
    "type": "bearer",
    "bearer": [{
      "key": "token",
      "value": "{{accessToken}}",
      "type": "string"
    }]
  },
  "variable": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080"
    },
    {
      "key": "accessToken",
      "value": ""
    }
  ]
}
```

---

**API Version**: 1.0  
**Last Updated**: 2026-02-11
