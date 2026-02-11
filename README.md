# 💬 Real-Time Chat Application

A **production-grade, scalable chat application** built with Spring Boot microservices architecture, featuring real-time messaging, event-driven communication, and dual database design.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-brightgreen)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-3.5-black)
![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-yellow)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)

---

## 🎯 Project Overview

This is a **WhatsApp-like chat application** demonstrating modern microservices architecture, real-time communication, and scalable system design principles. Built as a learning project and interview showcase.

### Key Features

✅ **Real-time Messaging** - WebSocket with STOMP protocol  
✅ **Microservices Architecture** - 4 independent, scalable services  
✅ **Event-Driven Design** - Apache Kafka for async communication  
✅ **Dual Database Strategy** - PostgreSQL + MongoDB for optimal performance  
✅ **JWT Authentication** - Secure, stateless authentication  
✅ **API Gateway Pattern** - Centralized routing and security  
✅ **Docker Compose** - One-command deployment  
✅ **1:1 & Group Chat** - Direct messages and group conversations  
✅ **Read Receipts** - Message delivery status tracking  
✅ **Typing Indicators** - Real-time typing awareness  
✅ **Message Pagination** - Efficient message history loading  

---

## 🏗️ System Architecture

\`\`\`
                    ┌─────────────────────────┐
                    │     API GATEWAY         │
                    │     (Port 8080)         │
                    │  - JWT Validation       │
                    │  - Request Routing      │
                    │  - CORS Handling        │
                    └───────────┬─────────────┘
                                │
            ┌───────────────────┼───────────────────┐
            │                   │                   │
    ┌───────▼────────┐  ┌───────▼────────┐  ┌──────▼──────────┐
    │  Auth Service  │  │  User Service  │  │  Chat Service   │
    │   (Port 8081)  │  │   (Port 8082)  │  │   (Port 8083)   │
    │                │  │                │  │                 │
    │ - Registration │  │ - User Profile │  │ - WebSocket     │
    │ - Login        │  │ - Avatar       │  │ - Messages      │
    │ - JWT Tokens   │  │ - Status       │  │ - Kafka Events  │
    │ - Refresh      │  │ - Search       │  │ - Chat Mgmt     │
    └───────┬────────┘  └───────┬────────┘  └──────┬──────────┘
            │                   │                   │
    ┌───────▼────────┐  ┌───────▼────────┐  ┌──────▼──────────┐
    │  PostgreSQL    │  │  PostgreSQL    │  │  PostgreSQL     │
    │   auth_db      │  │   user_db      │  │   chat_db       │
    │ (Port 5432)    │  │ (Port 5433)    │  │ (Port 5434)     │
    └────────────────┘  └────────────────┘  └──────┬──────────┘
                                                    │
                                            ┌───────▼──────────┐
                                            │    MongoDB       │
                                            │  chat_messages   │
                                            │  (Port 27017)    │
                                            └───────┬──────────┘
                                                    │
                                            ┌───────▼──────────┐
                                            │   Apache Kafka   │
                                            │   (Port 9092)    │
                                            │                  │
                                            │ Topics:          │
                                            │ - message.sent   │
                                            │ - message.read   │
                                            │ - user.online    │
                                            │ - user.offline   │
                                            └──────────────────┘
\`\`\`

---

## 🛠️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.2.2
- **Language**: Java 17
- **API Gateway**: Spring Cloud Gateway
- **Real-time**: Spring WebSocket + STOMP
- **Security**: Spring Security + JWT (JJWT 0.12.3)
- **Messaging**: Apache Kafka
- **Build Tool**: Maven 3.9+

### Databases
- **Relational**: PostgreSQL 16 (for structured data)
- **NoSQL**: MongoDB 7 (for high-throughput messages)
- **Cache**: Redis 7 (for presence tracking - future)

### DevOps
- **Containerization**: Docker
- **Orchestration**: Docker Compose
- **Logging**: SLF4J + Logback

### Frontend (Future)
- React + TypeScript
- SockJS + STOMP.js
- Tailwind CSS

---

## 📂 Project Structure

\`\`\`
chat-application/
├── api-gateway/              # API Gateway service
│   ├── src/
│   │   └── main/
│   │       ├── java/com/chat/gateway/
│   │       │   ├── config/           # Gateway & CORS config
│   │       │   ├── filter/           # JWT authentication filter
│   │       │   └── security/         # JWT utilities
│   │       └── resources/
│   │           └── application.yml
│   └── Dockerfile
│
├── auth-service/             # Authentication service
│   ├── src/
│   │   └── main/
│   │       ├── java/com/chat/auth/
│   │       │   ├── config/           # Security config
│   │       │   ├── controller/       # REST endpoints
│   │       │   ├── entity/           # User, RefreshToken
│   │       │   ├── repository/       # JPA repositories
│   │       │   ├── security/         # JWT provider
│   │       │   └── service/          # Business logic
│   │       └── resources/
│   │           └── application.yml
│   └── Dockerfile
│
├── user-service/             # User profile service
│   ├── src/
│   │   └── main/
│   │       ├── java/com/chat/user/
│   │       │   ├── controller/       # REST endpoints
│   │       │   ├── entity/           # User profile
│   │       │   ├── repository/       # JPA repositories
│   │       │   └── service/          # Business logic
│   │       └── resources/
│   │           └── application.yml
│   └── Dockerfile
│
├── chat-service/             # Chat & messaging service
│   ├── src/
│   │   └── main/
│   │       ├── java/com/chat/chatservice/
│   │       │   ├── config/           # WebSocket & Kafka config
│   │       │   ├── controller/       # REST & WebSocket controllers
│   │       │   ├── document/         # MongoDB documents
│   │       │   ├── entity/           # PostgreSQL entities
│   │       │   ├── kafka/            # Kafka producer
│   │       │   ├── repository/       # JPA & Mongo repositories
│   │       │   └── service/          # Business logic
│   │       └── resources/
│   │           ├── application.yml
│   │           └── static/
│   │               └── test-chat.html
│   └── Dockerfile
│
├── common-lib/               # Shared DTOs and utilities
│   └── src/
│       └── main/
│           └── java/com/chat/common/
│               ├── dto/              # Shared DTOs
│               └── exception/        # Custom exceptions
│
├── docker-compose.yml        # Complete system orchestration
├── pom.xml                   # Parent Maven configuration
├── start.sh                  # Start all services
├── stop.sh                   # Stop all services
└── README.md                 # This file
\`\`\`

---

## 🚀 Quick Start

### Prerequisites

- **Java 17+** ([Download](https://adoptium.net/))
- **Maven 3.8+** ([Download](https://maven.apache.org/download.cgi))
- **Docker Desktop** ([Download](https://www.docker.com/products/docker-desktop))

### Option 1: Docker Compose (Recommended)

\`\`\`bash
# Clone the repository
git clone https://github.com/arnavgautam0209/chat-application.git
cd chat-application

# Start all services
./start.sh

# Wait 1-2 minutes for services to start
# Access API Gateway at http://localhost:8080
\`\`\`

### Option 2: Manual Setup

\`\`\`bash
# 1. Start infrastructure
docker-compose up -d auth-postgres user-postgres chat-postgres mongodb kafka zookeeper

# 2. Build all services
mvn clean install

# 3. Start services (in separate terminals)
cd auth-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
cd chat-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
\`\`\`

### Verify Installation

\`\`\`bash
# Check health endpoints
curl http://localhost:8080/health          # API Gateway
curl http://localhost:8081/api/auth/health # Auth Service
curl http://localhost:8082/api/users/health # User Service
curl http://localhost:8083/api/chats/health # Chat Service
\`\`\`

---

## 📖 API Documentation

### Authentication APIs

#### Register User
\`\`\`bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}

Response:
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "uuid",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "userId": "uuid",
  "email": "john@example.com"
}
\`\`\`

#### Login
\`\`\`bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}
\`\`\`

#### Refresh Token
\`\`\`bash
POST http://localhost:8080/api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "your-refresh-token"
}
\`\`\`

### User APIs

#### Create User Profile
\`\`\`bash
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "userId": "uuid-from-registration",
  "username": "john_doe",
  "email": "john@example.com"
}
\`\`\`

#### Get User Profile
\`\`\`bash
GET http://localhost:8080/api/users/\{userId\}
Authorization: Bearer {accessToken}
\`\`\`

#### Update Profile
\`\`\`bash
PUT http://localhost:8080/api/users/\{userId\}
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "status": "Available",
  "avatarUrl": "https://example.com/avatar.jpg"
}
\`\`\`

#### Search Users
\`\`\`bash
GET http://localhost:8080/api/users/search\?q\=john
Authorization: Bearer {accessToken}
\`\`\`

### Chat APIs

#### Create Chat
\`\`\`bash
POST http://localhost:8080/api/chats
Authorization: Bearer {accessToken}
Content-Type: application/json

# Direct Chat
{
  "type": "DIRECT",
  "memberIds": ["user-id-1", "user-id-2"]
}

# Group Chat
{
  "type": "GROUP",
  "name": "Team Chat",
  "memberIds": ["user-id-1", "user-id-2", "user-id-3"]
}
\`\`\`

#### Get User's Chats
\`\`\`bash
GET http://localhost:8080/api/chats
Authorization: Bearer {accessToken}
\`\`\`

#### Get Chat Messages
\`\`\`bash
GET http://localhost:8080/api/chats/\{chatId\}/messages\?page\=0\&size\=50
Authorization: Bearer {accessToken}
\`\`\`

### WebSocket APIs

#### Connect to WebSocket
\`\`\`javascript
const socket = new SockJS('http://localhost:8083/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to chat
    stompClient.subscribe('/topic/chat/' + chatId, function(message) {
        const msg = JSON.parse(message.body);
        console.log('Received:', msg);
    });
});
\`\`\`

#### Send Message
\`\`\`javascript
stompClient.send('/app/chat.send', {}, JSON.stringify({
    chatId: 'chat-uuid',
    content: 'Hello World!',
    type: 'TEXT',
    mediaUrl: null
}));
\`\`\`

#### Mark Message as Read
\`\`\`javascript
stompClient.send('/app/chat.read', {}, JSON.stringify({
    chatId: 'chat-uuid',
    messageId: 'message-uuid'
}));
\`\`\`

---

## 🧪 Testing

### WebSocket Test Client

Open in browser: \`http://localhost:8083/test-chat.html\`

1. Enter your User ID
2. Click "Connect"
3. Enter Chat ID
4. Click "Subscribe to Chat"
5. Send messages and see real-time updates

### Manual Testing Flow

\`\`\`bash
# 1. Register two users
curl -X POST http://localhost:8080/api/auth/register \\
  -H "Content-Type: application/json" \\
  -d '{"username":"alice","email":"alice@test.com","password":"pass123"}'

curl -X POST http://localhost:8080/api/auth/register \\
  -H "Content-Type: application/json" \\
  -d '{"username":"bob","email":"bob@test.com","password":"pass123"}'

# 2. Create user profiles (use userIds from registration)

# 3. Create a chat between Alice and Bob (use Alice's token)

# 4. Test WebSocket messaging with test client
\`\`\`

---

## 🎓 Architecture Decisions & Interview Talking Points

### 1. Why Microservices?

**Decision**: Split into 4 services instead of monolith

**Reasons**:
- **Separation of Concerns**: Auth, User, Chat have distinct responsibilities
- **Independent Scaling**: Can scale chat service (high traffic) without scaling auth
- **Technology Flexibility**: Can use different databases per service
- **Fault Isolation**: Auth failure doesn't bring down messaging
- **Team Autonomy**: Different teams can own different services

**Trade-offs**:
- Increased complexity (service discovery, distributed transactions)
- Network latency between services
- More infrastructure to manage

---

### 2. Why API Gateway?

**Decision**: Single entry point vs direct service access

**Reasons**:
- **Security**: Centralized JWT validation (DRY principle)
- **Routing**: Clients don't need to know service URLs
- **Cross-Cutting Concerns**: Logging, rate limiting, CORS in one place
- **API Versioning**: Easy to add v2 routes

**Implementation**: Spring Cloud Gateway (reactive, non-blocking)

---

### 3. Why Dual Database (PostgreSQL + MongoDB)?

**Decision**: Use both relational and NoSQL databases

**Reasons**:
- **PostgreSQL for Metadata**:
  - Chats, members need referential integrity
  - ACID transactions for consistency
  - Complex joins for chat queries
  
- **MongoDB for Messages**:
  - High write throughput (millions of messages/day)
  - Flexible schema (easy to add message types)
  - Horizontal scaling with sharding
  - Document model fits message structure

**Alternative Considered**: PostgreSQL for everything
- **Rejected**: Would become write bottleneck, harder to scale

---

### 4. Why Kafka?

**Decision**: Event-driven architecture vs direct service calls

**Reasons**:
- **Decoupling**: Chat service doesn't know about notification service
- **Async Communication**: Message sending doesn't wait for notifications
- **Multiple Consumers**: Same event can trigger notifications + analytics
- **Replay Capability**: Can replay events for debugging
- **Scalability**: Horizontal scaling with partitions

**Topics**:
- \`message.sent\` → Notification service sends push notifications
- \`message.read\` → Analytics service tracks engagement
- \`user.online/offline\` → Presence service updates Redis

---

### 5. Why WebSocket with STOMP?

**Decision**: WebSocket vs HTTP polling vs Server-Sent Events

**Reasons**:
- **Bidirectional**: Client and server can both initiate messages
- **Low Latency**: Persistent connection, no handshake overhead
- **STOMP Protocol**: Pub/sub semantics (like Kafka for frontend)
- **Spring Support**: Built-in Spring Boot integration

**Alternative Considered**: HTTP Long Polling
- **Rejected**: Higher latency, more server resources

---

### 6. Database Per Service Pattern

**Decision**: Each service has its own database

**Reasons**:
- **Loose Coupling**: Services don't share database schema
- **Independent Scaling**: Can scale databases independently
- **Technology Choice**: Can use best database for each use case
- **Failure Isolation**: Database failure affects only one service

**Challenge**: How to get user info in chat service?
- **Solution**: Cache user data or query user service (eventual consistency)

---

## 🔒 Security

### Authentication Flow

1. User registers → Password hashed with BCrypt
2. User logs in → JWT access token (15 min) + refresh token (7 days)
3. Client stores tokens → LocalStorage or HttpOnly cookies
4. Client includes token → \`Authorization: Bearer {token}\`
5. Gateway validates JWT → Adds \`X-User-Id\` header to request
6. Service trusts gateway → Uses \`X-User-Id\` for business logic

### Security Features

✅ **BCrypt Password Hashing** - Industry standard (adaptive cost)  
✅ **JWT Tokens** - Stateless authentication  
✅ **Refresh Tokens** - Stored in DB, can be revoked  
✅ **Gateway Validation** - Centralized security boundary  
✅ **CORS Configuration** - Controlled frontend access  

### Production Security Enhancements (TODO)

- [ ] HTTPS/TLS encryption
- [ ] Rate limiting (API Gateway)
- [ ] Input sanitization (XSS prevention)
- [ ] SQL injection prevention (Parameterized queries)
- [ ] Secrets management (Vault, AWS Secrets Manager)
- [ ] OAuth2/OpenID Connect integration

---

## 📊 Scalability Considerations

### Current Design

| Component | Scaling Strategy |
|-----------|------------------|
| **API Gateway** | Horizontal (load balancer) |
| **Auth Service** | Horizontal (stateless) |
| **User Service** | Horizontal (stateless) |
| **Chat Service** | Horizontal (sticky sessions for WebSocket) |
| **PostgreSQL** | Read replicas, vertical scaling |
| **MongoDB** | Sharding by chatId |
| **Kafka** | Increase partitions |

### Scaling WebSocket Connections

**Problem**: WebSocket is stateful (persistent connection)

**Solutions**:
1. **Sticky Sessions**: Load balancer routes same user to same instance
2. **Redis Pub/Sub**: Share WebSocket messages across instances
3. **Message Broker**: Use RabbitMQ for internal message routing

**Current**: Single instance (development)  
**Production**: Sticky sessions + Redis pub/sub

---

## 🐛 Failure Handling

### Service Failures

- **Circuit Breaker** (future): Resilience4j to prevent cascade failures
- **Retry Logic**: Exponential backoff for transient failures
- **Fallbacks**: Degraded functionality vs complete failure

### Database Failures

- **Transactions**: ACID properties ensure consistency
- **Connection Pooling**: HikariCP for efficient connections
- **Health Checks**: Docker Compose health checks restart unhealthy services

### Kafka Failures

- **Replication**: Topics have replication factor
- **Acknowledgments**: \`acks=all\` ensures message durability
- **Retry**: Producer retries failed sends

---

## 🚀 Deployment

### Local Development

\`\`\`bash
# Start infrastructure only
docker-compose up -d auth-postgres user-postgres chat-postgres mongodb kafka zookeeper

# Run services in IDE for debugging
\`\`\`

### Full Docker Deployment

\`\`\`bash
# Build and start everything
./start.sh

# View logs
docker-compose logs -f chat-service

# Stop everything
./stop.sh
\`\`\`

### Production Deployment (Kubernetes)

\`\`\`yaml
# Future: Kubernetes manifests
- Deployments for each service
- Services for internal communication
- Ingress for external access
- ConfigMaps for configuration
- Secrets for sensitive data
- HorizontalPodAutoscaler for auto-scaling
\`\`\`

---

## 📈 Performance Optimization

### Current Optimizations

✅ **Database Indexing**: Indexes on frequently queried columns  
✅ **Connection Pooling**: HikariCP for database connections  
✅ **Message Pagination**: Prevent loading entire chat history  
✅ **Compound Index**: MongoDB index on (chatId, createdAt)  
✅ **Kafka Partitioning**: Parallel message processing  

### Future Optimizations

- [ ] **Redis Caching**: Cache user profiles, online status
- [ ] **CDN**: Serve static assets, profile images
- [ ] **Database Read Replicas**: Offload read queries
- [ ] **Message Batching**: Batch Kafka events
- [ ] **Lazy Loading**: Load messages on scroll

---

## 🔮 Future Enhancements

### Phase 1: Core Features
- [ ] Presence Service (Redis-based online/offline)
- [ ] Notification Service (push notifications)
- [ ] File Upload (S3 integration)
- [ ] Message Reactions (emoji reactions)
- [ ] Voice Messages

### Phase 2: Advanced Features
- [ ] End-to-End Encryption
- [ ] Video/Voice Calls (WebRTC)
- [ ] Message Search (Elasticsearch)
- [ ] Message Editing/Deletion
- [ ] User Blocking

### Phase 3: Analytics
- [ ] User Analytics (message frequency, active users)
- [ ] System Monitoring (Prometheus + Grafana)
- [ ] Distributed Tracing (Zipkin)
- [ ] Centralized Logging (ELK Stack)

### Phase 4: Frontend
- [ ] React Web App
- [ ] React Native Mobile App
- [ ] Desktop App (Electron)

---

## 🤝 Contributing

This is a learning/portfolio project, but suggestions are welcome!

1. Fork the repository
2. Create feature branch (\`git checkout -b feature/amazing-feature\`)
3. Commit changes (\`git commit -m 'feat: add amazing feature'\`)
4. Push to branch (\`git push origin feature/amazing-feature\`)
5. Open Pull Request

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

## 👨‍💻 Author

**Arnav Gautam**

- GitHub: [@arnavgautam0209](https://github.com/arnavgautam0209)
- LinkedIn: [Add your LinkedIn]
- Email: [Add your email]

---

## 🙏 Acknowledgments

- Spring Boot Team for excellent framework
- Apache Kafka for reliable messaging
- MongoDB Team for flexible database
- Docker for containerization
- Open source community

---

## 📚 Resources & Learning

### Documentation
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway)
- [Apache Kafka](https://kafka.apache.org/documentation/)
- [MongoDB Manual](https://www.mongodb.com/docs/manual/)
- [WebSocket RFC](https://datatracker.ietf.org/doc/html/rfc6455)

### Inspired By
- Martin Fowler's Microservices Architecture
- Chris Richardson's Microservices Patterns
- System Design Primer

---

## ⭐ Star this Repository

If this project helped you learn microservices or prepare for interviews, please give it a ⭐!

---

**Built with ❤️ for learning and growth**
