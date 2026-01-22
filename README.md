# DDO Plus Backend - Complete Project Guide

## 🎯 Project Overview

A clean, production-ready Spring Boot REST API for user authentication following **Clean Architecture** and **SOLID Principles**.

**Key Features:**
- ✅ Login API endpoint (email + password)
- ✅ JWT Token Authentication
- ✅ Protected API endpoints with token validation
- ✅ Scrypt password encryption (Node.js compatible)
- ✅ Clean architecture with clear separation of concerns
- ✅ SOLID principles throughout
- ✅ PostgreSQL integration with JPA
- ✅ MapStruct for DTO mapping
- ✅ Comprehensive documentation
- ✅ Ready for Postman testing

---

## 📁 Project Structure

### Cleaned Up

Removed all unused code:
- ❌ `com.example.demo` (old package)
- ❌ `com.example.user` (old package)
- ❌ `/goal` folders (unused features)
- ❌ Old test files
- ✅ Everything unnecessary purged

### Created with Clean Architecture

```
ddo-plus-backend/
├── src/main/java/com/example/ddo/
│   ├── auth/                                    # Auth feature module
│   │   ├── presentation/                        # External interface layer
│   │   │   ├── controller/
│   │   │   │   └── AuthController.java         # REST endpoint
│   │   │   ├── dto/
│   │   │   │   ├── LoginRequest.java           # Request DTO
│   │   │   │   └── LoginResponse.java          # Response DTO
│   │   │   └── mapper/
│   │   │       └── UserMapper.java             # Entity ↔ DTO mapping
│   │   ├── application/                         # Business logic layer
│   │   │   └── usecase/
│   │   │       └── LoginUseCase.java           # Login use case
│   │   └── domain/                              # Domain layer
│   │       ├── entity/
│   │       │   └── User.java                   # JPA Entity
│   │       └── repository/
│   │           └── UserRepository.java         # Data access interface
│   ├── config/                                  # Configuration classes
│   │   ├── PasswordEncoderConfig.java          # Password encoding config
│   │   └── SecurityConfig.java                 # Spring Security config
│   ├── infrastructure/                          # Infrastructure layer
│   │   └── persistence/                         # Future: persistence implementation
│   └── DdoPlusApplication.java                 # Application entry point
├── src/main/resources/
│   └── application.properties                   # Configuration
├── pom.xml                                      # Maven dependencies
├── API_DOCUMENTATION.md                         # API docs
├── SETUP_AND_TESTING_GUIDE.md                  # Setup & Postman guide
├── ARCHITECTURE_AND_SOLID_PRINCIPLES.md        # Architecture explanation
└── DDO_Plus_API.postman_collection.json        # Postman collection
```

---

## 🚀 Quick Start (5 Minutes)

### 1. Prerequisites
```bash
# Check Java version (need 21+)
java -version

# PostgreSQL should be running on localhost:5432
```

### 2. Database Setup
```sql
-- Create database
CREATE DATABASE "DdoPlus";

-- Create users table (run in DdoPlus database)
CREATE TABLE IF NOT EXISTS public.users (
    "createdAt" timestamp with time zone NOT NULL,
    "updatedAt" timestamp with time zone NOT NULL,
    id bigint NOT NULL DEFAULT nextval('users_id_seq'::regclass),
    nickname character varying(255),
    email character varying(255) UNIQUE NOT NULL,
    phone character varying(255) UNIQUE,
    password character varying(255) NOT NULL,
    "appLang" character varying(255),
    "resetToken" character varying(255) UNIQUE,
    "systemSettings" json DEFAULT '{}'::json,
    sort bigint,
    "createdById" bigint,
    "updatedById" bigint,
    "FK_User_ID" bigint,
    CONSTRAINT users_pkey PRIMARY KEY (id)
);

-- Insert test user (password: password123)
INSERT INTO users (email, password, nickname, phone, "appLang", "createdAt", "updatedAt")
VALUES (
    'test@example.com',
    '$2a$10$slYQmyNdGzin7olVMwhuCOYvFkmVe6GyFsF5C3h5r0Q4PBjbLGWFm',
    'Test User',
    '+1234567890',
    'en',
    NOW(),
    NOW()
);
```

### 3. Build & Run
```bash
# Navigate to project
cd d:\project\ddo-plus-backend

# Build
.\mvnw.cmd clean install

# Run
.\mvnw.cmd spring-boot:run
```

App starts at: `http://localhost:8084`

### 4. Test in Postman

**Create New Request:**
- **Method:** POST
- **URL:** http://localhost:8084/api/v1/auth/login
- **Headers:** Content-Type: application/json
- **Body:**
```json
{
    "email": "test@example.com",
    "password": "password123"
}
```

