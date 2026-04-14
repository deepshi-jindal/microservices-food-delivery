# Food Delivery System - Container Setup Guide

## Overview

This guide explains how to run the complete Food Delivery System with both **Customer App** and **Admin Dashboard** running in Podman containers.

---

## Architecture

### Backend Services (Running Locally)
- **Config Server**: Port 8888
- **Eureka Server**: Port 8761
- **User Service**: Port 8081
- **Restaurant Service**: Port 8082
- **Order Service**: Port 8083
- **Delivery Service**: Port 8084
- **Payment Service**: Port 8085
- **Notification Service**: Port 8086
- **API Gateway**: Port 8080

### Frontend Applications (Podman Containers)
- **Customer App**: http://localhost:3000
- **Admin Dashboard**: http://localhost:3001

### Database (Podman Container)
- **PostgreSQL**: Port 5432

### Message Queue (Podman Container)
- **RabbitMQ**: Port 5672 (AMQP), 15672 (Management UI)

---

## Quick Start

### 1. Start All Backend Services

```bash
./start-all-services.sh
```

This starts:
- PostgreSQL database
- RabbitMQ message broker
- Config Server
- Eureka Server
- All microservices

### 2. Start Frontend Containers

```bash
./start-frontend-containers.sh
```

This:
- Creates the `food-delivery-network` network
- Builds and runs the Customer App container on port 3000
- Builds and runs the Admin Dashboard container on port 3001

### 3. Access the Applications

**Customer App:**
- URL: http://localhost:3000
- Features:
  - User registration and login
  - Browse restaurants
  - View menu items
  - Add items to cart
  - Place orders
  - View order history
  - Payment processing

**Admin Dashboard:**
- URL: http://localhost:3001
- **Login Credentials:**
  - Username: `admin`
  - Password: `admin`
- Features:
  - View all orders
  - View all users
  - Edit user details (name, email, phone, role)
  - Delete orders
  - Delete users
  - Statistics dashboard

---

## Stopping the System

### Stop Frontend Containers

```bash
./stop-frontend-containers.sh
```

### Stop All Backend Services

```bash
./stop-all-services.sh
```

---

## Container Management

### View Running Containers

```bash
podman ps
```

### View Container Logs

**Customer App:**
```bash
podman logs -f food-delivery-customer-frontend
```

**Admin Dashboard:**
```bash
podman logs -f food-delivery-admin-frontend
```

### Restart a Container

**Customer App:**
```bash
podman restart food-delivery-customer-frontend
```

**Admin Dashboard:**
```bash
podman restart food-delivery-admin-frontend
```

### Rebuild and Restart After Code Changes

If you make changes to the HTML files:

```bash
# Stop the container
podman stop food-delivery-admin-frontend

# Rebuild the image
cd admin-frontend
podman build -t food-delivery-admin-frontend .

# Restart the container
podman run -d --name food-delivery-admin-frontend \
  --network food-delivery-network \
  -p 3001:80 \
  --replace \
  food-delivery-admin-frontend
```

---

## Backend API Endpoints

### User Service (http://localhost:8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /users/register | Register new user |
| POST | /users/login | User login |
| GET | /users/{userId} | Get user by ID |
| GET | /users/all | Get all users (Admin) |
| PUT | /users/{userId} | Update user details (Admin) |
| DELETE | /users/{userId} | Delete user (Admin) |
| POST | /users/{userId}/addresses | Add address |
| GET | /users/{userId}/addresses | Get user addresses |

### Order Service (http://localhost:8083)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /carts | Add item to cart |
| GET | /carts/{userId} | Get user's cart |
| POST | /orders | Place order |
| GET | /orders | Get all orders (Admin) |
| GET | /orders/{orderId} | Get order by ID |
| GET | /orders/user/{userId} | Get user's orders |
| PUT | /orders/{orderId}/status | Update order status |
| DELETE | /orders/{orderId} | Delete order (Admin) |

### Restaurant Service (http://localhost:8082)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /restaurants | Create restaurant |
| GET | /restaurants | Get all restaurants |
| GET | /restaurants/{id} | Get restaurant by ID |
| POST | /restaurants/{id}/menu-items | Add menu item |
| GET | /restaurants/{id}/menu-items | Get menu items |

### Payment Service (http://localhost:8085)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /payments/initiate | Initiate payment |
| POST | /payments/{id}/process | Process payment |
| GET | /payments/order/{orderId} | Get payment by order |

---

## Troubleshooting

### Port Already in Use

If you get "address already in use" errors:

```bash
# Find process using port 3000
lsof -ti :3000 | xargs kill -9

# Find process using port 3001
lsof -ti :3001 | xargs kill -9
```

### Container Won't Start

```bash
# Remove old container
podman rm -f food-delivery-customer-frontend
podman rm -f food-delivery-admin-frontend

# Rebuild and restart
./start-frontend-containers.sh
```

### Backend Service Not Responding

```bash
# Check service logs
tail -f /tmp/user-service.log
tail -f /tmp/order-service.log

# Restart specific service
cd user-service
mvn spring-boot:run > /tmp/user-service.log 2>&1 &
```

