# Bulk Refactoring Guide for WebTrak

## Quick Refactoring Steps

Due to the complexity (100+ files), here's the fastest approach:

### Step 1: Use IntelliJ IDEA Refactor Feature

#### For admin-service:
1. **Open IntelliJ IDEA**
2. **Right-click** on `admin-service/src/main/java/com/webtrak/user_service/` folder
3. **Select**: `Refactor → Rename`
4. **Enter**: `admin_service` (new package name)
5. **Check**: "Search in comments and strings" and "Search for text occurrences"
6. **Click**: "Refactor"
7. **IntelliJ will automatically**:
   - Rename all package declarations
   - Update all imports
   - Update all references

#### For employee-service (after creating it):
1. Same process: Rename `leave_service` → `employee_service`

### Step 2: Manual File Operations

After IntelliJ refactoring, you'll need to:

1. **Move files** to correct package directories
2. **Copy project-service and allocation-service code** into admin-service
3. **Copy timelog-service code** into employee-service
4. **Refactor Allocation entity** (manual - see below)

### Step 3: Critical Code Changes

#### Allocation Entity Refactoring

**File**: `admin-service/src/main/java/com/webtrak/admin_service/entity/Allocation.java`

**Change**:
```java
// REMOVE these lines:
@Column(name = "user_id", nullable = false)
private Long userId;

@Column(name = "project_id", nullable = false)
private Long projectId;

// ADD these lines:
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "project_id", nullable = false)
private Project project;
```

#### Update AllocationService

**File**: `admin-service/src/main/java/com/webtrak/admin_service/service/AllocationService.java`

**Change all references**:
- `allocation.getUserId()` → `allocation.getUser().getId()`
- `allocation.setUserId(id)` → `allocation.setUser(userRepository.findById(id).orElseThrow(...))`
- `allocation.getProjectId()` → `allocation.getProject().getId()`
- `allocation.setProjectId(id)` → `allocation.setProject(projectRepository.findById(id).orElseThrow(...))`

#### Update AllocationRepository

**File**: `admin-service/src/main/java/com/webtrak/admin_service/repository/AllocationRepository.java`

**Update query**:
```java
// BEFORE
@Query("SELECT a FROM Allocation a WHERE " +
       "(:projectId IS NULL OR a.projectId = :projectId) AND " +
       "(:userId IS NULL OR a.userId = :userId) ...")

// AFTER
@Query("SELECT a FROM Allocation a WHERE " +
       "(:projectId IS NULL OR a.project.id = :projectId) AND " +
       "(:userId IS NULL OR a.user.id = :userId) ...")
```

### Step 4: Update DTOs

**File**: `admin-service/.../dto/request/CreateAllocationRequest.java`

**Change**:
```java
// Keep Long userId and Long projectId in DTO
// But in service, convert to entities:
User user = userRepository.findById(request.getUserId())
    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
Project project = projectRepository.findById(request.getProjectId())
    .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

allocation.setUser(user);
allocation.setProject(project);
```

### Step 5: Update Database Schema

**File**: `create-database.sql`

**Update**:
```sql
CREATE SCHEMA IF NOT EXISTS admin;  -- For admin-service (users, projects, allocations)
CREATE SCHEMA IF NOT EXISTS employee;  -- For employee-service (leaves, timelogs)
```

**File**: `admin-service/src/main/resources/application.yml`
```yaml
default_schema: admin
```

**File**: `employee-service/src/main/resources/application.yml`
```yaml
default_schema: employee
```

## Summary

✅ **Use IntelliJ Refactor** for bulk package renaming (fastest)
✅ **Manual copy** of project/allocation code into admin-service
✅ **Manual copy** of timelog code into employee-service  
✅ **Manual refactor** Allocation entity relationships
✅ **Update** service/repository code to use relationships
✅ **Update** database schemas

This approach will be much faster than doing it file-by-file!