**Click Send** → Should see 200 OK with user details!

---

## 📚 Documentation Files

| File | Purpose |
|------|---------|
| [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) | Complete API endpoint reference |
| [SETUP_AND_TESTING_GUIDE.md](./SETUP_AND_TESTING_GUIDE.md) | Detailed setup and Postman instructions |
| [ARCHITECTURE_AND_SOLID_PRINCIPLES.md](./ARCHITECTURE_AND_SOLID_PRINCIPLES.md) | Deep dive into architecture patterns |
| [DDO_Plus_API.postman_collection.json](./DDO_Plus_API.postman_collection.json) | Import into Postman for pre-configured requests |

---

## 🔑 API Endpoint

### POST `/api/v1/auth/login`

**Request:**
```json
{
    "email": "test@example.com",
    "password": "password123"
}
```

**Success Response (200 OK):**
```json
{
    "id": 1,
    "email": "test@example.com",
    "nickname": "Test User",
    "phone": "+1234567890",
    "appLang": "en",
    "message": "Login successful",
    "authToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "roles": [
        {
            "userId": 1,
            "roleName": "admin",
            "isDefault": true,
            "createdAt": "2026-01-21T08:50:10.123456+00:00",
            "updatedAt": "2026-01-21T08:50:10.123456+00:00"
        }
    ],
    "createdAt": "2026-01-21T08:50:10.123456+00:00",
    "updatedAt": "2026-01-21T08:50:10.123456+00:00"
}
```

### Using the Auth Token

After successful login, use the `authToken` in the `Authorization` header for protected endpoints:

**Header:**
```
Authorization: Bearer <authToken>
```

