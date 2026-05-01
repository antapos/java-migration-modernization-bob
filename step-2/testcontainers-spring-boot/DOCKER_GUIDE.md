# Docker Deployment Guide

## Overview

This guide explains how to build and run the Java 25 Spring Boot application using Docker, without requiring Java or Maven installed on your host machine.

## Prerequisites

- **Docker**: Version 20.10 or higher
- **Docker Compose**: Version 2.0 or higher

Check your Docker installation:
```bash
docker --version
docker-compose --version
```

## Quick Start

### Option 1: Using Docker Compose (Recommended)

Build and start everything with a single command:

```bash
docker-compose up --build
```

This will:
1. Build the Spring Boot application using Maven in a container
2. Start MySQL database
3. Start the application
4. Connect them together

Access the application:
- **Web Interface**: http://localhost:8080/hero
- **REST API**: http://localhost:8080/heros
- **Health Check**: http://localhost:8080/actuator/health

Stop the application:
```bash
docker-compose down
```

Stop and remove volumes (clean slate):
```bash
docker-compose down -v
```

### Option 2: Using Docker Only

#### Step 1: Build the Docker Image

```bash
docker build -t hero-app:java25 .
```

This creates a Docker image named `hero-app:java25` using the multi-stage Dockerfile.

#### Step 2: Start MySQL Database

```bash
docker run -d \
  --name hero-mysql \
  -e MYSQL_ROOT_PASSWORD=my-secret-pw \
  -e MYSQL_DATABASE=test \
  -e MYSQL_USER=user \
  -e MYSQL_PASSWORD=pwd \
  -p 3306:3306 \
  mysql:8.0
```

Wait for MySQL to be ready (about 30 seconds):
```bash
docker logs hero-mysql -f
# Wait for "ready for connections" message, then Ctrl+C
```

#### Step 3: Start the Application

```bash
docker run -d \
  --name hero-app \
  --link hero-mysql:mysql \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/test \
  -e SPRING_DATASOURCE_USERNAME=user \
  -e SPRING_DATASOURCE_PASSWORD=pwd \
  -p 8080:8080 \
  hero-app:java25
```

#### Step 4: View Logs

```bash
docker logs hero-app -f
```

#### Step 5: Stop and Clean Up

```bash
docker stop hero-app hero-mysql
docker rm hero-app hero-mysql
```

## Docker Architecture

### Multi-Stage Build

The Dockerfile uses a multi-stage build for optimal image size:

**Stage 1: Builder**
- Base: `maven:3.9.9-eclipse-temurin-25-alpine`
- Purpose: Compile and package the application
- Output: JAR file

**Stage 2: Runtime**
- Base: `eclipse-temurin:25-jre-alpine`
- Purpose: Run the application
- Size: ~200MB (vs ~800MB if using full JDK)

### Benefits

1. **No Host Dependencies**: Java and Maven run only in containers
2. **Reproducible Builds**: Same environment every time
3. **Small Runtime Image**: Only JRE needed, not full JDK
4. **Security**: Non-root user, minimal attack surface
5. **Layer Caching**: Dependencies cached for faster rebuilds

## Docker Compose Services

### MySQL Service
- **Image**: mysql:8.0
- **Port**: 3306
- **Database**: test
- **User**: user
- **Password**: pwd
- **Health Check**: Automatic readiness detection

### Application Service
- **Build**: From Dockerfile
- **Port**: 8080
- **Dependencies**: Waits for MySQL to be healthy
- **Restart Policy**: Automatic restart on failure

## Common Commands

### View Running Containers
```bash
docker-compose ps
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f app
docker-compose logs -f mysql
```

### Restart Services
```bash
# Restart all
docker-compose restart

# Restart specific service
docker-compose restart app
```

### Rebuild After Code Changes
```bash
docker-compose up --build -d
```

### Execute Commands in Container
```bash
# Access application container shell
docker-compose exec app sh

# Access MySQL
docker-compose exec mysql mysql -u user -ppwd test
```

### Check Application Health
```bash
curl http://localhost:8080/actuator/health
```

## Development Workflow

### 1. Make Code Changes
Edit your Java files as needed.

### 2. Rebuild and Restart
```bash
docker-compose up --build -d
```

