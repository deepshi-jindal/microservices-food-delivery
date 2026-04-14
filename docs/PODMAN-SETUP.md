# Food Delivery System - Podman Setup Guide

This guide shows how to run the Food Delivery System using **Podman** instead of Docker.

## 📦 Why Podman?

- **Rootless**: Runs without requiring root privileges
- **Docker-compatible**: Uses the same commands and compose files
- **Lightweight**: No daemon required
- **Secure**: Better security isolation

## 🛠️ Installing Podman (macOS)

### Option 1: Using Homebrew (Recommended)
```bash
# Install Podman and Podman Compose
brew install podman podman-compose

# Initialize Podman machine
podman machine init

# Start Podman machine
podman machine start

# Verify installation
podman --version
podman-compose --version
```

### Option 2: Using Podman Desktop (GUI)
1. Download from: https://podman-desktop.io/
2. Install the application
3. Launch Podman Desktop
4. It will automatically set up the Podman machine

## 🚀 Quick Start with Podman

### Step 1: Start Infrastructure Services
```bash
# Use podman-compose instead of docker-compose
podman-compose up -d
```

This will start:
- PostgreSQL on port 5432
- MongoDB on port 27017
- Redis on port 6379
- RabbitMQ on port 5672 (Management: 15672)
- Zipkin on port 9411

### Step 2: Verify Containers
```bash
# List running containers
podman ps

# Check specific container logs
podman logs food-delivery-postgres
podman logs food-delivery-rabbitmq
```

### Step 3: Build and Run Services
```bash
# Automated startup (macOS)
./start-podman.sh

# Or follow manual steps from README.md
```

## 🔄 Podman vs Docker Commands

All Docker commands work with Podman by replacing `docker` with `podman`:

| Docker | Podman |
|--------|--------|
| `docker ps` | `podman ps` |
| `docker images` | `podman images` |
| `docker logs <container>` | `podman logs <container>` |
| `docker exec -it <container> bash` | `podman exec -it <container> bash` |
| `docker-compose up -d` | `podman-compose up -d` |
| `docker-compose down` | `podman-compose down` |

## 📝 Common Podman Commands

```bash
# Start Podman machine (macOS)
podman machine start

# Stop Podman machine
podman machine stop

# View machine info
podman machine info

# List all containers (including stopped)
podman ps -a

# Remove all containers
podman rm -f $(podman ps -aq)

# Remove all images
podman rmi -f $(podman images -q)

# View container logs
podman logs -f food-delivery-postgres

# Execute command in container
podman exec -it food-delivery-postgres psql -U postgres

# Inspect container
podman inspect food-delivery-postgres

# View resource usage
podman stats
```

## 🗄️ Database Access with Podman

### PostgreSQL
```bash
# Connect to PostgreSQL
podman exec -it food-delivery-postgres psql -U postgres

# List databases
podman exec -it food-delivery-postgres psql -U postgres -c "\l"

# Backup database
podman exec food-delivery-postgres pg_dump -U postgres user_service_db > backup.sql

# Restore database
cat backup.sql | podman exec -i food-delivery-postgres psql -U postgres user_service_db
```

### MongoDB
```bash
# Connect to MongoDB
podman exec -it food-delivery-mongodb mongosh -u mongo -p mongo

# Show databases
podman exec -it food-delivery-mongodb mongosh -u mongo -p mongo --eval "show dbs"
```

### Redis
```bash
# Connect to Redis CLI
podman exec -it food-delivery-redis redis-cli

# Check Redis info
podman exec -it food-delivery-redis redis-cli INFO
```

## 🔧 Troubleshooting Podman

### Podman Machine Not Running
```bash
# Start the machine
podman machine start

# If initialization needed
podman machine init --cpus 4 --memory 8192 --disk-size 50
podman machine start
```

### Port Conflicts
```bash
# Find processes using a port
lsof -i :5432

# Kill the process
kill -9 <PID>
```

### Container Won't Start
```bash
# View detailed logs
podman logs --tail 100 food-delivery-postgres

# Remove and recreate
podman-compose down
podman-compose up -d
```

### Network Issues
```bash
# List networks
podman network ls

# Inspect network
podman network inspect food-delivery-system_food-delivery-network

# Recreate network
podman network rm food-delivery-system_food-delivery-network
podman network create food-delivery-network
```

### Permission Denied Errors
```bash
# Podman runs rootless, but if you have permission issues:
# Check SELinux context (Linux)
ls -Z /path/to/volume

# Fix SELinux context
sudo chcon -Rt svirt_sandbox_file_t /path/to/volume
```

## 🐳 Migrating from Docker to Podman

If you have Docker installed and want to switch:

```bash
# Stop all Docker containers
docker-compose down

# Install Podman
brew install podman podman-compose

# Initialize Podman
podman machine init
podman machine start

# Use the same docker-compose.yml
podman-compose up -d
```

## 🚀 Performance Tips

### Optimize Podman Machine (macOS)
```bash
# Stop machine
podman machine stop

# Remove existing machine
podman machine rm

# Create optimized machine
podman machine init \
  --cpus 4 \
  --memory 8192 \
  --disk-size 100 \
  --rootful=false

# Start machine
podman machine start
```

### Resource Limits for Containers
The compose file already includes resource limits, but you can adjust:

```yaml
services:
  postgres:
    deploy:
      resources:
        limits:
          cpus: '2.0'
          memory: 2G
        reservations:
          cpus: '1.0'
          memory: 1G
```

## 📊 Monitoring with Podman

```bash
# Real-time resource monitoring
podman stats

# System-wide info
podman system df

# Container health
podman healthcheck run <container>

# Events stream
podman events
```

## 🛑 Cleanup

```bash
# Stop all services
podman-compose down

# Remove volumes (fresh start)
podman-compose down -v

# Clean up system
podman system prune -a -f --volumes

# Stop Podman machine (macOS)
podman machine stop
```

## 🔐 Security Benefits of Podman

1. **Rootless containers**: Runs without root privileges
2. **No daemon**: Each container is a separate process
3. **SELinux support**: Better isolation on Linux
4. **User namespaces**: Improved security boundaries
5. **Audit logging**: Better tracking of container activities

## 📚 Additional Resources

- Podman Documentation: https://docs.podman.io/
- Podman Desktop: https://podman-desktop.io/
- Podman Compose: https://github.com/containers/podman-compose
- Migration Guide: https://podman.io/getting-started/

## ✅ Verification Checklist

After starting with Podman, verify:

- [ ] Podman machine is running: `podman machine info`
- [ ] All containers are up: `podman ps`
- [ ] PostgreSQL is accessible: `podman exec -it food-delivery-postgres psql -U postgres -c "SELECT 1"`
- [ ] RabbitMQ UI loads: http://localhost:15672
- [ ] Services register with Eureka: http://localhost:8761
- [ ] API Gateway responds: `curl http://localhost:8080/api/restaurants`

---

**You're now running the Food Delivery System with Podman! 🎉**
