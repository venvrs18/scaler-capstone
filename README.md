<div align="center">

# 🛒 Scaler Capstone Backend [E-Commerce Microservices]

**A cloud-native, modular Spring Boot microservices backend engineered for high availability and AWS deployment.**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-7-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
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

This repository houses the backend platform for an enterprise **E-Commerce System**, refactored from a modular monolith into a **Maven Multi-Module Microservices Architecture**. Each business domain runs as an isolated Spring Boot service with decoupled data models, centralized shared utilities (`common-lib`), stateless JWT security, and interactive OpenAPI 3 documentation.

---

## 🚀 Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | **Java 21** | Modern LTS runtime with Java Records for immutable DTOs |
| **Framework** | **Spring Boot 4.1.2** | RESTful microservices, Spring Web & Spring Data JPA |
| **Security** | **Spring Security 7 & JJWT 0.11.5** | Stateless authentication & BCrypt password hashing |
| **Database** | **MySQL** | Relational persistence (configured for **AWS RDS** in production) |
| **API Docs** | **SpringDoc OpenAPI 3.2.0** | Interactive Swagger UI & OpenAPI v3 JSON specs per service |
| **Build Tool** | **Maven Reactor** | Multi-module dependency management & independent JAR packaging |
| **Target Cloud** | **AWS** | ELB, EC2/ECS (compute), RDS (database), SES (notifications) |

---

## 🏗 Architecture & Project Structure

```text
capstone/                                  # Root Aggregator (capstone-parent)
├── pom.xml                                # Parent POM managing versions, plugins & child modules
├── common-lib/                            # Shared non-runnable JAR (JwtService, OpenApiConfig, DTOs)
├── user-service/                          # [8081] Registration, JWT auth, password reset & user profiles
├── product-service/                       # [8082] Product catalog, category browsing & keyword search
├── cart-service/                          # [8083] Shopping cart management & checkout workflow
├── order-service/                         # [8084] Order confirmation snapshots, history & delivery tracking
└── payment-service/                       # [8085] Payment transaction processing & receipt generation
```

### 🧩 Microservices Directory

| Module | Port | Base Path | Core Responsibilities |
| :--- | :---: | :--- | :--- |
| **`common-lib`** | — | — | Shared `JwtService`, `OpenApiConfig`, and cross-service DTO records |
| **`user-service`** | `8081` | `/api/v1/auth`<br>`/api/v1/users` | User registration, BCrypt hashing, JWT issuance, profile CRUD, password reset |
| **`product-service`** | `8082` | `/api/v1/products` | Product listings, category filtering, detailed specs, keyword search |
| **`cart-service`** | `8083` | `/api/v1/cart` | Add/update cart items via decoupled product snapshots, totals, checkout |
| **`order-service`** | `8084` | `/api/v1/orders` | Immutable order line-item snapshots, chronological history, status tracking |
| **`payment-service`** | `8085` | `/api/v1/payments` | Multi-method payment processing & unique transaction receipt generation |

---

## ✨ Key Capabilities

<details open>
<summary><b>1. User & Authentication Service (<code>user-service</code> • Port 8081)</b></summary>

* **Stateless JWT Security:** Token generation and validation powered by Spring Security 7 and `JwtAuthFilter`.
* **Account Lifecycle:** Duplicate-checked user registration with `BCryptPasswordEncoder`.
* **Profile Management:** Authenticated retrieval and updates of user profile details.
* **Secure Password Reset:** Time-bound reset token generation and password update workflow.
</details>

<details open>
<summary><b>2. Product Catalog Service (<code>product-service</code> • Port 8082)</b></summary>

* **Catalog & Categories:** Browse full product inventory or filter dynamically by `categoryId`.
* **Rich Product Views:** Exposes pricing, descriptions, specifications, and image URLs.
* **Keyword Search:** Case-insensitive search across product titles and descriptions.
</details>

<details open>
<summary><b>3. Cart & Checkout Service (<code>cart-service</code> • Port 8083)</b></summary>

* **Decoupled Cart Storage:** Stores product snapshots (`productId`, `productName`, unit price) to eliminate cross-service JPA coupling.
* **Smart Quantity Merging:** Automatically increments item quantities when adding duplicate products.
* **Checkout Workflow:** Validates active cart items, calculates totals, clears the cart, and issues an `ORD-*` reference.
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
* **MySQL Server 8.0+**
* **Maven 3.9+** (or use the included `./mvnw` / `./mvnw.cmd` wrapper)

### 2. Database & Service Configuration
Create the local MySQL database:
```sql
CREATE DATABASE capstonedb;
```

Verify `src/main/resources/application.properties` in each service module (`user-service`, `product-service`, `cart-service`, `order-service`, `payment-service`) uses its dedicated port (`8081`–`8085`):

```properties
server.port=8081
spring.application.name=user-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update
```

> **Note:** Update `server.port` and `spring.application.name` per module: `8081` (`user-service`), `8082` (`product-service`), `8083` (`cart-service`), `8084` (`order-service`), and `8085` (`payment-service`).

### 3. Build All Modules
From the root directory (`capstone/`), compile `common-lib` and all five microservices in reactor order:

```bash
# Linux / macOS / Git Bash
./mvnw clean install -U

# Windows PowerShell / CMD
./mvnw.cmd clean install -U
```

### 4. Run Microservices Locally
Start each service in its own terminal window:

```bash
./mvnw -pl user-service spring-boot:run
./mvnw -pl product-service spring-boot:run
./mvnw -pl cart-service spring-boot:run
./mvnw -pl order-service spring-boot:run
./mvnw -pl payment-service spring-boot:run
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
| `GET` | `/products` | Retrieve all available products |
| `GET` | `/products/{id}` | Get full product details by ID |
| `GET` | `/products/category/{categoryId}` | Filter products by category ID |
| `GET` | `/products/search?keyword={keyword}` | Search products by name or description keyword |

### 🛒 Cart & Checkout (`http://localhost:8083/api/v1`)
> Requires `UserId` request header during direct service testing.

| Method | Endpoint | Description |
| :---: | :--- | :--- |
| `POST` | `/cart/add` | Add a product to the cart or increment quantity |
| `GET` | `/cart` | View current cart items, unit prices, and grand total |
| `POST` | `/cart/checkout` | Place order with delivery address & payment method |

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
- [ ] **Phase 2 — Polyglot Persistence:** Migrate `cart-service` to **MongoDB + Redis** and index `product-service` into **Elasticsearch**.
- [ ] **Phase 3 — Event-Driven Messaging:** Wire **Apache Kafka** topics (`UserRegisteredEvent`, `OrderPlacedEvent`, `PaymentCompletedEvent`) and add `notification-service` (AWS SES).
- [ ] **Phase 4 — Edge API Gateway:** Deploy **Kong API Gateway** on port `8080` for centralized routing, rate limiting, and JWT validation.
- [ ] **Phase 5 — Containerization & AWS Deployment:** Package services with Docker Compose and deploy behind **AWS ELB** on **ECS/EC2** with **AWS RDS**.