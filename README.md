# Recon Backend - Microservices Architecture

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A comprehensive microservices-based backend system for vehicle reconditioning management with AI-powered recommendations and approval workflows.

## 🏗️ Architecture Overview

This project implements a microservices architecture with the following services:

- **API Gateway** (Port 8080) - Central entry point for all client requests
- **Vehicle Service** (Port 8081) - Manages vehicle inventory and information
- **Task Service** (Port 8082) - Handles reconditioning tasks and workflows
- **Approval Service** (Port 8083) - Manages approval workflows and decisions
- **AI Service** (Port 8084) - Provides AI-powered recommendations (Python-based)
- **Audit Service** (Port 8085) - Tracks and logs all system activities
- **Auth Service** (Port 8086) - Handles authentication and authorization

### Infrastructure Components

- **PostgreSQL** - Primary database for all services
- **Apache Kafka** - Event streaming and inter-service communication
- **Zookeeper** - Kafka cluster coordination

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Docker and Docker Compose
- Gradle 8.x
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/Recon_Backend.git
cd Recon_Backend
```

### 2. Configure Environment Variables

Copy the example environment file and configure your settings:

```bash
cp .env.example .env
```

Edit `.env` and add your API keys:
- `GROQ_API_KEY` - Required for AI service (get from https://console.groq.com)

### 3. Build the Project

```bash
./gradlew clean build
```

### 4. Start All Services

Using Docker Compose:

```bash
docker-compose up -d
```

This will start all microservices and infrastructure components.

### 5. Verify Services

Check that all services are running:

```bash
docker-compose ps
```

Access the API Gateway:
```bash
curl http://localhost:8080/actuator/health
```

## 📚 Service Documentation

### API Gateway
- **URL**: http://localhost:8080
- **Purpose**: Routes requests to appropriate microservices
- **Technology**: Spring Cloud Gateway

### Vehicle Service
- **URL**: http://localhost:8081
- **Purpose**: Vehicle inventory management
- **Endpoints**: `/api/vehicles/*`

### Task Service
- **URL**: http://localhost:8082
- **Purpose**: Task and workflow management
- **Endpoints**: `/api/tasks/*`

### Approval Service
- **URL**: http://localhost:8083
- **Purpose**: Approval workflow management
- **Endpoints**: `/api/approvals/*`

### AI Service
- **URL**: http://localhost:8084
- **Purpose**: AI-powered recommendations
- **Technology**: Python with Groq AI
- **Endpoints**: `/api/ai/*`

### Audit Service
- **URL**: http://localhost:8085
- **Purpose**: System activity logging
- **Endpoints**: `/api/audit/*`

### Auth Service
- **URL**: http://localhost:8086
- **Purpose**: Authentication and authorization
- **Endpoints**: `/api/auth/*`

## 🛠️ Development

### Running Individual Services

Each service can be run independently:

```bash
cd vehicle-service
./gradlew bootRun
```

### Running Tests

Run all tests:
```bash
./gradlew test
```

Run tests for a specific service:
```bash
./gradlew :vehicle-service:test
```

### Code Coverage

Generate coverage reports:
```bash
./gradlew jacocoTestReport
```

Reports will be available in `build/reports/jacoco/test/html/index.html`

## 🐳 Docker

### Building Individual Service Images

```bash
docker build -t recon-vehicle-service ./vehicle-service
```

### Stopping Services

```bash
docker-compose down
```

### Viewing Logs

```bash
docker-compose logs -f [service-name]
```

## 📖 API Documentation

API documentation is available via Swagger:
- Swagger YAML: `swagger.yaml`
- Interactive docs will be available at: http://localhost:8080/swagger-ui.html (when configured)

## 🔧 Configuration

### Database Configuration
- Default database: `recon_ai`
- Default user: `postgres`
- Default password: `postgres`
- Port: `5432`

### Kafka Configuration
- Bootstrap servers: `localhost:9092`
- Zookeeper: `localhost:2181`


