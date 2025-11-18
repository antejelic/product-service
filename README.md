# Products Service

A simple **RESTful service** for managing products, built with 
**Java 17, Spring Boot + Spring MVC, PostgreSQL**, and JPA/Hibernate. 
This service allows creation, retrieval, and listing of products, 
including dynamic calculation of `price_usd` via the HNB API.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Technology Stack](#technology-stack)
3. [Local Setup](#local-setup)

---

## Project Overview

The service provides:

- Create a product (`POST /products`)
- View a single product (`GET /products/{id}`)
- View all products (`GET /products`)

Each product has:

| Field | Type | Constraints |
|-------|------|------------|
| id | Long | Auto-generated primary key |
| code | String | Unique, exactly 10 characters |
| name | String | Required |
| price_eur | BigDecimal | ≥ 0 |
| price_usd | BigDecimal | ≥ 0, dynamically calculated using HNB API |
| is_available | Boolean | Default: true |

`price_usd` is **calculated at runtime** from `price_eur` using the **HNB API “srednji tečaj”**.

---

## Technology Stack / Prerequisites

- **Java 17+**
- **Spring Boot 3.x** + Spring MVC (`spring-boot-starter-web`)
- **Spring Data JPA + Hibernate**
- **PostgreSQL** (via Docker)
- **Maven** for dependency management
- **Git** for version control

---

## Local Setup

### 1. Clone Repository

```zsh
git clone <your-repo-url>
cd products-service
```
### 2. Docker: Start PostgreSQL

A `docker-compose.yml` is provided in the project root:
```zsh
docker-compose up -d
```
### 3. Sample data

- `src/main/resources/schema.sql` → creates tables
- `src/main/resources/data.sql` → inserts initial products

Spring Boot auto-runs these scripts on application startup.

### 3. Testing

- IntelliJ HTTP Request file: `src/main/resources/products.http`

### 4. Running the Application

- Using Maven:

```zsh
mvn spring-boot:run
```

Or using IntelliJ: open ProductsServiceApplication.java and click Run.

### 5. Swagger documentation

UI: http://localhost:8080/swagger-ui/index.html
OpenAPI JSON: http://localhost:8080/v3/api-docs

