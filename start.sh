#!/bin/bash

echo "🚀 Starting Chat Application..."
echo ""

# Stop existing containers
echo "🛑 Stopping existing containers..."
docker-compose down

# Remove old images (optional)
# docker-compose down --rmi all

# Build and start
echo "🔨 Building and starting all services..."
docker-compose up --build -d

echo ""
echo "⏳ Waiting for services to be healthy..."
sleep 30

echo ""
echo "✅ Services starting up..."
echo ""
echo "📊 Service Status:"
docker-compose ps

echo ""
echo "🎉 Chat Application is running!"
echo ""
echo "📍 Service URLs:"
echo "   API Gateway:   http://localhost:8080"
echo "   Auth Service:  http://localhost:8081"
echo "   User Service:  http://localhost:8082"
echo "   Chat Service:  http://localhost:8083"
echo ""
echo "📊 Infrastructure:"
echo "   PostgreSQL (Auth):  localhost:5432"
echo "   PostgreSQL (User):  localhost:5433"
echo "   PostgreSQL (Chat):  localhost:5434"
echo "   MongoDB:            localhost:27017"
echo "   Redis:              localhost:6379"
echo "   Kafka:              localhost:9092"
echo ""
echo "📖 View logs: docker-compose logs -f [service-name]"
echo "🛑 Stop all:  docker-compose down"
