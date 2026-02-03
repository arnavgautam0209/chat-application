# 💬 Chat Application

Production-grade WhatsApp-like chat application built with Spring Boot microservices.

## 🏗️ Architecture

```
┌─────────────────┐
│  API Gateway    │
└────────┬────────┘
         │
    ┌────┴────┬──────────┐
    │         │          │
┌───▼────┐ ┌─▼──────┐ ┌─▼──────────┐
│  Auth  │ │  User  │ │   Chat     │
│Service │ │Service │ │  Service   │
└────────┘ └────────┘ └──────┬─────┘
                              │
                         ┌────▼─────┐
                         │  Kafka   │
                         └──┬───┬───┘
                    ┌───────┘   └────────┐
              ┌─────▼─────┐      ┌───────▼────────┐
              │ Presence  │      │ Notification   │
              │  Service  │      │    Service     │
              └───────────┘      └────────────────┘
```

## 🛠️ Tech Stack

- **Backend**: Spring Boot 3.2.x
- **API Gateway**: Spring Cloud Gateway
- **Real-time**: WebSocket (STOMP)
- **Messaging**: Apache Kafka
- **Databases**: PostgreSQL, MongoDB
- **Cache**: Redis
- **Security**: Spring Security + JWT
- **Frontend**: React + TypeScript
- **Containerization**: Docker

## 📦 Modules

- `common-lib` - Shared DTOs and utilities
- `auth-service` - Authentication & JWT
- `user-service` - User profiles
- `chat-service` - Real-time messaging
- `presence-service` - Online/offline status
- `notification-service` - Push notifications
- `api-gateway` - Entry point & routing

## 🚀 Getting Started

```bash
# Clone the repository
git clone https://github.com/arnavgautam0209/chat-application.git

# Navigate to project
cd chat-application

# Build all modules
mvn clean install

# Run with Docker Compose
docker-compose up
```

## 👨‍💻 Author

Arnav Gautam - [GitHub](https://github.com/arnavgautam0209)