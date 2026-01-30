# WebTrak - Complete Project Guide

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Microservices Breakdown](#microservices-breakdown)
4. [Service Communication](#service-communication)
5. [Authentication & Authorization](#authentication--authorization)
6. [API Documentation](#api-documentation)
7. [Testing Guide](#testing-guide)
8. [End-to-End Flow](#end-to-end-flow)

---

## Project Overview

**WebTrak** is a microservices-based enterprise application for managing:
- 👥 **Users** - Employee management, roles, profiles
- 📁 **Projects** - Project creation and management
- 📊 **Allocations** - Employee allocation to projects
- 🏖️ **Leaves** - Leave/WFH/Comp-off requests and approvals
- ⏰ **Time Logs** - Time tracking and approval
- 📧 **Notifications** - Email notifications via Kafka

### Tech Stack
- **Java 17**
- **Spring Boot 3.2.0**
- **PostgreSQL** (separate database per service)
- **Kafka** (event-driven communication)
- **JWT** (authentication)
- **Swagger UI** (API documentation)
- **Maven** (build tool)

---

## Architecture

### Microservices Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client (Frontend)                        │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ HTTP/REST
                              │
        ┌─────────────────────┴─────────────────────┐
        │                                           │
        ▼                                           ▼
┌──────────────┐                          ┌──────────────┐
│ auth-service │                          │ user-service │
│  (Port 8087) │◄─────────────────────────│  (Port 8081) │
│              │    REST API Calls        │              │
└──────────────┘                          └──────────────┘
        │                                           │
        │                                           │
        ▼                                           ▼
┌──────────────────────────────────────────────────────────────┐
│                    Other Services (8082-8086)                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │project-service│  │allocation-   │  │leave-service │       │
│  │  (Port 8082)  │  │service       │  │  (Port 8084) │       │
│  │               │  │(Port 8083)   │  │              │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
│                                                               │
│  ┌──────────────┐  ┌──────────────┐                         │
│  │timelog-service│  │notification- │                         │
│  │  (Port 8085)  │  │service       │                         │
│  │               │  │(Port 8086)   │                         │
│  └──────────────┘  └──────────────┘                         │
└──────────────────────────────────────────────────────────────┘
                              │
                              │ Kafka Events
                              │
                    ┌─────────┴─────────┐
                    │   Kafka Broker    │
                    │   (localhost:9092)│
                    └───────────────────┘
```

### Service Ports

| Service | Port | Database | Purpose |
|---------|------|----------|---------|
| **auth-service** | 8087 | None | Authentication & JWT token generation |
| **user-service** | 8081 | `webtrak_user_db` | User management |
| **project-service** | 8082 | `webtrak_project_db` | Project management |
| **allocation-service** | 8083 | `webtrak_allocation_db` | Employee allocations |
| **leave-service** | 8084 | `webtrak_leave_db` | Leave requests & approvals |
| **timelog-service** | 8085 | `webtrak_timelog_db` | Time logging |
| **notification-service** | 8086 | None | Email notifications (Kafka consumer) |

---

## Microservices Breakdown

### 1. auth-service (Port 8087)

**Purpose**: Centralized authentication and authorization

**Responsibilities**:
- User signup/registration
- User login
- JWT token generation
- Token validation
- Logout

**Key Features**:
- ✅ Public signup endpoint
- ✅ Password validation (strong requirements)
- ✅ JWT token generation with roles
- ✅ Calls user-service for credential validation

**No Database**: Stateless service

---

### 2. user-service (Port 8081)

**Purpose**: User management and profiles

**Responsibilities**:
- User CRUD operations
- Role assignment (ADMIN, HR, MANAGER, EMPLOYEE)
- Profile management
- Profile picture upload
- User search and pagination
- Credential validation (for auth-service)

**Key Features**:
- ✅ Admin-only user creation
- ✅ Public signup endpoint
- ✅ Role-based access control
- ✅ Profile picture storage (local)
- ✅ User status management (ACTIVE/INACTIVE)

**Database**: `webtrak_user_db`

**Entities**:
- `User` - User information, roles, profile

---

### 3. project-service (Port 8082)

**Purpose**: Project management

**Responsibilities**:
- Project creation
- Project viewing
- Project manager assignment
- Project type management (CLIENT, IN_HOUSE, STAFFING)

**Key Features**:
- ✅ Project CRUD operations
- ✅ Project manager mapping
- ✅ Project search

**Database**: `webtrak_project_db`

**Entities**:
- `Project` - Project details, type, manager

---

### 4. allocation-service (Port 8083)

**Purpose**: Employee allocation to projects

**Responsibilities**:
- Allocate employees to projects
- BENCH auto-allocation logic
- Allocation rules enforcement
- Allocation deactivation (scheduled)
- Manager role assignment

**Key Features**:
- ✅ Allocation creation with rules
- ✅ BENCH auto-allocation
- ✅ Allocation type (FULL_TIME, PART_TIME, STAFFING, LOCKED)
- ✅ Scheduled deactivation of expired allocations
- ✅ Manager role assignment (PM/DM/AM)

**Database**: `webtrak_allocation_db`

**Entities**:
- `Allocation` - Employee-project allocation details

**Scheduled Jobs**:
- Deactivate expired allocations (daily)

---

### 5. leave-service (Port 8084)

**Purpose**: Leave management

**Responsibilities**:
- Leave/WFH/Comp-off requests
- Two-level approval (Manager → HR)
- Leave balance calculation
- Leave transactions
- Auto-approval for short leaves
- Monthly leave addition
- Leave reminders

**Key Features**:
- ✅ Leave request creation
- ✅ Two-level approval workflow
- ✅ Leave balance tracking
- ✅ Auto-approval (< 3 days)
- ✅ Monthly leave addition (scheduled)
- ✅ Leave reminders (scheduled)

**Database**: `webtrak_leave_db`

**Entities**:
- `LeaveRequest` - Leave request details
- `LeaveBalance` - User leave balances
- `LeaveTransaction` - Leave transaction history
- `LeaveApproval` - Approval records

**Scheduled Jobs**:
- Monthly leave addition (1st of every month)
- Auto-approval check (daily)
- Leave reminders (daily)

---

### 6. timelog-service (Port 8085)

**Purpose**: Time logging and tracking

**Responsibilities**:
- Time log entry
- Approval by project manager
- Time log reports
- Default time log notifications

**Key Features**:
- ✅ Time log creation
- ✅ Manager approval workflow
- ✅ Time log reports
- ✅ Default time log notifications (scheduled)

**Database**: `webtrak_timelog_db`

**Entities**:
- `TimeLog` - Time log entries

**Scheduled Jobs**:
- Default time log notifications (daily)

---

### 7. notification-service (Port 8086)

**Purpose**: Email notifications

**Responsibilities**:
- Consume Kafka events
- Send email notifications
- Handle various notification types

**Key Features**:
- ✅ Kafka consumer (11 topics)
- ✅ Email sending via SMTP (Gmail)
- ✅ No REST APIs (except health check)
- ✅ Event-driven architecture

**No Database**: Pure consumer service

**Kafka Topics Consumed**:
- `user.created`
- `leave.requested`
- `leave.approved`
- `leave.auto.approved`
- `leave.reminder`
- `timelog.submitted`
- `timelog.approved`
- `timelog.default.notification`
- `allocation.created`
- `allocation.manager.assigned`
- `project.created`

---

## Service Communication

### 1. REST API Communication

**auth-service → user-service**:
- `POST /api/users/public/signup` - Create user during signup
- `POST /api/users/validate-credentials` - Validate login credentials

**Other services → user-service** (Future):
- Get user details by ID
- Get user roles

### 2. Kafka Event-Driven Communication

**Producers** (Publish Events):
- `user-service` → `user.created`
- `project-service` → `project.created`
- `allocation-service` → `allocation.created`, `allocation.manager.assigned`
- `leave-service` → `leave.requested`, `leave.approved`, `leave.auto.approved`, `leave.reminder`
- `timelog-service` → `timelog.submitted`, `timelog.approved`, `timelog.default.notification`

**Consumer**:
- `notification-service` → Consumes all events and sends emails

---

## Authentication & Authorization

### Authentication Flow

```
1. User Signup
   Client → POST /api/auth/signup (auth-service)
   auth-service → POST /api/users/public/signup (user-service)
   ← User created with ROLE_EMPLOYEE

2. User Login
   Client → POST /api/auth/login (auth-service)
   auth-service → POST /api/users/validate-credentials (user-service)
   ← JWT Token (contains email + roles)

3. Using JWT Token
   Client → All API calls with header: Authorization: Bearer <token>
   Each service → Validates JWT token independently
   ← Authorized response
```

### JWT Token Structure

```json
{
  "sub": "user@example.com",
  "roles": "ROLE_EMPLOYEE,HR",
  "iat": 1234567890,
  "exp": 1234654290
}
```

### Roles in System

1. **ADMIN** - Full system access
2. **HR** - Human Resources access
3. **MANAGER** - Project manager role (auto-assigned)
4. **ROLE_EMPLOYEE** - Default role for all users

### Authorization Rules

| Endpoint | Required Role |
|----------|---------------|
| Create User | ADMIN |
| Assign Role | ADMIN, HR |
| View All Users | HR |
| Create Project | ADMIN, HR |
| Create Allocation | HR |
| Approve Leave | MANAGER, HR |
| Approve Time Log | MANAGER |

---

## API Documentation

### auth-service (Port 8087)

#### 1. Signup
- **Endpoint**: `POST /api/auth/signup`
- **Auth**: None (Public)
- **Input**:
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
- **Output** (201 Created):
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "email": "user@example.com",
  "note": "Please login to continue"
}
```

#### 2. Login
- **Endpoint**: `POST /api/auth/login`
- **Auth**: None (Public)
- **Input**:
```json
{
  "email": "user@example.com",
  "password": "Password123"
}
```
- **Output** (200 OK):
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

#### 3. Validate Token
- **Endpoint**: `GET /api/auth/validate`
- **Auth**: Bearer Token
- **Headers**: `Authorization: Bearer <token>`
- **Output** (200 OK):
```json
{
  "valid": true
}
```

#### 4. Logout
- **Endpoint**: `POST /api/auth/logout`
- **Auth**: None
- **Output** (200 OK):
```json
{
  "message": "Logged out successfully",
  "note": "Please discard the JWT token on client side"
}
```

---

### user-service (Port 8081)

#### 1. Create User (Admin Only)
- **Endpoint**: `POST /api/users`
- **Auth**: Bearer Token (ADMIN) + Admin Password Header
- **Headers**: 
  - `Authorization: Bearer <admin-jwt-token>`
  - `Authorization: Bearer <admin-password>` (special header)
- **Input**:
```json
{
  "employeeId": "EMP002",
  "email": "newuser@example.com",
  "password": "Password123",
  "firstName": "Jane",
  "lastName": "Smith",
  "userType": "EMPLOYEE",
  "phone": "9876543210",
  "department": "HR",
  "designation": "HR Manager"
}
```
- **Output** (201 Created):
```json
{
  "id": 2,
  "employeeId": "EMP002",
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "userType": "EMPLOYEE",
  "status": "ACTIVE",
  "roles": ["ROLE_EMPLOYEE"],
  "phone": "9876543210",
  "department": "HR",
  "designation": "HR Manager",
  "createdAt": "2026-01-30T10:00:00",
  "updatedAt": "2026-01-30T10:00:00"
}
```

#### 2. Get User by ID
- **Endpoint**: `GET /api/users/{id}`
- **Auth**: Bearer Token
- **Output** (200 OK): Same as Create User response

#### 3. Update User Profile
- **Endpoint**: `PUT /api/users/{id}`
- **Auth**: Bearer Token (Own profile or HR/ADMIN)
- **Input**:
```json
{
  "firstName": "John Updated",
  "lastName": "Doe Updated",
  "phone": "1111111111",
  "department": "Engineering",
  "designation": "Senior Engineer"
}
```
- **Output** (200 OK): Updated user response

#### 4. Assign Role
- **Endpoint**: `POST /api/users/{id}/roles`
- **Auth**: Bearer Token (ADMIN or HR)
- **Input**:
```json
{
  "role": "HR"
}
```
- **Output** (200 OK): User with updated roles

#### 5. Search Users
- **Endpoint**: `GET /api/users?searchTerm=john&userType=EMPLOYEE&status=ACTIVE&page=0&size=20`
- **Auth**: Bearer Token (HR)
- **Output** (200 OK):
```json
{
  "users": [...],
  "totalElements": 50,
  "totalPages": 3,
  "currentPage": 0,
  "pageSize": 20
}
```

#### 6. Upload Profile Picture
- **Endpoint**: `POST /api/users/{id}/profile-picture`
- **Auth**: Bearer Token (Own profile)
- **Content-Type**: `multipart/form-data`
- **Input**: File upload
- **Output** (200 OK): User with profile picture URL

---

### project-service (Port 8082)

#### 1. Create Project
- **Endpoint**: `POST /api/projects`
- **Auth**: Bearer Token (ADMIN or HR)
- **Input**:
```json
{
  "projectCode": "PROJ001",
  "projectName": "E-Commerce Platform",
  "projectType": "CLIENT",
  "description": "Building e-commerce platform",
  "startDate": "2026-01-01",
  "endDate": "2026-12-31",
  "projectManagerId": 1
}
```
- **Output** (201 Created):
```json
{
  "id": 1,
  "projectCode": "PROJ001",
  "projectName": "E-Commerce Platform",
  "projectType": "CLIENT",
  "description": "Building e-commerce platform",
  "startDate": "2026-01-01",
  "endDate": "2026-12-31",
  "projectManagerId": 1,
  "status": "ACTIVE",
  "createdAt": "2026-01-30T10:00:00"
}
```

#### 2. Get Project by ID
- **Endpoint**: `GET /api/projects/{id}`
- **Auth**: Bearer Token
- **Output** (200 OK): Project details

#### 3. Get All Projects
- **Endpoint**: `GET /api/projects`
- **Auth**: Bearer Token
- **Output** (200 OK): List of projects

---

### allocation-service (Port 8083)

#### 1. Create Allocation
- **Endpoint**: `POST /api/allocations`
- **Auth**: Bearer Token (HR)
- **Input**:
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
- **Output** (201 Created):
```json
{
  "id": 1,
  "userId": 1,
  "projectId": 1,
  "allocationType": "FULL_TIME",
  "startDate": "2026-02-01",
  "endDate": "2026-12-31",
  "hoursPerDay": 8,
  "allocationRole": "Developer",
  "isActive": true,
  "createdAt": "2026-01-30T10:00:00"
}
```

#### 2. Search Allocations
- **Endpoint**: `GET /api/allocations?projectId=1&userId=1&allocationType=FULL_TIME&page=0&size=20`
- **Auth**: Bearer Token (HR)
- **Output** (200 OK): Paginated allocation list

#### 3. Update Allocation
- **Endpoint**: `PUT /api/allocations/{id}`
- **Auth**: Bearer Token (HR)
- **Output** (200 OK): Updated allocation

#### 4. Delete Allocation
- **Endpoint**: `DELETE /api/allocations/{id}`
- **Auth**: Bearer Token (HR)
- **Output** (200 OK): Success message

---

### leave-service (Port 8084)

#### 1. Create Leave Request
- **Endpoint**: `POST /api/leaves/requests`
- **Auth**: Bearer Token (Any authenticated user)
- **Input**:
```json
{
  "leaveType": "LEAVE",
  "startDate": "2026-02-15",
  "endDate": "2026-02-17",
  "reason": "Family vacation",
  "numberOfDays": 3
}
```
- **Output** (201 Created):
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

#### 2. Approve Leave (Manager)
- **Endpoint**: `POST /api/leaves/requests/{id}/approve`
- **Auth**: Bearer Token (MANAGER)
- **Input**:
```json
{
  "approved": true,
  "comments": "Approved"
}
```
- **Output** (200 OK): Updated leave request

#### 3. Approve Leave (HR)
- **Endpoint**: `POST /api/leaves/requests/{id}/hr-approve`
- **Auth**: Bearer Token (HR)
- **Input**: Same as Manager approval
- **Output** (200 OK): Final approved leave request

#### 4. Get Leave Balance
- **Endpoint**: `GET /api/leaves/balance?userId=1`
- **Auth**: Bearer Token
- **Output** (200 OK):
```json
{
  "userId": 1,
  "leaveBalance": 12,
  "wfhBalance": 4,
  "compOffBalance": 2
}
```

#### 5. Get Leave Requests
- **Endpoint**: `GET /api/leaves/requests?userId=1&status=PENDING`
- **Auth**: Bearer Token
- **Output** (200 OK): List of leave requests

---

### timelog-service (Port 8085)

#### 1. Create Time Log
- **Endpoint**: `POST /api/timelogs`
- **Auth**: Bearer Token (Any authenticated user)
- **Input**:
```json
{
  "userId": 1,
  "projectId": 1,
  "date": "2026-01-30",
  "hours": 8,
  "description": "Working on feature X"
}
```
- **Output** (201 Created):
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

#### 2. Approve Time Log
- **Endpoint**: `POST /api/timelogs/{id}/approve`
- **Auth**: Bearer Token (MANAGER)
- **Input**:
```json
{
  "approved": true,
  "comments": "Approved"
}
```
- **Output** (200 OK): Updated time log

#### 3. Get Time Logs
- **Endpoint**: `GET /api/timelogs?userId=1&projectId=1&status=SUBMITTED`
- **Auth**: Bearer Token
- **Output** (200 OK): List of time logs

---

### notification-service (Port 8086)

#### 1. Health Check
- **Endpoint**: `GET /actuator/health`
- **Auth**: None
- **Output** (200 OK):
```json
{
  "status": "UP",
  "service": "notification-service"
}
```

**Note**: This service has no REST APIs except health check. It only consumes Kafka events.

---

## Testing Guide

### Prerequisites

1. **Start PostgreSQL** and create databases:
```sql
-- Run create-databases.sql
CREATE DATABASE webtrak_user_db;
CREATE DATABASE webtrak_project_db;
CREATE DATABASE webtrak_allocation_db;
CREATE DATABASE webtrak_leave_db;
CREATE DATABASE webtrak_timelog_db;
```

2. **Start Kafka** (if using Kafka):
```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka
bin/kafka-server-start.sh config/server.properties
```

3. **Start All Services**:
   - auth-service (8087)
   - user-service (8081)
   - project-service (8082)
   - allocation-service (8083)
   - leave-service (8084)
   - timelog-service (8085)
   - notification-service (8086)

### Accessing Swagger UI

Each service has its own Swagger UI:

| Service | Swagger URL |
|---------|-------------|
| auth-service | http://localhost:8087/swagger-ui.html |
| user-service | http://localhost:8081/swagger-ui.html |
| project-service | http://localhost:8082/swagger-ui.html |
| allocation-service | http://localhost:8083/swagger-ui.html |
| leave-service | http://localhost:8084/swagger-ui.html |
| timelog-service | http://localhost:8085/swagger-ui.html |

### Testing in Swagger UI

#### Step 1: Signup (auth-service)

1. Open: http://localhost:8087/swagger-ui.html
2. Find: `POST /api/auth/signup` under "Authentication"
3. Click "Try it out"
4. Enter request body:
```json
{
  "employeeId": "EMP001",
  "email": "test@example.com",
  "password": "Password123",
  "firstName": "Test",
  "lastName": "User",
  "userType": "EMPLOYEE"
}
```
5. Click "Execute"
6. **Expected Output**: 201 Created with user ID

#### Step 2: Login (auth-service)

1. Same Swagger UI: http://localhost:8087/swagger-ui.html
2. Find: `POST /api/auth/login`
3. Click "Try it out"
4. Enter request body:
```json
{
  "email": "test@example.com",
  "password": "Password123"
}
```
5. Click "Execute"
6. **Expected Output**: 200 OK with JWT token
7. **Copy the token** from response

#### Step 3: Authorize in Swagger UI

1. Click the **"Authorize"** button (lock icon) at the top
2. In the "Value" field, enter: `Bearer <your-token>`
   - Example: `Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
3. Click "Authorize"
4. Click "Close"
5. Now all requests will include the token automatically

#### Step 4: Test Protected Endpoints

**Example: Get User Profile (user-service)**

1. Open: http://localhost:8081/swagger-ui.html
2. Click "Authorize" and add your token
3. Find: `GET /api/users/{id}`
4. Click "Try it out"
5. Enter `id`: `1` (or your user ID from signup)
6. Click "Execute"
7. **Expected Output**: 200 OK with user details

**Example: Create Project (project-service)**

1. Open: http://localhost:8082/swagger-ui.html
2. Click "Authorize" and add your token
3. Find: `POST /api/projects`
4. Click "Try it out"
5. Enter request body:
```json
{
  "projectCode": "PROJ001",
  "projectName": "Test Project",
  "projectType": "CLIENT",
  "description": "Test description",
  "startDate": "2026-01-01",
  "endDate": "2026-12-31"
}
```
6. Click "Execute"
7. **Expected Output**: 201 Created with project details

### Testing Complete Flow

#### Scenario: Employee Requests Leave

1. **Signup** (auth-service) → Get user ID
2. **Login** (auth-service) → Get JWT token
3. **Create Leave Request** (leave-service):
   - Use token in Authorization
   - POST `/api/leaves/requests`
   - Input: Leave details
   - Output: Leave request with status PENDING
4. **Manager Approves** (leave-service):
   - Manager logs in → Gets manager token
   - POST `/api/leaves/requests/{id}/approve`
   - Status changes to APPROVED (pending HR)
5. **HR Approves** (leave-service):
   - HR logs in → Gets HR token
   - POST `/api/leaves/requests/{id}/hr-approve`
   - Status changes to APPROVED
6. **Check Notification**:
   - notification-service consumes `leave.approved` event
   - Sends email to employee

---

## End-to-End Flow

### Complete User Journey

```
1. SIGNUP
   User → POST /api/auth/signup
   → User created with ROLE_EMPLOYEE
   → Status: ACTIVE

2. LOGIN
   User → POST /api/auth/login
   → JWT Token received
   → Token contains: email, roles

3. UPDATE PROFILE
   User → PUT /api/users/{id}
   → Profile updated

4. UPLOAD PROFILE PICTURE
   User → POST /api/users/{id}/profile-picture
   → Picture uploaded

5. VIEW PROJECTS
   User → GET /api/projects
   → List of projects

6. REQUEST LEAVE
   User → POST /api/leaves/requests
   → Leave request created (PENDING)
   → Kafka: leave.requested event
   → Notification sent to manager

7. MANAGER APPROVES
   Manager → POST /api/leaves/requests/{id}/approve
   → Status: APPROVED (pending HR)
   → Kafka: leave.approved event

8. HR APPROVES
   HR → POST /api/leaves/requests/{id}/hr-approve
   → Status: APPROVED
   → Leave balance updated
   → Kafka: leave.approved event
   → Notification sent to employee

9. LOG TIME
   User → POST /api/timelogs
   → Time log created (SUBMITTED)
   → Kafka: timelog.submitted event
   → Notification sent to manager

10. MANAGER APPROVES TIME LOG
    Manager → POST /api/timelogs/{id}/approve
    → Status: APPROVED
    → Kafka: timelog.approved event
    → Notification sent to employee
```

### HR Workflow

```
1. CREATE USER (Admin)
   Admin → POST /api/users (with admin password)
   → User created
   → Kafka: user.created event
   → Welcome email sent

2. ASSIGN ROLE
   HR → POST /api/users/{id}/roles
   → Role assigned (HR/MANAGER)

3. CREATE PROJECT
   HR → POST /api/projects
   → Project created
   → Kafka: project.created event

4. ALLOCATE EMPLOYEE
   HR → POST /api/allocations
   → Employee allocated to project
   → Kafka: allocation.created event
   → If PM/DM/AM role: allocation.manager.assigned event
```

### Manager Workflow

```
1. VIEW TEAM ALLOCATIONS
   Manager → GET /api/allocations?projectId={id}
   → List of team members

2. APPROVE LEAVE REQUESTS
   Manager → POST /api/leaves/requests/{id}/approve
   → Leave approved (pending HR)

3. APPROVE TIME LOGS
   Manager → POST /api/timelogs/{id}/approve
   → Time log approved
```

---

## Important Notes

### JWT Secret Configuration

**All services must use the SAME JWT secret** to validate tokens:

```yaml
jwt:
  secret: webtrak-auth-service-secret-key-2024-very-secure-shared-across-services
```

Update in all `application.yml` files.

### Kafka Configuration

**All services** have Kafka producer configuration:
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
```

**notification-service** has Kafka consumer configuration:
```yaml
spring:
  kafka:
    consumer:
      group-id: notification-service-group
```

### Database Configuration

Each service has its own database:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/webtrak_<service>_db
    username: postgres
    password: postgres
```

### Email Configuration

**notification-service** requires Gmail App Password:
```yaml
spring:
  mail:
    username: abc@webknot.in
    password: ${MAIL_PASSWORD}  # Set as environment variable
```

---

## Summary

✅ **7 Microservices** - Each with specific responsibility
✅ **JWT Authentication** - Centralized in auth-service
✅ **Role-Based Authorization** - Using @PreAuthorize
✅ **Kafka Events** - Event-driven communication
✅ **Swagger UI** - API documentation for all services
✅ **Separate Databases** - One per service
✅ **Scheduled Jobs** - Automated tasks (leaves, allocations, timelogs)

This is a production-ready microservices architecture following best practices!