**Example Protected Endpoint:**
```
GET /api/v1/protected/user-info
Headers:
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Success Response (200 OK):**
```json
{
    "message": "This is a protected endpoint",
    "authenticatedUser": "test@example.com",
    "authorities": [{"authority": "ROLE_USER"}]
}
```

**Error Response (401 Unauthorized) - Missing Token:**
```json
{
    "statusCode": 401,
    "errorType": "UNAUTHORIZED",
    "message": "Missing or invalid Authorization header. Please provide a valid token.",
    "path": "/api/v1/protected/user-info"
}
```

**Error Response (401 Unauthorized):**
```json
{
    "id": null,
    "email": null,
    "nickname": null,
    "phone": null,
    "appLang": null,
    "message": "Authentication failed: Invalid email or password",
    "createdAt": null,
    "updatedAt": null
}
```

---

## 🏗️ Architecture Overview

### Layers

**Presentation Layer** (REST API)
- `AuthController`: Handles HTTP requests/responses
- `LoginRequest/LoginResponse`: DTOs for data transfer
- `UserMapper`: Maps between Entity and DTO

↓ depends on

**Application Layer** (Business Logic)
- `LoginUseCase`: Implements login workflow
- Coordinates domain and infrastructure layers

↓ depends on

**Domain Layer** (Core Business Rules)
- `User`: Entity representing user domain concept
- `UserRepository`: Interface for data access (no implementation details)

↓ depends on

**Infrastructure Layer** (Technical Details)
- `UserRepositoryImpl`: Spring Data JPA implementation
- `BCryptPasswordEncoder`: Password encryption
- `PostgreSQL Driver`: Database connection

### Key Principle: Dependency Flow

```
Higher levels (Presentation) → Lower levels (Infrastructure)
Lower levels (Domain) ← Abstractions ← Higher levels
```

This ensures:
✅ Easy to test (mock lower levels)
✅ Easy to change (modify infrastructure without touching business logic)
✅ High-level code independent of low-level details

---

## 💡 SOLID Principles Applied

### S - Single Responsibility
Each class does ONE thing:
- `AuthController` → Handle HTTP
- `LoginUseCase` → Execute login logic
- `UserRepository` → Access data
- `User` → Represent user domain

### O - Open/Closed
Closed for modification, open for extension:
- Add new auth methods without modifying existing code
- Example: Can add `OAuthService` without changing `EmailPasswordService`

### L - Liskov Substitution
All implementations fulfill the contract:
- `UserRepository` can be replaced with mock/test implementations
- Works seamlessly due to interface contract

### I - Interface Segregation
Small, focused interfaces:
- `UserRepository` only has methods needed (not bloated)
- `PasswordEncoder` only encodes/matches passwords

### D - Dependency Inversion
Depend on abstractions, not concrete classes:
- `LoginUseCase` depends on `UserRepository` interface
- Not on `PostgresUserRepository` implementation

---

## 🔐 Security Features

✅ **Password Encryption:** Scrypt (Node.js compatible)
✅ **JWT Authentication:** Token-based authentication
✅ **Token Validation:** Automatic validation on protected endpoints
✅ **CSRF Protection:** Disabled for stateless API
✅ **Stateless Sessions:** JWT-based stateless architecture
✅ **Public Endpoints:** `/api/v1/auth/**` accessible without authentication
✅ **Protected Endpoints:** All others require `Authorization: Bearer <token>` header

---

## 🧪 Testing Scenarios

### Test 1: Valid Login ✅
```json
{"email": "test@example.com", "password": "password123"}
```
Expected: 200 OK

### Test 2: Non-existent User ❌
```json
{"email": "nonexistent@example.com", "password": "password123"}
```
Expected: 401 Unauthorized

### Test 3: Wrong Password ❌
```json
{"email": "test@example.com", "password": "wrongpassword"}
```
Expected: 401 Unauthorized

---

## 📦 Dependencies

| Dependency | Purpose |
|---|---|
| Spring Boot 3.5.9 | Framework |
| Spring Data JPA | Database abstraction |
| Spring Security | Authentication/Authorization |
| PostgreSQL Driver | Database connector |
| MapStruct | Object mapping |
| Lombok | Boilerplate reduction |
| BCrypt | Password encryption |

---

## 🛠️ Development Workflow

### Build
```bash
.\mvnw.cmd clean install
```

### Run
```bash
.\mvnw.cmd spring-boot:run
```

### Package for Production
```bash
.\mvnw.cmd clean package -DskipTests
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

### Run Tests
```bash
.\mvnw.cmd test
```

---

## 📝 Code Quality Features

✅ **Immutable DTOs** - Using @Builder
✅ **No Null Checks** - Using Optional
✅ **Constructor Injection** - @RequiredArgsConstructor
✅ **Meaningful Names** - Clear intent in code
✅ **Single Responsibility** - Each class has one reason to change
✅ **Dependency Injection** - Loose coupling
✅ **Interface-based** - Easy to mock and test

---

## 🚦 Configuration

### Database (application.properties)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/DdoPlus
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Server
```properties
server.port=8084
```

### Logging
```properties
logging.level.com.example.ddo=DEBUG
```

---

## 🔄 Data Flow Example

```
1. POST /api/v1/auth/login
   ↓
2. AuthController.login(LoginRequest)
   ↓
3. LoginUseCase.execute(LoginRequest)
   ↓
4. UserRepository.findByEmail(email)
   ↓
5. Query PostgreSQL Database
   ↓
6. Get User entity
   ↓
7. PasswordEncoder.matches(raw, encoded)
   ↓
8. UserMapper.userToLoginResponse(user)
   ↓
9. Return LoginResponse DTO
   ↓
10. AuthController returns ResponseEntity<LoginResponse>
   ↓
11. HTTP 200 with JSON response
```

---

## 📞 Troubleshooting

### Build fails
→ Run `mvn clean install -U` to update dependencies

### Database connection error
→ Ensure PostgreSQL is running and DdoPlus database exists

### Port already in use
→ Change `server.port` in application.properties

### Invalid credentials
→ Verify user exists: `SELECT * FROM users WHERE email='test@example.com';`

---

## 🎓 Learning Resources

- **Clean Architecture:** [Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- **SOLID Principles:** [Wikipedia](https://en.wikipedia.org/wiki/SOLID)
- **Spring Boot:** [docs.spring.io](https://docs.spring.io/spring-boot/)
- **JPA/Hibernate:** [hibernate.org](https://hibernate.org/)

---

## 🎯 Next Steps

1. ✅ **Add JWT Tokens** - Generate and validate JWT for session management
2. ✅ **Refresh Tokens** - Implement token refresh mechanism
3. ✅ **User Registration** - Create new user endpoint
4. ✅ **Password Reset** - Reset password with token
5. ✅ **Rate Limiting** - Prevent brute force attacks
6. ✅ **Unit Tests** - JUnit tests with Mockito
7. ✅ **Integration Tests** - Full API workflow tests
8. ✅ **Swagger/OpenAPI** - Auto-generated API documentation
9. ✅ **Audit Logging** - Track all authentication attempts
10. ✅ **Error Handling** - Custom exceptions and global error handler

---

## 📄 License

This is a demo project for educational purposes.

---

## 📧 Support

Refer to the documentation files for detailed information:
- Setup issues → [SETUP_AND_TESTING_GUIDE.md](./SETUP_AND_TESTING_GUIDE.md)
- API questions → [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)
- Architecture questions → [ARCHITECTURE_AND_SOLID_PRINCIPLES.md](./ARCHITECTURE_AND_SOLID_PRINCIPLES.md)

**Happy Coding! 🚀**
