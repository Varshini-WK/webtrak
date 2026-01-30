# Fix "Cannot resolve symbol" Errors - Maven Dependencies

## Problem
IntelliJ shows errors like:
- `Cannot resolve symbol 'springframework'`
- `Cannot resolve symbol 'SpringBootApplication'`
- `Cannot resolve symbol 'SpringApplication'`

This means Maven dependencies haven't been downloaded or the project isn't recognized as a Maven project.

## Solution: Reload Maven Project

### Step 1: Reload Maven Project

1. **Right-click on**: `leave-service/pom.xml` in the Project Explorer
2. **Select**: Maven → Reload Project
   - This will download all dependencies

### Step 2: If That Doesn't Work - Reimport

1. **Right-click on**: `leave-service/pom.xml`
2. **Select**: Maven → Reimport
   - Wait for it to finish downloading dependencies

### Step 3: Enable Auto-Import (Recommended)

1. **When IntelliJ shows a notification** about Maven projects not imported:
   - Click: "Enable Auto-Import"
   - This will automatically reload Maven projects when `pom.xml` changes

### Step 4: Check Maven Settings

1. **Go to**: File → Settings (or `Ctrl+Alt+S`)
2. **Navigate to**: Build, Execution, Deployment → Build Tools → Maven
3. **Verify**:
   - Maven home directory is set correctly
   - User settings file points to your Maven settings
   - Local repository path is correct

### Step 5: Download Dependencies Manually

1. **Open Terminal in IntelliJ**: View → Tool Windows → Terminal
2. **Navigate to leave-service**:
   ```powershell
   cd leave-service
   ```
3. **Download dependencies**:
   ```powershell
   mvn dependency:resolve
   ```
   Or:
   ```powershell
   mvn clean install
   ```

### Step 6: Invalidate Caches and Restart

If dependencies still don't resolve:

1. **File → Invalidate Caches**
2. **Select**: "Invalidate and Restart"
3. **After restart**, right-click on `pom.xml` → Maven → Reload Project

## Verify Dependencies Are Loaded

After reloading, check:

1. **Expand**: `leave-service` → External Libraries
2. **You should see**:
   - `spring-boot-starter-web`
   - `spring-boot-starter-data-jpa`
   - `spring-boot-starter-security`
   - Other Spring dependencies

3. **The red underlines should disappear** from your code

## Quick Checklist

- [ ] Right-click `pom.xml` → Maven → Reload Project
- [ ] Wait for "Indexing..." to complete
- [ ] Check External Libraries folder has Spring dependencies
- [ ] Red underlines disappear from code
- [ ] Project compiles without errors

## If Still Not Working

1. **Check internet connection** (Maven needs to download from repositories)
2. **Check Maven repository** is accessible
3. **Try**: File → Project Structure → Modules → leave-service → Dependencies
   - Should show all Maven dependencies
4. **If empty**, Maven isn't loading properly - check Maven settings

## Common Issues

### Issue: Maven not installed
- **Solution**: Install Maven or use IntelliJ's bundled Maven

### Issue: Proxy/Firewall blocking downloads
- **Solution**: Configure Maven proxy settings

### Issue: Corrupted local repository
- **Solution**: Delete `C:\Users\HP\.m2\repository` and reload (will re-download everything)


