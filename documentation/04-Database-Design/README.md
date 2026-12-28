# 04 – Database Design (MySQL 8.0)

RoomIO uses **MySQL 8.0** (`roomio_db`) with **Spring Data JPA (Hibernate)** and **UTF-8** encoding.

## Local Setup (Secure – No Secrets Committed)
1. Copy `backend/src/main/resources/application-local.properties.example` to `backend/src/main/resources/application-local.properties` (this file is gitignored).
2. Enter your local MySQL username and password.
3. Start the backend — `createDatabaseIfNotExist=true` automatically creates `roomio_db` on first successful connection.

Optional manual SQL command (if preferred):
```sql
CREATE DATABASE IF NOT EXISTS roomio_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## Schema Documentation Status
- High-level entity inventory is maintained in [PROJECT_MASTER_LOG.md](../../PROJECT_MASTER_LOG.md#6-planned-database-entity-inventory).
- Detailed table schemas, constraints, foreign keys, and indexes will be added module by module starting with Module 2 (`users`, `email_verification_tokens`, `password_reset_tokens`).
