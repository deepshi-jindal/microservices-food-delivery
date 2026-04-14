# Food Delivery System - Complete Getting Started Guide
## How to Run the Project and Place Orders

**Version:** 1.0  
**Date:** April 14, 2026  
**Environment:** macOS, Java 25, Podman, Maven  

---

## 📑 Table of Contents

1. [Prerequisites](#prerequisites)
2. [Step-by-Step Startup](#step-by-step-startup)
3. [Accessing via Browser](#accessing-via-browser)
4. [Complete Order Flow Tutorial](#complete-order-flow-tutorial)
5. [Service Endpoints](#service-endpoints)
6. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Required Software

Before starting, ensure you have:

```bash
# 1. Java 25 (or Java 21+)
java -version
# Expected: openjdk version "25.0.2"

# 2. Maven 3.8+
mvn -version
# Expected: Apache Maven 3.x

# 3. Podman
podman --version
# Expected: podman version 4.x or 5.x

# 4. Podman Compose
podman-compose --version
# Expected: podman-compose version 1.x
```

### Installation (if needed)

```bash
# Install all required tools
brew install openjdk@25 maven podman podman-compose

# Initialize Podman machine
podman machine init
podman machine start
```

---

## Step-by-Step Startup

### Step 1: Start Infrastructure Services

Open a terminal and navigate to the project directory:

```bash
# Navigate to project
cd /Users/abbhatia/Desktop/deepshi/food-delivery-system

# Start infrastructure (PostgreSQL, MongoDB, Redis, RabbitMQ, Zipkin)
podman-compose up -d

# Verify all containers are running
podman ps
```

**Expected Output:**
```
CONTAINER ID  IMAGE                          STATUS         PORTS
xxxxx         postgres:15-alpine             Up 10 seconds  0.0.0.0:5432->5432/tcp
xxxxx         mongo:7                        Up 10 seconds  0.0.0.0:27017->27017/tcp
xxxxx         redis:7-alpine                 Up 10 seconds  0.0.0.0:6379->6379/tcp
xxxxx         rabbitmq:3.12-management       Up 10 seconds  0.0.0.0:5672->5672/tcp, 0.0.0.0:15672->15672/tcp
xxxxx         openzipkin/zipkin              Up 10 seconds  0.0.0.0:9411->9411/tcp
```

**Wait 30 seconds** for databases to initialize.

---

### Step 2: Build the Project

Build all microservices:

```bash
# Build from root directory
mvn clean install -DskipTests
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  18.345 s
```

**Note:** This step takes ~20-40 seconds. Run only once unless you modify code.

---

### Step 3: Start Services in Order

Services must start in this specific order for proper dependency resolution.

#### 3.1 Start Config Server (First)

Open Terminal Tab/Window 1:

```bash
cd config-server
mvn spring-boot:run
```

**Wait for this message:**
```
Started ConfigServerApplication in 0.694 seconds
```

**Verify it's running:**
```bash
# In a new terminal
curl http://localhost:8888/actuator/health
```

Expected response: `{"name":"actuator","profiles":["health"]...}`

---

#### 3.2 Start Eureka Server (Second)

Open Terminal Tab/Window 2:

```bash
cd eureka-server
mvn spring-boot:run
```

**Wait for:**
```
Started EurekaServerApplication in X seconds
```

**Verify:**
```bash
open http://localhost:8761
```

You should see the Eureka Dashboard in your browser.

---

#### 3.3 Start Business Services (Parallel)

Now start all business services. Open 6 new terminal tabs/windows:

**Terminal 3 - User Service:**
```bash
cd user-service
mvn spring-boot:run
```

**Terminal 4 - Restaurant Service:**
```bash
cd restaurant-service
mvn spring-boot:run
```

**Terminal 5 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

**Terminal 6 - Delivery Service:**
```bash
cd delivery-service
mvn spring-boot:run
```

**Terminal 7 - Payment Service:**
```bash
cd payment-service
mvn spring-boot:run
```

**Terminal 8 - Notification Service:**
```bash
cd notification-service
mvn spring-boot:run
```

**Wait ~30 seconds** for all services to register with Eureka.

---

#### 3.4 Start API Gateway (Last)

Open Terminal Tab/Window 9:

```bash
cd api-gateway
mvn spring-boot:run
```

**Wait for:**
```
Started ApiGatewayApplication in X seconds
```

---

### Step 4: Verify All Services

Check Eureka Dashboard:

```bash
open http://localhost:8761
```

You should see all 6 services registered:
- ✅ USER-SERVICE
- ✅ RESTAURANT-SERVICE
- ✅ ORDER-SERVICE
- ✅ DELIVERY-SERVICE
- ✅ PAYMENT-SERVICE
- ✅ NOTIFICATION-SERVICE
- ✅ API-GATEWAY

---

## Accessing via Browser

### Option 1: Using Browser Extensions

#### Install REST Client Extension

**For Chrome/Edge:**
1. Install "Talend API Tester" or "Postman Interceptor"
2. Or use online tool: https://reqbin.com/

**For Firefox:**
1. Install "RESTClient"

#### Using Postman

1. Download Postman: https://www.postman.com/downloads/
2. Import the collection:
   - File → Import
   - Select `postman-collection.json` from project root
3. All API requests will be ready to use

---

### Option 2: Using HTML Test Interface

Create a simple HTML test interface:

```bash
cd /Users/abbhatia/Desktop/deepshi/food-delivery-system
cat > web-interface.html << 'EOF'
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Food Delivery System - Test Interface</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
            background: #f5f5f5;
        }
        h1 { color: #2c3e50; }
        .section {
            background: white;
            padding: 20px;
            margin: 20px 0;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        button {
            background: #3498db;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            margin: 5px;
        }
        button:hover { background: #2980b9; }
        input, textarea {
            width: 100%;
            padding: 10px;
            margin: 5px 0;
            border: 1px solid #ddd;
            border-radius: 4px;
        }
        .response {
            background: #ecf0f1;
            padding: 15px;
            border-radius: 5px;
            margin-top: 10px;
            white-space: pre-wrap;
            font-family: monospace;
            max-height: 400px;
            overflow-y: auto;
        }
        .success { color: #27ae60; font-weight: bold; }
        .error { color: #e74c3c; font-weight: bold; }
    </style>
</head>
<body>
    <h1>🍕 Food Delivery System - Test Interface</h1>

    <!-- User Registration -->
    <div class="section">
        <h2>1️⃣ Register New Customer</h2>
        <input type="text" id="userName" placeholder="Name" value="John Doe">
        <input type="email" id="userEmail" placeholder="Email" value="john@example.com">
        <input type="password" id="userPassword" placeholder="Password" value="password123">
        <input type="tel" id="userPhone" placeholder="Phone" value="+1234567890">
        <button onclick="registerUser()">Register Customer</button>
        <div id="registerResponse" class="response"></div>
    </div>

    <!-- Create Restaurant -->
    <div class="section">
        <h2>2️⃣ Create Restaurant</h2>
        <input type="text" id="restName" placeholder="Restaurant Name" value="Pizza Palace">
        <input type="text" id="restDesc" placeholder="Description" value="Best pizzas in town">
        <input type="text" id="restAddress" placeholder="Address" value="456 Food Street">
        <input type="text" id="restCity" placeholder="City" value="New York">
        <button onclick="createRestaurant()">Create Restaurant</button>
        <div id="restaurantResponse" class="response"></div>
    </div>

    <!-- Add Menu Item -->
    <div class="section">
        <h2>3️⃣ Add Menu Item</h2>
        <input type="number" id="menuRestId" placeholder="Restaurant ID" value="1">
        <input type="text" id="menuName" placeholder="Item Name" value="Margherita Pizza">
        <input type="text" id="menuDesc" placeholder="Description" value="Classic Italian pizza">
        <input type="number" id="menuPrice" placeholder="Price" value="12.99">
        <button onclick="addMenuItem()">Add Menu Item</button>
        <div id="menuResponse" class="response"></div>
    </div>

    <!-- Browse Restaurants -->
    <div class="section">
        <h2>4️⃣ Browse Restaurants</h2>
        <button onclick="getRestaurants()">Get All Restaurants</button>
        <div id="browseResponse" class="response"></div>
    </div>

    <!-- Add Address -->
    <div class="section">
        <h2>5️⃣ Add Delivery Address</h2>
        <input type="number" id="addrUserId" placeholder="User ID" value="1">
        <input type="text" id="addrLine" placeholder="Address Line" value="123 Main Street">
        <input type="text" id="addrCity" placeholder="City" value="New York">
        <input type="text" id="addrState" placeholder="State" value="NY">
        <input type="text" id="addrPincode" placeholder="Pincode" value="10001">
        <button onclick="addAddress()">Add Address</button>
        <div id="addressResponse" class="response"></div>
    </div>

    <!-- Add to Cart -->
    <div class="section">
        <h2>6️⃣ Add to Cart</h2>
        <input type="number" id="cartUserId" placeholder="User ID" value="1">
        <input type="number" id="cartRestId" placeholder="Restaurant ID" value="1">
        <input type="number" id="cartItemId" placeholder="Menu Item ID" value="1">
        <input type="text" id="cartItemName" placeholder="Item Name" value="Margherita Pizza">
        <input type="number" id="cartQty" placeholder="Quantity" value="2">
        <input type="number" id="cartPrice" placeholder="Price" value="12.99">
        <button onclick="addToCart()">Add to Cart</button>
        <div id="cartResponse" class="response"></div>
    </div>

    <!-- Place Order -->
    <div class="section">
        <h2>7️⃣ Place Order</h2>
        <input type="number" id="orderUserId" placeholder="User ID" value="1">
        <input type="number" id="orderRestId" placeholder="Restaurant ID" value="1">
        <input type="number" id="orderAddrId" placeholder="Address ID" value="1">
        <textarea id="orderInstructions" placeholder="Special Instructions" rows="2">Extra cheese please</textarea>
        <button onclick="placeOrder()">Place Order</button>
        <div id="orderResponse" class="response"></div>
    </div>

    <!-- Process Payment -->
    <div class="section">
        <h2>8️⃣ Process Payment</h2>
        <input type="number" id="paymentOrderId" placeholder="Order ID" value="1">
        <input type="number" id="paymentUserId" placeholder="User ID" value="1">
        <input type="number" id="paymentAmount" placeholder="Amount" value="50.00">
        <input type="text" id="paymentMethod" placeholder="Payment Method" value="CARD">
        <button onclick="initiatePayment()">Initiate Payment</button>
        <button onclick="processPayment()">Process Payment</button>
        <div id="paymentResponse" class="response"></div>
    </div>

    <script>
        const API_BASE = 'http://localhost:8080/api';

        async function apiCall(url, method = 'GET', data = null) {
            try {
                const options = {
                    method,
                    headers: { 'Content-Type': 'application/json' }
                };
                if (data) options.body = JSON.stringify(data);
                
                const response = await fetch(url, options);
                const result = await response.json();
                return { success: response.ok, data: result, status: response.status };
            } catch (error) {
                return { success: false, error: error.message };
            }
        }

        function displayResponse(elementId, result) {
            const element = document.getElementById(elementId);
            const status = result.success ? '<span class="success">✅ SUCCESS</span>' : '<span class="error">❌ ERROR</span>';
            element.innerHTML = status + '\n\n' + JSON.stringify(result.data || result.error, null, 2);
        }

        async function registerUser() {
            const data = {
                name: document.getElementById('userName').value,
                email: document.getElementById('userEmail').value,
                password: document.getElementById('userPassword').value,
                phone: document.getElementById('userPhone').value,
                role: 'CUSTOMER'
            };
            const result = await apiCall(`${API_BASE}/users/register`, 'POST', data);
            displayResponse('registerResponse', result);
        }

        async function createRestaurant() {
            const data = {
                ownerId: 1,
                name: document.getElementById('restName').value,
                description: document.getElementById('restDesc').value,
                address: document.getElementById('restAddress').value,
                city: document.getElementById('restCity').value,
                latitude: 40.7589,
                longitude: -73.9851,
                phone: '+1234567890'
            };
            const result = await apiCall(`${API_BASE}/restaurants`, 'POST', data);
            displayResponse('restaurantResponse', result);
        }

        async function addMenuItem() {
            const restId = document.getElementById('menuRestId').value;
            const data = {
                name: document.getElementById('menuName').value,
                description: document.getElementById('menuDesc').value,
                price: parseFloat(document.getElementById('menuPrice').value),
                isVeg: true,
                isAvailable: true
            };
            const result = await apiCall(`${API_BASE}/restaurants/${restId}/menu-items`, 'POST', data);
            displayResponse('menuResponse', result);
        }

        async function getRestaurants() {
            const result = await apiCall(`${API_BASE}/restaurants`);
            displayResponse('browseResponse', result);
        }

        async function addAddress() {
            const userId = document.getElementById('addrUserId').value;
            const data = {
                label: 'HOME',
                addressLine: document.getElementById('addrLine').value,
                city: document.getElementById('addrCity').value,
                state: document.getElementById('addrState').value,
                pincode: document.getElementById('addrPincode').value,
                latitude: 40.7128,
                longitude: -74.0060,
                isDefault: true
            };
            const result = await apiCall(`${API_BASE}/users/${userId}/addresses`, 'POST', data);
            displayResponse('addressResponse', result);
        }

        async function addToCart() {
            const data = {
                userId: parseInt(document.getElementById('cartUserId').value),
                restaurantId: parseInt(document.getElementById('cartRestId').value),
                menuItemId: parseInt(document.getElementById('cartItemId').value),
                itemName: document.getElementById('cartItemName').value,
                quantity: parseInt(document.getElementById('cartQty').value),
                price: parseFloat(document.getElementById('cartPrice').value)
            };
            const result = await apiCall(`${API_BASE}/carts`, 'POST', data);
            displayResponse('cartResponse', result);
        }

        async function placeOrder() {
            const data = {
                userId: parseInt(document.getElementById('orderUserId').value),
                restaurantId: parseInt(document.getElementById('orderRestId').value),
                deliveryAddressId: parseInt(document.getElementById('orderAddrId').value),
                specialInstructions: document.getElementById('orderInstructions').value
            };
            const result = await apiCall(`${API_BASE}/orders`, 'POST', data);
            displayResponse('orderResponse', result);
        }

        let paymentId = null;

        async function initiatePayment() {
            const data = {
                orderId: parseInt(document.getElementById('paymentOrderId').value),
                userId: parseInt(document.getElementById('paymentUserId').value),
                amount: parseFloat(document.getElementById('paymentAmount').value),
                paymentMethod: document.getElementById('paymentMethod').value
            };
            const result = await apiCall(`${API_BASE}/payments/initiate`, 'POST', data);
            if (result.success && result.data.data) {
                paymentId = result.data.data.id;
            }
            displayResponse('paymentResponse', result);
        }

        async function processPayment() {
            if (!paymentId) {
                alert('Please initiate payment first!');
                return;
            }
            const result = await apiCall(`${API_BASE}/payments/${paymentId}/process`, 'POST');
            displayResponse('paymentResponse', result);
        }
    </script>
</body>
</html>
EOF

# Open the interface
open web-interface.html
```

---

## Complete Order Flow Tutorial

### Scenario: Ordering Pizza

Follow these steps to place a complete order through the system:

#### Step 1: Register as a Customer

**Using curl:**
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Customer",
    "email": "alice@example.com",
    "password": "password123",
    "phone": "+1111111111",
    "role": "CUSTOMER"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "email": "alice@example.com",
    "name": "Alice Customer",
    "role": "CUSTOMER"
  }
}
```

**💡 Save the `userId` (e.g., 1) for next steps**

---

#### Step 2: Add Delivery Address

```bash
curl -X POST http://localhost:8080/api/users/1/addresses \
  -H "Content-Type: application/json" \
  -d '{
    "label": "HOME",
    "addressLine": "123 Main Street, Apt 4B",
    "city": "New York",
    "state": "NY",
    "pincode": "10001",
    "latitude": 40.7128,
    "longitude": -74.0060,
    "isDefault": true
  }'
```

**💡 Save the address `id` (e.g., 1)**

---

#### Step 3: Create a Restaurant (Owner/Admin)

```bash
curl -X POST http://localhost:8080/api/restaurants \
  -H "Content-Type: application/json" \
  -d '{
    "ownerId": 1,
    "name": "Delicious Pizza Co.",
    "description": "Authentic New York Style Pizza",
    "address": "456 Food Avenue",
    "city": "New York",
    "latitude": 40.7589,
    "longitude": -73.9851,
    "phone": "+1234567890",
    "openTime": "10:00:00",
    "closeTime": "23:00:00"
  }'
```

**💡 Save the restaurant `id` (e.g., 1)**

---

#### Step 4: Add Menu Items

```bash
# Add Margherita Pizza
curl -X POST http://localhost:8080/api/restaurants/1/menu-items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Margherita Pizza",
    "description": "Fresh mozzarella, tomatoes, basil",
    "price": 14.99,
    "isVeg": true,
    "isAvailable": true
  }'

