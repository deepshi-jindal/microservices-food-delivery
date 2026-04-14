# Deployment Guide

## Overview

This guide covers deployment options for the Food Delivery Microservices Platform.

## Prerequisites

- Java 21 or later
- Maven 3.6+
- Docker or Podman
- PostgreSQL 15+
- 8GB RAM minimum
- 20GB disk space

## Local Development Deployment

### Step 1: Build All Services

```bash
mvn clean install -DskipTests
```

### Step 2: Start Infrastructure

```bash
./start-podman.sh
```

This starts:
- PostgreSQL (Port 5432)
- MongoDB (Port 27017)
- Redis (Port 6379)
- RabbitMQ (Ports 5672, 15672)
- Zipkin (Port 9411)

### Step 3: Start Microservices

```bash
./start-all-services.sh
```

### Step 4: Start Frontend Containers

```bash
./start-frontend-containers.sh
```

### Step 5: Verify Deployment

Check Eureka Dashboard: http://localhost:8761

All services should be registered and UP.

## Production Deployment

### Docker Deployment

1. **Build Docker Images**

```bash
cd user-service
docker build -t food-delivery/user-service:1.0 .

cd ../order-service
docker build -t food-delivery/order-service:1.0 .

# Repeat for all services
```

2. **Run with Docker Compose**

```bash
docker-compose up -d
```

### Kubernetes Deployment

1. **Create Deployment YAMLs**

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: food-delivery/user-service:1.0
        ports:
        - containerPort: 8081
```

2. **Deploy to Cluster**

```bash
kubectl apply -f k8s/
```

## Environment Configuration

### Development
- Log Level: DEBUG
- Database: Local PostgreSQL
- External APIs: Mock

### Staging
- Log Level: INFO
- Database: Staging PostgreSQL
- External APIs: Sandbox

### Production
- Log Level: WARN
- Database: Production PostgreSQL RDS
- External APIs: Live
- SSL/TLS enabled
- Security headers enabled

## Database Migration

### Initial Setup

```bash
psql -U postgres -f init-db.sql
```

### Production Migration

Use Flyway or Liquibase for version-controlled migrations.

## Monitoring Setup

### Prometheus

```yaml
scrape_configs:
  - job_name: food-delivery-services
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: [localhost:8081, localhost:8082]
```

### Grafana Dashboards

Import Spring Boot dashboard: 4701

## Scaling Guidelines

### Horizontal Scaling

- User Service: 3-5 instances
- Order Service: 5-10 instances
- Payment Service: 3-5 instances
- Other services: 2-3 instances

### Database Scaling

- Read replicas for read-heavy services
- Connection pooling (HikariCP)
- Database sharding for large datasets

## Security Checklist

- [ ] Change default passwords
- [ ] Enable HTTPS/TLS
- [ ] Configure CORS properly
- [ ] Use secrets management
- [ ] Enable rate limiting
- [ ] Set up firewall rules
- [ ] Regular security updates
- [ ] Backup strategy in place

## Backup and Recovery

### Database Backup

```bash
pg_dump -U postgres -d user_service_db > backup.sql
```

### Automated Backups

Set up cron jobs for daily backups:

```bash
0 2 * * * /scripts/backup-databases.sh
```

## Troubleshooting

See [TROUBLESHOOTING.md](TROUBLESHOOTING.md) for common issues and solutions.

