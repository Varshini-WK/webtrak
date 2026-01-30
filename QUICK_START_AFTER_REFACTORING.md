# Quick Start Guide - After Refactoring

## ✅ Refactoring Complete!

**7 microservices → 4 microservices** with **single shared database**.

---

## Services Overview

| Service | Port | Database Schema | Purpose |
|---------|------|----------------|---------|
| **auth-service** | 8087 | `auth` | Authentication & JWT |
| **admin-service** | 8081 | `admin` | User, Project, Allocation |
| **employee-service** | 8084 | `employee` | Leave, TimeLog |
| **notification-service** | 8086 | None | Email notifications |

---

## Step 1: Create Database

```sql
-- Run in PostgreSQL
CREATE DATABASE webtrak;
\c webtrak;
CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS admin;
CREATE SCHEMA IF NOT EXISTS employee;
```

Or run: `psql -U postgres -f create-database.sql`

---

## Step 2: Start Services

### In IntelliJ IDEA:

1. **auth-service** → Run `AdminServiceApplication` (Wait, that's wrong - it should be `AuthServiceApplication`)
2. **admin-service** → Run `AdminServiceApplication`
3. **employee-service** → Run `EmployeeServiceApplication`
4. **notification-service** → Run `NotificationServiceApplication`

### Or via Maven:
```bash
cd auth-service && mvn spring-boot:run
cd admin-service && mvn spring-boot:run
cd employee-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
```

---

## Step 3: Access Swagger UI

| Service | Swagger URL |
|---------|-------------|
| auth-service | http://localhost:8087/swagger-ui.html |
| admin-service | http://localhost:8081/swagger-ui.html |
| employee-service | http://localhost:8084/swagger-ui.html |

---

## Step 4: Test Flow

1. **Signup** (auth-service):
   ```
   POST http://localhost:8087/api/auth/signup
   {
     "employeeId": "EMP001",
     "email": "test@example.com",
     "password": "Password123",
     "firstName": "Test",
     "lastName": "User"
   }
   ```

2. **Login** (auth-service):
   ```
   POST http://localhost:8087/api/auth/login
   {
     "email": "test@example.com",
     "password": "Password123"
   }
   ```
   → Copy the JWT token

3. **Use Token** in Swagger UI:
   - Click "Authorize" button
   - Enter: `Bearer <your-token>`
   - Click "Authorize"

4. **Test Endpoints**:
   - admin-service: `/api/users`, `/api/projects`, `/api/allocations`
   - employee-service: `/api/leaves`, `/api/timelogs`

---

## Key Changes Summary

### ✅ What Changed:
- **7 services → 4 services**
- **Separate databases → Single database (`webtrak`)**
- **Allocation entity**: Now uses JPA relationships (`@ManyToOne User`, `@ManyToOne Project`)
- **Package names**: All updated to new structure

### ✅ What Stayed Same:
- **Kafka events**: All 11 topics unchanged
- **API endpoints**: Same paths (just in different services)
- **JWT authentication**: Same across all services
- **Swagger UI**: Available for all services

---

## Troubleshooting

### Issue: "Schema does not exist"
**Solution**: Run `create-database.sql` to create schemas

### Issue: "Cannot resolve symbol User/Project"
**Solution**: Make sure Allocation entity imports are correct:
```java
import com.webtrak.admin_service.entity.User;
import com.webtrak.admin_service.entity.Project;
```

### Issue: "Table already exists"
**Solution**: Normal - Hibernate will update existing tables

### Issue: "Port already in use"
**Solution**: Stop other services or change port in `application.yml`

---

## Cleanup (After Verification)

Once you verify everything works, delete:
- `user-service/` (replaced by admin-service)
- `project-service/` (merged into admin-service)
- `allocation-service/` (merged into admin-service)
- `leave-service/` (replaced by employee-service)
- `timelog-service/` (merged into employee-service)

---

## Summary

✅ **Refactoring Complete**
✅ **Ready to Test**
✅ **Single Database Configured**
✅ **JPA Relationships Implemented**

**Start the services and test!** 🚀

