# WebTrak Refactoring - Execution Summary

## Status: IN PROGRESS

This is a **MASSIVE** refactoring that requires:
1. Renaming 32+ Java files in user-service → admin-service
2. Copying and merging project-service code (17 files)
3. Copying and merging allocation-service code (18 files)
4. Refactoring Allocation entity with JPA relationships
5. Updating all package names and imports
6. Creating employee-service from leave-service + timelog-service
7. Updating database schemas

## Current Progress

✅ **Phase 1 Started**:
- Created admin-service directory (copy of user-service)
- Updated pom.xml (artifactId, name, description)
- Updated application.yml (service name, schema)

## Remaining Work

### admin-service (Critical)
1. **Rename Main Application Class**
   - `UserServiceApplication.java` → `AdminServiceApplication.java`
   - Update package: `com.webtrak.user_service` → `com.webtrak.admin_service`

2. **Update All Package Names** (32+ files)
   - Find/Replace: `com.webtrak.user_service` → `com.webtrak.admin_service`
   - Update all imports

3. **Copy Project Service Code**
   - Copy all files from `project-service/src/main/java/com/webtrak/project_service/`
   - Update package names to `com.webtrak.admin_service`
   - Merge controllers, services, repositories

4. **Copy Allocation Service Code**
   - Copy all files from `allocation-service/src/main/java/com/webtrak/allocation_service/`
   - Update package names to `com.webtrak.admin_service`
   - **CRITICAL**: Refactor Allocation entity to use JPA relationships

5. **Refactor Allocation Entity**
   ```java
   // BEFORE
   @Column(name = "user_id")
   private Long userId;
   
   @Column(name = "project_id")
   private Long projectId;
   
   // AFTER
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "user_id", nullable = false)
   private User user;
   
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "project_id", nullable = false)
   private Project project;
   ```

6. **Update Allocation Service/Repository**
   - Update queries to use `allocation.user.id` instead of `allocation.userId`
   - Update queries to use `allocation.project.id` instead of `allocation.projectId`

### employee-service (Similar Process)
1. Rename leave-service → employee-service
2. Update package names
3. Copy timelog-service code
4. Merge and update

## Recommendation

Given the complexity (100+ files to modify), I recommend:

**Option 1**: I continue with systematic refactoring (will take many operations)
**Option 2**: You use IntelliJ's "Refactor → Rename Package" feature for bulk renaming, then I handle the entity relationships and merging

Which approach would you prefer?

