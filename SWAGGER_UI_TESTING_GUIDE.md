# Swagger UI Testing Guide - Quick Reference

## Quick Start

### Step 1: Start All Services
1. Start PostgreSQL
2. Start Kafka (optional, for notifications)
3. Start all 7 services in IntelliJ

### Step 2: Access Swagger UI

| Service | URL |
|---------|-----|
| **auth-service** | http://localhost:8087/swagger-ui.html |
| **user-service** | http://localhost:8081/swagger-ui.html |
| **project-service** | http://localhost:8082/swagger-ui.html |
| **allocation-service** | http://localhost:8083/swagger-ui.html |
| **leave-service** | http://localhost:8084/swagger-ui.html |
| **timelog-service** | http://localhost:8085/swagger-ui.html |

---

## Testing Sequence

### 🔐 Phase 1: Authentication (auth-service)

#### 1. Signup
- **URL**: http://localhost:8087/swagger-ui.html
- **Endpoint**: `POST /api/auth/signup`
- **Click**: "Try it out"
- **Request Body**:
```json
{
  "employeeId": "EMP001",
  "email": "john@example.com",
  "password": "Password123",
  "firstName": "John",
  "lastName": "Doe",
  "userType": "EMPLOYEE"
}
```
- **Expected Response**: 201 Created
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "email": "john@example.com",
  "note": "Please login to continue"
}
```
- **Note**: Copy the `userId` for later use

#### 2. Login
- **Same Swagger UI**: http://localhost:8087/swagger-ui.html
- **Endpoint**: `POST /api/auth/login`
- **Click**: "Try it out"
- **Request Body**:
```json
{
  "email": "john@example.com",
  "password": "Password123"
}
```
- **Expected Response**: 200 OK
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwicm9sZXMiOiJST0xFX0VNUExPWUVFIiwiaWF0IjoxNzA2NjE2MDAwLCJleHAiOjE3MDY3MDI0MDB9...",
  "email": "john@example.com",
  "userId": 1,
  "roles": ["ROLE_EMPLOYEE"],
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```
- **IMPORTANT**: Copy the `token` value (without quotes)

