# DB Task 3 – Student, Owner & Owner Verification Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (3):** `student_profiles`, `owner_profiles`, `owner_verification_documents`

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| STUDENT_PROFILES : "1:1"
    USERS ||--o| OWNER_PROFILES : "1:1"
    OWNER_PROFILES ||--o{ OWNER_VERIFICATION_DOCUMENTS : "1:N submits"
    USERS ||--o{ OWNER_VERIFICATION_DOCUMENTS : "reviewed_by"
    USERS ||--o{ OWNER_PROFILES : "verified_by"

    STUDENT_PROFILES {
        BIGINT id PK
        BIGINT user_id UK,FK
        VARCHAR college_name
        VARCHAR course
        VARCHAR study_year
        VARCHAR gender
        DATE date_of_birth
        VARCHAR address
        VARCHAR profile_image
        DATETIME created_at
        DATETIME updated_at
    }
    OWNER_PROFILES {
        BIGINT id PK
        BIGINT user_id UK,FK
        VARCHAR owner_type
        VARCHAR business_name
        VARCHAR address
        VARCHAR verification_status
        BIGINT verified_by FK
        DATETIME verified_at
        VARCHAR rejection_reason
        DATETIME created_at
        DATETIME updated_at
    }
    OWNER_VERIFICATION_DOCUMENTS {
        BIGINT id PK
        BIGINT owner_id FK
        VARCHAR document_type
        VARCHAR document_name
        VARCHAR document_path
        VARCHAR verification_status
        VARCHAR rejection_reason
        BIGINT reviewed_by FK
        DATETIME reviewed_at
        DATETIME uploaded_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `student_profiles`
Stores student-specific academic and personal details linked `1:1` to `users`.
*(Note: Search preferences such as preferred city, budget, and amenities live in `student_preferences` in DB Task 6 to avoid duplication.)*

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_student_profiles_user_id`), `FK → users(id) ON DELETE CASCADE` |
| `college_name` | `VARCHAR(150)` | YES | `NULL` | Student's college/university name |
| `course` | `VARCHAR(100)` | YES | `NULL` | Degree/course (e.g., MSc Computer Science) |
| `study_year` | `VARCHAR(30)` | YES | `NULL` | Current academic year |
| `gender` | `VARCHAR(20)` | YES | `NULL` | Optional (`MALE`, `FEMALE`, `OTHER`, `PREFER_NOT_TO_SAY`) |
| `date_of_birth` | `DATE` | YES | `NULL` | Optional |
| `address` | `VARCHAR(255)` | YES | `NULL` | Current address |
| `profile_image` | `VARCHAR(500)` | YES | `NULL` | Safe storage path/URL (never raw file blob) |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `uk_student_profiles_user_id` (unique), `idx_student_profiles_college` (`college_name`).

---

### 2.2 `owner_profiles`
Stores property owner management details and **owner verification status** (strictly separate from `users.email_verified`).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_owner_profiles_user_id`), `FK → users(id) ON DELETE CASCADE` |
| `owner_type` | `VARCHAR(30)` | NO | `'INDIVIDUAL'` | `CHECK (owner_type IN ('INDIVIDUAL', 'BUSINESS'))` |
| `business_name` | `VARCHAR(150)` | YES | `NULL` | Optional for `INDIVIDUAL` owners |
| `address` | `VARCHAR(255)` | YES | `NULL` | Owner residential/business address |
| `verification_status` | `VARCHAR(30)` | NO | `'NOT_SUBMITTED'` | `CHECK (verification_status IN ('NOT_SUBMITTED', 'PENDING', 'UNDER_REVIEW', 'VERIFIED', 'REJECTED', 'MORE_INFO_REQUIRED', 'SUSPENDED'))` *(expanded per Verified Owner Program)* |
| `verified_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (Admin who finalized verification) |
| `verified_at` | `DATETIME` | YES | `NULL` | Timestamp when owner became `VERIFIED` |
| `rejection_reason` | `VARCHAR(500)` | YES | `NULL` | Admin feedback if `REJECTED` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `uk_owner_profiles_user_id` (unique), `idx_owner_profiles_verification_status` (`verification_status`), `idx_owner_profiles_verified_by` (`verified_by`).

---

### 2.3 `owner_verification_documents`
Stores metadata and protected storage references for identity/ownership verification documents submitted by owners.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `owner_id` | `BIGINT` | NO | – | `FK → owner_profiles(id) ON DELETE CASCADE` |
| `document_type` | `VARCHAR(50)` | NO | – | e.g., `IDENTITY_PROOF`, `OWNERSHIP_PROOF`, `AUTHORIZATION_LETTER`, `UTILITY_BILL`, `OTHER` |
| `document_name` | `VARCHAR(150)` | NO | – | Original display filename (sanitized) |
| `document_path` | `VARCHAR(500)` | NO | – | Protected server-generated storage path/key (UUID-based) |
| `verification_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED'))` |
| `rejection_reason` | `VARCHAR(500)` | YES | `NULL` | Admin reason if rejected |
| `reviewed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (Admin user ID) |
| `reviewed_at` | `DATETIME` | YES | `NULL` | Review timestamp |
| `uploaded_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Upload timestamp |

**Indexes:** `idx_owner_docs_owner_id` (`owner_id`), `idx_owner_docs_status` (`verification_status`), `idx_owner_docs_reviewed_by` (`reviewed_by`).

## 3. Owner Verification Workflow

```mermaid
flowchart TD
    A["Owner Registers"] --> B["Email Verification (users.email_verified)"]
    B --> C["Complete Owner Profile (NOT_SUBMITTED)"]
    C --> D["Upload Verification Documents (PENDING)"]
    D --> E["Admin Reviews Documents"]
    E --> F{"Decision"}
    F -->|"Verified"| G["Owner VERIFIED – Can Publish Valid Listings Directly"]
    F -->|"Rejected"| H["Owner REJECTED – Reason Shown, May Resubmit"]
```

- **Email verification ≠ Owner verification.**
- Verified owners can publish valid listings immediately; unverified owners require Admin listing approval.
- Admin makes the final verification decision; AI may only flag anomalies, never auto-approve/reject.

## 4. Refinements & Security Decisions Applied
1. **Added `verified_by` (nullable FK → `users.id`) on `owner_profiles`** to audit which Admin approved/verified the owner overall (in addition to per-document `reviewed_by`).
2. **File-storage security:** Raw files are stored in protected private storage outside `static/`, never as MySQL BLOBs. `document_path` uses a server-generated UUID path (never the raw user-supplied filename) to prevent path traversal and overwrites.
3. **Audit preservation:** `reviewed_by` and `verified_by` use `ON DELETE SET NULL` so verification history survives even if an Admin user is deleted.
4. **No duplicate preferences:** Student room-search preferences stay strictly in `student_preferences` (DB Task 6).
5. **Explicit constraints & indexes:** Added `CHECK` constraints for `owner_type` and `verification_status`, `UNIQUE (user_id)` for true 1:1 mappings, and queue-lookup indexes.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE student_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    college_name VARCHAR(150) NULL,
    course VARCHAR(100) NULL,
    study_year VARCHAR(30) NULL,
    gender VARCHAR(20) NULL,
    date_of_birth DATE NULL,
    address VARCHAR(255) NULL,
    profile_image VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_student_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_student_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_student_profiles_college (college_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE owner_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    owner_type VARCHAR(30) NOT NULL DEFAULT 'INDIVIDUAL',
    business_name VARCHAR(150) NULL,
    address VARCHAR(255) NULL,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'NOT_SUBMITTED',
    verified_by BIGINT NULL,
    verified_at DATETIME NULL,
    rejection_reason VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_owner_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_owner_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_owner_profiles_verified_by FOREIGN KEY (verified_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_owner_type CHECK (owner_type IN ('INDIVIDUAL', 'BUSINESS')),
    CONSTRAINT chk_owner_verification_status CHECK (verification_status IN ('NOT_SUBMITTED', 'PENDING', 'UNDER_REVIEW', 'VERIFIED', 'REJECTED', 'MORE_INFO_REQUIRED', 'SUSPENDED')),
    INDEX idx_owner_profiles_verification_status (verification_status),
    INDEX idx_owner_profiles_verified_by (verified_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE owner_verification_documents (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    document_name VARCHAR(150) NOT NULL,
    document_path VARCHAR(500) NOT NULL,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    rejection_reason VARCHAR(500) NULL,
    reviewed_by BIGINT NULL,
    reviewed_at DATETIME NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_owner_docs_owner FOREIGN KEY (owner_id) REFERENCES owner_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_owner_docs_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_owner_doc_status CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    INDEX idx_owner_docs_owner_id (owner_id),
    INDEX idx_owner_docs_status (verification_status),
    INDEX idx_owner_docs_reviewed_by (reviewed_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
