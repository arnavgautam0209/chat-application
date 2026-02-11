# 🏗️ Architecture Documentation

This document provides in-depth architectural decisions, patterns, and design choices for the Chat Application.

---

## Table of Contents

1. [System Overview](#system-overview)
2. [Architectural Patterns](#architectural-patterns)
3. [Service Design](#service-design)
4. [Data Architecture](#data-architecture)
5. [Communication Patterns](#communication-patterns)
6. [Security Architecture](#security-architecture)
7. [Scalability & Performance](#scalability--performance)
8. [Failure Handling](#failure-handling)
9. [Monitoring & Observability](#monitoring--observability)

---

## System Overview

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        Client Layer                          │
│              (Web, Mobile, Desktop - Future)                 │
└───────────────────────────┬─────────────────────────────────┘
                            │
                            │ HTTPS/WSS
                            │
┌───────────────────────────▼─────────────────────────────────┐
│                      API Gateway Layer                       │
│                   (Spring Cloud Gateway)                     │
│  • Request Routing  • JWT Validation  • CORS  • Rate Limit  │
└───────────────────────────┬─────────────────────────────────┘
                            │
          ┌─────────────────┼─────────────────┐
          │                 │                 │
┌─────────▼──────┐  ┌───────▼──────┐  ┌──────▼────────┐
│  Auth Service  │  │ User Service │  │ Chat Service  │
│                │  │              │  │               │
│ • Register     │  │ • Profiles   │  │ • WebSocket   │
│ • Login        │  │ • Search     │  │ • Messages    │
│ • JWT          │  │ • Status     │  │ • Kafka       │
└────────┬───────┘  └──────┬───────┘  └───────┬───────┘
         │                 │                  │
┌────────▼───────┐  ┌──────▼───────┐  ┌──────▼────────┐
│  PostgreSQL    │  │ PostgreSQL   │  │  PostgreSQL   │
│   (auth_db)    │  │  (user_db)   │  │  (chat_db)    │
└────────────────┘  └──────────────┘  │   +           │
                                       │  MongoDB      │
                                       │ (messages)    │
                                       └───────┬───────┘
                                               │
                                       ┌───────▼───────┐
                                       │     Kafka     │
                                       │  (Events)     │
                                       └───────────────┘
```

---

## Architectural Patterns

### 1. Microservices Architecture

**Pattern**: Decompose application into small, independent services

**Implementation**:
- 4 independent services (Gateway, Auth, User, Chat)
- Each service has single responsibility
- Services communicate via REST and events
- Independent deployment and scaling

**Benefits**:
- Technology diversity (can use different tech per service)
- Independent scaling
- Fault isolation
- Team autonomy

**Challenges**:
- Distributed system complexity
- Data consistency across services
- Network latency
- Testing complexity

---

### 2. API Gateway Pattern

**Pattern**: Single entry point for all client requests

**Implementation**: Spring Cloud Gateway (Reactive)

**Responsibilities**:
- Route requests to appropriate services
- Authenticate requests (JWT validation)
- CORS handling
- Rate limiting (future)
- Request/response transformation
- Aggregation (future)

**Why Reactive?**
- Non-blocking I/O
- Better resource utilization
- Handles high concurrent connections
- Backpressure support

---

### 3. Database Per Service Pattern

**Pattern**: Each service owns its data

**Implementation**:
- Auth Service → PostgreSQL (auth_db)
- User Service → PostgreSQL (user_db)
- Chat Service → PostgreSQL (chat_db) + MongoDB (messages)

**Benefits**:
- Loose coupling
- Independent schema evolution
- Technology choice freedom
- Service isolation

**Challenges**:
- Data duplication (eventual consistency)
- Distributed transactions (avoided by design)
- Queries across services complex

**Solution for Cross-Service Queries**:
- Event-driven sync (Kafka)
- Caching (Redis - future)
- API composition at gateway (future)

---

### 4. Event-Driven Architecture

**Pattern**: Services communicate via asynchronous events

**Implementation**: Apache Kafka

**Event Flow**:
```
Chat Service → Kafka Topic → Notification Service (future)
                          → Analytics Service (future)
                          → Search Indexer (future)
```

**Events**:
- `message.sent` - New message created
- `message.read` - Message marked as read
- `user.online` - User connected
- `user.offline` - User disconnected

**Benefits**:
- Loose coupling
- Scalability
- Fault tolerance
- Audit trail

---

### 5. CQRS (Light Implementation)

**Pattern**: Separate read and write models

**Implementation** (Chat Service):
- **Write**: Save to MongoDB (append-only)
- **Read**: Query MongoDB with pagination

**Future Enhancement**:
- Read model in Elasticsearch for advanced search
- Materialized views for frequently accessed data

---

## Service Design

### API Gateway

**Technology**: Spring Cloud Gateway (WebFlux - Reactive)

**Key Components**:
- `JwtAuthenticationFilter` - JWT validation
- `RouteLocator` - Route configuration
- `CorsConfig` - CORS policy

**Route Rules**:
```
/api/auth/**  → auth-service (public)
/api/users/** → user-service (protected)
/api/chats/** → chat-service (protected)
/ws/**        → chat-service (WebSocket)
```

**Flow**:
1. Client request arrives at gateway
2. JWT validation filter checks token
3. Extract userId from JWT
4. Add `X-User-Id` header
5. Route to appropriate service
6. Service trusts gateway's userId

---

### Auth Service

**Responsibility**: Authentication and authorization

**Database**: PostgreSQL

**Tables**:
- `auth_users` - User credentials
- `refresh_tokens` - Long-lived tokens

**Key Features**:
- BCrypt password hashing (cost factor 10)
- JWT access tokens (15 min expiry)
- Refresh tokens (7 days expiry)
- Token revocation via logout

**Security**:
- Passwords never logged
- Refresh tokens can be revoked
- JWT secret in environment variable
- HTTPS in production

---

### User Service

**Responsibility**: User profile management

**Database**: PostgreSQL

**Tables**:
- `users` - Profile data

**Key Features**:
- User search (case-insensitive)
- Avatar management
- Status messages
- Online/offline tracking

**Why Separate from Auth?**
- Different scaling needs
- Profile updates don't affect auth
- Can add features without touching auth
- Clear separation of concerns

---

### Chat Service

**Responsibility**: Real-time messaging

**Databases**: 
- PostgreSQL (chat metadata)
- MongoDB (messages)

**PostgreSQL Tables**:
- `chats` - Chat metadata
- `chat_members` - Chat membership

**MongoDB Collections**:
- `messages` - Message documents

**Key Components**:
- `WebSocketConfig` - STOMP configuration
- `WebSocketController` - Real-time message handling
- `ChatController` - REST API
- `KafkaProducer` - Event publishing

**WebSocket Flow**:
```
1. Client connects: /ws
2. Client subscribes: /topic/chat/{chatId}
3. Client sends to: /app/chat.send
4. Server saves to MongoDB
5. Server broadcasts to: /topic/chat/{chatId}
6. Server publishes to Kafka: message.sent
7. All subscribers receive message
```

---

## Data Architecture

### PostgreSQL Schema Design

#### Auth Service
```sql
-- auth_users
id UUID PRIMARY KEY
email VARCHAR UNIQUE
password_hash TEXT
created_at TIMESTAMP

-- refresh_tokens
id UUID PRIMARY KEY
token TEXT UNIQUE
user_id UUID
expires_at TIMESTAMP
```

#### User Service
```sql
-- users
id UUID PRIMARY KEY
username VARCHAR UNIQUE
email VARCHAR UNIQUE
avatar_url TEXT
status TEXT
online BOOLEAN
last_seen TIMESTAMP
```

#### Chat Service
```sql
-- chats
id UUID PRIMARY KEY
type VARCHAR (DIRECT/GROUP)
name VARCHAR
created_at TIMESTAMP

-- chat_members
id UUID PRIMARY KEY
chat_id UUID
user_id UUID
role VARCHAR (ADMIN/MEMBER)
UNIQUE(chat_id, user_id)
```

### MongoDB Schema Design

```javascript
// messages collection
{
  _id: ObjectId,
  chatId: "uuid",
  senderId: "uuid",
  content: "Hello!",
  type: "TEXT",
  mediaUrl: null,
  status: "SENT",
  createdAt: ISODate
}

// Indexes
db.messages.createIndex({ chatId: 1, createdAt: -1 })
db.messages.createIndex({ senderId: 1 })
```

**Why MongoDB for Messages?**
- Write-heavy workload (append-only)
- Flexible schema (easy to add message types)
- Horizontal scaling (sharding by chatId)
- Better performance for time-series data

---

## Communication Patterns

### Synchronous (REST)

**Used For**:
- Client to Gateway (all requests)
- Gateway to Services (request-response)

**Pattern**: HTTP/REST with JSON

**Example**:
```
Client → GET /api/users/{id} → Gateway → User Service → Response
```

---

### Asynchronous (Kafka)

**Used For**:
- Service-to-service events
- Fire-and-forget operations
- Multiple consumers

**Pattern**: Publish-Subscribe

**Example**:
```
Chat Service → message.sent → Kafka
                               ↓
                         Notification Service (future)
                         Analytics Service (future)
```

---

### Real-time (WebSocket)

**Used For**:
- Bidirectional real-time communication
- Push notifications from server

**Pattern**: WebSocket with STOMP

**Lifecycle**:
1. HTTP upgrade to WebSocket
2. STOMP handshake
3. Subscribe to topics
4. Bidirectional messaging
5. Disconnect

---

## Security Architecture

### Authentication Flow

```
1. User Registration
   → Password hashed with BCrypt
   → Stored in auth_db

2. User Login
   → Verify password
   → Generate JWT access token (15 min)
   → Generate refresh token (7 days)
   → Store refresh token in DB

3. API Request
   → Client includes: Authorization: Bearer {token}
   → Gateway validates JWT
   → Gateway adds X-User-Id header
   → Service uses userId

4. Token Refresh
   → Client sends refresh token
   → Auth service validates
   → Issues new access token
   → Same refresh token reused

5. Logout
   → Delete refresh token from DB
   → Client discards tokens
```

### JWT Structure

```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "user-uuid",
    "email": "user@example.com",
    "iat": 1234567890,
    "exp": 1234568790
  },
  "signature": "HMACSHA256(...)"
}
```

---

## Scalability & Performance

### Horizontal Scaling

| Service | Strategy |
|---------|----------|
| Gateway | Stateless - add instances behind load balancer |
| Auth | Stateless - add instances |
| User | Stateless - add instances |
| Chat (REST) | Stateless - add instances |
| Chat (WebSocket) | Sticky sessions OR Redis pub/sub |

### Database Scaling

**PostgreSQL**:
- Read replicas for read-heavy queries
- Vertical scaling (more CPU/RAM)
- Connection pooling (HikariCP)

**MongoDB**:
- Sharding by chatId
- Replica sets for high availability
- Compound indexes for query optimization

**Kafka**:
- Increase partitions for parallelism
- Consumer groups for load distribution

---

### Caching Strategy (Future)

```
Redis Cache
├── User Profiles (TTL: 1 hour)
├── Online Status (TTL: 5 minutes)
├── Chat Metadata (TTL: 30 minutes)
└── Recent Messages (TTL: 10 minutes)
```

---

## Failure Handling

### Service Failures

**Circuit Breaker** (future - Resilience4j):
```
User Service Down
    ↓
Circuit Open
    ↓
Return Cached Data OR Degraded Response
```

### Database Failures

- Connection pooling with retry
- Read replicas failover
- Graceful degradation

### Kafka Failures

- Producer retries (3 attempts)
- Dead letter queue for failed messages
- Consumer group rebalancing

---

## Monitoring & Observability

### Health Checks

Each service exposes `/health` endpoint:
- Database connectivity
- Kafka connectivity
- Memory usage

### Logging

- Structured logging (JSON)
- Correlation IDs for tracing
- Log levels: DEBUG, INFO, WARN, ERROR

### Metrics (Future)

- Prometheus for metrics collection
- Grafana for visualization
- Key metrics:
  - Request rate
  - Error rate
  - Response time (p50, p95, p99)
  - WebSocket connections
  - Kafka lag

### Distributed Tracing (Future)

- Zipkin/Jaeger integration
- Trace requests across services
- Identify bottlenecks

---

## Trade-offs & Alternatives

### Chosen vs Alternatives

| Decision | Chosen | Alternative | Why Chosen |
|----------|--------|-------------|------------|
| Architecture | Microservices | Monolith | Learning, scalability |
| Gateway | Spring Cloud Gateway | Nginx/Kong | Spring ecosystem |
| Auth | JWT | Session | Stateless, mobile-friendly |
| DB (Messages) | MongoDB | PostgreSQL | Write performance |
| Messaging | Kafka | RabbitMQ | Event replay, analytics |
| Real-time | WebSocket | Long Polling | Low latency |

---

**Document Version**: 1.0  
**Last Updated**: 2026-02-11  
**Author**: Arnav Gautam