### Database Connection Issues

```bash
# Check PostgreSQL is running
podman ps | grep postgres

# Restart PostgreSQL
podman restart food-delivery-postgres
```

### Network Issues

```bash
# Recreate network
podman network rm food-delivery-network
podman network create food-delivery-network

# Restart containers
./stop-frontend-containers.sh
./start-frontend-containers.sh
```

---

## Development Workflow

### Making Changes to Customer App

1. Edit `customer-frontend/index.html`
2. Rebuild container:
```bash
cd customer-frontend
podman build -t food-delivery-customer-frontend .
podman stop food-delivery-customer-frontend
podman run -d --name food-delivery-customer-frontend --network food-delivery-network -p 3000:80 --replace food-delivery-customer-frontend
```

### Making Changes to Admin Dashboard

1. Edit `admin-frontend/admin.html`
2. Rebuild container:
```bash
cd admin-frontend
podman build -t food-delivery-admin-frontend .
podman stop food-delivery-admin-frontend
podman run -d --name food-delivery-admin-frontend --network food-delivery-network -p 3001:80 --replace food-delivery-admin-frontend
```

### Making Changes to Backend Services

1. Edit Java code
2. Rebuild service:
```bash
cd user-service
mvn clean package -DskipTests
```
3. Restart service:
```bash
# Kill old process
pkill -9 -f "user-service.*spring-boot:run"

# Start new process
mvn spring-boot:run > /tmp/user-service.log 2>&1 &
```

---

## Testing the Complete Flow

### Customer Flow

1. Open http://localhost:3000
2. Click "Register" and create an account
3. Browse restaurants
4. Add items to cart
5. Proceed to checkout
6. Enter delivery address
7. Place order
8. View order history in "My Orders"

### Admin Flow

1. Open http://localhost:3001
2. Login with username: `admin`, password: `admin`
3. View statistics dashboard
4. Click "Users" tab to manage users
5. Edit a user (change name, email, phone, or role)
6. Click "Orders" tab to view all orders
7. Delete test orders or users as needed

---

## Security Notes

⚠️ **Important for Production:**

1. **Admin Credentials**: Change default admin credentials
2. **CORS Configuration**: Restrict allowed origins (currently set to `*`)
3. **Database Passwords**: Use strong passwords
4. **HTTPS**: Enable SSL/TLS for production
5. **JWT Secrets**: Change default JWT secret keys
6. **Password Hashing**: Passwords are currently stored in plain text - implement bcrypt hashing

---

## Performance Optimization

### Container Resource Limits

You can set resource limits for containers:

```bash
podman run -d --name food-delivery-customer-frontend \
  --network food-delivery-network \
  -p 3000:80 \
  --memory=512m \
  --cpus=1 \
  --replace \
  food-delivery-customer-frontend
```

### Database Connection Pooling

Check `application.yml` in each service for connection pool settings:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
```

---

## Monitoring

### Check Service Health

```bash
# Eureka Dashboard
open http://localhost:8761

# RabbitMQ Management UI
open http://localhost:15672
# Username: guest
# Password: guest

# Check all services
curl http://localhost:8081/actuator/health
curl http://localhost:8083/actuator/health
```

### View Logs

```bash
# Backend services
tail -f /tmp/user-service.log
tail -f /tmp/order-service.log
tail -f /tmp/payment-service.log

# Frontend containers
podman logs -f food-delivery-customer-frontend
podman logs -f food-delivery-admin-frontend
```

---

## Cleanup

### Remove All Containers

```bash
./stop-frontend-containers.sh
podman stop food-delivery-postgres food-delivery-rabbitmq
podman rm food-delivery-postgres food-delivery-rabbitmq food-delivery-customer-frontend food-delivery-admin-frontend
```

### Remove Network

```bash
podman network rm food-delivery-network
```

### Clear Database

```bash
podman exec food-delivery-postgres psql -U postgres -c "DROP DATABASE IF EXISTS user_service_db;"
podman exec food-delivery-postgres psql -U postgres -c "DROP DATABASE IF EXISTS restaurant_service_db;"
podman exec food-delivery-postgres psql -U postgres -c "DROP DATABASE IF EXISTS order_service_db;"
podman exec food-delivery-postgres psql -U postgres -c "DROP DATABASE IF EXISTS delivery_service_db;"
podman exec food-delivery-postgres psql -U postgres -c "DROP DATABASE IF EXISTS payment_service_db;"
```

Then restart services to recreate databases:
```bash
./stop-all-services.sh
./start-all-services.sh
```

---

## Support

For issues and troubleshooting, check:
- `TROUBLESHOOTING-REPORT.md` - Complete list of all issues and resolutions
- `TROUBLESHOOTING-REPORT.pdf` - PDF version of troubleshooting guide
- Service logs in `/tmp/*-service.log`
- Container logs via `podman logs`

---

**System Status**: ✅ Fully Operational
**Last Updated**: April 14, 2026
