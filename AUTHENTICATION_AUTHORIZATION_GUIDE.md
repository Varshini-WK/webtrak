# Authentication & Authorization in WebTrak Microservices

## Overview

WebTrak uses **JWT (JSON Web Token)** based authentication and **role-based authorization** across all microservices.

**Important**: Authentication is handled by a dedicated **auth-service** (port 8087), separate from user-service. This follows microservices best practices.

## Architecture

### Authentication Flow

```
1. User → POST /api/auth/login (email + password)
2. Server validates credentials
3. Server generates JWT token (contains email + roles)
4. Server returns JWT token to client
5. Client stores token (localStorage/sessionStorage)
6. Client sends token in every request: Authorization: Bearer <token>
7. JWT Filter validates token on each request
8. Spring Security sets authentication in context
9. @PreAuthorize checks roles for authorization
```

### Authorization Flow

```
1. Request arrives with JWT token in Authorization header
2. JwtAuthenticationFilter extracts and validates token
3. Extracts email and roles from token
4. Sets Authentication in SecurityContext
5. @PreAuthorize annotation checks required role
6. Request proceeds if authorized, else 403 Forbidden
```

## Implementation Details

### 1. Login (Authentication)

**Service**: `auth-service` (Port 8087)

**Endpoint**: `POST http://localhost:8087/api/auth/login`

**Request**:
```json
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
  "roles": ["ROLE_EMPLOYEE", "HR"],
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

**How it works**:
1. Client sends login request to **auth-service**
2. **auth-service** calls **user-service** to validate credentials
3. **user-service** validates email/password and returns user info
4. **auth-service** checks if user is ACTIVE
5. **auth-service** generates JWT token with email and roles
6. **auth-service** returns token to client

### 2. Using JWT Token

**In API Requests**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Example (cURL)**:
```bash
curl -X GET http://localhost:8081/api/users \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Example (Swagger UI)**:
1. Click "Authorize" button (lock icon)
2. Enter: `Bearer <your-jwt-token>`
3. Click "Authorize"
4. Now all requests will include the token

### 3. Logout

**Service**: `auth-service` (Port 8087)

**Endpoint**: `POST http://localhost:8087/api/auth/logout`

**Note**: JWT is **stateless**, so logout is handled **client-side**:
- Client discards the token
- Server doesn't maintain session
- Token remains valid until expiration (24 hours)

**Response**:
```json
{
  "message": "Logged out successfully",
  "note": "Please discard the JWT token on client side"
}
```

### 4. Token Validation

**Service**: `auth-service` (Port 8087)

**Endpoint**: `GET http://localhost:8087/api/auth/validate`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "valid": true
}
```

## JWT Token Structure

JWT tokens contain:
- **Subject**: User email
- **Claims**: User roles (comma-separated)
- **Expiration**: 24 hours (configurable in `application.yml`)
- **Signature**: HMAC SHA-256

**Example Token Claims**:
```json
{
  "sub": "user@example.com",
  "roles": "ROLE_EMPLOYEE,HR",
  "iat": 1234567890,
  "exp": 1234654290
}
```

## Role-Based Authorization

### Roles in System

1. **ADMIN** - Full system access
2. **HR** - Human Resources access
3. **MANAGER** - Project-specific manager role
4. **ROLE_EMPLOYEE** - Default role for all users

### Using @PreAuthorize

**In Controllers**:
```java
@PreAuthorize("hasRole('ADMIN')")              // Only ADMIN
@PreAuthorize("hasAnyRole('ADMIN', 'HR')")     // ADMIN or HR
@PreAuthorize("hasRole('HR')")                 // Only HR
@PreAuthorize("hasRole('MANAGER')")            // Only MANAGER
```

**Examples**:
- `@PreAuthorize("hasRole('ADMIN')")` - Only admins can access
- `@PreAuthorize("hasAnyRole('ADMIN', 'HR')")` - Admins or HR can access
- No annotation - Any authenticated user can access

## Security Configuration

### Public Endpoints (No Authentication Required)

- `/api/auth/login` - Login endpoint
- `/api/auth/validate` - Token validation
- `/swagger-ui/**` - Swagger UI
- `/api-docs/**` - API documentation
- `/actuator/health` - Health check

### Protected Endpoints (Authentication Required)

- All other endpoints require valid JWT token

## How It Works Across Services

### Each Service Has:

1. **JWT Authentication Filter** - Validates tokens
2. **JWT Util** - Token validation utilities
3. **Security Config** - Spring Security configuration

### Token Validation:

- Each service validates JWT tokens independently
- Token contains email and roles
- Services extract roles from token for authorization
- No need to call user-service for every request

### Cross-Service Authentication:

When service A calls service B:
1. Service A receives JWT token from client
2. Service A forwards the same token to Service B
3. Service B validates the token independently
4. Both services trust the same JWT secret (in production, use shared secret or OAuth2)

## Current Implementation

### ✅ Implemented:

1. **Login Endpoint** - `/api/auth/login`
2. **Logout Endpoint** - `/api/auth/logout`
3. **Token Validation** - `/api/auth/validate`
4. **JWT Filter** - Validates tokens on each request
5. **Role-Based Authorization** - Using `@PreAuthorize`
6. **Password Encoding** - BCrypt hashing

### 🔧 Configuration:

**JWT Secret** (in `application.yml`):
```yaml
jwt:
  secret: webtrak-user-service-secret-key-2024-very-secure
  expiration: 86400000  # 24 hours
```

**Important**: Each service has its own JWT secret. In production, use a **shared secret** or **OAuth2** for cross-service authentication.

## Testing Authentication

### Step 1: Create a User (Admin Only)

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

### Step 2: Login (via auth-service)

```bash
POST http://localhost:8087/api/auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123"
}
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "test@example.com",
  "roles": ["ROLE_EMPLOYEE"],
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

### Step 3: Use Token

```bash
GET http://localhost:8081/api/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Logout Implementation

### Client-Side Logout:

Since JWT is stateless:
1. **Client discards token** (remove from localStorage/sessionStorage)
2. **Client stops sending token** in requests
3. **Server doesn't need to do anything**

### Server-Side Logout (Optional):

The `/api/auth/logout` endpoint:
- Logs the logout event
- Returns success message
- Client should still discard the token

## Security Best Practices

1. ✅ **Use HTTPS** in production
2. ✅ **Store tokens securely** (httpOnly cookies or secure storage)
3. ✅ **Set token expiration** (24 hours is reasonable)
4. ✅ **Use strong JWT secrets** (at least 256 bits)
5. ✅ **Validate tokens on every request**
6. ✅ **Use role-based authorization**
7. ⚠️ **Share JWT secret** across services (or use OAuth2)

## Troubleshooting

### Issue: 401 Unauthorized
- **Solution**: Check if token is included in Authorization header
- **Format**: `Authorization: Bearer <token>` (note the space after "Bearer")

### Issue: 403 Forbidden
- **Solution**: User doesn't have required role
- **Check**: User roles in token vs required role in `@PreAuthorize`

### Issue: Token expired
- **Solution**: Token expired (24 hours). User needs to login again.

### Issue: Invalid token
- **Solution**: Token signature invalid or malformed. Check JWT secret matches.