# Add Pepperoni Pizza
curl -X POST http://localhost:8080/api/restaurants/1/menu-items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Pepperoni Pizza",
    "description": "Classic pepperoni with extra cheese",
    "price": 16.99,
    "isVeg": false,
    "isAvailable": true
  }'

# Add Garlic Bread
curl -X POST http://localhost:8080/api/restaurants/1/menu-items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Garlic Bread",
    "description": "Crispy garlic bread with herbs",
    "price": 5.99,
    "isVeg": true,
    "isAvailable": true
  }'
```

**💡 Save the menu item IDs (1, 2, 3)**

---

#### Step 5: Browse Restaurants

```bash
# Get all restaurants
curl http://localhost:8080/api/restaurants

# Get restaurant menu
curl http://localhost:8080/api/restaurants/1/menu

# Search nearby restaurants
curl "http://localhost:8080/api/restaurants/nearby?latitude=40.7128&longitude=-74.0060&radius=5"
```

---

#### Step 6: Add Items to Cart

```bash
# Add Margherita Pizza (x2)
curl -X POST http://localhost:8080/api/carts \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "restaurantId": 1,
    "menuItemId": 1,
    "itemName": "Margherita Pizza",
    "quantity": 2,
    "price": 14.99
  }'

# Add Garlic Bread (x1)
curl -X POST http://localhost:8080/api/carts \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "restaurantId": 1,
    "menuItemId": 3,
    "itemName": "Garlic Bread",
    "quantity": 1,
    "price": 5.99
  }'

