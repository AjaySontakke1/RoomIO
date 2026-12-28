# DB Task 5 – Listing Approval, Audit & Reported Listings Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (3):** `listing_approvals`, `listing_audit_logs`, `reported_listings`
> **Cross-task update:** Added `listing_status` column to `rooms` in [DB-Task-04-Property-Room-Amenities.md](DB-Task-04-Property-Room-Amenities.md) to separate current listing state from approval history.

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    ROOMS ||--o{ LISTING_APPROVALS : "1:N history"
    ROOMS ||--o{ LISTING_AUDIT_LOGS : "1:N timeline"
    ROOMS ||--o{ REPORTED_LISTINGS : "1:N reports"
    USERS ||--o{ LISTING_APPROVALS : "submitted_by / reviewed_by"
    USERS ||--o{ LISTING_AUDIT_LOGS : "performed_by"
    USERS ||--o{ REPORTED_LISTINGS : "reported_by / reviewed_by"

    LISTING_APPROVALS {
        BIGINT id PK
        BIGINT room_id FK
        BIGINT submitted_by FK
        BIGINT reviewed_by FK
        VARCHAR approval_mode
        VARCHAR approval_status
        DATETIME submission_date
        DATETIME reviewed_at
        VARCHAR rejection_reason
        VARCHAR admin_remarks
    }
    LISTING_AUDIT_LOGS {
        BIGINT id PK
        BIGINT room_id FK
        BIGINT performed_by FK
        VARCHAR action
        VARCHAR old_status
        VARCHAR new_status
        VARCHAR remarks
        DATETIME created_at
    }
    REPORTED_LISTINGS {
        BIGINT id PK
        BIGINT room_id FK
        BIGINT reported_by FK
        VARCHAR reason
        TEXT description
        VARCHAR report_status
        BIGINT reviewed_by FK
        VARCHAR admin_remarks
        DATETIME created_at
        DATETIME reviewed_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `listing_approvals`
Preserves full submission and approval **history** for every room listing (never overwrites prior review rows when resubmitted).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `submitted_by` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `reviewed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (NULL while pending or when auto-published by verified owner) |
| `approval_mode` | `VARCHAR(30)` | NO | `'ADMIN_REVIEW'` | `CHECK (approval_mode IN ('AUTO_VERIFIED_OWNER', 'ADMIN_REVIEW'))` |
| `approval_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED'))` |
| `submission_date` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Submission timestamp |
| `reviewed_at` | `DATETIME` | YES | `NULL` | Review/decision timestamp |
| `rejection_reason` | `VARCHAR(500)` | YES | `NULL` | Required in service when `REJECTED` |
| `admin_remarks` | `VARCHAR(500)` | YES | `NULL` | Optional internal/owner note |

**Indexes:** `idx_listing_approvals_room_id` (`room_id`), `idx_listing_approvals_status_date` (`approval_status`, `submission_date`), `idx_listing_approvals_reviewed_by` (`reviewed_by`).

---

### 2.2 `listing_audit_logs`
Append-only audit trail recording every important listing lifecycle event (no edits/deletes allowed in normal app flows).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `performed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (NULL allowed only for automated system actions) |
| `action` | `VARCHAR(50)` | NO | – | e.g., `CREATED`, `SUBMITTED`, `AUTO_PUBLISHED`, `APPROVED`, `REJECTED`, `UPDATED`, `UNPUBLISHED`, `SUSPENDED`, `REINSTATED` |
| `old_status` | `VARCHAR(30)` | YES | `NULL` | Previous `rooms.listing_status` |
| `new_status` | `VARCHAR(30)` | YES | `NULL` | New `rooms.listing_status` |
| `remarks` | `VARCHAR(500)` | YES | `NULL` | Human/system explanation |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Event timestamp |

**Indexes:** `idx_listing_audit_room_time` (`room_id`, `created_at`), `idx_listing_audit_actor` (`performed_by`).

---

### 2.3 `reported_listings`
Stores student/user reports for suspicious or misleading room listings.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `reported_by` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `reason` | `VARCHAR(100)` | NO | – | e.g., `FAKE_PHOTOS`, `WRONG_RENT`, `WRONG_LOCATION`, `DUPLICATE_LISTING`, `MISLEADING_FACILITIES`, `SCAM_SUSPECTED`, `OTHER` |
| `description` | `TEXT` | YES | `NULL` | Detailed report explanation |
| `report_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (report_status IN ('PENDING', 'UNDER_REVIEW', 'RESOLVED', 'DISMISSED'))` |
| `reviewed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (Admin user) |
| `admin_remarks` | `VARCHAR(500)` | YES | `NULL` | Admin outcome note |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Report timestamp |
| `reviewed_at` | `DATETIME` | YES | `NULL` | Resolution timestamp |

**Indexes:** `idx_reported_listings_room_id` (`room_id`), `idx_reported_listings_status_date` (`report_status`, `created_at`), `idx_reported_listings_reporter` (`reported_by`).

## 3. Listing Status Transitions (`rooms.listing_status`)

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> PUBLISHED : Verified owner + valid listing (AUTO_VERIFIED_OWNER)
    DRAFT --> PENDING_APPROVAL : Unverified owner submits (ADMIN_REVIEW)
    PENDING_APPROVAL --> PUBLISHED : Admin approves
    PENDING_APPROVAL --> REJECTED : Admin rejects
    REJECTED --> PENDING_APPROVAL : Unverified owner corrects & resubmits
    REJECTED --> PUBLISHED : Verified owner corrects & republishes
    PUBLISHED --> UNPUBLISHED : Owner temporarily hides listing
    UNPUBLISHED --> PUBLISHED : Owner republishes (if valid & permitted)
    PUBLISHED --> SUSPENDED : Admin suspends (policy/report violation)
    SUSPENDED --> PUBLISHED : Admin reinstates
```

## 4. Refinements Applied During Finalization
1. **Added `rooms.listing_status` in DB Task 4** (`DRAFT`, `PENDING_APPROVAL`, `PUBLISHED`, `REJECTED`, `UNPUBLISHED`, `SUSPENDED`) so current status is fast to query while `listing_approvals` preserves full historical reviews.
2. **Added `approval_mode` on `listing_approvals`** (`AUTO_VERIFIED_OWNER` vs `ADMIN_REVIEW`) to directly audit the hybrid approval policy.
3. **Allowed nullable `performed_by` on `listing_audit_logs`** for automated system events while keeping `ON DELETE SET NULL` to preserve history.
4. **Business rule:** Reports **never** automatically unpublish a listing; backend should block duplicate active reports (`PENDING`/`UNDER_REVIEW`) from the same reporter on the same room.
5. **AI boundary:** AI listing risk flags (`ai_analyses`, DB Task 13) inform human review and never auto-approve/reject.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE listing_approvals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    submitted_by BIGINT NOT NULL,
    reviewed_by BIGINT NULL,
    approval_mode VARCHAR(30) NOT NULL DEFAULT 'ADMIN_REVIEW',
    approval_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    submission_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL,
    rejection_reason VARCHAR(500) NULL,
    admin_remarks VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_listing_approvals_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_listing_approvals_submitted_by FOREIGN KEY (submitted_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_listing_approvals_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_listing_approval_mode CHECK (approval_mode IN ('AUTO_VERIFIED_OWNER', 'ADMIN_REVIEW')),
    CONSTRAINT chk_listing_approval_status CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED')),
    INDEX idx_listing_approvals_room_id (room_id),
    INDEX idx_listing_approvals_status_date (approval_status, submission_date),
    INDEX idx_listing_approvals_reviewed_by (reviewed_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE listing_audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    performed_by BIGINT NULL,
    action VARCHAR(50) NOT NULL,
    old_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NULL,
    remarks VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_listing_audit_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_listing_audit_performed_by FOREIGN KEY (performed_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_listing_audit_room_time (room_id, created_at),
    INDEX idx_listing_audit_actor (performed_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reported_listings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    reported_by BIGINT NOT NULL,
    reason VARCHAR(100) NOT NULL,
    description TEXT NULL,
    report_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    reviewed_by BIGINT NULL,
    admin_remarks VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reported_listings_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reported_listings_reporter FOREIGN KEY (reported_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reported_listings_reviewer FOREIGN KEY (reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_reported_listing_status CHECK (report_status IN ('PENDING', 'UNDER_REVIEW', 'RESOLVED', 'DISMISSED')),
    INDEX idx_reported_listings_room_id (room_id),
    INDEX idx_reported_listings_status_date (report_status, created_at),
    INDEX idx_reported_listings_reporter (reported_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
