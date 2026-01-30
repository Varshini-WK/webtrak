# How to Access and Test WebTrak Microservices

## Step 1: Restart the Service

After updating the security configuration, **restart the user-service** in IntelliJ IDEA:

1. Stop the running service (click the stop button or press `Ctrl+F2`)
2. Start it again (click the run button or press `Shift+F10`)

## Step 2: Access Swagger UI

Once the service is running, access Swagger UI using these URLs:

### User Service (Port 8081)
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs (JSON)**: http://localhost:8081/api-docs

### Other Services (when running):
- **Project Service**: http://localhost:8082/swagger-ui.html
- **Allocation Service**: http://localhost:8083/swagger-ui.html
- **Leave Service**: http://localhost:8084/swagger-ui.html
- **Time Log Service**: http://localhost:8085/swagger-ui.html

## Step 3: Using Swagger UI

1. **Open the URL** in your browser (Chrome, Firefox, Edge, etc.)
2. **You'll see all available APIs** listed
3. **Click on any API** to expand it
4. **Click "Try it out"** to test the API
5. **Fill in the request parameters** (if any)
6. **Click "Execute"** to send the request
7. **View the response** below

## Step 4: Testing APIs (Important Notes)

### ⚠️ Authentication Required

Most APIs require JWT authentication. However, since we don't have a login endpoint yet, you have two options:

#### Option A: Temporarily Disable Security for Testing

For initial testing, you can temporarily allow all requests:

**In `SecurityConfig.java`**, change:
```java
.anyRequest().authenticated()
```
to:
```java
.anyRequest().permitAll()
```

⚠️ **Remember to change it back** after testing!

#### Option B: Create a Test User First

1. Use the **POST /api/users** endpoint (requires admin password)
2. Create a user
3. Generate a JWT token (you'll need to implement a login endpoint or use a JWT generator)

## Step 5: Viewing Console Output

### In IntelliJ IDEA:

1. **Look at the bottom panel** - you'll see tabs like:
   - **Run** - Shows application logs
   - **Build** - Shows build output
   - **Debug** - Shows debug information

2. **Check the Run tab** for:
   - Application startup logs
   - Database connection status
   - JPA entity creation
   - API request logs
   - Error messages

### What to Look For:

✅ **Success indicators:**
- `Started UserServiceApplication in X seconds`
- `Tomcat started on port 8081`
- `Initialized JPA EntityManagerFactory`

❌ **Error indicators:**
- `APPLICATION FAILED TO START`
- `Connection refused` (database/Kafka not running)
- `Table doesn't exist` (database issue)

## Step 6: Testing Database Connection

Check if the database is connected:

1. **Look for this in logs:**
   ```
   Initialized JPA EntityManagerFactory for persistence unit 'default'
   ```

2. **If you see connection errors:**
   - Verify PostgreSQL is running
   - Check database name in `application.yml`
   - Verify username/password

## Step 7: Common Issues and Solutions

### Issue: 403 Forbidden on Swagger UI

**Solution**: 
- Restart the service after updating SecurityConfig
- Clear browser cache
- Try: http://localhost:8081/swagger-ui/index.html

### Issue: Database Connection Failed

**Solution**:
- Start PostgreSQL service
- Verify database exists: `psql -U postgres -l`
- Check credentials in `application.yml`

### Issue: Kafka Connection Failed

**Solution**:
- Start Kafka (if using)
- Or temporarily disable Kafka (services will still work, just no events)

### Issue: Port Already in Use

**Solution**:
- Change port in `application.yml`
- Or stop the service using port 8081

## Step 8: Viewing API Responses

### In Swagger UI:
- Response appears in the **"Responses"** section below the request
- Status code (200, 400, 404, etc.)
- Response body (JSON)
- Response headers

### In Console:
- Look for log messages like:
  ```
  INFO: Creating user with email: test@example.com
  INFO: User created successfully with ID: 1
  ```

## Quick Test Checklist

- [ ] Service starts without errors
- [ ] Swagger UI accessible at http://localhost:8081/swagger-ui.html
- [ ] Database connection successful (check logs)
- [ ] Can see API endpoints in Swagger UI
- [ ] Can expand API details
- [ ] Can execute test requests (if security allows)

## Next Steps

1. **Create a login/authentication endpoint** to generate JWT tokens
2. **Test creating a user** (requires admin password)
3. **Test other CRUD operations**
4. **Start other services** and test inter-service communication

