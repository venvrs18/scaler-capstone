# 🛒 Scaler Capstone Backend \[E-Commerce Microservices\]

**A cloud-native, modular Spring Boot microservices backend engineered for high availability, polyglot persistence, event-driven processing, and AWS deployment.**

[Architecture](#-architecture--project-structure) •
[Tech Stack](#-tech-stack) •
[Service Directory](#-microservices-directory) •
[Quick Start](#-setup--installation) •
[Kafka Event Flow & Testing](#-kafka-event-flow--end-to-end-testing) •
[Swagger UI](#-api-documentation-swagger-ui) •
[API Reference](#-api-endpoints-reference)

## 📖 Overview

This repository houses the backend platform for an enterprise **E-Commerce System**, refactored from a modular monolith into a **Maven Multi-Module Microservices Architecture** with polyglot persistence and asynchronous event-driven workflows. Each business domain runs as an isolated Spring Boot service with decoupled data models, centralized shared utilities (`common-lib`), stateless JWT security, Apache Kafka event choreography, and interactive OpenAPI 3 documentation.

## 🚀 Tech Stack

| Layer | Technology | Purpose | 
| ----- | ----- | ----- |
| **Language** | **Java 21** | Modern LTS runtime with Java Records for immutable DTOs and Kafka events | 
| **Framework** | **Spring Boot 4.1.2** | RESTful microservices, Spring Web, Data JPA, Data Elasticsearch, MongoDB, Redis & Kafka | 
| **Event Broker** | **Apache Kafka (`9092`)** | Asynchronous checkout-to-payment choreography (`cart.checkout`, `order.placed`, `payment.completed`) | 
| **Security** | **Spring Security 7 & JJWT** | Shared-secret HS256 stateless JWT authentication & BCrypt password hashing | 
| **Relational DB** | **MySQL 8.0 (`capstonedb`)** | Primary relational persistence (configured for **AWS RDS** in production) | 
| **Search Engine** | **Elasticsearch 9.2.0 (`9200`)** | Full-text product indexing and fast keyword search (`products` index) | 
| **NoSQL & Cache** | **MongoDB 7.0 (`27017`) & Redis (`6379`)** | Document persistence (`capstone_cart_db.carts`) & in-memory caching (`carts::<userId>`) for `cart-service` | 
| **Container Runtime** | **Docker & Docker Compose** | Local datastore and broker orchestration (`docker-compose.datastores.yml`) | 
| **API Docs** | **SpringDoc OpenAPI 3.2.0** | Interactive Swagger UI & OpenAPI v3 JSON specs per service | 
| **Build Tool** | **Maven Reactor** | Multi-module dependency management & independent JAR packaging | 
| **Target Cloud** | **AWS** | ELB, Kong API Gateway, ECS/EKS (compute), RDS (database), SES (notifications) | 

## 🏗 Architecture & Project Structure

```
capstone/                                  # Root Aggregator (capstone-parent)
├── docker-compose.datastores.yml          # Local Docker Compose for Elasticsearch, MongoDB, Redis & Kafka
├── pom.xml                                # Parent POM managing versions, plugins & child modules
├── common-lib/                            # Shared JAR (JwtService, OpenApiConfig, DTOs, KafkaEvents)
├── user-service/                          # [8081] Registration, JWT auth, password reset & user profiles
├── product-service/                       # [8082] Product catalog (MySQL) & keyword search (Elasticsearch)
├── cart-service/                          # [8083] Shopping cart (MongoDB + Redis) & Kafka checkout producer
├── order-service/                         # [8084] Order persistence, Kafka consumers/producers, history & tracking
└── payment-service/                       # [8085] Kafka payment processor, transaction logs & receipts

```

### 🧩 Microservices Directory

| Module | Port | Datastore(s) / Broker | Base Path | Core Responsibilities | 
| ----- | ----- | ----- | ----- | ----- |
| **`common-lib`** | — | — | — | Shared `JwtService` (`config`), `OpenApiConfig`, DTOs, and `KafkaEvents` records | 
| **`user-service`** | `8081` | MySQL | `/api/v1/auth`  `/api/v1/users` | User registration, BCrypt hashing, JWT issuance, profile CRUD, password reset | 
| **`product-service`** | `8082` | MySQL + Elasticsearch (`9200`) | `/api/v1/products` | Product CRUD/listings, category filtering, detailed specs, Elasticsearch search | 
| **`cart-service`** | `8083` | MongoDB (`27017`) + Redis (`6379`) + Kafka | `/api/v1/cart` | Document-based cart items, Redis cache-aside, checkout event publisher | 
| **`order-service`** | `8084` | MySQL + Kafka | `/api/v1/orders` | Consumes `cart.checkout` (`PENDING`), emits `order.placed`, confirms on `payment.completed` | 
| **`payment-service`** | `8085` | MySQL + Kafka | `/api/v1/payments` | Consumes `order.placed`, persists payment receipt, emits `payment.completed` | 

## ✨ Key Capabilities

* **Stateless JWT Security:** Token generation and validation powered by Spring Security 7, `JwtService` (`common-lib`), and `JwtAuthFilter` using a shared `app.jwt.secret`.

* **Account Lifecycle:** Duplicate-checked user registration with `BCryptPasswordEncoder` and credential authentication via `AuthenticationManager`.

* **Profile Management:** Authenticated retrieval and updates of user profile details (`Authorization: Bearer <token>`).

* **Secure Password Reset:** Time-bound reset token generation and BCrypt password update workflow.


* **Dual Persistence & Search Sync:** Persists canonical product and category records in MySQL while indexing and updating documents in Elasticsearch (`products` index).

* **Catalog & Categories:** Create products, browse full product inventory, or filter dynamically by `categoryId`.

* **Rich Product Views:** Exposes pricing, descriptions, specifications, and image URLs.

* **Elasticsearch Keyword Search:** Case-insensitive search across product names and descriptions via `ProductSearchRepository`.


* **Polyglot Persistence (MongoDB + Redis):** Stores flexible cart documents in MongoDB (`capstone_cart_db` -> `carts` collection) and accelerates reads via Spring Cache + Redis (`carts::<userId>` with 10-minute TTL).

* **Smart Quantity Merging:** Automatically increments item quantities when adding duplicate products and evicts stale cache entries on writes.

* **Event-Driven Checkout:** Validates active cart items, calculates totals, clears the cart, evicts the Redis cache key, generates an `ORD-*` reference, and publishes `CartCheckoutEvent` to Kafka (`cart.checkout`).


* **Asynchronous Order Creation:** `CartCheckoutConsumer` listens on `cart.checkout`, persists the order (`PENDING`) and line-item snapshots in MySQL, and publishes `OrderPlacedEvent` to `order.placed`.

* **Payment Confirmation Loop:** `PaymentCompletedConsumer` listens on `payment.completed` and transitions matching orders from `PENDING` to `CONFIRMED`.

* **JWT-Protected Queries & Error Handling:** `JwtAuthFilter` validates incoming Bearer tokens and `GlobalExceptionHandler` maps missing orders cleanly to `404 Not Found`.

* **Order History & Live Tracking:** Chronological order lookup (`orderDate` descending) and real-time lifecycle status tracking (`PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`).


* **Event-Driven Payment Execution:** `OrderPlacedConsumer` listens on `order.placed`, records the payment transaction in MySQL, and publishes `PaymentCompletedEvent` to `payment.completed`.

* **Digital Receipts:** Generates unique `TXN-*` transaction IDs with timestamps and payment status logs (`SUCCESS`, `FAILED`, `PENDING`), plus supports direct REST execution via `/api/v1/payments/process`.

## ⚙️ Setup & Installation

### 1. Prerequisites

* **Java Development Kit (JDK) 21+**

* **Docker Desktop** (with Linux containers / WSL 2 engine running)

* **MySQL Server 8.0+**

* **Apache Kafka (`localhost:9092`)** (running locally or via Docker Compose)

* **Maven 3.9+** (or use the included `./mvnw` / `.\mvnw.cmd` wrapper)

### 2. Start Docker Datastores (Elasticsearch, MongoDB & Redis)

1. Launch **Docker Desktop** and confirm the engine is running (`docker info`).

2. Start the datastore containers defined in `docker-compose.datastores.yml` from the root directory (`C:\Users\Rummie\Desktop\Scaler\capstone\capstone`):

```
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

> **Note:** Elasticsearch takes \~15–25 seconds after container startup before port `9200` accepts HTTP connections.

### 3. Database & Service Configuration

Create the local MySQL database and seed a test category/product if testing order item foreign keys directly:

```
CREATE DATABASE IF NOT EXISTS capstonedb;
USE capstonedb;

INSERT IGNORE INTO categories (id, name, description)
VALUES (1, 'General', 'Default category for testing');

INSERT IGNORE INTO products (id, name, description, price, stock_quantity, category_id)
VALUES (1, 'Product #1', 'Sample product', 10.00, 100, 1);

```

Ensure `app.jwt.secret` is identical across `user-service`, `order-service`, and `payment-service` (any service loading `JwtService` from `common-lib`):

* **User Service (`user-service`: `8081` — MySQL + JWT):**

```
server.port=8081
spring.application.name=user-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update

app.jwt.secret=capstone-shared-jwt-secret-key-2026-scaler-microservices

```

* **Product Service (`product-service`: `8082` — MySQL + Elasticsearch):**

```
server.port=8082
spring.application.name=product-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update

spring.elasticsearch.uris=http://localhost:9200

```

* **Cart Service (`cart-service`: `8083` — MongoDB + Redis + Kafka):**

```
server.port=8083
spring.application.name=cart-service

spring.mongodb.uri=mongodb://localhost:27017/capstone_cart_db
spring.mongodb.database=capstone_cart_db

spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.cache.type=redis
spring.cache.redis.time-to-live=600000

spring.kafka.bootstrap-servers=localhost:9092
app.kafka.topics.cart-checkout=cart.checkout

```

* **Order Service (`order-service`: `8084` — MySQL + Kafka + JWT):**

```
server.port=8084
spring.application.name=order-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update

app.jwt.secret=capstone-shared-jwt-secret-key-2026-scaler-microservices

spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=order-service-group
spring.kafka.consumer.auto-offset-reset=earliest
app.kafka.topics.cart-checkout=cart.checkout
app.kafka.topics.order-placed=order.placed
app.kafka.topics.payment-completed=payment.completed

```

* **Payment Service (`payment-service`: `8085` — MySQL + Kafka + JWT):**

```
server.port=8085
spring.application.name=payment-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update

app.jwt.secret=capstone-shared-jwt-secret-key-2026-scaler-microservices

spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=payment-service-group
spring.kafka.consumer.auto-offset-reset=earliest
app.kafka.topics.order-placed=order.placed
app.kafka.topics.payment-completed=payment.completed

```

### 4. Build All Modules

From the root directory (`capstone/`), install `common-lib` and compile all five microservices in reactor order:

```
# Install common-lib first so shared JwtService and KafkaEvents are updated in local .m2
.\mvnw.cmd -pl common-lib clean install -U

# Build all modules
.\mvnw.cmd clean install -U

```

### 5. Run Microservices Locally

Start each service in its own terminal window (after Docker datastores, MySQL, and Kafka are up):

```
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

## 🔄 Kafka Event Flow & End-to-End Testing

### Asynchronous Checkout-to-Confirmation Choreography

```
[cart-service :8083]
   │  POST /api/v1/cart/checkout
   ▼  publishes CartCheckoutEvent ──► Topic: cart.checkout
[order-service :8084] (CartCheckoutConsumer)
   │  persists Order (status = PENDING)
   ▼  publishes OrderPlacedEvent ───► Topic: order.placed
[payment-service :8085] (OrderPlacedConsumer)
   │  persists Payment (status = SUCCESS, TXN-*)
   ▼  publishes PaymentCompletedEvent ► Topic: payment.completed
[order-service :8084] (PaymentCompletedConsumer)
   │  updates Order (status = CONFIRMED)
   ▼  GET /api/v1/orders/{orderReference}/track ──► "status": "CONFIRMED"

```

### PowerShell End-to-End Verification Script

Run the following commands in PowerShell to verify JWT authentication, cart checkout, Kafka event processing, and order confirmation:

```
# 1. Authenticate with user-service (8081) to obtain a JWT
$token = Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/v1/auth/login" `
  -ContentType "application/json" `
  -Body '{
    "email": "user.test@example.com",
    "password": "securePassword123"
  }'

$authHeaders = @{
  Authorization = "Bearer $token"
  UserId        = "1"
}

# 2. Add an item to cart on cart-service (8083)
Invoke-RestMethod -Method Post -Uri "http://localhost:8083/api/v1/cart/add" `
  -Headers @{ UserId = "1" } `
  -ContentType "application/json" `
  -Body '{"productId": 1, "quantity": 2}'

# 3. Initiate checkout -> publishes CartCheckoutEvent to cart.checkout
$checkout = Invoke-RestMethod -Method Post -Uri "http://localhost:8083/api/v1/cart/checkout" `
  -Headers @{ UserId = "1" } `
  -ContentType "application/json" `
  -Body '{"deliveryAddress": "123 Main St", "paymentMethod": "CREDIT_CARD"}'
$checkout

# 4. Wait for the Kafka chain (PENDING -> Payment SUCCESS -> CONFIRMED)
Start-Sleep -Seconds 5

# 5. Track order status on order-service (8084) using Bearer JWT
Invoke-RestMethod -Method Get `
  -Uri "http://localhost:8084/api/v1/orders/$($checkout.orderReference)/track" `
  -Headers $authHeaders | ConvertTo-Json -Depth 5

# 6. View user order history on order-service (8084)
Invoke-RestMethod -Method Get `
  -Uri "http://localhost:8084/api/v1/orders/history" `
  -Headers $authHeaders | ConvertTo-Json -Depth 5

```

### Expected Output

* **Checkout Response:** `status: "SUCCESS"`, `orderReference: "ORD-XXXXXXXX"`

* **Order Tracking (`/track`):** `status: "CONFIRMED"` with `estimatedDeliveryDate`

* **Order History (`/history`):** Lists the `CONFIRMED` order along with line-item snapshots (`productId`, `productName`, `quantity`, `price`)

## 📚 API Documentation (Swagger UI)

Every microservice auto-generates an interactive Swagger console and OpenAPI v3 JSON schema:

| Service | Port | Interactive Swagger UI | OpenAPI JSON Spec | 
| ----- | ----- | ----- | ----- |
| **User Service** | `8081` | <http://localhost:8081/swagger-ui/index.html> | `http://localhost:8081/v3/api-docs` | 
| **Product Service** | `8082` | <http://localhost:8082/swagger-ui/index.html> | `http://localhost:8082/v3/api-docs` | 
| **Cart Service** | `8083` | <http://localhost:8083/swagger-ui/index.html> | `http://localhost:8083/v3/api-docs` | 
| **Order Service** | `8084` | <http://localhost:8084/swagger-ui/index.html> | `http://localhost:8084/v3/api-docs` | 
| **Payment Service** | `8085` | <http://localhost:8085/swagger-ui/index.html> | `http://localhost:8085/v3/api-docs` | 

## 📖 API Endpoints Reference

### 🔐 User & Authentication (`http://localhost:8081/api/v1`)

> Protected `/users/**` endpoints require `Authorization: Bearer <jwt_token>`.

| Method | Endpoint | Auth | Description | 
| ----- | ----- | ----- | ----- |
| `POST` | `/auth/register` | Public | Register a new user account | 
| `POST` | `/auth/login` | Public | Authenticate credentials and receive a JWT | 
| `POST` | `/auth/forgot-password` | Public | Generate a time-limited password reset token | 
| `POST` | `/auth/reset-password` | Public | Reset password using a valid reset token | 
| `GET` | `/users/{userId}/profile` | Bearer JWT | Fetch user profile details | 
| `PUT` | `/users/{userId}/profile` | Bearer JWT | Update user profile name details | 

### 🛍 Product Catalog (`http://localhost:8082/api/v1`)

| Method | Endpoint | Description | 
| ----- | ----- | ----- |
| `POST` | `/products` | Create a new product (persists to MySQL and indexes into Elasticsearch) | 
| `GET` | `/products` | Retrieve all available products | 
| `GET` | `/products/{id}` | Get full product details by ID | 
| `GET` | `/products/category/{categoryId}` | Filter products by category ID | 
| `GET` | `/products/search?keyword={keyword}` | Search products via Elasticsearch `products` index | 
| `PUT` | `/products/{id}` | Update product details (syncs MySQL and Elasticsearch) | 

### 🛒 Cart & Checkout (`http://localhost:8083/api/v1`)

> Requires `UserId` request header during direct service testing.

| Method | Endpoint | Description | 
| ----- | ----- | ----- |
| `POST` | `/cart/add` | Add a product to MongoDB (`capstone_cart_db.carts`) and evict/refresh Redis cache | 
| `GET` | `/cart` | View current cart items, unit prices, and grand total (cached in Redis `carts::<userId>`) | 
| `POST` | `/cart/checkout` | Place order, clear cart, evict cache, and publish `CartCheckoutEvent` to Kafka | 

### 📦 Order Management (`http://localhost:8084/api/v1`)

> Protected `/orders/**` endpoints validate `Authorization: Bearer <jwt_token>` via `JwtAuthFilter`.

| Method | Endpoint | Auth | Description | 
| ----- | ----- | ----- | ----- |
| `GET` | `/orders/history` | Bearer JWT + `UserId` | Retrieve chronological order history (`PENDING` / `CONFIRMED`) | 
| `GET` | `/orders/{orderReference}/track` | Bearer JWT | Track order status and estimated delivery date (`404` if not found) | 

### 💳 Payment (`http://localhost:8085/api/v1`)

| Method | Endpoint | Description | 
| ----- | ----- | ----- |
| `POST` | `/payments/process` | Process payment for an order reference, publish `PaymentCompletedEvent`, and return a receipt | 

## 🗺️ Architecture Evolution Roadmap

* \[x\] **Phase 1 — Multi-Module Microservices Split:** Extracted `common-lib` and 5 domain services (`user`, `product`, `cart`, `order`, `payment`) with decoupled schemas.

* \[x\] **Phase 2 — Polyglot Persistence:** Migrated `cart-service` to **MongoDB (`capstone_cart_db.carts`) + Redis (`carts::<userId>`)** and indexed `product-service` into **Elasticsearch 9.2.0**.

* \[x\] **Phase 3A — Core Kafka Choreography (`cart` → `order` → `payment`):** Wired `cart.checkout`, `order.placed`, and `payment.completed` topics for end-to-end `PENDING` → `CONFIRMED` order processing.

* \[ \] **Phase 3B — JWT Filter Rollout & Notifications:** Extend `JwtAuthFilter` to `cart-service` and `payment-service`, wire `UserRegisteredEvent`, and add `notification-service` (AWS SES).

* \[ \] **Phase 4 — Edge API Gateway:** Deploy **Kong API Gateway** on port `8080` for centralized routing, rate limiting, and JWT validation.

* \[ \] **Phase 5 — Containerization & AWS Deployment:** Package services with Docker Compose and deploy behind **AWS ELB** on **ECS/EC2** with **AWS RDS**.