# View cart
curl http://localhost:8080/api/carts/1
```

**Expected Cart Total:**
- 2 × Margherita Pizza: $29.98
- 1 × Garlic Bread: $5.99
- **Subtotal: $35.97**

---

#### Step 7: Place Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "restaurantId": 1,
    "deliveryAddressId": 1,
    "specialInstructions": "Please ring doorbell twice"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Order placed successfully",
  "data": {
    "id": 1,
    "orderNumber": "ORD-A1B2C3D4",
    "userId": 1,
    "restaurantId": 1,
    "subtotal": 35.97,
    "deliveryFee": 50.00,
    "tax": 1.80,
    "totalAmount": 87.77,
    "status": "PLACED",
    "paymentStatus": "PENDING",
    "estimatedDeliveryTime": "2026-04-14T21:30:00"
  }
}
```

**💡 Save the order `id` and `totalAmount`**

**Note:** Cart is automatically cleared after placing order!

---

#### Step 8: Process Payment

```bash
# 8a. Initiate Payment
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "userId": 1,
    "amount": 87.77,
    "paymentMethod": "CARD"
  }'
```

**Save the payment `id` (e.g., 1)**

```bash
# 8b. Complete Payment
curl -X POST http://localhost:8080/api/payments/1/process
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Payment processed successfully",
  "data": {
    "id": 1,
    "orderId": 1,
    "amount": 87.77,
    "status": "COMPLETED",
    "transactionId": "TXN-12345678"
  }
}
```

