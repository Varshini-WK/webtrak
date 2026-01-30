# Auth Service Architecture

## Overview

**auth-service** is a dedicated microservice for authentication and authorization, separate from user-service. This follows microservices best practices by separating concerns.

## Architecture

```
┌─────────────┐         ┌──────────────┐         ┌─────────────┐
│   Client    │────────▶│ auth-service │────────▶│user-service │
│             │         │  (Port 8087) │         │ (Port 8081) │
└─────────────┘         └──────────────┘         └─────────────┘
      │                        │
      │                        │
      │ 1. POST /api/auth/login│
      │    (email + password)  │
      │                        │
      │                        │ 2. POST /api/users/validate-credentials
      │                        │    (email + password)
      │                        │
      │                        │ 3. Returns user info (id, email, roles, status)
      │                        │
      │ 4. Returns JWT token   │
      │    (with email + roles)│
      │                        │
      │                        │
      │ 5. Use JWT token in    │
      │    all requests        │
      └────────────────────────┘
```

## Service Responsibilities

### auth-service (Port 8087)
- ✅ **Authentication** - Login, logout
- ✅ **JWT Token Generation** - Creates JWT tokens
- ✅ **Token Validation** - Validates JWT tokens
- ✅ **Credential Validation** - Calls user-service to validate credentials

### user-service (Port 8081)
- ✅ **User Management** - CRUD operations for users
- ✅ **Credential Storage** - Stores passwords (hashed)
- ✅ **Credential Validation Endpoint** - `/api/users/validate-credentials` (internal)
- ❌ **No Authentication Logic** - Auth is handled by auth-service

## API Endpoints

### auth-service Endpoints

#### 1. Login
```
POST http://localhost:8087/api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "userId": 1,
  "roles": ["ROLE_EMPLOYEE"],
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

#### 2. Logout
```
POST http://localhost:8087/api/auth/logout
```

**Response**:
```json
{
  "message": "Logged out successfully",
  "note": "Please discard the JWT token on client side"
}
```

#### 3. Validate Token
```
GET http://localhost:8087/api/auth/validate
Authorization: Bearer <token>
```

**Response**:
```json
{
  "valid": true
}
```

### user-service Internal Endpoint

#### Validate Credentials (Internal - for auth-service)
```
POST http://localhost:8081/api/users/validate-credentials
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response**:
```json
{
  "id": 1,
  "email": "user@example.com",
  "roles": ["ROLE_EMPLOYEE"],
  "status": "ACTIVE"
}
```

## Authentication Flow

1. **Client** sends login request to **auth-service**
2. **auth-service** calls **user-service** to validate credentials
3. **user-service** validates email/password and returns user info
4. **auth-service** generates JWT token with email and roles
5. **auth-service** returns JWT token to client
6. **Client** uses JWT token in all subsequent requests
7. All services validate JWT token independently

## JWT Token Sharing

### Important: Shared JWT Secret

All services must use the **same JWT secret** to validate tokens:

**auth-service** (generates tokens):
```yaml
jwt:
  secret: webtrak-auth-service-secret-key-2024-very-secure-shared-across-services
```

**Other services** (validate tokens):
```yaml
jwt:
  secret: webtrak-auth-service-secret-key-2024-very-secure-shared-across-services
```

⚠️ **In production**, use:
- Environment variables for secrets
- Secret management service (AWS Secrets Manager, HashiCorp Vault)
- OAuth2 for better security

## Benefits of Separate Auth Service

1. ✅ **Separation of Concerns** - Auth logic separate from user management
2. ✅ **Single Responsibility** - Each service has one clear purpose
3. ✅ **Scalability** - Can scale auth-service independently
4. ✅ **Security** - Centralized authentication logic
5. ✅ **Reusability** - Other services can use auth-service
6. ✅ **Maintainability** - Easier to maintain and update

## Migration from user-service Auth

The old authentication endpoints in user-service (`/api/auth/*`) are **deprecated**. Use auth-service instead:

- ❌ Old: `POST http://localhost:8081/api/auth/login`
- ✅ New: `POST http://localhost:8087/api/auth/login`

## Testing

### Step 1: Start Services
1. Start **user-service** (port 8081)
2. Start **auth-service** (port 8087)

### Step 2: Create User (via user-service)
```bash
POST http://localhost:8081/api/users
Authorization: Bearer admin123
Content-Type: application/json

{
  "employeeId": "EMP001",
  "email": "test@example.com",
  "password": "password123",
  "firstName": "Test",
  "lastName": "User",
  "userType": "EMPLOYEE"
}
```

### Step 3: Login (via auth-service)
```bash
POST http://localhost:8087/api/auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123"
}
```

### Step 4: Use Token
```bash
GET http://localhost:8081/api/users/1
Authorization: Bearer <token-from-step-3>
```

## Swagger UI

- **auth-service**: http://localhost:8087/swagger-ui.html
- **user-service**: http://localhost:8081/swagger-ui.html

## Configuration

### auth-service application.yml
```yaml
server:
  port: 8087

jwt:
  secret: webtrak-auth-service-secret-key-2024-very-secure-shared-across-services
  expiration: 86400000

user-service:
  url: http://localhost:8081
  endpoint: /api/users/validate-credentials
```

### Update Other Services

Update JWT secret in all other services to match auth-service:
```yaml
jwt:
  secret: webtrak-auth-service-secret-key-2024-very-secure-shared-across-services
```

## Summary

- ✅ **auth-service** handles all authentication
- ✅ **user-service** handles user management
- ✅ Services communicate via REST API
- ✅ JWT tokens are shared across all services
- ✅ Clean separation of concerns

