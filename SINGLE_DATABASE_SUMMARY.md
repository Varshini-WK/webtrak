# Single Database Configuration Summary

## ✅ Changes Made

### 1. Database Configuration
- **Single Database**: All services now use `webtrak` database
- **Schema Separation**: Each service uses its own schema:
  - `auth` - auth-service
  - `users` - user-service
  - `projects` - project-service
  - `allocations` - allocation-service
  - `leaves` - leave-service
  - `timelogs` - timelog-service

### 2. Updated Files

#### Database Creation
- ✅ `create-database.sql` - Creates single database with schemas
- ❌ `create-databases.sql` - Old file (can be deleted)

#### Service Configurations
- ✅ `auth-service/src/main/resources/application.yml` - Added database config
- ✅ `auth-service/pom.xml` - Added JPA and PostgreSQL dependencies
- ✅ `user-service/src/main/resources/application.yml` - Updated to use `webtrak` database
- ✅ `project-service/src/main/resources/application.yml` - Updated to use `webtrak` database
- ✅ `allocation-service/src/main/resources/application.yml` - Updated to use `webtrak` database
- ✅ `leave-service/src/main/resources/application.yml` - Updated to use `webtrak` database
- ✅ `timelog-service/src/main/resources/application.yml` - Updated to use `webtrak` database

#### JWT Secret
- ✅ All services now use the same JWT secret for token validation

## 📋 Setup Steps

### Step 1: Create Database
```sql
-- Run create-database.sql
CREATE DATABASE webtrak;
\c webtrak;
CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS users;
CREATE SCHEMA IF NOT EXISTS projects;
CREATE SCHEMA IF NOT EXISTS allocations;
CREATE SCHEMA IF NOT EXISTS leaves;
CREATE SCHEMA IF NOT EXISTS timelogs;
```

### Step 2: Update Maven Dependencies
- **auth-service**: Reload Maven project (JPA dependencies added)

### Step 3: Start Services
- All services will automatically create tables in their respective schemas
- Hibernate `ddl-auto: update` handles table creation

## 🔍 Verification

### Check Database Connection
Each service should connect to:
```
jdbc:postgresql://localhost:5432/webtrak
```

### Check Schema Usage
Each service uses:
- auth-service → `auth` schema
- user-service → `users` schema
- project-service → `projects` schema
- allocation-service → `allocations` schema
- leave-service → `leaves` schema
- timelog-service → `timelogs` schema

### Verify Tables Created
```sql
\c webtrak;

-- Check users schema
SELECT table_name FROM information_schema.tables WHERE table_schema = 'users';

-- Check projects schema
SELECT table_name FROM information_schema.tables WHERE table_schema = 'projects';

-- And so on for other schemas...
```

## ⚠️ Important Notes

1. **Schema Isolation**: Tables are separated by schema, so no conflicts
2. **Auto Table Creation**: Hibernate creates tables on first startup
3. **JWT Secret**: All services must use the same secret (already configured)
4. **Connection Pooling**: Each service has its own connection pool
5. **Backup**: Backup single `webtrak` database for all data

## 🚀 Benefits

✅ **Simplified Setup** - One database instead of 6
✅ **Easier Management** - Single backup/restore
✅ **Easier Development** - No database switching
✅ **Schema Separation** - Logical isolation maintained
✅ **Future Flexibility** - Can migrate to separate databases later

## 📝 Configuration Summary

| Service | Database | Schema | Port |
|---------|----------|--------|------|
| auth-service | webtrak | auth | 8087 |
| user-service | webtrak | users | 8081 |
| project-service | webtrak | projects | 8082 |
| allocation-service | webtrak | allocations | 8083 |
| leave-service | webtrak | leaves | 8084 |
| timelog-service | webtrak | timelogs | 8085 |

All services are now configured to use the single `webtrak` database! 🎉

