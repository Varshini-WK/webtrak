# Quick Fix for Leave Service ClassNotFoundException

## The Problem
The `LeaveServiceApplication.java` file keeps ending up in the wrong location (`src/main/resources` instead of `src/main/java`).

## Step-by-Step Fix

### Step 1: Verify File Location
Make sure the file is at:
```
leave-service/src/main/java/com/webtrak/leave_service/LeaveServiceApplication.java
```

**NOT at:**
```
leave-service/src/main/resources/LeaveServiceApplication.java  ❌
```

### Step 2: Mark Source Root in IntelliJ

1. **In IntelliJ Project Explorer**, find:
   - `leave-service` → `src` → `main` → `java`

2. **Right-click on the `java` folder**

3. **Select**: "Mark Directory as" → "Sources Root"
   - The folder icon should turn **blue**

4. **Also mark `resources` folder**:
   - Right-click on `src/main/resources`
   - Select: "Mark Directory as" → "Resources Root"
   - The folder icon should turn **green/yellow**

### Step 3: Clean and Rebuild

1. **In IntelliJ**: Build → Clean Project
2. **Then**: Build → Rebuild Project
3. **Or use shortcut**: `Ctrl+Shift+F9` (Rebuild)

### Step 4: Reload Maven Project

1. **Right-click on**: `leave-service/pom.xml`
2. **Select**: Maven → Reload Project

### Step 5: Verify Run Configuration

1. **Go to**: Run → Edit Configurations
2. **Select your LeaveServiceApplication configuration**
3. **Check**:
   - Main class: `com.webtrak.leave_service.LeaveServiceApplication`
   - Working directory: `$MODULE_DIR$` or `leave-service`
   - Use classpath of module: `leave-service`

### Step 6: If Still Not Working

1. **Delete the `target` folder**:
   - In IntelliJ: Right-click on `leave-service/target` → Delete
   - Or manually delete: `leave-service\target`

2. **Invalidate Caches**:
   - File → Invalidate Caches → Invalidate and Restart

3. **Rebuild again**

## Alternative: Run from Command Line

If IntelliJ still has issues, use Maven:

```powershell
cd leave-service
mvn clean compile
mvn spring-boot:run
```

## Verify It's Fixed

After these steps:
- ✅ File is in `src/main/java/com/webtrak/leave_service/`
- ✅ `java` folder is marked as Sources Root (blue icon)
- ✅ Project rebuilds without errors
- ✅ Application runs successfully

## Why This Keeps Happening

IntelliJ might be auto-moving the file if:
- The `java` folder isn't marked as a source root
- The project structure isn't recognized
- Maven hasn't been reloaded

**Solution**: Always mark the `java` folder as Sources Root first!

