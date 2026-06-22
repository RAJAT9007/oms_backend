<div align="center">

# 🛒 Order Management System

### A production-ready backend REST API built with Java & Spring Boot

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.6-green?style=for-the-badge&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14-blue?style=for-the-badge&logo=postgresql)
![JWT](https://img.shields.io/badge/JWT-Auth-black?style=for-the-badge&logo=jsonwebtokens)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apachemaven)

> A scalable backend system for managing the full order lifecycle —
> product catalog, inventory, order placement, and tracking — secured with JWT and Role-Based Access Control (RBAC).

</div>

---

## 🚀 What This Project Does

The **Order Management System (OMS)** is a fully functional backend API simulating a real-world e-commerce backend. It handles:

- **JWT-Based Authentication**: Secure registration and login yielding Bearer tokens.
- **Role-Based Access Control (RBAC)**: Enforced granular security via method security annotations (`CUSTOMER`, `ADMIN`, and `MANAGER` roles).
- **Broken Object Level Authorization (BOLA) Protection**: Security contexts securely map customer actions, preventing ID spoofing.
- **Product & Category Catalogs**: CRUD operations for products and categories.
- **Order Placement**: Placing orders, calculating subtotals, and checking stock constraints.
- **Inventory Stock Management**: Stock levels dynamically update when orders are processed.

---

## ⚙️ Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| Language | Java 21 | Core language |
| Framework | Spring Boot 4.0.6 | REST API & DI |
| Security | Spring Security 6 + JWT | Authentication & RBAC |
| ORM | Spring Data JPA + Hibernate | Database access |
| Database | PostgreSQL | Persistent storage |
| Build | Maven | Dependency management |
| Utilities | Lombok | Boilerplate reduction |

---

## 🏗️ Architecture

```
Client Request
     │
     ▼
┌─────────────┐
│  Controller │  ← Handles HTTP requests, input validation, PreAuthorize RBAC
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   Service   │  ← Business logic, BOLA validation, DTO mapping
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ Repository  │  ← JPA queries, database access
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  PostgreSQL │  ← Persistent storage
└─────────────┘
```

---

## 📁 Project Structure

```
src/main/java/com/example/OMS_1/
 ├── 📂 Controller/       # REST endpoints (Product, Category, Order, User, ShippingAddress)
 ├── 📂 Service/          # Core Business logic services
 ├── 📂 Repository/       # Spring Data JPA repositories
 ├── 📂 Entity/           # JPA database entities
 ├── 📂 DTO/              # Request / Response Transfer Objects
 ├── 📂 Security/         # JWT filter, UserDetailsService, JwtService, EntryPoint config
 └── 📂 enums/            # Roles (CUSTOMER, MANAGER, ADMIN), Statuses
```

---

## 🔧 Getting Started

### Prerequisites
- Java 21+
- PostgreSQL 14+
- Maven 3.8+

### Run Locally

```bash
# 1. Clone the repo
git clone https://github.com/your-username/oms.git
cd oms

# 2. Create the database
psql -U postgres -c "CREATE DATABASE \"OMS-1\";"

# 3. Set database credentials in application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/OMS-1
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

# 4. Start the server
mvn spring-boot:run
```

> Server starts at `http://localhost:8080`

---

## 🔐 Authentication Flow

```
POST /api/users/register   →   Create account, returns user details + JWT
POST /api/users/login      →   Returns user details + JWT
Authorization: Bearer <token>   →   Use on all protected routes
```

### Register
```http
POST /api/users/register
Content-Type: application/json

{
  "fullName": "Jane Doe",
  "email": "jane.doe@example.com",
  "password": "securepassword123",
  "phone": "+1234567890",
  "role": "CUSTOMER"
}
```

### Login & Get Token
```http
POST /api/users/login
Content-Type: application/json

{
  "email": "jane.doe@example.com",
  "password": "securepassword123"
}
```
Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lLmRvZUBleGFtcGxlLmNvbSIsImlhdCI6MTc4MD...",
  "tokenType": "Bearer",
  "user": {
    "id": "e2c34567-d89b-12d3-a456-426614174000",
    "fullName": "Jane Doe",
    "email": "jane.doe@example.com",
    "phone": "+1234567890",
    "role": "CUSTOMER",
    "status": "ACTIVE"
  }
}
```

---

## 📡 API Reference

### 🔑 Users & Auth
| Method | Endpoint | Description | Role Access |
|--------|----------|-------------|-------------|
| POST | `/api/users/register` | Register new account | PermitAll |
| POST | `/api/users/login` | Login and get JWT | PermitAll |
| PATCH | `/api/users/email/update/{email}` | Update profile details | Owner / ADMIN |

### 📦 Products
| Method | Endpoint | Description | Role Access |
|--------|----------|-------------|-------------|
| GET | `/api/products/all` | List all products | PermitAll |
| GET | `/api/products/{id}` | Get product details | PermitAll |
| POST | `/api/products/create` | Create new product | ADMIN / MANAGER |
| PATCH | `/api/products/update/{id}` | Update product info | ADMIN / MANAGER |
| DELETE | `/api/products/delete/{id}` | Delete product | ADMIN Only |

### 🗂️ Categories
| Method | Endpoint | Description | Role Access |
|--------|----------|-------------|-------------|
| GET | `/api/category/all` | List all categories | PermitAll |
| GET | `/api/category/{id}` | Get category details | PermitAll |
| POST | `/api/category/create` | Create new category | ADMIN / MANAGER |
| PATCH | `/api/category/update/{id}` | Update category | ADMIN / MANAGER |
| DELETE | `/api/category/delete/{id}` | Delete category | ADMIN Only |

### 🛍️ Orders
| Method | Endpoint | Description | Role Access |
|--------|----------|-------------|-------------|
| POST | `/api/orders/create` | Place new order | CUSTOMER |
| GET | `/api/orders/all` | Retrieve all orders | ADMIN / MANAGER |
| GET | `/api/orders/{id}` | Get order by ID | Owner / ADMIN / MANAGER |
| PATCH | `/api/orders/{orderId}/status` | Update order status | ADMIN / MANAGER |

### 📊 Inventory
| Method | Endpoint | Description | Role Access |
|--------|----------|-------------|-------------|
| POST | `/api/inventory/addStock` | Increase product stock | ADMIN / MANAGER |
| GET | `/api/inventory/checkStock` | Check stock availability | ADMIN / MANAGER |
| POST | `/api/inventory/reduceStock` | Reduce product stock | ADMIN / MANAGER |

### 📍 Shipping Addresses
| Method | Endpoint | Description | Role Access |
|--------|----------|-------------|-------------|
| POST | `/api/shipping-addresses/create` | Create shipping address | CUSTOMER |
| PATCH | `/api/shipping-addresses/update/{id}` | Update shipping address | Owner / ADMIN / MANAGER |

---

## 💡 Sample: Place an Order

```http
POST /api/orders/create
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "customerId": "e2c34567-d89b-12d3-a456-426614174000",
  "shippingAddressId": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
  "items": [
    { 
      "productId": "b2c14567-d89b-12d3-a456-426614174111", 
      "quantity": 2 
    }
  ]
}
```

```json
{
  "orderId": "a1c34567-d89b-12d3-a456-426614174999",
  "customerName": "Jane Doe",
  "totalAmount": 199.98,
  "orderStatus": "PENDING",
  "paymentStatus": "UNPAID",
  "items": [
    {
      "productName": "Wireless Headphones",
      "quantity": 2,
      "price": 99.99,
      "totalAmount": 199.98
    }
  ]
}
```

---

## ⚠️ Error Handling

All unauthorized/invalid calls yield standardized, secure JSON response structures:

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource",
  "path": "/api/orders/create"
}
```

---

## 🔮 Roadmap

- [x] JWT Authentication & stateless security filter chain
- [x] Role-Based Access Control (CUSTOMER / ADMIN / MANAGER)
- [x] Broken Object Level Authorization (BOLA) security checks
- [x] Unit & Integration Tests (JUnit)
- [ ] Swagger / OpenAPI Documentation
- [ ] Docker & Docker Compose support
- [ ] Event-Driven Architecture (Apache Kafka)

---

## 👨‍💻 Author

**Rajat**  
Backend Developer — Java | Spring Boot | PostgreSQL

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue?style=flat&logo=linkedin)](https://linkedin.com/in/your-profile)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-black?style=flat&logo=github)](https://github.com/your-username)
[![Email](https://img.shields.io/badge/Email-Contact-red?style=flat&logo=gmail)](mailto:your.email@example.com)
