# Week 7: E-commerce Backend with Database Integration

A comprehensive e-commerce backend system built with **Spring Boot 3.2**, **Spring Data JPA**, **PostgreSQL/H2**, **Flyway**, and **HikariCP**. This project demonstrates database design, entity relationships, transaction management, query optimization, and production-ready patterns.

## 📚 Theory Concepts Covered

| Concept | Implementation |
|---------|---------------|
| **Relational Database Fundamentals** | 6 tables with foreign keys, constraints, and indexes |
| **JPA & Hibernate ORM** | Entity mapping with `@Entity`, `@Table`, `@Column` |
| **Entity Relationships** | One-to-One, One-to-Many, Many-to-One, Self-referential |
| **Spring Data JPA** | Repository pattern, derived queries, `@Query` (JPQL & native) |
| **Database Migration** | Flyway with versioned SQL scripts (V1, V2, V3) |
| **Transaction Management** | `@Transactional` with rollback on failure |
| **Query Optimization** | Indexes, `JOIN FETCH`, lazy loading, `@Cacheable` |
| **Connection Pooling** | HikariCP with configurable pool size |
| **Auditing** | `@CreationTimestamp` and `@UpdateTimestamp` on all entities |

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────────┐
│                   REST Controllers                    │
│  ProductController  OrderController  UserController   │
│  PaymentController  CategoryController                │
├──────────────────────────────────────────────────────┤
│                   Service Layer                       │
│  ProductService  OrderService  UserService            │
│  PaymentService  CategoryService                      │
│  (@Transactional, @Cacheable, Business Logic)         │
├──────────────────────────────────────────────────────┤
│                Repository Layer                       │
│  Spring Data JPA Repositories                         │
│  (Derived Queries, JPQL, Native Queries)              │
├──────────────────────────────────────────────────────┤
│                Entity / Model Layer                   │
│  User  Product  Category  Order  OrderItem  Payment   │
│  (JPA Entities with Relationships)                    │
├──────────────────────────────────────────────────────┤
│              Database (PostgreSQL / H2)               │
│  Flyway Migrations | HikariCP Pool | Indexes          │
└──────────────────────────────────────────────────────┘
```

## 🗄️ Database Schema

```
users ──────< orders ──────< order_items >────── products
                │                                    │
                └── payments (1:1)          categories ◄──┐
                                               │          │
                                               └──────────┘
                                             (self-referential)
```

### Entity Relationships
- **User → Orders**: One-to-Many
- **Order → OrderItems**: One-to-Many (cascade, orphanRemoval)
- **Order → Payment**: One-to-One
- **Product → Category**: Many-to-One
- **Category → Category**: Self-referential (parent/children hierarchy)
- **OrderItem → Product**: Many-to-One

## 🚀 Quick Start

### Prerequisites
- **Java 21+** (tested with Java 25)
- **Maven** (or use the included `mvnw` wrapper)

### Run with H2 (Default - No Docker Required)
```bash
cd week7-ecommerce-backend
./mvnw spring-boot:run
```

The app starts with H2 in-memory database, Flyway migrations run automatically, and seed data is loaded.

### Run with PostgreSQL (Docker)
```bash
# Start PostgreSQL
docker-compose up -d

# Run with postgres profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Access Points
| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI (API docs) |
| http://localhost:8080/h2-console | H2 Database Console |
| http://localhost:8080/api/products | Products API |
| http://localhost:8080/api/orders | Orders API |

### H2 Console Settings
- **JDBC URL**: `jdbc:h2:mem:ecommerce_db`
- **Username**: `sa`
- **Password**: *(empty)*

## 🔗 API Endpoints

### Product Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List products (paginated, filterable) |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/products/search?keyword=` | Search by name |
| GET | `/api/products/filter/price?minPrice=&maxPrice=` | Filter by price |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Soft delete product |

### Order Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order (with stock validation) |
| GET | `/api/orders/{id}` | Get order details |
| GET | `/api/orders` | Get user orders (paginated) |
| PUT | `/api/orders/{id}/cancel` | Cancel order (restores stock) |
| GET | `/api/orders/report/daily` | Daily sales report |