---

#### Step 9: Create Delivery

```bash
curl -X POST http://localhost:8080/api/deliveries \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "pickupLatitude": 40.7589,
    "pickupLongitude": -73.9851,
    "deliveryLatitude": 40.7128,
    "deliveryLongitude": -74.0060
  }'
```

**💡 Save the delivery `id`**

---

#### Step 10: Assign Driver

```bash
# Register a driver first (if not done)
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Bob Driver",
    "email": "bob@example.com",
    "password": "password123",
    "phone": "+2222222222",
    "role": "DRIVER"
  }'

# Assign driver to delivery
curl -X POST "http://localhost:8080/api/deliveries/1/assign?driverId=2"
```

---

#### Step 11: Track Order

```bash
# View order details
curl http://localhost:8080/api/orders/1

# Track delivery
curl http://localhost:8080/api/deliveries/order/1

# View all user orders
curl http://localhost:8080/api/orders/user/1
```

---

#### Step 12: Update Order Status (Restaurant/Admin)

```bash
# Restaurant accepts order
curl -X PUT "http://localhost:8080/api/orders/1/status?status=ACCEPTED"

# Restaurant preparing
curl -X PUT "http://localhost:8080/api/orders/1/status?status=PREPARING"

# Food ready
curl -X PUT "http://localhost:8080/api/orders/1/status?status=READY"

# Driver picked up
curl -X PUT "http://localhost:8080/api/deliveries/1/status?status=PICKED_UP"
curl -X PUT "http://localhost:8080/api/orders/1/status?status=PICKED_UP"

# On the way
curl -X PUT "http://localhost:8080/api/deliveries/1/status?status=ON_THE_WAY"
curl -X PUT "http://localhost:8080/api/orders/1/status?status=ON_THE_WAY"

# Delivered
curl -X PUT "http://localhost:8080/api/deliveries/1/status?status=DELIVERED"
curl -X PUT "http://localhost:8080/api/orders/1/status?status=DELIVERED"
```

