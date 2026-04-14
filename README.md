# Food Delivery Microservices Platform

A comprehensive, production-ready food delivery system built with Spring Boot microservices architecture, featuring real-time order tracking, payment processing, and delivery management.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [Documentation](#documentation)
- [API Documentation](#api-documentation)
- [Contributing](#contributing)
- [License](#license)

## 🌟 Overview

This platform provides a complete solution for food delivery operations, including:

- **Customer Portal**: Browse restaurants, place orders, track deliveries
- **Admin Dashboard**: Manage users, orders, and system operations
- **Restaurant Management**: Menu management, order processing
- **Delivery Tracking**: Real-time order and delivery status updates
- **Payment Processing**: Secure payment integration

## ✨ Features

### Customer Features
- User registration and authentication
- Restaurant browsing and search
- Menu item selection and cart management
- Order placement and tracking
- Multiple delivery addresses
- Order history and reordering
- Real-time order status updates

### Admin Features
- User management (CRUD operations)
- Order management and tracking
- Restaurant and menu administration
- Payment status monitoring
- System analytics and reporting

### Technical Features
- Microservices architecture with Spring Cloud
- Service discovery with Eureka
- Centralized configuration
- Event-driven communication with RabbitMQ
- Distributed tracing with Zipkin
- API Gateway for routing
- Containerized deployment with Docker/Podman
- RESTful API design

## 🏗️ Architecture

### Microservices Components

```
├── config-server       # Centralized configuration management
├── eureka-server       # Service discovery and registration
├── api-gateway         # API Gateway and routing
├── user-service        # User management and authentication
├── restaurant-service  # Restaurant and menu management
├── order-service       # Order processing and cart management
├── payment-service     # Payment processing
├── delivery-service    # Delivery tracking
└── notification-service # Email/SMS notifications
```

### System Architecture

```
┌─────────────┐         ┌─────────────┐
│   Customer  │         │    Admin    │
│     App     │         │  Dashboard  │
└──────┬──────┘         └──────┬──────┘
       │                       │
       └───────────┬───────────┘
                   │
            ┌──────▼──────┐
            │ API Gateway │
            └──────┬──────┘
                   │
       ┌───────────┼───────────┐
       │           │           │
┌──────▼──┐  ┌────▼────┐  ┌───▼────┐
│  User   │  │  Order  │  │Payment │
│ Service │  │ Service │  │Service │
└─────────┘  └─────────┘  └────────┘
       │           │           │
       └───────────┼───────────┘
                   │
            ┌──────▼──────┐
            │  PostgreSQL │
            └─────────────┘
```

## 🛠️ Technology Stack

### Backend
- **Java 21** - Programming language
- **Spring Boot 3.4.1** - Application framework
- **Spring Cloud 2024.0.0** - Microservices framework
- **PostgreSQL** - Primary database
- **MongoDB** - Document storage
- **Redis** - Caching layer
- **RabbitMQ** - Message broker
- **Zipkin** - Distributed tracing

### Frontend
- **HTML5/CSS3/JavaScript** - Customer and admin interfaces
- **Nginx** - Web server

### DevOps
- **Maven** - Build tool
- **Docker/Podman** - Containerization
- **Git** - Version control

## 🚀 Getting Started

### Prerequisites

- Java 21 or later
- Maven 3.6+
- Docker or Podman
- PostgreSQL 15+
- Git

### Quick Start

1. **Clone the repository**
```bash
git clone https://github.com/deepshi-jindal/microservices-food-delivery.git
cd microservices-food-delivery
```

2. **Build the project**
```bash
mvn clean install -DskipTests
```

3. **Start infrastructure services**
```bash
./start-podman.sh
```

4. **Start all microservices**
```bash
./start-all-services.sh
```

5. **Access the applications**
- Customer App: http://localhost:3000
- Admin Dashboard: http://localhost:3001
- Eureka Dashboard: http://localhost:8761
- API Gateway: http://localhost:8080

### Detailed Setup

For detailed setup instructions, see [GETTING-STARTED-GUIDE.md](docs/GETTING-STARTED-GUIDE.md)

## 📚 Documentation

- [Getting Started Guide](docs/GETTING-STARTED-GUIDE.md)
- [Architecture Documentation](docs/ARCHITECTURE.md)
- [API Documentation](docs/API-DOCUMENTATION.md)
- [Deployment Guide](docs/DEPLOYMENT.md)
- [Admin Features](docs/ADMIN-FEATURES.md)
- [Troubleshooting Guide](docs/TROUBLESHOOTING.md)

## 🔌 API Documentation

### Authentication Endpoints

```http
POST /users/register
POST /users/login
GET  /users/{userId}
PUT  /users/{userId}
DELETE /users/{userId}
```

### Order Endpoints

```http
POST /orders
GET  /orders/{orderId}
GET  /orders/user/{userId}
PUT  /orders/{orderId}
DELETE /orders/{orderId}
```

### Restaurant Endpoints

```http
GET  /restaurants
POST /restaurants
GET  /restaurants/{restaurantId}/menu-items
POST /restaurants/{restaurantId}/menu-items
```

For complete API documentation, see [API-DOCUMENTATION.md](docs/API-DOCUMENTATION.md)

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific service tests
cd user-service
mvn test
```

## 📊 Monitoring

- **Eureka Dashboard**: http://localhost:8761
- **Zipkin Tracing**: http://localhost:9411
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- Deepshi Jindal - [GitHub](https://github.com/deepshi-jindal)

## 🙏 Acknowledgments

- Spring Framework team for excellent documentation
- Netflix OSS for Eureka and other cloud components
- PostgreSQL and RabbitMQ communities

## 📞 Support

For support, email deepshijindal18@gmail.com or open an issue in the repository.

---

**Built with ❤️ using Spring Boot and microservices architecture**