### User Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register user |
| GET | `/api/users/{id}` | Get user profile |
| GET | `/api/users/profile` | Get profile (via header) |
| PUT | `/api/users/{id}` | Update profile |

### Payment Processing
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments` | Process payment |
| GET | `/api/payments/{id}` | Get payment details |
| GET | `/api/payments/order/{orderId}` | Get payment by order |
| PUT | `/api/payments/{id}/refund` | Refund payment |

### Category Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/categories` | List all categories |
| GET | `/api/categories/tree` | Get category tree |
| GET | `/api/categories/{id}` | Get category details |
| POST | `/api/categories` | Create category |
| PUT | `/api/categories/{id}` | Update category |

## 🧪 Sample Order Flow

```bash
# 1. Create an order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "items": [
      {"productId": 5, "quantity": 2},
      {"productId": 12, "quantity": 1}
    ],
    "shippingAddress": "123 Main St, City, Country"
  }'

# 2. Process payment
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 6,
    "paymentMethod": "CREDIT_CARD"
  }'

# 3. Check order status
curl http://localhost:8080/api/orders/6
```

## 🧪 Running Tests

```bash
./mvnw test
```

### Test Coverage
| Test Class | Type | What it tests |
|-----------|------|---------------|
| `ProductRepositoryTest` | `@DataJpaTest` | Custom queries, search, pagination |
| `OrderRepositoryTest` | `@DataJpaTest` | Complex joins, date ranges, JOIN FETCH |
| `OrderServiceTest` | `@SpringBootTest` | Transactional order creation, stock management |
| `ProductServiceTest` | Unit (Mockito) | Service logic in isolation |
| `ProductControllerTest` | `@WebMvcTest` | REST endpoint contracts |

## 💾 Flyway Migrations

| Version | Description |
|---------|-------------|
| V1 | Initial schema (6 tables with constraints) |
| V2 | Seed data (users, categories, products, orders) |
| V3 | Performance indexes on frequently queried columns |

## ⚡ Performance Features

- **HikariCP Connection Pool**: 5-10 connections
- **Database Indexes**: On all frequently queried columns
- **JOIN FETCH Queries**: Prevent N+1 select problems
- **In-Memory Caching**: `@Cacheable` for product catalog
- **Lazy Loading**: Default for all relationships
- **Batch Operations**: Hibernate batch insert/update (size=20)
- **Read-Only Transactions**: `@Transactional(readOnly=true)` for reads

## 📁 Project Structure

```
week7-ecommerce-backend/
├── src/main/java/com/ecommerce/
│   ├── EcommerceApplication.java
│   ├── config/
│   │   ├── CacheConfig.java
│   │   ├── JpaAuditingConfig.java
│   │   └── OpenApiConfig.java
│   ├── controller/
│   │   ├── CategoryController.java
│   │   ├── OrderController.java
│   │   ├── PaymentController.java
│   │   ├── ProductController.java
│   │   └── UserController.java
│   ├── exception/
│   │   ├── DuplicateResourceException.java
│   │   ├── GlobalExceptionHandler.java
│   │   ├── InsufficientStockException.java
│   │   ├── PaymentFailedException.java
│   │   └── ResourceNotFoundException.java
│   ├── model/
│   │   ├── dto/              (16 DTOs)
│   │   ├── entity/           (7 entities)
│   │   └── enums/            (4 enums)
│   ├── repository/           (6 repositories)
│   └── service/              (5 services)
├── src/main/resources/
│   ├── application.yml
│   ├── application-postgres.yml
│   └── db/migration/
│       ├── V1__initial_schema.sql
│       ├── V2__seed_data.sql
│       └── V3__add_indexes.sql
├── src/test/java/com/ecommerce/
│   ├── controller/ProductControllerTest.java
│   ├── repository/
│   │   ├── OrderRepositoryTest.java
│   │   └── ProductRepositoryTest.java
│   └── service/
│       ├── OrderServiceTest.java
│       └── ProductServiceTest.java
├── docker-compose.yml
├── pom.xml
└── README.md
```