---

## Service Endpoints

### Core Infrastructure

| Service | URL | Purpose |
|---------|-----|---------|
| Eureka Dashboard | http://localhost:8761 | Service registry |
| Config Server | http://localhost:8888 | Configuration management |
| API Gateway | http://localhost:8080 | Single entry point |
| RabbitMQ Management | http://localhost:15672 | Message broker (guest/guest) |
| Zipkin | http://localhost:9411 | Distributed tracing |

### Business Service Endpoints (via API Gateway)

All requests go through: `http://localhost:8080/api`

#### User Service APIs

```
POST   /api/users/register           - Register new user
POST   /api/users/login              - User login
GET    /api/users/{userId}           - Get user details
POST   /api/users/{userId}/addresses - Add address
GET    /api/users/{userId}/addresses - List addresses
```

#### Restaurant Service APIs

```
POST   /api/restaurants                      - Create restaurant
GET    /api/restaurants                      - List all restaurants
GET    /api/restaurants/{id}                 - Get restaurant details
GET    /api/restaurants/nearby               - Search nearby (with lat/lng params)
PUT    /api/restaurants/{id}/status          - Update status
GET    /api/restaurants/{id}/menu            - Get menu
POST   /api/restaurants/{id}/menu-items      - Add menu item
PUT    /api/restaurants/menu-items/{itemId}  - Update menu item
```

