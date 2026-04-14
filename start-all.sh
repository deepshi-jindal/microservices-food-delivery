#!/bin/bash

echo "========================================="
echo "Food Delivery System - Startup Script"
echo "========================================="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

echo "✅ Docker is running"
echo ""

# Start infrastructure services
echo "📦 Starting infrastructure services (PostgreSQL, MongoDB, Redis, RabbitMQ, Zipkin)..."
docker-compose up -d

echo "⏳ Waiting for services to be ready (30 seconds)..."
sleep 30

echo ""
echo "🏗️  Building all microservices..."
mvn clean install -DskipTests

echo ""
echo "========================================="
echo "Starting Microservices..."
echo "========================================="
echo ""

# Function to start a service in a new terminal window (macOS)
start_service() {
    SERVICE_NAME=$1
    echo "🚀 Starting $SERVICE_NAME..."
    osascript -e "tell application \"Terminal\" to do script \"cd '$(pwd)/$SERVICE_NAME' && mvn spring-boot:run\""
    sleep 5
}

# Start services in order
start_service "config-server"
echo "⏳ Waiting for Config Server to start..."
sleep 15

start_service "eureka-server"
echo "⏳ Waiting for Eureka Server to start..."
sleep 15

# Start business services
start_service "user-service"
sleep 5

start_service "restaurant-service"
sleep 5

start_service "order-service"
sleep 5

start_service "delivery-service"
sleep 5

start_service "payment-service"
sleep 5

start_service "notification-service"
sleep 5

# Start API Gateway last
start_service "api-gateway"

echo ""
echo "========================================="
echo "✅ All services are starting up!"
echo "========================================="
echo ""
echo "📊 Monitoring URLs:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - RabbitMQ Management: http://localhost:15672 (guest/guest)"
echo "  - Zipkin Tracing: http://localhost:9411"
echo ""
echo "🌐 API Gateway: http://localhost:8080"
echo ""
echo "⏳ Wait 1-2 minutes for all services to fully start"
echo "   Then check Eureka Dashboard to verify all services are UP"
echo ""
