# System Architecture

## Overview

The Food Delivery Microservices Platform follows a microservices architecture pattern with distributed systems design principles.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    Client Layer                              │
├──────────────────┬──────────────────┬───────────────────────┤
│  Customer Web    │  Admin Dashboard │   Mobile Apps         │
│  (Port 3000)     │  (Port 3001)     │   (Future)            │
└────────┬─────────┴────────┬─────────┴───────────┬───────────┘
         │                  │                     │
         └──────────────────┼─────────────────────┘
                            │
                ┌───────────▼──────────┐
                │   API Gateway        │
                │   (Port 8080)        │
                └───────────┬──────────┘
                            │
         ┌──────────────────┼──────────────────┐
         │                  │                  │
    ┌────▼────┐      ┌─────▼─────┐     ┌─────▼─────┐
    │ Eureka  │      │  Config   │     │ Zipkin    │
    │ Server  │      │  Server   │     │ Tracing   │
    │ (8761)  │      │  (8888)   │     │ (9411)    │
    └────┬────┘      └─────┬─────┘     └───────────┘
         │                  │
         └──────────────────┘
                   │
    ┌──────────────┼──────────────┐
    │              │              │
┌───▼───┐     ┌───▼───┐     ┌───▼───┐
│ User  │     │ Order │     │Payment│
│Service│     │Service│     │Service│
│ 8081  │     │ 8083  │     │ 8085  │
└───┬───┘     └───┬───┘     └───┬───┘
    │             │             │
    └─────────────┼─────────────┘
                  │
    ┌─────────────┼─────────────┐
    │             │             │
┌───▼────┐   ┌───▼────┐   ┌───▼────┐
│Rest-   │   │Delivery│   │Notif-  │
│aurant  │   │Service │   │ication │
│Service │   │ 8084   │   │Service │
│ 8082   │   └────────┘   │ 8086   │
└────────┘                └────────┘
```

## Service Components

### 1. Infrastructure Services

#### Config Server (Port 8888)
- Centralized configuration management
- Manages environment-specific configurations
- Git-based configuration storage
- Dynamic configuration refresh

#### Eureka Server (Port 8761)
- Service discovery and registration
- Health monitoring
- Load balancing support
- Client-side service discovery

#### API Gateway (Port 8080)
- Single entry point for all clients
- Request routing and filtering
- Authentication and authorization
- Rate limiting and throttling

#### Zipkin (Port 9411)
- Distributed tracing
- Performance monitoring
- Request flow visualization
- Latency analysis

### 2. Business Services

#### User Service (Port 8081)
**Responsibilities:**
- User registration and authentication
- Profile management
- Address management
- JWT token generation

**Database:** user_service_db (PostgreSQL)

**Key Endpoints:**
- POST /users/register
- POST /users/login
- GET /users/{userId}
- PUT /users/{userId}
- DELETE /users/{userId}

#### Restaurant Service (Port 8082)
**Responsibilities:**
- Restaurant management
- Menu item management
- Restaurant search and filtering

**Database:** restaurant_service_db (PostgreSQL)

**Key Endpoints:**
- GET /restaurants
- POST /restaurants
- GET /restaurants/{id}/menu-items
- POST /restaurants/{id}/menu-items

#### Order Service (Port 8083)
**Responsibilities:**
- Shopping cart management
- Order creation and tracking
- Order status updates
- Order history

**Database:** order_service_db (PostgreSQL)

**Key Endpoints:**
- POST /carts
- POST /orders
- GET /orders/{orderId}
- PUT /orders/{orderId}
- DELETE /orders/{orderId}

#### Payment Service (Port 8085)
**Responsibilities:**
- Payment initiation
- Payment processing
- Transaction management
- Refund processing

**Database:** payment_service_db (PostgreSQL)

**Key Endpoints:**
- POST /payments/initiate
- POST /payments/{id}/process
- GET /payments/order/{orderId}

#### Delivery Service (Port 8084)
**Responsibilities:**
- Delivery assignment
- Delivery tracking
- Driver management
- Location updates

**Database:** delivery_service_db (PostgreSQL)

#### Notification Service (Port 8086)
**Responsibilities:**
- Email notifications
- SMS notifications
- Push notifications
- Event-driven messaging

## Data Flow

### Order Placement Flow

1. Customer adds items to cart → Order Service
2. Customer proceeds to checkout → Order Service
3. Order Service creates order → Database
4. Order Service publishes ORDER_PLACED event → RabbitMQ
5. Payment Service consumes event → Initiates payment
6. Payment Service publishes PAYMENT_COMPLETED → RabbitMQ
7. Delivery Service consumes event → Assigns driver
8. Notification Service sends confirmation → Customer

## Communication Patterns

### Synchronous Communication
- REST APIs with JSON
- Service-to-service via Feign Client
- API Gateway routing

### Asynchronous Communication
- Event-driven with RabbitMQ
- Pub/Sub pattern
- Message queues for reliability

## Data Management

### Database Per Service
Each microservice has its own database:
- user_service_db
- restaurant_service_db
- order_service_db
- payment_service_db
- delivery_service_db

### Database Technologies
- **PostgreSQL**: Primary data storage
- **MongoDB**: Document storage
- **Redis**: Caching layer

## Security

### Authentication
- JWT-based authentication
- Token validation at API Gateway
- Service-to-service authentication

### Authorization
- Role-based access control (RBAC)
- Permission management
- Admin vs Customer roles

## Scalability

### Horizontal Scaling
- Multiple instances of each service
- Load balancing via Eureka
- Stateless service design

### Caching Strategy
- Redis for session data
- Application-level caching
- Database query caching

## Monitoring and Observability

### Distributed Tracing
- Zipkin integration
- Request correlation IDs
- Performance metrics

### Health Checks
- Spring Boot Actuator
- Eureka health monitoring
- Custom health indicators

### Logging
- Centralized logging
- Log aggregation
- Structured logging with JSON

## Deployment Architecture

### Containerization
- Docker/Podman containers
- Service isolation
- Resource management

### Network
- Podman network: food-delivery-network
- Container-to-container communication
- Port mapping for external access

## Technology Decisions

### Why Microservices?
- Independent deployment
- Technology flexibility
- Fault isolation
- Scalability

### Why Spring Cloud?
- Proven ecosystem
- Netflix OSS integration
- Strong community support
- Enterprise-ready

### Why PostgreSQL?
- ACID compliance
- Relational data model
- Strong consistency
- Rich feature set

### Why RabbitMQ?
- Reliable message delivery
- Multiple messaging patterns
- Easy integration
- Message persistence

## Design Patterns Used

1. **API Gateway Pattern**
   - Single entry point
   - Cross-cutting concerns

2. **Service Registry Pattern**
   - Dynamic service discovery
   - Health monitoring

3. **Circuit Breaker Pattern**
   - Fault tolerance
   - Graceful degradation

4. **Event Sourcing**
   - Order state tracking
   - Audit trail

5. **CQRS (Command Query Responsibility Segregation)**
   - Read/write optimization
   - Scalability

## Future Enhancements

- Service mesh with Istio
- Container orchestration with Kubernetes
- GraphQL API Gateway
- Event streaming with Kafka
- Multi-region deployment
- Auto-scaling policies

