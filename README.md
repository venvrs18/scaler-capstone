Scaler Capstone Backend Project [E-Commerce]

A scalable, robust Spring Boot microservices backend application designed for deployment on AWS. The project has been refactored from a modular monolith into a Maven Multi-Module microservices architecture built with the latest enterprise technology stack.

🚀 Tech Stack

Language: Java 21

Framework: Spring Boot 4.1.2 (REST APIs, Data JPA)

Security: Spring Security 7 & JSON Web Tokens (JWT) for stateless authentication

Database: MySQL (Configured for AWS RDS in production)

API Documentation: SpringDoc OpenAPI 3.2.0 (Swagger UI)

Build Tool: Maven (Multi-Module Reactor)

Cloud (Planned): AWS (ELB, EC2/ECS for hosting, RDS for DB, SES for emails)

Architecture: Microservices (Multi-Module Maven with Shared Library & Decoupled Domain Services)

📦 Project Structure

capstone/
├── pom.xml                  # Parent POM managing shared versions and child modules
├── common-lib/              # Shared library (JwtService, OpenApiConfig, shared DTOs)
├── user-service/            # Port 8081: Authentication, JWT security & user profiles
├── product-service/         # Port 8082: Product catalog, categories & keyword search
├── cart-service/            # Port 8083: Shopping cart & checkout workflow
├── order-service/           # Port 8084: Order history & delivery tracking
└── payment-service/         # Port 8085: Payment processing & transaction receipts


✨ Features

1. Shared Library (common-lib)

Centralized Utilities: Reusable JwtService, OpenApiConfig (Swagger UI), and shared DTOs across all services.

2. User & Authentication Service (user-service - Port 8081)

Secure Authentication: Stateless session management using JSON Web Tokens (JWT) and Spring Security 7.

Registration: Create user accounts with duplicate email validation and BCrypt password hashing.

Login: Authenticate users with email and password to receive a secure JWT.

Profile Management: Fetch and update user profile details for authenticated users.

Password Reset: Generate secure reset tokens and update passwords.

3. Product Catalog Service (product-service - Port 8082)

Browsing: Retrieve all products or filter products by specific categories.

Product Details: View detailed pages with images, prices, descriptions, and specifications.

Search: Search for products using keywords matching the product name or description.

4. Cart & Checkout Service (cart-service - Port 8083)

Add to Cart: Add products to the user's cart using decoupled product snapshots (updates quantity if already present).

Cart Review: View selected items, individual item totals, and the comprehensive cart total.

Checkout: Finalize the purchase with a delivery address and payment method, generating an order reference.

5. Order Management Service (order-service - Port 8084)

Order Confirmation: Stores decoupled order line-item snapshots (productId, productName, quantity, price) and status.

Order History: Retrieve a chronological list of past orders for a user.

Order Tracking: Track the delivery status and estimated arrival date of a specific order.

6. Payment Service (payment-service - Port 8085)

Secure Transactions: Process order payments by order reference across supported payment methods.

Payment Receipts: Generate receipts detailing transaction IDs, amounts, timestamps, and statuses.

⚙️ Setup and Installation

1. Prerequisites:
   Java 21+, MySQL Server, and Maven.

2. Database & Configuration:
   Create a MySQL database (capstonedb). Ensure each service's src/main/resources/application.properties has its assigned port (8081–8085) and database credentials:

server.port=8081
spring.application.name=user-service

spring.datasource.url=jdbc:mysql://localhost:3306/capstonedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update


3. Build & Run the Microservices:
   From the root directory (capstone/), build all modules together:

./mvnw clean install -U


Run each microservice independently in separate terminals:

./mvnw -pl user-service spring-boot:run
./mvnw -pl product-service spring-boot:run
./mvnw -pl cart-service spring-boot:run
./mvnw -pl order-service spring-boot:run
./mvnw -pl payment-service spring-boot:run


📚 API Documentation (Swagger)

Each microservice exposes its own interactive Swagger UI and OpenAPI JSON specification on its respective port:

User Service (8081): http://localhost:8081/swagger-ui/index.html | http://localhost:8081/v3/api-docs

Product Service (8082): http://localhost:8082/swagger-ui/index.html | http://localhost:8082/v3/api-docs

Cart Service (8083): http://localhost:8083/swagger-ui/index.html | http://localhost:8083/v3/api-docs

Order Service (8084): http://localhost:8084/swagger-ui/index.html | http://localhost:8084/v3/api-docs

Payment Service (8085): http://localhost:8085/swagger-ui/index.html | http://localhost:8085/v3/api-docs

📖 API Endpoints Summary

User & Authentication (http://localhost:8081/api/v1)

POST /auth/register - Register a new user

POST /auth/login - User login (Returns JWT)

POST /auth/forgot-password - Generate password reset token

POST /auth/reset-password - Reset password securely

GET /users/{userId}/profile - Get user profile (Requires Authorization: Bearer <token>)

PUT /users/{userId}/profile - Update user profile (Requires Authorization: Bearer <token>)

Product Catalog (http://localhost:8082/api/v1)

GET /products - Get all products

GET /products/{id} - Get product details by ID

GET /products/category/{categoryId} - Get products by category ID

GET /products/search?keyword={keyword} - Search products by keyword

Cart & Checkout (http://localhost:8083/api/v1)

POST /cart/add - Add item to cart

GET /cart - View current cart and totals

POST /cart/checkout - Checkout and place order

Order Management (http://localhost:8084/api/v1)

GET /orders/history - Fetch all past orders for the authenticated user

GET /orders/{orderReference}/track - Check the delivery status of a specific order

Payment (http://localhost:8085/api/v1)

POST /payments/process - Submit payment details to finalize an order and generate a receipt