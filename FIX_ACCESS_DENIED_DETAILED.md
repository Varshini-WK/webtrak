# Fix "Access is Denied" Error - Detailed Explanation

## What "Access is Denied" Means

The error `CreateProcess error=5, Access is denied` means:
- **Windows is blocking** IntelliJ from executing Java in the compile-server directory
- **Location**: `C:\Users\HP\AppData\Local\JetBrains\IntelliJIdea2025.3\compile-server`
- **Reason**: Usually permissions, antivirus, or security software blocking

## Solutions (Try in Order)

### Solution 1: Run IntelliJ as Administrator ⭐ (MOST COMMON FIX)

1. **Close IntelliJ completely**
2. **Right-click** on IntelliJ IDEA shortcut (on desktop or Start menu)
3. **Select**: "Run as administrator"
4. **Click**: Yes when Windows asks for permission
5. **Open your project** and try running again

**Why this works**: Administrator privileges bypass permission restrictions.

---

### Solution 2: Fix Compile-Server Directory Permissions

1. **Navigate to**: `C:\Users\HP\AppData\Local\JetBrains\IntelliJIdea2025.3\`
2. **Right-click** on the `compile-server` folder
3. **Select**: Properties → Security tab
4. **Click**: Edit
5. **Select your user account** (HP)
6. **Check**: "Full control" checkbox
7. **Click**: Apply → OK

**If the folder doesn't exist**: IntelliJ will create it when you run.

---

### Solution 3: Delete Compile-Server Folder

1. **Close IntelliJ completely**
2. **Navigate to**: `C:\Users\HP\AppData\Local\JetBrains\IntelliJIdea2025.3\`
3. **Delete** the `compile-server` folder (if it exists)
4. **Restart IntelliJ** - it will recreate the folder with correct permissions

---

### Solution 4: Add to Windows Defender Exclusions

Windows Defender might be blocking IntelliJ:

1. **Open**: Windows Security (search in Start menu)
2. **Go to**: Virus & threat protection
3. **Click**: Manage settings (under Virus & threat protection settings)
4. **Scroll down** to: Exclusions
5. **Click**: Add or remove exclusions
6. **Add these folders**:
   - `C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2`
   - `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot`
   - `C:\Users\HP\AppData\Local\JetBrains`
   - `C:\Users\HP\AppData\Local\Temp` (if using temp directory)

---

### Solution 5: Check Java Executable Permissions

1. **Navigate to**: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot\bin\`
2. **Right-click** on `java.exe`
3. **Select**: Properties → Security tab
4. **Verify** your user has "Read & execute" permission
5. **If not**, click Edit and add your user with appropriate permissions

---

### Solution 6: Disable Compile Server (Temporary Workaround)

1. **Go to**: File → Settings (Ctrl+Alt+S)
2. **Navigate to**: Build, Execution, Deployment → Compiler
3. **Find**: "Shared build process VM options"
4. **Uncheck** or disable shared build process
5. **Click**: OK
6. **Try running again**

---

### Solution 7: Use Different JDK Location

If JDK is in Program Files, try using a JDK in user directory:

1. **Download JDK** to: `C:\Users\HP\jdk-21` (or similar)
2. **In IntelliJ**: File → Project Structure → Project
3. **Set SDK** to the new JDK location
4. **Try running again**

---

## Quick Fix Checklist

Try these in order:

- [ ] **Run IntelliJ as Administrator** (Solution 1) - Fixes 90% of cases
- [ ] Delete compile-server folder and restart (Solution 3)
- [ ] Add IntelliJ to Windows Defender exclusions (Solution 4)
- [ ] Check Java executable permissions (Solution 5)
- [ ] Disable compile server temporarily (Solution 6)

## Why This Happens

Common causes:
1. **Windows UAC (User Account Control)** - Requires admin privileges
2. **Antivirus/Security Software** - Blocking execution
3. **File Permissions** - Folder doesn't have write permissions
4. **Program Files Protection** - Windows protects Program Files directory

## Verify It's Fixed

After applying a solution:
- ✅ IntelliJ can compile Java code
- ✅ Application runs without "Access is denied" error
- ✅ No errors in Run console

## Alternative: Run from Command Line

If IntelliJ still has issues, use Maven directly:

```powershell
cd leave-service
mvn clean spring-boot:run
```

This bypasses IntelliJ's compile server entirely.


