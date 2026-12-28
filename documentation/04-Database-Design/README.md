# 04 – Database Design (MySQL 8.0)

RoomIO uses **MySQL 8.0** (`roomio_db`) with **Spring Data JPA (Hibernate)** and **UTF-8** encoding.

## Local Setup (No `.properties` Files Committed)
1. Do **not** commit `application.properties` or any `.properties` files to GitHub (all `*.properties` and `*.properties.example` files are gitignored).
2. Create `backend/src/main/resources/application.properties` locally using the template shown in [backend/README.md](../../backend/README.md).
3. Enter your local MySQL username and password (or set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables).

Optional manual SQL command:
```sql
CREATE DATABASE IF NOT EXISTS roomio_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## Schema Documentation Status
- High-level entity inventory is maintained in [PROJECT_MASTER_LOG.md](../../PROJECT_MASTER_LOG.md#6-planned-database-entity-inventory).
- Detailed table schemas, constraints, foreign keys, and indexes will be added module by module starting with Module 2.
