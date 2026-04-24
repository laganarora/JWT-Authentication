# JWT Authentication - Spring Boot

A backend application implementing JWT (JSON Web Token) authentication using Spring Boot, Spring Security, and an H2 in-memory database.

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/auth/demo/
│   │   ├── controller/
│   │   │   ├── AuthController.java       # Handles login, register, logout routes
│   │   │   └── ProtectedController.java  # Protected routes requiring JWT
│   │   ├── service/
│   │   │   └── AuthService.java          # Business logic for auth operations
│   │   ├── security/
│   │   │   ├── JwtService.java           # JWT generation, validation, blacklisting
│   │   │   └── JwtAuthFilter.java        # Middleware: verifies JWT on each request
│   │   ├── config/
│   │   │   ├── AppConfig.java            # Beans: UserDetailsService, PasswordEncoder
│   │   │   └── SecurityConfig.java       # Security filter chain, route permissions
│   │   ├── model/
│   │   │   ├── User.java                 # User entity
│   │   │   └── UserRepository.java       # JPA repository for User
│   │   ├── dto/
│   │   │   └── AuthDTO.java              # Request/Response data transfer objects
│   │   └── DemoApplication.java          # Main entry point
│   └── resources/
│       └── application.properties        # Config: DB, JWT secret, server port
└── screenshots/                          # Postman testing screenshots
```

---

## ⚙️ Setup & Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Steps

```bash
# Navigate to this project folder
cd files

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

Server starts at: `http://localhost:8080`

If your machine does not have Maven installed globally, install Maven first, then run the same commands.

### Default Users (auto-seeded on startup)

| Username | Password    | Role  |
|----------|-------------|-------|
| user123  | password123 | USER  |
| admin    | admin123    | ADMIN |

---

## 🔐 How JWT Authentication Works

1. **User logs in** → Sends `POST /api/auth/login` with username & password
2. **Server authenticates** → Validates credentials against the database
3. **JWT token issued** → Server returns a signed JWT token (valid 24 hours)
4. **Client stores token** → Client includes `Authorization: Bearer <token>` on future requests
5. **Filter validates token** → `JwtAuthFilter` intercepts every request, validates the token, and sets the security context
6. **Access granted/denied** → Protected routes only accessible with a valid, non-expired, non-blacklisted token
7. **Logout** → Token is added to an in-memory blacklist; subsequent requests with that token are rejected

---

## 📡 API Endpoints

### Public Routes

| Method | Endpoint              | Description                        |
|--------|-----------------------|------------------------------------|
| POST   | `/api/auth/login`     | Login and receive JWT token        |
| POST   | `/api/auth/register`  | Register new user and receive token|

### Protected Routes (Require `Authorization: Bearer <token>`)

| Method | Endpoint          | Description                        |
|--------|-------------------|------------------------------------|
| GET    | `/api/protected`  | Access a protected resource        |
| GET    | `/api/profile`    | Get current user's profile         |
| POST   | `/api/auth/logout`| Invalidate JWT token (logout)      |

---

## 🧪 Postman Testing Guide

### 1. Login Request

- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/login`
- **Headers**: `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "username": "user123",
  "password": "password123"
}
```
- **Expected Response** (200 OK):
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "user123",
  "message": "Login successful"
}
```

### 2. Access Protected Route

- **Method**: `GET`
- **URL**: `http://localhost:8080/api/protected`
- **Headers**:
  - `Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...` ← paste token from step 1
- **Expected Response** (200 OK):
```json
{
  "message": "Access granted to protected route!",
  "username": "user123",
  "authorities": "[ROLE_USER]"
}
```

### 3. Access Without Token (Unauthorized)

- **Method**: `GET`
- **URL**: `http://localhost:8080/api/protected`
- *(No Authorization header)*
- **Expected Response** (403 Forbidden)

### 4. Logout (Token Invalidation)

- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/logout`
- **Headers**:
  - `Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...`
- **Expected Response** (200 OK):
```json
{
  "message": "Logged out successfully. Token has been invalidated."
}
```

After logout, using the same token on `/api/protected` will return **403 Forbidden**.

---

## 🔑 Key Implementation Details

### JWT Token Structure
- **Algorithm**: HMAC-SHA256 (HS256)
- **Claims**: `sub` (username), `iat` (issued at), `exp` (expiration)
- **Expiration**: 24 hours (configurable in `application.properties`)

### Token Blacklisting (Logout)
Since JWTs are stateless, logout is implemented by maintaining an **in-memory blacklist** of invalidated tokens. The `JwtAuthFilter` checks this blacklist on every request.

> **Note**: The in-memory blacklist is cleared on server restart. For production, use Redis or a persistent store.

### Password Security
All passwords are hashed using **BCrypt** before storage. Raw passwords are never saved.

---

## 🛡️ Security Configuration

- CSRF disabled (stateless REST API)
- Session management: `STATELESS` (no server-side sessions)
- Public routes: `/api/auth/login`, `/api/auth/register`
- All other routes require a valid JWT token

---

## 📸 Screenshots

See the `screenshots/` folder for Postman demonstrations:
1. `01-login-request.png` — Successful login, JWT token received
2. `02-protected-route-access.png` — Accessing protected route with token
3. `03-unauthorized-access.png` — Accessing protected route without token (403)
4. `04-logout-request.png` — Logout and token invalidation

For assessment submission, include at least the first 3 screenshots.