### 3. View Logs
```bash
docker-compose logs -f app
```

### 4. Test Changes
```bash
curl http://localhost:8080/hero
```

## Running Tests in Docker

### Run Tests During Build
```bash
docker build --target builder -t hero-test .
docker run --rm hero-test mvn test
```

### Run Tests with Docker Compose
Create a `docker-compose.test.yml`:
```yaml
version: '3.8'
services:
  test:
    build:
      context: .
      target: builder
    command: mvn test
    depends_on:
      - mysql
```

Run tests:
```bash
docker-compose -f docker-compose.test.yml up --abort-on-container-exit
```

## Troubleshooting

### Application Won't Start

**Check logs:**
```bash
docker-compose logs app
```

**Common issues:**
- MySQL not ready: Wait 30 seconds and restart
- Port 8080 in use: Change port in docker-compose.yml
- Build errors: Check Java 25 compatibility

### MySQL Connection Errors

**Verify MySQL is running:**
```bash
docker-compose ps mysql
```

**Check MySQL logs:**
```bash
docker-compose logs mysql
```

**Test connection:**
```bash
docker-compose exec mysql mysql -u user -ppwd test -e "SELECT 1;"
```

### Slow Build Times

**Use BuildKit for faster builds:**
```bash
DOCKER_BUILDKIT=1 docker-compose build
```

**Clear build cache if needed:**
```bash
docker builder prune
```

### Out of Disk Space

**Clean up unused resources:**
```bash
docker system prune -a --volumes
```

## Production Considerations

### Environment Variables

Create a `.env` file for production:
```env
MYSQL_ROOT_PASSWORD=secure-root-password
MYSQL_PASSWORD=secure-user-password
SPRING_PROFILES_ACTIVE=prod
```

Use in docker-compose.yml:
```yaml
services:
  mysql:
    env_file: .env
```

### Resource Limits

Add resource constraints:
```yaml
services:
  app:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 1G
        reservations:
          cpus: '1'
          memory: 512M
```

### Persistent Data

MySQL data is already persisted in a named volume:
```yaml
volumes:
  mysql-data:
    driver: local
```

### Health Checks

Both services have health checks configured:
- MySQL: `mysqladmin ping`
- App: `wget http://localhost:8080/actuator/health`

### Logging

Configure logging driver:
```yaml
services:
  app:
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"
```

## Performance Optimization

### Build Cache

The Dockerfile is optimized for layer caching:
1. Copy pom.xml first
2. Download dependencies (cached)
3. Copy source code
4. Build application

### Multi-Platform Builds

Build for multiple architectures:
```bash
docker buildx build --platform linux/amd64,linux/arm64 -t hero-app:java25 .
```

## Security Best Practices

✅ **Implemented:**
- Non-root user in container
- Minimal base image (Alpine)
- No secrets in Dockerfile
- Health checks enabled
- Resource limits (recommended)

⚠️ **Additional Recommendations:**
- Use secrets management for passwords
- Scan images for vulnerabilities
- Keep base images updated
- Use private registry for production

## Monitoring

### Container Stats
```bash
docker stats
```

### Application Metrics
```bash
curl http://localhost:8080/actuator/metrics
```

### Database Monitoring
```bash
docker-compose exec mysql mysqladmin -u root -pmy-secret-pw status
```

## Backup and Restore

### Backup MySQL Data
```bash
docker-compose exec mysql mysqldump -u root -pmy-secret-pw test > backup.sql
```

### Restore MySQL Data
```bash
docker-compose exec -T mysql mysql -u root -pmy-secret-pw test < backup.sql
```

## CI/CD Integration

### GitHub Actions Example
```yaml
name: Docker Build
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Build Docker image
        run: docker build -t hero-app:${{ github.sha }} .
      - name: Run tests
        run: docker-compose -f docker-compose.test.yml up --abort-on-container-exit
```

## Summary

**To run the application:**
```bash
docker-compose up --build
```

**To stop:**
```bash
docker-compose down
```

**Access at:**
- http://localhost:8080/hero

No Java or Maven installation required on your host! 🎉

---

**Last Updated**: 2026-05-01  
**Docker Version**: 20.10+  
**Docker Compose Version**: 2.0+