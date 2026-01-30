# Fix IntelliJ Source Root Issue

## Problem
IntelliJ shows warning: "Java file is located outside of the module source root, so it won't be compiled"

## Solution: Mark Directory as Source Root

### Method 1: Using the Warning Banner (Easiest)

1. **Click the "Move to source root" button** in the yellow warning banner at the top of the editor
   - This will automatically mark the directory correctly

### Method 2: Manual Configuration

1. **In the Project Explorer** (left sidebar), find the `leave-service` folder
2. **Expand** `leave-service` → `src` → `main`
3. **Right-click on the `java` folder**
4. **Select**: "Mark Directory as" → "Sources Root"
   - The folder icon should change to blue (indicating it's a source root)

### Method 3: Project Structure Settings

1. **Go to**: File → Project Structure (or press `Ctrl+Alt+Shift+S`)
2. **Select**: Modules (left sidebar)
3. **Select**: `leave-service` module
4. **Click**: "Sources" tab
5. **Find**: `src/main/java` folder
6. **If it's not marked as "Sources"**:
   - Select the folder
   - Click the "Sources" button (folder icon with blue dot) at the top
7. **Click**: OK

### Method 4: For All Services (If needed)

If other services have the same issue, repeat for:
- `user-service/src/main/java`
- `project-service/src/main/java`
- `allocation-service/src/main/java`
- `leave-service/src/main/java`
- `timelog-service/src/main/java`

## Verify It's Fixed

After marking as source root:
- The warning banner should disappear
- The `java` folder icon should turn blue
- You should be able to compile and run the application

## Additional: Mark Resources Root

Also make sure `src/main/resources` is marked as "Resources Root":
1. Right-click on `src/main/resources`
2. Select: "Mark Directory as" → "Resources Root"
   - The folder icon should turn green/yellow

## If Still Not Working

1. **Invalidate Caches**: File → Invalidate Caches → Invalidate and Restart
2. **Reimport Maven Project**: Right-click on `pom.xml` → Maven → Reload Project
3. **Rebuild**: Build → Rebuild Project

