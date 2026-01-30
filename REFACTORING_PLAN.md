# WebTrak Microservices Refactoring Plan

## Overview
Consolidate 7 microservices into 4 and migrate to single shared database.

## Target Architecture

### Before (7 Services)
1. auth-service (8087)
2. user-service (8081)
3. project-service (8082)
4. allocation-service (8083)
5. leave-service (8084)
6. timelog-service (8085)
7. notification-service (8086)

### After (4 Services)
1. **auth-service** (8087) - Keep as-is
2. **admin-service** (8081) - Merge: user-service + project-service + allocation-service
3. **employee-service** (8084) - Merge: leave-service + timelog-service
4. **notification-service** (8086) - Keep as-is

## Execution Plan

### Phase 1: Create admin-service (Merge user + project + allocation)
1. Rename user-service directory to admin-service
2. Update package names: `com.webtrak.user_service` → `com.webtrak.admin_service`
3. Copy project-service code into admin-service
4. Copy allocation-service code into admin-service
5. Refactor Allocation entity to use JPA relationships
6. Merge controllers, services, repositories
7. Update application.yml
8. Update pom.xml dependencies

### Phase 2: Create employee-service (Merge leave + timelog)
1. Rename leave-service directory to employee-service
2. Update package names: `com.webtrak.leave_service` → `com.webtrak.employee_service`
3. Copy timelog-service code into employee-service
4. Merge controllers, services, repositories
5. Update application.yml
6. Update pom.xml dependencies

### Phase 3: Update Database Configuration
1. All services use `webtrak` database
2. Update schemas: admin-service uses `admin` schema, employee-service uses `employee` schema
3. Update Allocation entity relationships

### Phase 4: Update Package Names & Imports
1. Update all package declarations
2. Update all imports
3. Update application.yml references

### Phase 5: Cleanup
1. Delete old directories: project-service, allocation-service, timelog-service
2. Update documentation

## Key Changes

### Allocation Entity Refactoring
**Before:**
```java
@Column(name = "user_id")
private Long userId;

@Column(name = "project_id")
private Long projectId;
```

**After:**
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "project_id", nullable = false)
private Project project;
```

### Schema Mapping
- admin-service → `admin` schema (users, projects, allocations tables)
- employee-service → `employee` schema (leaves, timelogs tables)
- auth-service → `auth` schema
- notification-service → No database

## Kafka Events (Unchanged)
All 11 Kafka topics remain the same to ensure notification-service compatibility.