#### Order Service APIs

```
POST   /api/carts                    - Add to cart
GET    /api/carts/{userId}           - Get cart
POST   /api/orders                   - Place order
GET    /api/orders/{orderId}         - Get order details
GET    /api/orders/user/{userId}     - Get user's orders
PUT    /api/orders/{orderId}/status  - Update order status
```

#### Payment Service APIs

```
POST   /api/payments/initiate        - Initiate payment
POST   /api/payments/{id}/process    - Process payment
GET    /api/payments/order/{orderId} - Get payment by order
GET    /api/wallets/{userId}         - Get wallet
POST   /api/wallets/{userId}/add-money - Add money to wallet
```

#### Delivery Service APIs

```
POST   /api/deliveries                  - Create delivery
POST   /api/deliveries/{id}/assign      - Assign driver
PUT    /api/deliveries/{id}/status      - Update delivery status
GET    /api/deliveries/order/{orderId}  - Track delivery
GET    /api/deliveries/driver/{driverId} - Get driver deliveries
```

---

## Troubleshooting

### Services Won't Start

**Problem:** Service fails to start

**Solutions:**

1. **Check if port is already in use:**
```bash
lsof -i :8081  # Replace with your service port
kill -9 <PID>  # Kill the process if needed
```

2. **Check infrastructure:**
```bash
podman ps
# All 5 containers should be running
```

