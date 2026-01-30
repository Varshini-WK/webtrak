# Signup/Registration Feature

## Overview

Users can now **signup/register** themselves before logging in. The signup endpoint is public (no authentication required) and creates a new user account with default role `ROLE_EMPLOYEE`.

## Architecture

```
Client → auth-service (POST /api/auth/signup) → user-service (POST /api/users/public/signup)
      ← auth-service (success message) ← user-service (user created)
```

## API Endpoints

### 1. Signup (Public - No Authentication Required)

**Service**: `auth-service` (Port 8087)

**Endpoint**: `POST http://localhost:8087/api/auth/signup`

**Request**:
```json
{
  "employeeId": "EMP001",
  "email": "user@example.com",
  "password": "Password123",
  "firstName": "John",
  "lastName": "Doe",
  "userType": "EMPLOYEE",
  "phone": "1234567890",
  "department": "Engineering",
  "designation": "Software Engineer"
}
```

**Required Fields**:
- `employeeId` (3-50 characters)
- `email` (valid email format)
- `password` (8-100 characters, must contain uppercase, lowercase, and number)
- `firstName` (2-50 characters)
- `lastName` (2-50 characters)

**Optional Fields**:
- `userType` (defaults to "EMPLOYEE" if not provided)
- `phone`
- `department`
- `designation`

**Response** (201 Created):
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "email": "user@example.com",
  "note": "Please login to continue"
}
```

**Error Responses**:

**400 Bad Request** - Validation errors:
```json
{
  "timestamp": "2026-01-30T10:00:00",
  "status": 400,
  "error": "Validation Failed",
  "email": "Email must be valid",
  "password": "Password must contain at least one uppercase letter, one lowercase letter, and one number"
}
```

**400 Bad Request** - User already exists:
```json
{
  "timestamp": "2026-01-30T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "User with this email or employee ID already exists"
}
```

### 2. Login (After Signup)

**Service**: `auth-service` (Port 8087)

**Endpoint**: `POST http://localhost:8087/api/auth/login`

**Request**:
```json
{
  "email": "user@example.com",
  "password": "Password123"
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

## User Flow

1. **Signup** → User registers with email, password, and personal details
2. **User Created** → Account created with status `ACTIVE` and role `ROLE_EMPLOYEE`
3. **Login** → User logs in with email and password
4. **Get JWT Token** → Receive JWT token for authenticated requests
5. **Use Application** → Use token in all subsequent API calls

## Password Requirements

- Minimum 8 characters
- Maximum 100 characters
- Must contain at least one uppercase letter (A-Z)
- Must contain at least one lowercase letter (a-z)
- Must contain at least one number (0-9)

**Example Valid Passwords**:
- `Password123`
- `MyPass123`
- `SecurePass1`

**Example Invalid Passwords**:
- `password` (no uppercase, no number)
- `PASSWORD123` (no lowercase)
- `Password` (no number)
- `Pass1` (too short, less than 8 characters)

## Default Values

- **User Type**: `EMPLOYEE` (if not specified)
- **Status**: `ACTIVE` (automatically set)
- **Role**: `ROLE_EMPLOYEE` (automatically assigned)
- **Created By**: `system` (for public signups)

## Security Considerations

1. ✅ **Public Endpoint** - No authentication required for signup
2. ✅ **Password Validation** - Strong password requirements enforced
3. ✅ **Email Validation** - Valid email format required
4. ✅ **Duplicate Check** - Prevents duplicate emails and employee IDs
5. ✅ **Password Hashing** - Passwords are hashed using BCrypt
6. ✅ **Default Role** - New users get `ROLE_EMPLOYEE` role only
7. ✅ **Active Status** - New users are automatically activated

## Testing

### Step 1: Signup
```bash
curl -X POST http://localhost:8087/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": "EMP001",
    "email": "test@example.com",
    "password": "Password123",
    "firstName": "Test",
    "lastName": "User",
    "userType": "EMPLOYEE"
  }'
```

### Step 2: Login
```bash
curl -X POST http://localhost:8087/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Password123"
  }'
```

### Step 3: Use Token
```bash
curl -X GET http://localhost:8081/api/users/1 \
  -H "Authorization: Bearer <token-from-step-2>"
```

## Swagger UI

- **auth-service**: http://localhost:8087/swagger-ui.html
  - Look for "Authentication" tag
  - `/api/auth/signup` endpoint

## Implementation Details

### auth-service
- **Controller**: `AuthController.signup()`
- **Service**: `AuthService.signup()`
- **Calls**: `user-service` `/api/users/public/signup`

### user-service
- **Controller**: `UserController.publicSignup()`
- **Service**: `UserService.createUser()`
- **Endpoint**: `/api/users/public/signup` (public, no auth required)

## Error Handling

The signup endpoint handles:
- ✅ Validation errors (missing/invalid fields)
- ✅ Duplicate email/employee ID
- ✅ User-service communication errors
- ✅ Returns appropriate HTTP status codes and error messages

## Summary

- ✅ **Public signup endpoint** in auth-service
- ✅ **Password validation** with strong requirements
- ✅ **Automatic role assignment** (ROLE_EMPLOYEE)
- ✅ **Automatic activation** (ACTIVE status)
- ✅ **Clean error handling** with descriptive messages
- ✅ **Ready for login** after successful signup

