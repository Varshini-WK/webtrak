# Fix 100 Build Errors - Maven Dependencies Not Resolved

## Problem
You're seeing 100+ build errors like:
- `package io.swagger.v3.oas.models does not exist`
- `package org.springframework.context.annotation does not exist`
- `cannot find symbol class Configuration`

**This means Maven dependencies haven't been downloaded.**

## Solution: Reload Maven Project

### Step 1: Reload Maven Project (CRITICAL)

1. **In the Maven panel** (top right), you should see "leave-service"
2. **Right-click on "leave-service"** in the Maven panel
3. **Select**: "Reload Project" (or click the refresh icon 🔄)
4. **Wait** for it to finish downloading dependencies
   - You'll see progress in the bottom-right corner
   - This may take 2-5 minutes depending on internet speed

### Step 2: If Maven Panel Doesn't Show leave-service

1. **Right-click on**: `leave-service/pom.xml` in Project Explorer
2. **Select**: "Add as Maven Project"
   - This tells IntelliJ it's a Maven project

### Step 3: Enable Auto-Import

1. **Look for a notification** at the top of IntelliJ
2. **Click**: "Enable Auto-Import"
   - This automatically reloads Maven when pom.xml changes

### Step 4: Download Dependencies Manually (If Needed)

1. **Open Terminal** in IntelliJ: View → Tool Windows → Terminal
2. **Navigate to leave-service**:
   ```powershell
   cd leave-service
   ```
3. **Download all dependencies**:
   ```powershell
   mvn dependency:resolve
   ```
   Or:
   ```powershell
   mvn clean install
   ```
4. **Wait** for it to finish (may take a few minutes)

### Step 5: Verify Dependencies Are Loaded

1. **In Project Explorer**, expand: `leave-service` → External Libraries
2. **You should see**:
   - `spring-boot-starter-web`
   - `spring-boot-starter-data-jpa`
   - `spring-boot-starter-security`
   - `springdoc-openapi-starter-webmvc-ui`
   - Other Spring and Swagger dependencies

3. **If External Libraries is empty**, dependencies aren't loaded yet

### Step 6: Invalidate Caches and Restart

If dependencies still don't load:

1. **File → Invalidate Caches**
2. **Select**: "Invalidate and Restart"
3. **After restart**:
   - Right-click on `leave-service/pom.xml` → Maven → Reload Project
   - Wait for indexing to complete

## Quick Checklist

- [ ] Right-click `leave-service` in Maven panel → Reload Project
- [ ] Wait for "Indexing..." to complete (2-5 minutes)
- [ ] Check External Libraries folder has Spring/Swagger dependencies
- [ ] Red underlines disappear from code
- [ ] Build succeeds (Build → Rebuild Project)

## What to Expect

**Before fix:**
- ❌ 100+ build errors
- ❌ Red underlines everywhere
- ❌ "package does not exist" errors

**After fix:**
- ✅ No build errors
- ✅ No red underlines
- ✅ External Libraries folder populated
- ✅ Project compiles successfully

## If Still Not Working

1. **Check internet connection** (Maven downloads from remote repositories)
2. **Check Maven settings**: File → Settings → Build Tools → Maven
3. **Try**: File → Project Structure → Modules → leave-service → Dependencies
   - Should show all Maven dependencies
4. **If empty**, Maven isn't configured properly

## Common Issues

### Issue: Maven not installed
- **Solution**: IntelliJ has bundled Maven, but check Settings → Build Tools → Maven

### Issue: Proxy/Firewall blocking
- **Solution**: Configure Maven proxy in Settings → Build Tools → Maven → User settings file

### Issue: Corrupted local repository
- **Solution**: Delete `C:\Users\HP\.m2\repository` and reload (will re-download everything)

