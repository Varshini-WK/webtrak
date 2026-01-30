# IntelliJ IDEA Refactoring Steps - WebTrak

## Step-by-Step Guide

### Phase 1: Refactor admin-service Package Names

1. **Open IntelliJ IDEA**
2. **Open the project**: `D:\Varshini Kulkarni\WebTrak`
3. **Wait for indexing** to complete (bottom right corner)

#### Rename Package: user_service → admin_service

4. **Navigate to**: `admin-service/src/main/java/com/webtrak/user_service/`
5. **Right-click** on the `user_service` folder
6. **Select**: `Refactor → Rename` (or press `Shift + F6`)
7. **Enter new name**: `admin_service`
8. **Check these options**:
   - ✅ Search in comments and strings
   - ✅ Search for text occurrences
   - ✅ Rename directory
9. **Click**: `Refactor`
10. **Review the preview** and click `Do Refactor`
11. **IntelliJ will automatically**:
    - Rename all package declarations
    - Update all imports
    - Update all references
    - Move files to new directory structure

#### Verify the Refactoring

12. **Check**: `admin-service/src/main/java/com/webtrak/admin_service/` folder exists
13. **Check**: All files have `package com.webtrak.admin_service;`
14. **Check**: Main class is `AdminServiceApplication.java`

### Phase 2: Copy Project Service Code

**After IntelliJ refactoring is complete**, I'll help you copy the project-service code.

### Phase 3: Copy Allocation Service Code

**After project-service is copied**, I'll help you copy the allocation-service code and refactor the Allocation entity.

### Phase 4: Create employee-service

**After admin-service is complete**, we'll create employee-service using the same process.

---

## What IntelliJ Will Do Automatically

✅ Rename all package declarations (32+ files)
✅ Update all imports across all files
✅ Update all class references
✅ Move files to correct directory structure
✅ Update Spring component scanning paths

## What I'll Do After

✅ Copy project-service code into admin-service
✅ Copy allocation-service code into admin-service
✅ Refactor Allocation entity (JPA relationships)
✅ Update AllocationService and AllocationRepository
✅ Create employee-service
✅ Update database schemas
✅ Clean up old directories

---

## Ready?

1. **Complete the IntelliJ refactoring** (Steps 1-11 above)
2. **Let me know when done**
3. **I'll continue with the rest!**

