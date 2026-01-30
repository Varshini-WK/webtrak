# Complete Refactoring Guide - WebTrak 7→4 Services

## Overview
- **Before**: 7 services (auth, user, project, allocation, leave, timelog, notification)
- **After**: 4 services (auth, admin, employee, notification)
- **Database**: Single `webtrak` database with schemas

---

## STEP 1: IntelliJ Refactoring (You Do This)

### 1.1 Refactor admin-service Package

1. **Open IntelliJ IDEA**
2. **Open project**: `D:\Varshini Kulkarni\WebTrak`
3. **Wait for indexing** to complete
4. **Navigate to**: `admin-service/src/main/java/com/webtrak/user_service/`
5. **Right-click** on `user_service` folder
6. **Select**: `Refactor → Rename` (or `Shift + F6`)
7. **Enter**: `admin_service`
8. **Check**:
   - ✅ Search in comments and strings
   - ✅ Search for text occurrences
   - ✅ Rename directory
9. **Click**: `Refactor`
10. **Review preview** → Click `Do Refactor`

**Result**: All 32+ files in admin-service will have package `com.webtrak.admin_service`

### 1.2 Verify Refactoring

- Check: `admin-service/src/main/java/com/webtrak/admin_service/` exists
- Check: Main class is `AdminServiceApplication.java`
- Check: All files have `package com.webtrak.admin_service;`

---

## STEP 2: Copy Project Service Code (I'll Do This After Step 1)

After you complete Step 1, I'll:
1. Copy all project-service files into admin-service
2. Update package names to `com.webtrak.admin_service`
3. Merge controllers, services, repositories

---

## STEP 3: Copy Allocation Service Code (I'll Do This After Step 2)

After Step 2, I'll:
1. Copy all allocation-service files into admin-service
2. Update package names
3. **Refactor Allocation entity** (JPA relationships)
4. **Update AllocationService** (use relationships)
5. **Update AllocationRepository** (use relationships)

---

## STEP 4: Create employee-service (I'll Do This)

1. Copy leave-service → employee-service
2. Refactor package: `leave_service` → `employee_service`
3. Copy timelog-service code
4. Merge and update

---

## STEP 5: Update Database Schema (I'll Do This)

Update `create-database.sql`:
```sql
CREATE SCHEMA IF NOT EXISTS admin;     -- For admin-service
CREATE SCHEMA IF NOT EXISTS employee;  -- For employee-service
```

---

## Critical Code Changes (I'll Handle These)

### Allocation Entity Refactoring

**File**: `admin-service/.../entity/Allocation.java`

**Change from**:
```java
@Column(name = "user_id", nullable = false)
private Long userId;

@Column(name = "project_id", nullable = false)
private Long projectId;
```

**Change to**:
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "project_id", nullable = false)
private Project project;
```

### AllocationService Updates

**All references change**:
- `allocation.getUserId()` → `allocation.getUser().getId()`
- `allocation.setUserId(id)` → `allocation.setUser(userRepository.findById(id).orElseThrow(...))`
- `allocation.getProjectId()` → `allocation.getProject().getId()`
- `allocation.setProjectId(id)` → `allocation.setProject(projectRepository.findById(id).orElseThrow(...))`

### AllocationRepository Updates

**Queries change**:
- `a.userId` → `a.user.id`
- `a.projectId` → `a.project.id`
- `findByUserId` → `findByUser_Id`
- `findByProjectId` → `findByProject_Id`

---

## What You Need to Do

✅ **Step 1 only**: Use IntelliJ to refactor `user_service` → `admin_service`

## What I'll Do

✅ Copy project-service code
✅ Copy allocation-service code  
✅ Refactor Allocation entity
✅ Update AllocationService
✅ Update AllocationRepository
✅ Create employee-service
✅ Update database schemas
✅ Clean up old directories

---

## Ready?

1. **Complete Step 1** (IntelliJ refactoring)
2. **Tell me when done**
3. **I'll continue with Steps 2-5!**

---

## Files I've Prepared

I've created reference files in `admin-service/`:
- `REFACTORED_ALLOCATION_ENTITY.java` - Shows the refactored entity
- `REFACTORED_ALLOCATION_REPOSITORY.java` - Shows the refactored repository

These are templates - I'll apply them after you complete the IntelliJ refactoring.

