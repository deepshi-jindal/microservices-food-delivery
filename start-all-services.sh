#!/bin/bash

echo "=========================================="
echo "🍕 Food Delivery System - Auto Startup"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if Podman is running
echo "📦 Step 1: Checking infrastructure..."
if ! podman ps >/dev/null 2>&1; then
    echo -e "${RED}❌ Podman is not running${NC}"
    exit 1
fi

CONTAINER_COUNT=$(podman ps | grep -c "food-delivery")
if [ "$CONTAINER_COUNT" -lt 5 ]; then
    echo -e "${YELLOW}⚠️  Infrastructure containers not running${NC}"
    echo "Starting infrastructure..."
    podman compose up -d
    echo "Waiting 30 seconds for databases to initialize..."
    sleep 30
fi

echo -e "${GREEN}✅ Infrastructure running ($CONTAINER_COUNT containers)${NC}"
echo ""

# Check if project is built
echo "🏗️  Step 2: Checking build..."
if [ ! -f "common/target/common-1.0.0.jar" ]; then
    echo -e "${YELLOW}⚠️  Project not built yet${NC}"
    echo "Building project (this may take a minute)..."
    mvn clean install -DskipTests
fi
echo -e "${GREEN}✅ Project built${NC}"
echo ""

# Start services
echo "🚀 Step 3: Starting microservices..."
echo ""

# Function to start a service
start_service() {
    SERVICE=$1
    PORT=$2
    WAIT=$3

    echo -e "${YELLOW}Starting $SERVICE on port $PORT...${NC}"
    cd $SERVICE
    mvn spring-boot:run > /tmp/$SERVICE.log 2>&1 &
    echo $! > /tmp/$SERVICE.pid
    cd ..

    sleep $WAIT

    # Check if service started
    if lsof -i :$PORT >/dev/null 2>&1; then
        echo -e "${GREEN}  ✅ $SERVICE running${NC}"
    else
        echo -e "${RED}  ❌ $SERVICE failed to start (check /tmp/$SERVICE.log)${NC}"
    fi
}

# Start services in order
start_service "config-server" 8888 20
start_service "eureka-server" 8761 25
start_service "user-service" 8081 10
start_service "restaurant-service" 8082 10
start_service "order-service" 8083 10
start_service "delivery-service" 8084 10
start_service "payment-service" 8085 10
start_service "notification-service" 8086 10
start_service "api-gateway" 8080 15

echo ""
echo "=========================================="
echo "🎉 Startup Complete!"
echo "=========================================="
echo ""
echo "📊 Service Dashboard:"
echo "   Eureka:  http://localhost:8761"
echo "   Gateway: http://localhost:8080"
echo ""
echo "📝 View Logs:"
echo "   tail -f /tmp/user-service.log"
echo "   tail -f /tmp/restaurant-service.log"
echo "   tail -f /tmp/order-service.log"
echo ""
echo "🛑 Stop All Services:"
echo "   ./stop-all-services.sh"
echo ""
echo "⏳ Note: Wait 1-2 minutes for all services to fully register"
echo ""

# Open Eureka Dashboard
read -p "Open Eureka Dashboard in browser? (y/n) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    open http://localhost:8761
fi
