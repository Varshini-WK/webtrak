-- WebTrak Single Database Creation Script
-- Run this script as PostgreSQL superuser (postgres)

-- Create single database for all microservices
CREATE DATABASE webtrak;

-- Connect to webtrak database
\c webtrak;

-- Create schemas for each microservice (for logical separation)
-- REFACTORED: Consolidated schemas for merged services
CREATE SCHEMA IF NOT EXISTS auth;      -- auth-service
CREATE SCHEMA IF NOT EXISTS admin;      -- admin-service (users, projects, allocations)
CREATE SCHEMA IF NOT EXISTS employee;   -- employee-service (leaves, timelogs)

-- Grant privileges (optional - adjust as needed)
GRANT ALL PRIVILEGES ON DATABASE webtrak TO postgres;
GRANT ALL ON SCHEMA auth TO postgres;
GRANT ALL ON SCHEMA admin TO postgres;
GRANT ALL ON SCHEMA employee TO postgres;

-- Verify database and schemas were created
SELECT datname FROM pg_database WHERE datname = 'webtrak';
SELECT schema_name FROM information_schema.schemata WHERE schema_name IN ('auth', 'admin', 'employee');

