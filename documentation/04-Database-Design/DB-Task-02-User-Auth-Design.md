# DB Task 2 – User & Authentication Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (5):** `users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens`

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : assigned
    ROLES ||--o{ USER_ROLES : granted_to
    USERS ||--o{ EMAIL_VERIFICATION_TOKENS : has
    USERS ||--o{ PASSWORD_RESET_TOKENS : has

    USERS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR password_hash
        BOOLEAN email_verified
        VARCHAR account_status
        DATETIME created_at
        DATETIME updated_at
    }
    ROLES {
        BIGINT id PK
        VARCHAR role_name UK
        VARCHAR description
    }
    USER_ROLES {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT role_id FK
    }
    EMAIL_VERIFICATION_TOKENS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR token_hash UK
        DATETIME expiry_date
        BOOLEAN used
        DATETIME created_at
    }
    PASSWORD_RESET_TOKENS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR token_hash UK
        DATETIME expiry_date
        BOOLEAN used
        DATETIME created_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `users`
Central authentication table for **Students, Owners, and Admins** (single login model).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `full_name` | `VARCHAR(100)` | NO | – | Full display name |
| `email` | `VARCHAR(150)` | NO | – | `UNIQUE` (`uk_users_email`), stored lowercase |
| `phone` | `VARCHAR(15)` | YES | `NULL` | Mobile number (`VARCHAR(15)` supports `+91` format) |
| `password_hash` | `VARCHAR(255)` | NO | – | BCrypt hash only (never plain text; synced with `User.java`) |
| `email_verified` | `BOOLEAN` | NO | `FALSE` | Set to `TRUE` after valid email token verification |
| `account_status` | `VARCHAR(20)` | NO | `'PENDING'` | `CHECK (account_status IN ('PENDING', 'ACTIVE', 'BLOCKED'))` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Record creation time |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last modification time |

**Indexes:** `uk_users_email` (unique), `idx_users_phone` (`phone`, added in `User.java`), `idx_users_account_status` (`account_status`).

---

### 2.2 `roles`
Stores fixed system roles.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `role_name` | `VARCHAR(30)` | NO | – | `UNIQUE` (`uk_roles_name`), standardized Spring Security prefix |
| `description` | `VARCHAR(150)` | YES | `NULL` | Role description |

**Seed Data (Standardized Naming):**

| `id` | `role_name` | `description` |
|---|---|---|
| 1 | `ROLE_STUDENT` | Student account for room discovery, booking, and stay management |
| 2 | `ROLE_OWNER` | Property owner account for listings, tenants, rent, and maintenance |
| 3 | `ROLE_ADMIN` | Central administrator account for verification, moderation, and oversight |

---

### 2.3 `user_roles`
Join table mapping users to roles (`M:N`, supports clean future extensibility).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE CASCADE` |
| `role_id` | `BIGINT` | NO | – | `FK → roles(id) ON DELETE RESTRICT` |

**Constraints & Indexes:**
- `UNIQUE (user_id, role_id)` (`uk_user_roles_user_role`) — prevents duplicate role assignments.
- `idx_user_roles_role_id` (`role_id`).

---

### 2.4 `email_verification_tokens`
Single-use, expiring tokens for mandatory email verification.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE CASCADE` |
| `token_hash` | `VARCHAR(255)` | NO | – | `UNIQUE` (`uk_email_verify_token_hash`) – store SHA-256 hash of raw token |
| `expiry_date` | `DATETIME` | NO | – | Expiration timestamp |
| `used` | `BOOLEAN` | NO | `FALSE` | Single-use flag |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Token creation time |

**Indexes:** `uk_email_verify_token_hash` (unique), `idx_email_verify_user_id` (`user_id`), `idx_email_verify_expiry` (`expiry_date`).

---

### 2.5 `password_reset_tokens`
Single-use, expiring tokens for forgot/reset password flow.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE CASCADE` |
| `token_hash` | `VARCHAR(255)` | NO | – | `UNIQUE` (`uk_pwd_reset_token_hash`) – store SHA-256 hash of raw token |
| `expiry_date` | `DATETIME` | NO | – | Expiration timestamp |
| `used` | `BOOLEAN` | NO | `FALSE` | Single-use flag |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Token creation time |

**Indexes:** `uk_pwd_reset_token_hash` (unique), `idx_pwd_reset_user_id` (`user_id`), `idx_pwd_reset_expiry` (`expiry_date`).

## 3. Refinements Applied During Finalization
1. **Standardized role names:** Resolved mismatch between `STUDENT` and `ROLE_STUDENT` by adopting `ROLE_STUDENT`, `ROLE_OWNER`, `ROLE_ADMIN` everywhere (matches Spring Security `hasRole(...)` convention).
2. **Token hashing consistency:** Upgraded `email_verification_tokens` from raw `token` to `token_hash` (matching `password_reset_tokens`) so leaked DB rows cannot be replayed.
3. **Database-level constraints:** Added `NOT NULL`, `DEFAULT`, `CHECK` on `account_status`, `ON DELETE` rules, and lookup indexes.
4. **Account status transition:** New public accounts start as `PENDING` (`email_verified = FALSE`), move to `ACTIVE` upon verification, and can be set to `BLOCKED` by Admin.

## 4. Security Rules Enforced
- Unique emails (normalized to lowercase before insert/lookup).
- Passwords stored only as BCrypt hashes; never exposed in API DTOs.
- Blocked users cannot log in; unverified users cannot access protected endpoints.
- Verification/reset tokens are single-use, expiring, hashed at rest, and never returned in API responses.
- Admin accounts are created via controlled setup/admin process — never via public registration.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(15) NULL,
    password VARCHAR(255) NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    account_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_account_status CHECK (account_status IN ('PENDING', 'ACTIVE', 'BLOCKED')),
    INDEX idx_users_account_status (account_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(30) NOT NULL,
    description VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_roles_name UNIQUE (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_roles_user_role UNIQUE (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT,
    INDEX idx_user_roles_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE email_verification_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expiry_date DATETIME NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_email_verify_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_email_verify_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_email_verify_user_id (user_id),
    INDEX idx_email_verify_expiry (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expiry_date DATETIME NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_pwd_reset_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_pwd_reset_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_pwd_reset_user_id (user_id),
    INDEX idx_pwd_reset_expiry (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
