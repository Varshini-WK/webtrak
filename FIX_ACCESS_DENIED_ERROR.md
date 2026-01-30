# Fix "Access is Denied" Error in IntelliJ

## Problem
Error: `CreateProcess error=5, Access is denied` when running Java application

## Solutions (Try in Order)

### Solution 1: Run IntelliJ as Administrator

1. **Close IntelliJ IDEA completely**
2. **Right-click on IntelliJ IDEA shortcut**
3. **Select**: "Run as administrator"
4. **Try running the application again**

### Solution 2: Fix IntelliJ Compile Server

1. **Go to**: File → Settings (or `Ctrl+Alt+S`)
2. **Navigate to**: Build, Execution, Deployment → Compiler
3. **Find**: "Shared build process VM options"
4. **Clear any custom VM options** (or add: `-Djava.io.tmpdir=C:\temp`)
5. **Click**: OK
6. **Restart IntelliJ**

### Solution 3: Clear Compile Server Cache

1. **Close IntelliJ**
2. **Delete the compile server directory**:
   - Navigate to: `C:\Users\HP\AppData\Local\JetBrains\IntelliJIdea2025.3\compile-server`
   - Delete the entire `compile-server` folder
3. **Restart IntelliJ**
4. **It will recreate the folder automatically**

### Solution 4: Check Antivirus/Windows Defender

1. **Add IntelliJ to exclusions**:
   - Open Windows Security
   - Go to: Virus & threat protection → Manage settings
   - Click: "Add or remove exclusions"
   - Add: `C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2`
   - Add: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot`
   - Add: `C:\Users\HP\AppData\Local\JetBrains`

### Solution 5: Check Java Installation Permissions

1. **Right-click on**: `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot\bin\java.exe`
2. **Select**: Properties → Security tab
3. **Ensure your user has "Full control"** or at least "Read & execute"
4. **If not, click "Edit"** and add your user with appropriate permissions

### Solution 6: Use Different JDK Location

If the JDK is in Program Files, try installing/using a JDK in a user directory:

1. **Download JDK** to: `C:\Users\HP\jdk-21` (or similar user directory)
2. **In IntelliJ**: File → Project Structure → Project
3. **Set SDK** to the new JDK location
4. **Try running again**

### Solution 7: Disable Compile Server (Temporary)

1. **Go to**: File → Settings → Build, Execution, Deployment → Compiler
2. **Uncheck**: "Build process heap size" or disable shared build process
3. **Click**: OK
4. **Try running again**

### Solution 8: Check File Path Issues

The error might be due to spaces in the path. Check:

1. **Your project path**: `D:\Varshini Kulkarni\WebTrak`
   - The space in "Varshini Kulkarni" might cause issues
2. **Try moving project** to a path without spaces:
   - Example: `D:\WebTrak` or `D:\Projects\WebTrak`

## Quick Fix Checklist

- [ ] Run IntelliJ as Administrator
- [ ] Clear compile-server cache
- [ ] Add IntelliJ to antivirus exclusions
- [ ] Check Java executable permissions
- [ ] Restart IntelliJ after changes

## Most Common Solution

**Try Solution 1 first** (Run as Administrator) - this fixes the issue in most cases.

## If Nothing Works

1. **Uninstall and reinstall IntelliJ IDEA**
2. **Or use a different JDK** (like OpenJDK from a different location)
3. **Or run from command line** using Maven:
   ```bash
   cd leave-service
   mvn spring-boot:run
   ```

