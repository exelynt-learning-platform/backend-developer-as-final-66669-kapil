# 🏢 RESTful Resource Booking System

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg)](https://spring.io/projects/spring-security)
[![JWT](https://img.shields.io/badge/JWT-JJWT%200.12.6-black.svg)](https://jwt.io/)
[![Database](https://img.shields.io/badge/Database-PostgreSQL%20%7C%20H2-blue.svg)](https://www.postgresql.org/)
[![OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger%20UI-green.svg)](https://swagger.io/)

A production-grade, secure **Resource Booking REST API** built with **Spring Boot 3**, **Spring Security 6**, **JWT Authentication**, and **JPA/Hibernate** with **PostgreSQL** support.

The system enables users to browse bookable resources (e.g., meeting rooms, vehicles, equipment, facilities) and manage their reservations, while administrators possess full control over resources and reservations with fine-grained Role-Based Access Control (RBAC).

---

## 🌟 What Is Implemented

1. **JWT-Based Authentication**:
   - `POST /auth/login` and `POST /auth/register` with BCrypt password hashing.
   - Stateless session management with HMAC-SHA256 signed Bearer tokens.
2. **ADMIN and USER Roles with Proper RBAC**:
   - **ADMIN**: Full CRUD access on resources and all reservations across the system.
   - **USER**: Read-only access on resources, create reservations, and access/manage **only their own** reservations.
3. **USER Identity Resolution from JWT**:
   - User identity is extracted strictly from the JWT SecurityContext (`UserDetails`), **never** accepted from reservation request bodies.
4. **Reservation Statuses & Workflow**:
   - Statuses: `PENDING`, `CONFIRMED`, `CANCELLED`.
   - Automated double-booking prevention / overlap checking (`409 Conflict`).
   - Automated decimal price computation based on reservation duration and resource hourly rate.
5. **Reservation Price as Decimal Value**:
   - Stored as `BigDecimal` (precision 10, scale 2).
6. **Reservation Filtering, Pagination & Sorting**:
   - Filter reservations by `status` (`PENDING`, `CONFIRMED`, `CANCELLED`), `minPrice`, and `maxPrice` (as well as `resourceId` and date ranges) using dynamic JPA `Specification`.
   - Pagination using `page` and `size` parameters.
   - Optional sorting for reservation results (`sort=totalPrice,desc`, `sort=startTime,asc`, `sort=createdAt,desc`).
7. **Reservation Access Control**:
   - ADMIN can view all reservations; USER can view only their own.
8. **Validation & Error Responses**:
   - Jakarta Validation on all incoming payloads.
   - Centralized `@RestControllerAdvice` returning standard `ErrorResponse` with appropriate HTTP status codes (400, 401, 403, 404, 409, 500).
9. **PostgreSQL Database Connection using JPA/Hibernate**:
   - Out-of-the-box **PostgreSQL** configured as default (`application.yml`).
   - In-memory **H2** used for unit/integration tests (`application-test.yml`).
10. **API Documentation**:
    - Interactive **Swagger UI** (`/swagger-ui.html`) with Bearer token authentication.
    - Ready-to-import **Postman Collection** (`postman_collection.json`).
11. **Seed Users for Testing**:
    - Seeded in `DataInitializer.java` with `ADMIN` and `USER` roles.

---

## 👥 Seed Test Users

When the application boots, default users, resources, and sample reservations are automatically seeded:

| Role | Username | Email | Password | Permissions |
| :--- | :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin@example.com` | `admin123` | Full CRUD on all resources & reservations |
| **USER** | `user` | `user@example.com` | `user123` | Read resources, create & manage own reservations |
| **USER** | `john` | `john.doe@example.com` | `user123` | Read resources, create & manage own reservations |

---

## 🏗️ Architecture & Package Structure

```
com.multigenesys.booking
├── config/
│   ├── SecurityConfig.java              # Spring Security 6 FilterChain, RBAC & Exception handlers
│   ├── JwtAuthenticationFilter.java     # Intercepts Bearer token & sets SecurityContext
│   ├── JwtTokenProvider.java            # HMAC-SHA256 token generation & validation
│   ├── OpenApiConfig.java               # Swagger OpenAPI 3 configuration
│   ├── UserPrincipal.java               # Spring Security UserDetails implementation
│   └── DataInitializer.java             # Database seeding on startup
├── controller/
│   ├── AuthController.java              # /auth/login, /auth/register, /auth/me
│   ├── ResourceController.java          # /api/resources CRUD & search
│   └── ReservationController.java       # /api/reservations CRUD, filtering, cancel
├── dto/
│   ├── auth/                            # LoginRequest, RegisterRequest, AuthResponse, UserDto
│   ├── resource/                        # ResourceRequest, ResourceResponse, ResourceSummaryDto
│   ├── reservation/                     # ReservationCreateRequest, ReservationUpdateRequest, etc.
│   └── common/                          # ApiResponse, PagedResponse, ErrorResponse
├── entity/
│   ├── User.java                        # User entity (ROLE_ADMIN, ROLE_USER)
│   ├── Role.java                        # Enum: ROLE_ADMIN, ROLE_USER
│   ├── Resource.java                    # Resource entity (pricePerHour, capacity, type)
│   ├── ResourceType.java                # Enum: ROOM, VEHICLE, EQUIPMENT, FACILITY, OTHER
│   ├── Reservation.java                 # Reservation entity (totalPrice, status, timestamps)
│   └── ReservationStatus.java           # Enum: PENDING, CONFIRMED, CANCELLED
├── exception/
│   ├── GlobalExceptionHandler.java      # Centralized error responses
│   ├── ResourceNotFoundException.java   # 404
│   ├── ReservationConflictException.java# 409
│   ├── BadRequestException.java         # 400
│   ├── UnauthorizedException.java       # 401
│   └── ForbiddenException.java          # 403
├── repository/
│   ├── UserRepository.java
│   ├── ResourceRepository.java
│   └── ReservationRepository.java
├── service/
│   ├── AuthService.java
│   ├── ResourceService.java
│   ├── ReservationService.java
│   └── CustomUserDetailsService.java
└── specification/
    ├── ReservationSpecification.java    # Dynamic JPA Predicates for filtering
    └── ResourceSpecification.java
```

---

## 🚀 Getting Started & Setup Instructions

### Prerequisites
- **Java 17+** (JDK 17, 21, or 25)
- Maven Wrapper (`./mvnw` or `mvnw.cmd` included)
- *(Optional)* Docker & Docker Compose

---

### Option 1: Run with Local/Docker PostgreSQL

1. Start PostgreSQL (or use Docker):
   ```bash
   docker run -d --name booking-postgres -p 5432:5432 -e POSTGRES_DB=booking_db -e POSTGRES_PASSWORD=root1234 postgres:15-alpine
   ```
2. Launch the application:
   ```bash
   # Windows PowerShell
   .\mvnw.cmd spring-boot:run

   # Linux/macOS
   ./mvnw spring-boot:run
   ```

- **Application URL**: `http://localhost:8085`
- **Swagger UI**: `http://localhost:8085/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8085/v3/api-docs`

---

### Option 2: Full Multi-Container Docker Compose

```bash
docker-compose up --build
```

---

## ⚙️ Environment Variables Reference

| Variable | Description | Default (Local) |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`postgres`, `test`) | `postgres` |
| `SERVER_PORT` | Application server port | `8085` |
| `DB_HOST` | PostgreSQL host name | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | PostgreSQL database name | `booking_db` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | `root1234` |
| `APP_JWT_SECRET` | 256-bit secret key for HMAC-SHA256 signing | `404E6352...` |
| `APP_JWT_EXPIRATION_MS` | JWT expiration time in milliseconds | `86400000` (24h) |

---

## 📖 REST API Reference

### 🔐 1. Authentication Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/login` | Public | Authenticates credentials and returns JWT Bearer token |
| `POST` | `/auth/register` | Public | Registers a new user and returns JWT Bearer token |
| `GET` | `/auth/me` | Authenticated | Retrieves current authenticated user profile |

---

### 📦 2. Resource Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/resources` | USER, ADMIN | List resources with search, type, price filter, pagination & sorting |
| `GET` | `/api/resources/{id}` | USER, ADMIN | Get resource details by ID |
| `POST` | `/api/resources` | **ADMIN Only** | Create a new bookable resource |
| `PUT` | `/api/resources/{id}` | **ADMIN Only** | Update an existing resource |
| `DELETE` | `/api/resources/{id}` | **ADMIN Only** | Delete a resource (if no active bookings exist) |

---

### 📅 3. Reservation Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/reservations` | USER, ADMIN | Create reservation (Identity extracted from JWT token) |
| `GET` | `/api/reservations` | USER, ADMIN | Filter by `status`, `minPrice`, `maxPrice`, paginated (`page`, `size`) & sorted (`sort`). ADMIN sees all; USER sees own. |
| `GET` | `/api/reservations/{id}` | USER, ADMIN | Get reservation details (Enforces user ownership) |
| `PUT` | `/api/reservations/{id}` | USER, ADMIN | Update reservation slot/notes (Enforces user ownership) |
| `PATCH` | `/api/reservations/{id}/status` | **ADMIN Only** | Update reservation status (`PENDING`, `CONFIRMED`, `CANCELLED`) |
| `PATCH` | `/api/reservations/{id}/cancel` | USER, ADMIN | Cancel reservation (Enforces user ownership) |
| `DELETE` | `/api/reservations/{id}` | **ADMIN Only** | Permanently delete reservation record |

---

## 💻 cURL Examples

### 1. Login as Admin
```bash
curl -X POST http://localhost:8085/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail": "admin", "password": "admin123"}'
```

### 2. Login as User
```bash
curl -X POST http://localhost:8085/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail": "user", "password": "user123"}'
```

### 3. Create Resource (Admin Only)
```bash
curl -X POST http://localhost:8085/api/resources \
  -H "Authorization: Bearer <ADMIN_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Design Thinking Studio",
    "description": "Collaboration room with smart whiteboard and 4K display.",
    "type": "ROOM",
    "pricePerHour": 95.00,
    "capacity": 10,
    "isAvailable": true
  }'
```

### 4. Create Reservation (User)
```bash
curl -X POST http://localhost:8085/api/reservations \
  -H "Authorization: Bearer <USER_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "resourceId": 1,
    "startTime": "2026-09-20T10:00:00",
    "endTime": "2026-09-20T12:00:00",
    "notes": "Sprint 42 Architecture Review"
  }'
```

### 5. Filter, Paginate & Sort Reservations
```bash
curl -X GET "http://localhost:8085/api/reservations?status=CONFIRMED&minPrice=100.00&maxPrice=500.00&page=0&size=5&sort=totalPrice,desc" \
  -H "Authorization: Bearer <USER_OR_ADMIN_JWT_TOKEN>"
```

### 6. Cancel Reservation
```bash
curl -X PATCH http://localhost:8085/api/reservations/1/cancel \
  -H "Authorization: Bearer <USER_JWT_TOKEN>"
```

---

## 🧪 Running Automated Tests

Run the complete test suite:

```bash
# Windows
.\mvnw.cmd clean test

# Linux/macOS
./mvnw clean test
```

### Test Suite Coverage:
- **`AuthControllerTest`**: Token generation on `/auth/login`, BCrypt password validation, invalid credentials rejection, registration, profile retrieval.
- **`ResourceControllerSecurityTest`**: RBAC permissions for USER vs ADMIN on all CRUD operations.
- **`ReservationControllerTest`**: JWT identity extraction, conflict detection (409 on overlap), ownership protection (403 for other users), status transitions, cancellation.
- **`ReservationFilterTest`**: Filtering by status, price range, pagination, and multi-field sorting.
- **`ReservationServiceTest`**: Unit tests for price calculation formulas, time validations, and conflict queries.

---

## 📮 Postman Collection

Import `postman_collection.json` into Postman. It includes pre-configured environment variables and automated test scripts that automatically capture and persist the `adminToken` and `userToken` upon login.

---

## 📄 License
This project is licensed under the Apache License 2.0.
