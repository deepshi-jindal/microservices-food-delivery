# API Documentation

## Base URLs

- **API Gateway**: http://localhost:8080/api
- **User Service**: http://localhost:8081
- **Restaurant Service**: http://localhost:8082
- **Order Service**: http://localhost:8083
- **Payment Service**: http://localhost:8085
- **Delivery Service**: http://localhost:8084

## Response Format

All API responses follow this structure:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { },
  "error": null
}
```

## Authentication

### Register User

**Endpoint:** `POST /users/register`

**Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "1234567890",
  "password": "securepassword",
  "role": "CUSTOMER"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGci...",
    "userId": 1,
    "email": "john@example.com",
    "name": "John Doe",
    "role": "CUSTOMER"
  }
}
```

### Login

**Endpoint:** `POST /users/login`

**Request:**
```json
{
  "email": "john@example.com",
  "password": "securepassword"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGci...",
    "userId": 1,
    "email": "john@example.com",
    "name": "John Doe",
    "role": "CUSTOMER"
  }
}
```

## User Management

### Get User

**Endpoint:** `GET /users/{userId}`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "email": "john@example.com",
    "phone": "1234567890",
    "role": "CUSTOMER",
    "status": "ACTIVE",
    "profile": {
      "name": "John Doe"
    }
  }
}
```

### Update User

**Endpoint:** `PUT /users/{userId}`

**Request:**
```json
{
  "name": "John Updated",
  "email": "john@example.com",
  "phone": "1234567890",
  "password": "newpassword",
  "role": "CUSTOMER",
  "status": "ACTIVE"
}
```

### Delete User

**Endpoint:** `DELETE /users/{userId}`

**Response:**
```json
{
  "success": true,
  "message": "User deleted successfully"
}
```

### Get All Users (Admin)

**Endpoint:** `GET /users/all`

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "email": "john@example.com",
      "role": "CUSTOMER"
    }
  ]
}
```

## Restaurant Management

### List Restaurants

**Endpoint:** `GET /restaurants`

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Pizza Palace",
      "description": "Best pizza in town",
      "address": "123 Main St",
      "city": "New York",
      "rating": 4.5
    }
  ]
}
```

### Create Restaurant

**Endpoint:** `POST /restaurants`

**Request:**
```json
{
  "name": "Pizza Palace",
  "description": "Best pizza in town",
  "address": "123 Main St",
  "city": "New York",
  "pincode": "10001",
  "phone": "5551234567"
}
```

### Get Menu Items

**Endpoint:** `GET /restaurants/{restaurantId}/menu-items`

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Margherita Pizza",
      "description": "Classic pizza",
      "price": 12.99,
      "category": "PIZZA",
      "available": true
    }
  ]
}
```

### Add Menu Item

**Endpoint:** `POST /restaurants/{restaurantId}/menu-items`

**Request:**
```json
{
  "name": "Margherita Pizza",
  "description": "Classic pizza",
  "price": 12.99,
  "category": "PIZZA",
  "vegetarian": true,
  "available": true
}
```

## Order Management

### Add to Cart

**Endpoint:** `POST /carts`

**Request:**
```json
{
  "userId": 1,
  "restaurantId": 1,
  "menuItemId": 1,
  "itemName": "Margherita Pizza",
  "quantity": 2,
  "price": 12.99
}
```

**Response:**
```json
{
  "success": true,
  "message": "Item added to cart",
  "data": {
    "id": 1,
    "userId": 1,
    "restaurantId": 1,
    "items": [
      {
        "id": 1,
        "menuItemId": 1,
        "itemName": "Margherita Pizza",
        "quantity": 2,
        "price": 12.99
      }
    ]
  }
}
```

### Get Cart

**Endpoint:** `GET /carts/{userId}`

### Place Order

**Endpoint:** `POST /orders`

**Request:**
```json
{
  "userId": 1,
  "restaurantId": 1,
  "deliveryAddressId": 1,
  "specialInstructions": "Ring the bell twice"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Order placed successfully",
  "data": {
    "id": 1,
    "orderNumber": "ORD-12345678",
    "userId": 1,
    "restaurantId": 1,
    "status": "PLACED",
    "subtotal": 25.98,
    "deliveryFee": 5.00,
    "tax": 1.55,
    "totalAmount": 32.53
  }
}
```

### Get Order

**Endpoint:** `GET /orders/{orderId}`

### Get User Orders

**Endpoint:** `GET /orders/user/{userId}`

### Update Order

**Endpoint:** `PUT /orders/{orderId}`

**Request:**
```json
{
  "status": "DELIVERED",
  "paymentStatus": "COMPLETED",
  "subtotal": 25.98,
  "deliveryFee": 5.00,
  "tax": 1.55,
  "totalAmount": 32.53,
  "specialInstructions": "Updated instructions"
}
```

### Update Order Status

**Endpoint:** `PUT /orders/{orderId}/status?status=CONFIRMED`

### Delete Order

**Endpoint:** `DELETE /orders/{orderId}`

### Get All Orders (Admin)

**Endpoint:** `GET /orders`

## Payment Management

### Initiate Payment

**Endpoint:** `POST /payments/initiate`

**Request:**
```json
{
  "orderId": 1,
  "userId": 1,
  "amount": 32.53,
  "paymentMethod": "CREDIT_CARD"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Payment initiated successfully",
  "data": {
    "id": 1,
    "orderId": 1,
    "amount": 32.53,
    "status": "PENDING",
    "paymentMethod": "CREDIT_CARD"
  }
}
```

### Process Payment

**Endpoint:** `POST /payments/{paymentId}/process`

**Response:**
```json
{
  "success": true,
  "message": "Payment processed successfully",
  "data": {
    "id": 1,
    "status": "COMPLETED",
    "transactionId": "TXN-abc123"
  }
}
```

### Get Payment by Order

**Endpoint:** `GET /payments/order/{orderId}`

## Address Management

### Add Address

**Endpoint:** `POST /users/{userId}/addresses`

**Request:**
```json
{
  "label": "Home",
  "addressLine": "123 Main St, Apt 4B",
  "city": "New York",
  "state": "NY",
  "pincode": "10001",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "isDefault": true
}
```

### Get User Addresses

**Endpoint:** `GET /users/{userId}/addresses`

## Status Codes

- `200` - Success
- `201` - Created
- `400` - Bad Request
- `401` - Unauthorized
- `403` - Forbidden
- `404` - Not Found
- `500` - Internal Server Error

## Error Response Format

```json
{
  "success": false,
  "message": "Error message",
  "data": null,
  "error": "Detailed error information"
}
```

## Order Status Values

- `PLACED` - Order placed
- `CONFIRMED` - Restaurant confirmed
- `PREPARING` - Food being prepared
- `READY` - Ready for pickup
- `PICKED_UP` - Driver picked up
- `DELIVERED` - Delivered to customer
- `CANCELLED` - Order cancelled

## Payment Status Values

- `PENDING` - Payment initiated
- `PROCESSING` - Payment in progress
- `COMPLETED` - Payment successful
- `FAILED` - Payment failed
- `REFUNDED` - Payment refunded

