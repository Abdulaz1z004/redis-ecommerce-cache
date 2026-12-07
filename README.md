
# Redis E-commerce Cache System

A Java Spring Boot e-commerce backend demonstrating Redis caching,
cache invalidation, TTL management, and database integration.

## Tech Stack

- Java 25
- Spring Boot 4.2
- Spring Data JPA
- Spring Data Redis
- Redis
- PostgreSQL
- Docker & Docker Compose
- Maven
- JUnit 5
- Mockito

## Architecture

Client → Spring Boot REST API → Product Service

The application uses:

- Redis for caching frequently requested product data.
- PostgreSQL as the persistent source of truth.
- Spring Cache Abstraction for cache management.
- Docker Compose for local infrastructure.

## Features

- Product CRUD REST API
- Product details caching with @Cacheable
- Cache invalidation with @CacheEvict
- Redis JSON serialization
- Configurable cache TTL
- Redis memory management
- PostgreSQL persistence
- Centralized exception handling
- Pagination
- Integration and unit testing

## Cache Key Example

```text
max::productDetails::1
```

## Getting Started

### Requirements

- JDK 25
- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/Abdulaz1z004/redis-ecommerce-cache.git
cd redis-ecommerce-cache
```

### 2. Configure environment variables

Copy the example environment file:

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Update the passwords in `.env`.

### 3. Start infrastructure

```bash
docker compose up -d
```

### 4. Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs on:

```text
http://localhost:8080
```

## Product API

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/products | Create product |
| GET | /api/products | List products |
| GET | /api/products/{id} | Get product |
| GET | /api/products/slug/{slug} | Get by slug |
| PUT | /api/products/{id} | Update product |
| DELETE | /api/products/{id} | Delete product |

## Testing

```powershell
.\mvnw.cmd clean test
```

## Redis Verification

```bash
redis-cli PING
```

Example Redis key:

```text
max::productDetails::1
```

## Learning Objectives

This project demonstrates practical knowledge of:

- Redis data structures
- Cache-Aside pattern
- Cache invalidation
- TTL and expiration
- Spring Cache Abstraction
- Cache performance testing
- Redis and PostgreSQL integration
