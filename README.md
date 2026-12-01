<div align="center">

# 🛒 Scaler Capstone Backend [E-Commerce Microservices]

**A cloud-native, modular Spring Boot microservices backend engineered for high availability, polyglot persistence, and AWS deployment.**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-7-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Elasticsearch](https://img.shields.io/badge/Elasticsearch-9.2.0-005571?style=for-the-badge&logo=elasticsearch&logoColor=white)](https://www.elastic.co/)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-47A248?style=for-the-badge&logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![Redis](https://img.shields.io/badge/Redis-Latest-DC382D?style=for-the-badge&logo=redis&logoColor=white)](https://redis.io/)
[![OpenAPI](https://img.shields.io/badge/OpenAPI-3.2.0-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](https://springdoc.org/)
[![Maven](https://img.shields.io/badge/Maven-Multi--Module-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![AWS Ready](https://img.shields.io/badge/AWS-Cloud%20Ready-232F3E?style=for-the-badge&logo=amazonaws&logoColor=white)](https://aws.amazon.com/)

[Architecture](#-architecture--project-structure) •
[Tech Stack](#-tech-stack) •
[Service Directory](#-microservices-directory) •
[Quick Start](#-setup--installation) •
[Swagger UI](#-api-documentation-swagger-ui) •
[API Reference](#-api-endpoints-reference)

</div>

---

## 📖 Overview

This repository houses the backend platform for an enterprise **E-Commerce System**, refactored from a modular monolith into a **Maven Multi-Module Microservices Architecture** with polyglot persistence. Each business domain runs as an isolated Spring Boot service with decoupled data models, centralized shared utilities (`common-lib`), stateless JWT security, and interactive OpenAPI 3 documentation.

---

## 🚀 Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | **Java 21** | Modern LTS runtime with Java Records for immutable DTOs |
| **Framework** | **Spring Boot 4.1.2** | RESTful microservices, Spring Web, Data JPA, Data Elasticsearch, MongoDB & Redis |
| **Security** | **Spring Security 7 & JJWT** | Stateless JWT authentication & BCrypt password hashing |
| **Relational DB** | **MySQL 8.0** | Primary relational persistence (configured for **AWS RDS** in production) |
| **Search Engine** | **Elasticsearch 9.2.0 (`9200`)** | Full-text product indexing and fast keyword search (`products` index) |
| **NoSQL & Cache** | **MongoDB 7.0 (`27017`) & Redis (`6379`)** | Document persistence (`capstone_cart_db.carts`) & in-memory caching (`carts::<userId>`) for `cart-service` |
| **Container Runtime** | **Docker & Docker Compose** | Local datastore orchestration via `docker-compose.datastores.yml` |
| **API Docs** | **SpringDoc OpenAPI 3.2.0** | Interactive Swagger UI & OpenAPI v3 JSON specs per service |
| **Build Tool** | **Maven Reactor** | Multi-module dependency management & independent JAR packaging |
| **Target Cloud** | **AWS** | ELB, Kong API Gateway, ECS/EKS (compute), RDS (database), SES (notifications) |

---

## 🏗 Architecture & Project Structure

```text
capstone/                                  # Root Aggregator (capstone-parent)
├── docker-compose.datastores.yml          # Local Docker Compose for Elasticsearch, MongoDB & Redis
├── pom.xml                                # Parent POM managing versions, plugins & child modules
├── common-lib/                            # Shared non-runnable JAR (JwtService, OpenApiConfig, DTOs)
├── user-service/                          # [8081] Registration, JWT auth, password reset & user profiles
├── product-service/                       # [8082] Product catalog (MySQL) & keyword search (Elasticsearch)
├── cart-service/                          # [8083] Shopping cart (MongoDB + Redis) & checkout workflow
├── order-service/                         # [8084] Order confirmation snapshots, history & delivery tracking
└── payment-service/                       # [8085] Payment transaction processing & receipt generation
```

### 🧩 Microservices Directory

| Module | Port | Datastore(s) | Base Path | Core Responsibilities |
| :--- | :---: | :---: | :--- | :--- |
| **`common-lib`** | — | — | — | Shared `JwtService`, `OpenApiConfig`, and cross-service DTO records |
| **`user-service`** | `8081` | MySQL | `/api/v1/auth`<br>`/api/v1/users` | User registration, BCrypt hashing, JWT issuance, profile CRUD, password reset |
| **`product-service`** | `8082` | MySQL + Elasticsearch (`9200`) | `/api/v1/products` | Product CRUD/listings, category filtering, detailed specs, Elasticsearch search |
| **`cart-service`** | `8083` | MongoDB (`27017`) + Redis (`6379`) | `/api/v1/cart` | Document-based cart items (`capstone_cart_db.carts`), Redis cache-aside, checkout |
| **`order-service`** | `8084` | MySQL | `/api/v1/orders` | Immutable order line-item snapshots, chronological history, status tracking |
| **`payment-service`** | `8085` | MySQL | `/api/v1/payments` | Multi-method payment processing & unique transaction receipt generation |

---

## ✨ Key Capabilities

<details open>
<summary><b>1. User & Authentication Service (<code>user-service</code> • Port 8081)</b></summary>

* **Stateless JWT Security:** Token generation and validation powered by Spring Security 7, `JwtService` (`common-lib`), and `JwtAuthFilter`.
* **Account Lifecycle:** Duplicate-checked user registration with `BCryptPasswordEncoder` and credential authentication via `AuthenticationManager`.
* **Profile Management:** Authenticated retrieval and updates of user profile details (`Authorization: Bearer <token>`).
* **Secure Password Reset:** Time-bound reset token generation and BCrypt password update workflow.
</details>

<details open>
<summary><b>2. Product Catalog & Search Service (<code>product-service</code> • Port 8082)</b></summary>

* **Dual Persistence & Search Sync:** Persists canonical product and category records in MySQL while indexing and updating documents in Elasticsearch (`products` index).
* **Catalog & Categories:** Create products, browse full product inventory, or filter dynamically by `categoryId`.
* **Rich Product Views:** Exposes pricing, descriptions, specifications, and image URLs.
* **Elasticsearch Keyword Search:** Case-insensitive search across product names and descriptions via `ProductSearchRepository`.
</details>

<details open>
<summary><b>3. Cart & Checkout Service (<code>cart-service</code> • Port 8083)</b></summary>

* **Polyglot Persistence (MongoDB + Redis):** Stores flexible cart documents in MongoDB (`capstone_cart_db` -> `carts` collection) and accelerates reads via Spring Cache + Redis (`carts::<userId>` with 10-minute TTL).
* **Smart Quantity Merging:** Automatically increments item quantities when adding duplicate products and evicts stale cache entries on writes.
* **Checkout Workflow:** Validates active cart items, calculates totals, clears the cart, evicts the Redis cache key, and issues an `ORD-*` reference.
</details>

<details open>
<summary><b>4. Order Management Service (<code>order-service</code> • Port 8084)</b></summary>

* **Order Snapshots:** Persists historical item quantities, unit prices, and delivery addresses independently.
* **Order History:** Chronological order lookup (`orderDate` descending) per user.
* **Live Delivery Tracking:** Tracks order lifecycle states (`PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`) and estimated arrival dates.
</details>

<details open>
<summary><b>5. Payment Service (<code>payment-service</code> • Port 8085)</b></summary>

* **Decoupled Payment Execution:** Processes payments by `orderReference` across supported payment methods (`CREDIT_CARD`, `ONLINE_BANKING`, etc.).
* **Digital Receipts:** Generates unique `TXN-*` transaction IDs with timestamps and payment status logs.
</details>

---

## ⚙️ Setup & Installation

### 1. Prerequisites
* **Java Development Kit (JDK) 21+**
* **Docker Desktop** (with Linux containers / WSL 2 engine running)
* **MySQL Server 8.0+**
* **Maven 3.9+** (or use the included `./mvnw` / `.\mvnw.cmd` wrapper)

### 2. Start Docker Datastores (Elasticsearch, MongoDB & Redis)
1. Launch **Docker Desktop** and confirm the engine is running (`docker info`).
2. Start the datastore containers defined in `docker-compose.datastores.yml` from the root directory (`C:\Users\Rummie\Desktop\Scaler\capstone\capstone`):

```powershell
# Start Elasticsearch (9200), MongoDB (27017), and Redis (6379)
docker compose -f docker-compose.datastores.yml up -d

# Check container health status
docker compose -f docker-compose.datastores.yml ps

# Verify Elasticsearch is reachable
Invoke-RestMethod -Uri "http://localhost:9200"
Invoke-RestMethod -Uri "http://localhost:9200/_cat/indices?v"

# Verify MongoDB (capstone_cart_db) inside the container
docker exec -it capstone-mongodb mongosh "mongodb://localhost:27017/capstone_cart_db" --eval "db.runCommand({ ping: 1 })"

# Verify Redis inside the container
docker exec -it capstone-redis redis-cli ping
```

> **Note:** Elasticsearch takes ~15–25 seconds after container startup before port `9200` accepts HTTP connections.

### 3. Database & Service Configuration
Create the local MySQL database:
```sql
CREATE DATABASE capstonedb;
```

Configure `src/main/resources/application.properties` per service module:

* **MySQL-backed services (`user-service`: `8081`, `order-service`: `8084`, `payment-service`: `8085`):**
```properties
server.port=8081
spring.application.name=user-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update
```

* **Product Service (`product-service`: `8082` — MySQL + Elasticsearch):**
```properties
server.port=8082
spring.application.name=product-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update

spring.elasticsearch.uris=http://localhost:9200
```

* **Cart Service (`cart-service`: `8083` — MongoDB + Redis on Spring Boot 4.x):**
```properties
server.port=8083
spring.application.name=cart-service

# MongoDB Configuration (Spring Boot 4.x prefix)
spring.mongodb.uri=mongodb://localhost:27017/capstone_cart_db
spring.mongodb.database=capstone_cart_db

# Redis Configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.cache.type=redis
spring.cache.redis.time-to-live=600000
```

### 4. Build All Modules
From the root directory (`capstone/`), compile `common-lib` and all five microservices in reactor order:

```bash
# Linux / macOS / Git Bash
./mvnw clean install -U

# Windows PowerShell / CMD
.\mvnw.cmd clean install -U
```

### 5. Run Microservices Locally
Start each service in its own terminal window (after Docker datastores and MySQL are up):

```powershell
# Terminal 1: User Service (Port 8081)
.\mvnw.cmd -pl user-service spring-boot:run

# Terminal 2: Product Service (Port 8082)
.\mvnw.cmd -pl product-service spring-boot:run

# Terminal 3: Cart Service (Port 8083)
.\mvnw.cmd -pl cart-service spring-boot:run

# Terminal 4: Order Service (Port 8084)
.\mvnw.cmd -pl order-service spring-boot:run

# Terminal 5: Payment Service (Port 8085)
.\mvnw.cmd -pl payment-service spring-boot:run
```

---

## 📚 API Documentation (Swagger UI)

Every microservice auto-generates an interactive Swagger console and OpenAPI v3 JSON schema:

| Service | Port | Interactive Swagger UI | OpenAPI JSON Spec |
| :--- | :---: | :--- | :--- |
| **User Service** | `8081` | [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html) | `http://localhost:8081/v3/api-docs` |
| **Product Service** | `8082` | [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html) | `http://localhost:8082/v3/api-docs` |
| **Cart Service** | `8083` | [http://localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html) | `http://localhost:8083/v3/api-docs` |
| **Order Service** | `8084` | [http://localhost:8084/swagger-ui/index.html](http://localhost:8084/swagger-ui/index.html) | `http://localhost:8084/v3/api-docs` |
| **Payment Service** | `8085` | [http://localhost:8085/swagger-ui/index.html](http://localhost:8085/swagger-ui/index.html) | `http://localhost:8085/v3/api-docs` |

---

## 📖 API Endpoints Reference

### 🔐 User & Authentication (`http://localhost:8081/api/v1`)
> Protected `/users/**` endpoints require `Authorization: Bearer <jwt_token>`.

| Method | Endpoint | Auth | Description |
| :---: | :--- | :---: | :--- |
| `POST` | `/auth/register` | Public | Register a new user account |
| `POST` | `/auth/login` | Public | Authenticate credentials and receive a JWT |
| `POST` | `/auth/forgot-password` | Public | Generate a time-limited password reset token |
| `POST` | `/auth/reset-password` | Public | Reset password using a valid reset token |
| `GET` | `/users/{userId}/profile` | Bearer JWT | Fetch user profile details |
| `PUT` | `/users/{userId}/profile` | Bearer JWT | Update user profile name details |

### 🛍 Product Catalog (`http://localhost:8082/api/v1`)

| Method | Endpoint | Description |
| :---: | :--- | :--- |
| `POST` | `/products` | Create a new product (persists to MySQL and indexes into Elasticsearch) |
| `GET` | `/products` | Retrieve all available products |
| `GET` | `/products/{id}` | Get full product details by ID |
| `GET` | `/products/category/{categoryId}` | Filter products by category ID |
| `GET` | `/products/search?keyword={keyword}` | Search products via Elasticsearch `products` index |
| `PUT` | `/products/{id}` | Update product details (syncs MySQL and Elasticsearch) |

### 🛒 Cart & Checkout (`http://localhost:8083/api/v1`)
> Requires `UserId` request header during direct service testing.

| Method | Endpoint | Description |
| :---: | :--- | :--- |
| `POST` | `/cart/add` | Add a product to MongoDB (`capstone_cart_db.carts`) and evict/refresh Redis cache |
| `GET` | `/cart` | View current cart items, unit prices, and grand total (cached in Redis `carts::<userId>`) |
| `POST` | `/cart/checkout` | Place order with delivery address & payment method, clear cart, and evict cache |

### 📦 Order Management (`http://localhost:8084/api/v1`)

| Method | Endpoint | Description |
| :---: | :--- | :--- |
| `GET` | `/orders/history` | Retrieve chronological order history (`UserId` header) |
| `GET` | `/orders/{orderReference}/track` | Track order status and estimated delivery date |

### 💳 Payment (`http://localhost:8085/api/v1`)

| Method | Endpoint | Description |
| :---: | :--- | :--- |
| `POST` | `/payments/process` | Process payment for an order reference and return a receipt |

---

## 🗺️ Architecture Evolution Roadmap

- [x] **Phase 1 — Multi-Module Microservices Split:** Extracted `common-lib` and 5 domain services (`user`, `product`, `cart`, `order`, `payment`) with decoupled schemas.
- [x] **Phase 2 — Polyglot Persistence:** Migrated `cart-service` to **MongoDB (`capstone_cart_db.carts`) + Redis (`carts::<userId>`)** and indexed `product-service` into **Elasticsearch 9.2.0**.
- [ ] **Phase 3 — Event-Driven Messaging:** Wire **Apache Kafka** topics (`UserRegisteredEvent`, `OrderPlacedEvent`, `PaymentCompletedEvent`) and add `notification-service` (AWS SES).
- [ ] **Phase 4 — Edge API Gateway:** Deploy **Kong API Gateway** on port `8080` for centralized routing, rate limiting, and JWT validation.
- [ ] **Phase 5 — Containerization & AWS Deployment:** Package services with Docker Compose and deploy behind **AWS ELB** on **ECS/EC2** with **AWS RDS**.