3. **Check logs:**
```bash
# Look for errors in service logs
tail -f /tmp/user-service.log
```

---

### API Returns 500 Error

**Problem:** API requests return Internal Server Error

**Solutions:**

1. **Check service is registered:**
   - Open http://localhost:8761
   - Verify service appears in registry

2. **Check database connection:**
```bash
# Connect to PostgreSQL
podman exec -it food-delivery-postgres psql -U postgres

# List databases
\l

# Connect to a database
\c user_service_db

# List tables
\dt
```

3. **Restart the specific service:**
```bash
# Stop service (Ctrl+C in its terminal)
# Restart it
cd <service-name>
mvn spring-boot:run
```

---

### Database Connection Refused

**Problem:** Services can't connect to database

**Solution:**

```bash
# Restart Podman containers
podman-compose down
podman-compose up -d

# Wait 30 seconds for initialization
sleep 30

# Restart services
```

---

### Order Placement Fails

**Common Issues:**

1. **Cart is empty:**
   - Add items to cart first
   - Use `GET /api/carts/{userId}` to verify

2. **Invalid address ID:**
   - Create address first
   - Verify address ID exists

3. **Restaurant ID mismatch:**
   - Cart items must be from same restaurant
   - Clear cart if changing restaurants

---

## Advanced Features

### Using Wallet

```bash
# Get wallet balance
curl http://localhost:8080/api/wallets/1

# Add money to wallet
curl -X POST "http://localhost:8080/api/wallets/1/add-money?amount=500.00"

# Use wallet for payment
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "userId": 1,
    "amount": 87.77,
    "paymentMethod": "WALLET"
  }'
```

---

### Monitoring Orders

```bash
# View order history
curl http://localhost:8080/api/orders/user/1 | jq '.'

# Track specific order
curl http://localhost:8080/api/orders/1 | jq '.data.status'

# View delivery status
curl http://localhost:8080/api/deliveries/order/1 | jq '.data.status'
```

---

## Quick Reference Commands

### Start Everything

```bash
# 1. Infrastructure
podman-compose up -d

# 2. Build (once)
mvn clean install -DskipTests

# 3. Start services (9 terminals needed)
# Terminal 1: cd config-server && mvn spring-boot:run
# Terminal 2: cd eureka-server && mvn spring-boot:run  
# Terminal 3: cd user-service && mvn spring-boot:run
# Terminal 4: cd restaurant-service && mvn spring-boot:run
# Terminal 5: cd order-service && mvn spring-boot:run
# Terminal 6: cd delivery-service && mvn spring-boot:run
# Terminal 7: cd payment-service && mvn spring-boot:run
# Terminal 8: cd notification-service && mvn spring-boot:run
# Terminal 9: cd api-gateway && mvn spring-boot:run
```

### Stop Everything

```bash
# Stop all services (Ctrl+C in each terminal)

# Stop infrastructure
podman-compose down

# OR Stop everything including data
podman-compose down -v
```

### Health Checks

```bash
# Check all services
curl http://localhost:8761

# Test API Gateway
curl http://localhost:8080/api/restaurants

# Check RabbitMQ
open http://localhost:15672
```

---

## Summary

You now have a complete working Food Delivery System! 🎉

**What you can do:**
- ✅ Register users (customers, drivers, restaurant owners)
- ✅ Create and manage restaurants
- ✅ Browse menu items
- ✅ Add items to cart
- ✅ Place orders
- ✅ Process payments
- ✅ Track deliveries
- ✅ View order history

**Next Steps:**
1. Explore the Postman collection for more APIs
2. Check the Eureka dashboard for service health
3. View distributed traces in Zipkin
4. Monitor RabbitMQ messages

---

**Need Help?**
- Check logs: `tail -f /tmp/*-service.log`
- View Eureka: http://localhost:8761
- Read TROUBLESHOOTING-REPORT.pdf for detailed issue resolution

**Happy Testing!** 🚀
