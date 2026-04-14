#!/bin/bash

echo "🛑 Stopping Food Delivery Frontend Containers..."

podman stop food-delivery-customer-frontend 2>/dev/null || true
podman stop food-delivery-admin-frontend 2>/dev/null || true

podman rm food-delivery-customer-frontend 2>/dev/null || true
podman rm food-delivery-admin-frontend 2>/dev/null || true

echo "✅ Frontend containers stopped and removed!"
