# ShopWise

[![Build & Deploy ShopWise](https://github.com)](https://github.com)

**Live Demo:** http://<YOUR_EC2_IP>

## Overview

ShopWise is a cloud-native, full-stack e-commerce platform built with a microservices-oriented backend architecture (`auth-service`, `product-service`, and `order-service`) and a React storefront. It features stateless JWT authentication, PostgreSQL with schema-per-service isolation, Redis caching, RabbitMQ event-driven inventory management, and Paystack checkout (`ZAR`) with webhook verification—deployed automatically to **AWS EC2** via **GitHub Actions**.

## Architecture

```text
                        ┌─────────────────────────┐
                        │   Client (Browser)      │
                        └────────────┬────────────┘
                                     │ HTTP / REST
                        ┌────────────▼────────────┐
                        │   Nginx Reverse Proxy   │
                        │   + React SPA (Vite)    │
                        └─┬──────────┬──────────┬─┘
                          │          │          │
            /api/auth     │          │          │  /api/orders & /api/payments
       ┌──────────────────▼┐   ┌─────▼────────┐ └─►┌──────────────────────────┐
       │   Auth Service    │   │   Product    │    │      Order Service       │
       │   (Spring Boot)   │   │   Service    │◄───┤      (Spring Boot)       │
       └─────────┬─────────┘   └─┬─────┬──────┘    └─┬──────────┬─────────────┘
                 │               │     │             │          │
                 │               │     │             │          ▼
                 │               │     │             │   ┌────────────────┐
                 │               │     │             │   │  Paystack API  │
                 │               │     │             │   │ (ZAR + Webhook)│
                 │               │     │             │   └────────────────┘
                 │               │     ▼             │
                 │               │  ┌──────┐         │   ┌────────────────┐
                 │               │  │Redis │         └──►│    RabbitMQ    │
                 │               │  │Cache │             │ (Order Events) │
                 │               │  └──────┘             └───────┬────────┘
                 │               │                               │
                 │               │◄──────────────────────────────┘
                 │               │      Idempotent Stock Deduction
                 ▼               ▼
       ┌──────────────────────────────────────────────────────────────────┐
       │               PostgreSQL 16 (Isolated Service Schemas)           │
       └──────────────────────────────────────────────────────────────────┘
```

## Features

- User registration and login with stateless JWT authentication
- Product browsing, search, category filtering, and product detail pages
- Shopping cart and checkout flow integrated with **Paystack** (`ZAR`)
- Payment-gated order confirmation via **HMAC-SHA512** webhook and callback verification
- Asynchronous, idempotent stock deduction over **RabbitMQ**
- Read-through product catalog caching with **Redis**
- Automated CI/CD testing (JUnit + Testcontainers) and deployment to **AWS EC2**

## Tech Stack

### Backend
- Java 17 & Spring Boot 3
- Spring Security & JWT
- Spring Data JPA / Hibernate & Flyway
- PostgreSQL 16
- Redis 7
- RabbitMQ
- Paystack REST API & Webhooks

### Frontend
- React & Vite
- JavaScript / TypeScript
- Tailwind CSS
- Nginx (Reverse Proxy & SPA Hosting)

### Infrastructure & DevOps
- Docker & Docker Compose
- GitHub Actions (CI/CD)
- AWS EC2 (Linux)

## Project Structure

```text
shopwise/
├── .github/workflows/
│   └── deploy.yml
├── backend/
│   ├── auth-service/
│   ├── product-service/
│   └── order-service/
├── frontend/
│   ├── src/
│   ├── Dockerfile
│   └── nginx.conf
├── infrastructure/
│   └── db/
│       └── init.sql
├── docker-compose.yml
├── docker-compose.prod.yml
├── .env.example
└── README.md
```

## Running ShopWise Locally

### Prerequisites

Make sure you have the following installed:

- [Git](https://git-scm.com/)
- [Docker](https://docs.docker.com/get-docker/)
- [Docker Compose](https://docs.docker.com/compose/)

### 1. Clone the Repository

```bash
git clone https://github.com/blastza/shopwise.git
cd shopwise
```

### 2. Configure Environment Variables

Create your local environment file:

```bash
cp .env.example .env
```

Generate a secure JWT secret:

```bash
openssl rand -hex 32
```

Open the `.env` file and replace the placeholder values with your database credentials, generated JWT secret, RabbitMQ credentials, and Paystack test secret key.

### 3. Build and Start the Application

Run the following command from the project root directory:

```bash
docker compose up --build -d
```

Docker Compose will build and start the following services:

| Service | URL / Port |
|---|---|
| Frontend | http://localhost:8080 |
| Auth Service | http://localhost:8081 |
| Product Service | http://localhost:8082 |
| Order Service | http://localhost:8083 |
| PostgreSQL | localhost:5433 |
| Redis | localhost:6380 |
| RabbitMQ Management | http://localhost:15672 |

### 4. Verify the Services

Check that all containers are running:

```bash
docker compose ps
```

### 5. View Application Logs

To view logs from all services:

```bash
docker compose logs -f
```

To view logs for a specific service:

```bash
docker compose logs -f order-service
```

### 6. Stop the Application

Stop and remove the running containers:

```bash
docker compose down
```

Docker volumes are retained, so persistent database and Redis data remain available when the application is started again.

### Accessing the Application
Once all services are running, open the frontend:
```bash
http://localhost:8080
```

## API Documentation

ShopWise uses Swagger UI (OpenAPI) to provide interactive API documentation for its backend microservices.

### Swagger UI

- **Auth Service:** http://localhost:8081/swagger-ui/index.html
- **Product Service:** http://localhost:8082/swagger-ui/index.html
- **Order Service:** http://localhost:8083/swagger-ui/index.html