#### 3. Authorize in Swagger UI
1. Click **"Authorize"** button (🔒 lock icon at top right)
2. In the "Value" field, enter: `Bearer <paste-your-token>`
   - Example: `Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
3. Click **"Authorize"**
4. Click **"Close"**
5. ✅ Now all requests will automatically include the token

---

### 👤 Phase 2: User Management (user-service)

**URL**: http://localhost:8081/swagger-ui.html

**IMPORTANT**: First authorize with your token (from login)

#### 1. Get My Profile
- **Endpoint**: `GET /api/users/{id}`
- **Path Parameter**: `id` = `1` (your userId from signup)
- **Click**: "Try it out" → Enter `1` → "Execute"
- **Expected Response**: 200 OK with your user details

#### 2. Update My Profile
- **Endpoint**: `PUT /api/users/{id}`
- **Path Parameter**: `id` = `1`
- **Request Body**:
```json
{
  "firstName": "John Updated",
  "lastName": "Doe Updated",
  "phone": "1234567890",
  "department": "Engineering",
  "designation": "Software Engineer"
}
```
- **Expected Response**: 200 OK with updated user

#### 3. Upload Profile Picture
- **Endpoint**: `POST /api/users/{id}/profile-picture`
- **Path Parameter**: `id` = `1`
- **Content-Type**: `multipart/form-data`
- **Click**: "Try it out"
- **Click**: "Choose File" and select an image
- **Click**: "Execute"
- **Expected Response**: 200 OK with profile picture URL

---

### 📁 Phase 3: Project Management (project-service)

**URL**: http://localhost:8082/swagger-ui.html

**IMPORTANT**: 
- First authorize with your token
- You need ADMIN or HR role to create projects
- If you only have ROLE_EMPLOYEE, you can only view projects

#### 1. Create Project (Admin/HR Only)
- **Endpoint**: `POST /api/projects`
- **Request Body**:
```json
{
  "projectCode": "PROJ001",
  "projectName": "E-Commerce Platform",
  "projectType": "CLIENT",
  "description": "Building e-commerce platform for client",
  "startDate": "2026-02-01",
  "endDate": "2026-12-31",
  "projectManagerId": 1
}
```
- **Expected Response**: 201 Created
```json
{
  "id": 1,
  "projectCode": "PROJ001",
  "projectName": "E-Commerce Platform",
  "projectType": "CLIENT",
  "description": "Building e-commerce platform for client",
  "startDate": "2026-02-01",
  "endDate": "2026-12-31",
  "projectManagerId": 1,
  "status": "ACTIVE",
  "createdAt": "2026-01-30T10:00:00"
}
```
- **Note**: Copy the `id` for allocation

#### 2. Get All Projects
- **Endpoint**: `GET /api/projects`
- **Expected Response**: 200 OK with list of projects

#### 3. Get Project by ID
- **Endpoint**: `GET /api/projects/{id}`
- **Path Parameter**: `id` = `1`
- **Expected Response**: 200 OK with project details

---

### 📊 Phase 4: Allocation Management (allocation-service)

**URL**: http://localhost:8083/swagger-ui.html

**IMPORTANT**: 
- First authorize with your token
- You need HR role to create allocations

#### 1. Create Allocation (HR Only)
- **Endpoint**: `POST /api/allocations`
- **Request Body**:
```json
{
  "userId": 1,
  "projectId": 1,
  "allocationType": "FULL_TIME",
  "startDate": "2026-02-01",
  "endDate": "2026-12-31",
  "hoursPerDay": 8,
  "allocationRole": "Developer"
}
```
- **Expected Response**: 201 Created with allocation details

#### 2. Search Allocations
- **Endpoint**: `GET /api/allocations`
- **Query Parameters**:
  - `projectId`: `1` (optional)
  - `userId`: `1` (optional)
  - `allocationType`: `FULL_TIME` (optional)
  - `page`: `0` (default)
  - `size`: `20` (default)
- **Expected Response**: 200 OK with paginated allocations

---

### 🏖️ Phase 5: Leave Management (leave-service)

**URL**: http://localhost:8084/swagger-ui.html

**IMPORTANT**: First authorize with your token

#### 1. Create Leave Request
- **Endpoint**: `POST /api/leaves/requests`
- **Request Body**:
```json
{
  "leaveType": "LEAVE",
  "startDate": "2026-02-15",
  "endDate": "2026-02-17",
  "reason": "Family vacation",
  "numberOfDays": 3
}
```
- **Expected Response**: 201 Created
```json
{
  "id": 1,
  "userId": 1,
  "leaveType": "LEAVE",
  "startDate": "2026-02-15",
  "endDate": "2026-02-17",
  "reason": "Family vacation",
  "numberOfDays": 3,
  "status": "PENDING",
  "createdAt": "2026-01-30T10:00:00"
}
```
- **Note**: Copy the `id` for approval

#### 2. Get Leave Balance
- **Endpoint**: `GET /api/leaves/balance`
- **Query Parameter**: `userId` = `1`
- **Expected Response**: 200 OK
```json
{
  "userId": 1,
  "leaveBalance": 12,
  "wfhBalance": 4,
  "compOffBalance": 2
}
```

#### 3. Get My Leave Requests
- **Endpoint**: `GET /api/leaves/requests`
- **Query Parameters**:
  - `userId`: `1`
  - `status`: `PENDING` (optional)
- **Expected Response**: 200 OK with list of leave requests

#### 4. Approve Leave (Manager Only)
- **Endpoint**: `POST /api/leaves/requests/{id}/approve`
- **Path Parameter**: `id` = `1` (leave request ID)
- **Request Body**:
```json
{
  "approved": true,
  "comments": "Approved by manager"
}
```
- **Expected Response**: 200 OK with updated leave request (status: APPROVED, pending HR)

#### 5. HR Approve Leave (HR Only)
- **Endpoint**: `POST /api/leaves/requests/{id}/hr-approve`
- **Path Parameter**: `id` = `1`
- **Request Body**: Same as manager approval
- **Expected Response**: 200 OK with final approved leave request

---

### ⏰ Phase 6: Time Logging (timelog-service)

**URL**: http://localhost:8085/swagger-ui.html

**IMPORTANT**: First authorize with your token

#### 1. Create Time Log
- **Endpoint**: `POST /api/timelogs`
- **Request Body**:
```json
{
  "userId": 1,
  "projectId": 1,
  "date": "2026-01-30",
  "hours": 8,
  "description": "Working on feature X"
}
```
- **Expected Response**: 201 Created
```json
{
  "id": 1,
  "userId": 1,
  "projectId": 1,
  "date": "2026-01-30",
  "hours": 8,
  "description": "Working on feature X",
  "status": "SUBMITTED",
  "createdAt": "2026-01-30T10:00:00"
}
```
- **Note**: Copy the `id` for approval

#### 2. Get My Time Logs
- **Endpoint**: `GET /api/timelogs`
- **Query Parameters**:
  - `userId`: `1`
  - `projectId`: `1` (optional)
  - `status`: `SUBMITTED` (optional)
- **Expected Response**: 200 OK with list of time logs

#### 3. Approve Time Log (Manager Only)
- **Endpoint**: `POST /api/timelogs/{id}/approve`
- **Path Parameter**: `id` = `1` (time log ID)
- **Request Body**:
```json
{
  "approved": true,
  "comments": "Approved by manager"
}
```
- **Expected Response**: 200 OK with approved time log

---

## Common Issues & Solutions

### Issue 1: "401 Unauthorized"
**Solution**: 
- Make sure you clicked "Authorize" and entered token correctly
- Format: `Bearer <token>` (with space after Bearer)
- Check if token is expired (login again)

### Issue 2: "403 Forbidden"
**Solution**:
- You don't have required role
- Check your roles in login response
- Some endpoints require ADMIN/HR/MANAGER role

### Issue 3: "400 Bad Request"
**Solution**:
- Check request body format (JSON)
- Verify required fields are present
- Check validation errors in response

### Issue 4: "404 Not Found"
**Solution**:
- Check if service is running
- Verify URL is correct
- Check if resource ID exists

### Issue 5: Token Not Working Across Services
**Solution**:
- Make sure all services use the SAME JWT secret
- Check `application.yml` in each service
- Secret should be: `webtrak-auth-service-secret-key-2024-very-secure-shared-across-services`

---

## Testing Complete Workflow

### Scenario: Employee Lifecycle

1. **Signup** (auth-service) → User created
2. **Login** (auth-service) → Get token
3. **Update Profile** (user-service) → Profile updated
4. **View Projects** (project-service) → See available projects
5. **Request Leave** (leave-service) → Leave request created
6. **Log Time** (timelog-service) → Time logged
7. **View My Allocations** (allocation-service) → See my project allocations

### Scenario: Manager Workflow

1. **Login as Manager** (auth-service) → Get manager token
2. **View Team Allocations** (allocation-service) → See team members
3. **Approve Leave Requests** (leave-service) → Approve pending leaves
4. **Approve Time Logs** (timelog-service) → Approve time logs

### Scenario: HR Workflow

1. **Login as HR** (auth-service) → Get HR token
2. **Create User** (user-service) → Create new employee
3. **Assign Role** (user-service) → Assign HR/MANAGER role
4. **Create Project** (project-service) → Create new project
5. **Allocate Employee** (allocation-service) → Allocate to project
6. **Final Approve Leaves** (leave-service) → Final approval

---

## Quick Reference: All Endpoints

### auth-service (8087)
- ✅ `POST /api/auth/signup` - Public
- ✅ `POST /api/auth/login` - Public
- ✅ `GET /api/auth/validate` - Bearer Token
- ✅ `POST /api/auth/logout` - Public

### user-service (8081)
- ✅ `POST /api/users` - ADMIN + Admin Password
- ✅ `GET /api/users/{id}` - Bearer Token
- ✅ `PUT /api/users/{id}` - Bearer Token (Own/HR/ADMIN)
- ✅ `POST /api/users/{id}/roles` - ADMIN/HR
- ✅ `GET /api/users` - HR
- ✅ `POST /api/users/{id}/profile-picture` - Bearer Token (Own)

### project-service (8082)
- ✅ `POST /api/projects` - ADMIN/HR
- ✅ `GET /api/projects` - Bearer Token
- ✅ `GET /api/projects/{id}` - Bearer Token

### allocation-service (8083)
- ✅ `POST /api/allocations` - HR
- ✅ `GET /api/allocations` - HR
- ✅ `PUT /api/allocations/{id}` - HR
- ✅ `DELETE /api/allocations/{id}` - HR

### leave-service (8084)
- ✅ `POST /api/leaves/requests` - Bearer Token
- ✅ `GET /api/leaves/requests` - Bearer Token
- ✅ `POST /api/leaves/requests/{id}/approve` - MANAGER
- ✅ `POST /api/leaves/requests/{id}/hr-approve` - HR
- ✅ `GET /api/leaves/balance` - Bearer Token

### timelog-service (8085)
- ✅ `POST /api/timelogs` - Bearer Token
- ✅ `GET /api/timelogs` - Bearer Token
- ✅ `POST /api/timelogs/{id}/approve` - MANAGER

---

## Tips for Testing

1. **Always authorize first** - Click "Authorize" button before testing protected endpoints
2. **Copy tokens carefully** - Include full token (it's long)
3. **Check roles** - Some endpoints require specific roles
4. **Use correct IDs** - Use IDs from previous responses
5. **Check response codes** - 200 = Success, 201 = Created, 400 = Bad Request, 401 = Unauthorized, 403 = Forbidden
6. **Read error messages** - They tell you what's wrong

---

## Summary

✅ **7 Services** with Swagger UI
✅ **JWT Authentication** - Authorize once, use everywhere
✅ **Role-Based Access** - Different roles have different permissions
✅ **Complete Workflows** - Signup → Login → Use Services
✅ **Easy Testing** - All APIs documented in Swagger UI

Happy Testing! 🚀

