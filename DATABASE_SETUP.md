# Database Setup Guide

## Single Database Architecture

All WebTrak microservices now use a **single PostgreSQL database** named `webtrak` with **separate schemas** for logical separation.

### Database Structure

```
webtrak (Database)
├── auth (Schema)          - auth-service tables
├── users (Schema)         - user-service tables
├── projects (Schema)       - project-service tables
├── allocations (Schema)   - allocation-service tables
├── leaves (Schema)        - leave-service tables
└── timelogs (Schema)      - timelog-service tables
```

## Setup Instructions

### Step 1: Create Database and Schemas

1. **Open PostgreSQL** (pgAdmin or psql command line)

2. **Run the SQL script**:
   ```sql
   -- File: create-database.sql
   CREATE DATABASE webtrak;
   
   \c webtrak;
   
   CREATE SCHEMA IF NOT EXISTS auth;
   CREATE SCHEMA IF NOT EXISTS users;
   CREATE SCHEMA IF NOT EXISTS projects;
   CREATE SCHEMA IF NOT EXISTS allocations;
   CREATE SCHEMA IF NOT EXISTS leaves;
   CREATE SCHEMA IF NOT EXISTS timelogs;
   ```

3. **Or use psql command line**:
   ```bash
   psql -U postgres -f create-database.sql
   ```

### Step 2: Verify Database Creation

```sql
-- Connect to webtrak database
\c webtrak;

-- Check database exists
SELECT datname FROM pg_database WHERE datname = 'webtrak';

-- Check schemas exist
SELECT schema_name 
FROM information_schema.schemata 
WHERE schema_name IN ('auth', 'users', 'projects', 'allocations', 'leaves', 'timelogs');
```

### Step 3: Configuration

All services are already configured to use:
- **Database**: `webtrak`
- **Username**: `postgres`
- **Password**: `postgres`
- **Schemas**: Each service uses its own schema

### Service Schema Mapping

| Service | Schema | Tables |
|---------|--------|--------|
| **auth-service** | `auth` | (Future: auth tokens, sessions) |
| **user-service** | `users` | `user` |
| **project-service** | `projects` | `project` |
| **allocation-service** | `allocations` | `allocation` |
| **leave-service** | `leaves` | `leave_request`, `leave_balance`, `leave_transaction`, `leave_approval` |
| **timelog-service** | `timelogs` | `time_log` |

## Benefits of Single Database

✅ **Simplified Setup** - One database to manage
✅ **Easier Backup** - Single backup for all data
✅ **Cross-Service Queries** - Can query across services if needed
✅ **Schema Separation** - Logical separation maintained
✅ **Easier Development** - No need to switch databases

## Important Notes

1. **Schema Isolation**: Each service uses its own schema, so tables won't conflict
2. **Hibernate DDL**: All services use `ddl-auto: update` - tables are created automatically
3. **Connection Pooling**: Each service has its own connection pool
4. **Future Scaling**: Can easily migrate to separate databases later if needed

## Troubleshooting

### Issue: "Schema does not exist"
**Solution**: Run the `create-database.sql` script to create all schemas

### Issue: "Connection refused"
**Solution**: 
- Check PostgreSQL is running
- Verify connection details in `application.yml`
- Check firewall settings

### Issue: "Permission denied"
**Solution**: 
- Grant privileges: `GRANT ALL ON SCHEMA <schema_name> TO postgres;`
- Or run as postgres superuser

### Issue: "Table already exists"
**Solution**: 
- This is normal if you've run the service before
- Hibernate will update existing tables
- Or drop and recreate: `DROP SCHEMA <schema_name> CASCADE; CREATE SCHEMA <schema_name>;`

## Migration from Separate Databases

If you previously used separate databases:

1. **Export data** from old databases (if any)
2. **Create new single database** using `create-database.sql`
3. **Update all services** (already done in code)
4. **Restart services** - Tables will be created automatically
5. **Import data** if needed

## Verification

After starting all services, verify tables are created:

```sql
-- Connect to webtrak database
\c webtrak;

-- Check users schema tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'users';

-- Check projects schema tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'projects';

-- Check allocations schema tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'allocations';

-- Check leaves schema tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'leaves';

-- Check timelogs schema tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'timelogs';
```

## Summary

✅ **Single Database**: `webtrak`
✅ **Schema Separation**: Each service has its own schema
✅ **Auto Table Creation**: Hibernate creates tables automatically
✅ **Easy Management**: One database to backup and manage

All services are configured and ready to use the single database!

