# Creating PostgreSQL Databases for WebTrak Microservices

## Step 1: Create PostgreSQL Databases

### Method 1: Using psql Command Line

1. **Open Command Prompt or PowerShell**

2. **Connect to PostgreSQL** (default password is usually `postgres`):
   ```bash
   psql -U postgres
   ```
   Or if you need to specify host and port:
   ```bash
   psql -U postgres -h localhost -p 5432
   ```

3. **Run the SQL script**:
   ```sql
   CREATE DATABASE webtrak_user_db;
   CREATE DATABASE webtrak_project_db;
   CREATE DATABASE webtrak_allocation_db;
   CREATE DATABASE webtrak_leave_db;
   CREATE DATABASE webtrak_timelog_db;
   ```

4. **Verify databases were created**:
   ```sql
   \l
   ```
   Or:
   ```sql
   SELECT datname FROM pg_database WHERE datname LIKE 'webtrak%';
   ```

5. **Exit psql**:
   ```sql
   \q
   ```

### Method 2: Using pgAdmin (GUI Tool)

1. **Open pgAdmin 4**

2. **Connect to your PostgreSQL server** (usually `localhost`)

3. **Right-click on "Databases"** → **Create** → **Database**

4. **Create each database one by one**:
   - Database name: `webtrak_user_db`
   - Owner: `postgres`
   - Click "Save"
   
   Repeat for:
   - `webtrak_project_db`
   - `webtrak_allocation_db`
   - `webtrak_leave_db`
   - `webtrak_timelog_db`

### Method 3: Using SQL Script File

1. **Save the `create-databases.sql` file** (provided in the project root)

2. **Run it using psql**:
   ```bash
   psql -U postgres -f create-databases.sql
   ```

   Or in PowerShell:
   ```powershell
   psql -U postgres -f .\create-databases.sql
   ```

### Method 4: Using IntelliJ IDEA Database Tool

1. **Open IntelliJ IDEA**

2. **Go to View** → **Tool Windows** → **Database** (or press `Alt+1`)

3. **Click the "+" icon** → **Data Source** → **PostgreSQL**

4. **Configure connection**:
   - Host: `localhost`
   - Port: `5432`
   - Database: `postgres` (default database)
   - User: `postgres`
   - Password: `postgres`
   - Click **Test Connection** → **OK**

5. **Right-click on the connection** → **New** → **Query Console**

6. **Run the SQL commands**:
   ```sql
   CREATE DATABASE webtrak_user_db;
   CREATE DATABASE webtrak_project_db;
   CREATE DATABASE webtrak_allocation_db;
   CREATE DATABASE webtrak_leave_db;
   CREATE DATABASE webtrak_timelog_db;
   ```

## Verification

After creating the databases, verify they exist:

```sql
SELECT datname FROM pg_database WHERE datname LIKE 'webtrak%';
```

You should see:
- webtrak_user_db
- webtrak_project_db
- webtrak_allocation_db
- webtrak_leave_db
- webtrak_timelog_db

## Database Connection Details

Each service is configured to connect to its respective database:

| Service | Database | Port | Username | Password |
|---------|----------|------|----------|----------|
| user-service | webtrak_user_db | 5432 | postgres | postgres |
| project-service | webtrak_project_db | 5432 | postgres | postgres |
| allocation-service | webtrak_allocation_db | 5432 | postgres | postgres |
| leave-service | webtrak_leave_db | 5432 | postgres | postgres |
| timelog-service | webtrak_timelog_db | 5432 | postgres | postgres |

**Note**: Update the password in each service's `application.yml` if your PostgreSQL password is different.

## Troubleshooting

### If you get "permission denied" error:
- Make sure you're connected as the `postgres` superuser
- Or use a user with CREATEDB privilege

### If PostgreSQL is not running:
- Start PostgreSQL service:
  ```bash
  # Windows (as Administrator)
  net start postgresql-x64-XX
  
  # Or use Services app
  # Search for "postgresql" and start the service
  ```

### If connection fails:
- Check if PostgreSQL is listening on port 5432
- Verify username and password
- Check `pg_hba.conf` for authentication settings

