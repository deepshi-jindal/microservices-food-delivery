#!/bin/bash

echo "=========================================="
echo "🛑 Stopping All Services"
echo "=========================================="
echo ""

# Stop all Maven processes
echo "Stopping microservices..."
for pid_file in /tmp/*-service.pid /tmp/*-server.pid /tmp/*-gateway.pid; do
    if [ -f "$pid_file" ]; then
        PID=$(cat "$pid_file")
        SERVICE=$(basename "$pid_file" .pid)
        if ps -p $PID > /dev/null; then
            echo "  Stopping $SERVICE (PID: $PID)"
            kill $PID 2>/dev/null
        fi
        rm "$pid_file"
    fi
done

# Also kill any remaining Maven processes
pkill -f "mvn spring-boot:run" 2>/dev/null

sleep 3

echo "✅ All services stopped"
echo ""

# Ask about infrastructure
read -p "Stop infrastructure (Podman containers)? (y/n) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "Stopping infrastructure..."
    podman compose down
    echo "✅ Infrastructure stopped"
fi

echo ""
echo "Cleanup complete!"
echo ""
echo "To start again: ./start-all-services.sh"
echo ""
