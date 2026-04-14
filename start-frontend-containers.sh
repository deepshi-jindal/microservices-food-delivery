#!/bin/bash

echo "🚀 Starting Food Delivery Frontend Containers..."

# Create network if it doesn't exist
echo "📡 Creating network..."
podman network exists food-delivery-network || podman network create food-delivery-network

# Build and run customer frontend
echo "🏗️  Building customer frontend..."
cd customer-frontend
podman build -t food-delivery-customer-frontend .
echo "🚀 Starting customer frontend on port 3000..."
podman run -d --name food-delivery-customer-frontend \
  --network food-delivery-network \
  -p 3000:80 \
  --replace \
  food-delivery-customer-frontend

# Build and run admin frontend
echo "🏗️  Building admin frontend..."
cd ../admin-frontend
podman build -t food-delivery-admin-frontend .
echo "🚀 Starting admin frontend on port 3001..."
podman run -d --name food-delivery-admin-frontend \
  --network food-delivery-network \
  -p 3001:80 \
  --replace \
  food-delivery-admin-frontend

cd ..

echo ""
echo "✅ Frontend containers started successfully!"
echo ""
echo "📱 Customer App: http://localhost:3000"
echo "🛡️  Admin Dashboard: http://localhost:3001"
echo ""
echo "To view logs:"
echo "  podman logs -f food-delivery-customer-frontend"
echo "  podman logs -f food-delivery-admin-frontend"
echo ""
echo "To stop containers:"
echo "  ./stop-frontend-containers.sh"
