# DB Task 10 – Complaints & Maintenance Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (4):** `complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history`
> *(Added `complaint_status_history` per recommended refinement — updated total planned tables from 46 to 47.)*

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    BOOKINGS ||--o{ COMPLAINTS : "1:N raises"
    STUDENT_PROFILES ||--o{ COMPLAINTS : "1:N submits"
    ROOMS ||--o{ COMPLAINTS : "1:N has"
    COMPLAINTS ||--o{ COMPLAINT_IMAGES : "1:N attaches"
    COMPLAINTS ||--o{ COMPLAINT_STATUS_HISTORY : "1:N tracks"
    COMPLAINTS ||--o{ MAINTENANCE_RECORDS : "0..1:N triggers"
    ROOMS ||--o{ MAINTENANCE_RECORDS : "1:N serviced"
    USERS ||--o{ MAINTENANCE_RECORDS : "assigned_to (optional)"
    USERS ||--o{ COMPLAINT_STATUS_HISTORY : "changed_by"

    COMPLAINTS {
        BIGINT id PK
        VARCHAR complaint_reference UK
        BIGINT booking_id FK
        BIGINT student_id FK
        BIGINT room_id FK
        VARCHAR title
        TEXT description
        VARCHAR category
        VARCHAR priority
        VARCHAR complaint_status
        TEXT owner_remarks
        TEXT resolution_description
        DATETIME reported_at
        DATETIME assigned_at
        DATETIME resolved_at
        DATETIME closed_at
        DATETIME created_at
        DATETIME updated_at
    }
    COMPLAINT_IMAGES {
        BIGINT id PK
        BIGINT complaint_id FK
        VARCHAR image_name
        VARCHAR image_path
        VARCHAR content_type
        BIGINT file_size
        DATETIME uploaded_at
    }
    MAINTENANCE_RECORDS {
        BIGINT id PK
        BIGINT complaint_id FK
        BIGINT room_id FK
        BIGINT assigned_to FK
        VARCHAR external_vendor_name
        VARCHAR maintenance_title
        TEXT work_description
        VARCHAR maintenance_status
        DECIMAL estimated_cost
        DECIMAL actual_cost
        DATETIME scheduled_at
        DATETIME started_at
        DATETIME completed_at
        DATETIME created_at
        DATETIME updated_at
    }
    COMPLAINT_STATUS_HISTORY {
        BIGINT id PK
        BIGINT complaint_id FK
        VARCHAR old_status
        VARCHAR new_status
        BIGINT changed_by FK
        VARCHAR remarks
        DATETIME changed_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `complaints`
Main student maintenance complaint table. AI category/priority suggestions live separately in `ai_complaint_analyses` (DB Task 13); **the owner decides final `category` and `priority`**.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `complaint_reference` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_complaints_reference`), e.g., `ROOMIO-CMP-0001` |
| `booking_id` | `BIGINT` | NO | – | `FK → bookings(id) ON DELETE RESTRICT` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `title` | `VARCHAR(150)` | NO | – | Short complaint summary |
| `description` | `TEXT` | NO | – | Detailed problem description |
| `category` | `VARCHAR(50)` | NO | – | `CHECK (category IN ('PLUMBING','ELECTRICAL','INTERNET','FURNITURE','CLEANING','AC','OTHER'))` |
| `priority` | `VARCHAR(20)` | NO | `'MEDIUM'` | `CHECK (priority IN ('LOW','MEDIUM','HIGH','URGENT'))` |
| `complaint_status` | `VARCHAR(30)` | NO | `'OPEN'` | `CHECK (complaint_status IN ('OPEN','ASSIGNED','IN_PROGRESS','ON_HOLD','RESOLVED','CLOSED','REJECTED'))` |
| `owner_remarks` | `TEXT` | YES | `NULL` | Owner note / hold reason / rejection explanation |
| `resolution_description` | `TEXT` | YES | `NULL` | Work completed summary |
| `reported_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Submission timestamp |
| `assigned_at` | `DATETIME` | YES | `NULL` | Owner assignment timestamp |
| `resolved_at` | `DATETIME` | YES | `NULL` | Resolution timestamp |
| `closed_at` | `DATETIME` | YES | `NULL` | Closure timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last update timestamp |

**Indexes:** `uk_complaints_reference` (unique), `idx_complaints_student_status` (`student_id`, `complaint_status`), `idx_complaints_room_status` (`room_id`, `complaint_status`), `idx_complaints_booking_id` (`booking_id`), `idx_complaints_priority_status` (`priority`, `complaint_status`).

---

### 2.2 `complaint_images`
Stores metadata and protected storage references for complaint photo evidence (no BLOBs in MySQL).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `complaint_id` | `BIGINT` | NO | – | `FK → complaints(id) ON DELETE CASCADE` |
| `image_name` | `VARCHAR(150)` | NO | – | Sanitized original filename |
| `image_path` | `VARCHAR(500)` | NO | – | Server-generated UUID path in private storage |
| `content_type` | `VARCHAR(100)` | NO | – | Validated image MIME type (e.g., `image/jpeg`, `image/png`) |
| `file_size` | `BIGINT` | NO | – | File size in bytes; `CHECK (file_size > 0)` |
| `uploaded_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Upload timestamp |

**Indexes:** `idx_complaint_images_complaint_id` (`complaint_id`).

---

### 2.3 `maintenance_records`
Tracks actual repair or preventive maintenance work performed on a room.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `complaint_id` | `BIGINT` | YES | `NULL` | `FK → complaints(id) ON DELETE RESTRICT` (nullable to support preventive/general room maintenance) |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `assigned_to` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (optional RoomIO account) |
| `external_vendor_name` | `VARCHAR(100)` | YES | `NULL` | Optional name/contact note for external electrician/plumber without a RoomIO account |
| `maintenance_title` | `VARCHAR(150)` | NO | – | Work summary |
| `work_description` | `TEXT` | YES | `NULL` | Detailed work notes |
| `maintenance_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (maintenance_status IN ('PENDING','SCHEDULED','IN_PROGRESS','COMPLETED','CANCELLED'))` |
| `estimated_cost` | `DECIMAL(12,2)` | YES | `NULL` | `CHECK (estimated_cost IS NULL OR estimated_cost >= 0)` |
| `actual_cost` | `DECIMAL(12,2)` | YES | `NULL` | `CHECK (actual_cost IS NULL OR actual_cost >= 0)` |
| `scheduled_at` | `DATETIME` | YES | `NULL` | Planned service time |
| `started_at` | `DATETIME` | YES | `NULL` | Actual start time |
| `completed_at` | `DATETIME` | YES | `NULL` | Actual completion time (`>= started_at` when both present) |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last update timestamp |

**Constraints & Indexes:**
- `CHECK (completed_at IS NULL OR started_at IS NULL OR completed_at >= started_at)`
- `idx_maintenance_room_status` (`room_id`, `maintenance_status`)
- `idx_maintenance_complaint_id` (`complaint_id`)
- `idx_maintenance_assigned_to` (`assigned_to`)

---

### 2.4 `complaint_status_history` *(Added Refinement)*
Append-only audit trail preserving every complaint status transition (mirrors `booking_status_history`).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `complaint_id` | `BIGINT` | NO | – | `FK → complaints(id) ON DELETE RESTRICT` |
| `old_status` | `VARCHAR(30)` | YES | `NULL` | Previous status (`NULL` on initial creation) |
| `new_status` | `VARCHAR(30)` | NO | – | New `complaint_status` |
| `changed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` |
| `remarks` | `VARCHAR(500)` | YES | `NULL` | Reason or note |
| `changed_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Change timestamp |

**Indexes:** `idx_complaint_history_complaint_time` (`complaint_id`, `changed_at`), `idx_complaint_history_actor` (`changed_by`).

## 3. Complaint Lifecycle State Diagram

```mermaid
stateDiagram-v2
    [*] --> OPEN : Student submits complaint
    OPEN --> ASSIGNED : Owner accepts
    OPEN --> REJECTED : Invalid / out-of-scope
    ASSIGNED --> IN_PROGRESS : Work starts
    ASSIGNED --> ON_HOLD : Waiting for parts/vendor
    IN_PROGRESS --> ON_HOLD : Paused with reason
    ON_HOLD --> IN_PROGRESS : Work resumed
    IN_PROGRESS --> RESOLVED : Owner marks fixed
    RESOLVED --> CLOSED : Student confirms / formal close
    RESOLVED --> IN_PROGRESS : Reopened if issue persists
```

## 4. Refinements Applied During Finalization
1. **Added `complaint_status_history`** (append-only audit table) to track every complaint transition, actor, and timestamp.
2. **Made `maintenance_records.complaint_id` nullable** so preventive/general room maintenance (painting, routine AC service) can be tracked without fabricating a student complaint.
3. **Added `external_vendor_name`** on `maintenance_records` so external electricians/plumbers don't need RoomIO user accounts.
4. **Added `CHECK` constraints** on categories, priorities, statuses, `file_size > 0`, non-negative costs, and `completed_at >= started_at`.
5. **AI boundary:** Suggestions stored separately in `ai_complaint_analyses` (DB Task 13); owner holds final control.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE complaints (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_reference VARCHAR(50) NOT NULL,
    booking_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    complaint_status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    owner_remarks TEXT NULL,
    resolution_description TEXT NULL,
    reported_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_at DATETIME NULL,
    resolved_at DATETIME NULL,
    closed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_complaints_reference UNIQUE (complaint_reference),
    CONSTRAINT fk_complaints_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT chk_complaints_category CHECK (category IN ('PLUMBING', 'ELECTRICAL', 'INTERNET', 'FURNITURE', 'CLEANING', 'AC', 'OTHER')),
    CONSTRAINT chk_complaints_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    CONSTRAINT chk_complaints_status CHECK (complaint_status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'ON_HOLD', 'RESOLVED', 'CLOSED', 'REJECTED')),
    INDEX idx_complaints_student_status (student_id, complaint_status),
    INDEX idx_complaints_room_status (room_id, complaint_status),
    INDEX idx_complaints_booking_id (booking_id),
    INDEX idx_complaints_priority_status (priority, complaint_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE complaint_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    image_name VARCHAR(150) NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_complaint_images_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON DELETE CASCADE,
    CONSTRAINT chk_complaint_images_size CHECK (file_size > 0),
    INDEX idx_complaint_images_complaint_id (complaint_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE maintenance_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NULL,
    room_id BIGINT NOT NULL,
    assigned_to BIGINT NULL,
    external_vendor_name VARCHAR(100) NULL,
    maintenance_title VARCHAR(150) NOT NULL,
    work_description TEXT NULL,
    maintenance_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    estimated_cost DECIMAL(12,2) NULL,
    actual_cost DECIMAL(12,2) NULL,
    scheduled_at DATETIME NULL,
    started_at DATETIME NULL,
    completed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_maintenance_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON DELETE RESTRICT,
    CONSTRAINT fk_maintenance_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_maintenance_assigned_to FOREIGN KEY (assigned_to) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_maintenance_status CHECK (maintenance_status IN ('PENDING', 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_maintenance_est_cost CHECK (estimated_cost IS NULL OR estimated_cost >= 0),
    CONSTRAINT chk_maintenance_act_cost CHECK (actual_cost IS NULL OR actual_cost >= 0),
    CONSTRAINT chk_maintenance_dates CHECK (completed_at IS NULL OR started_at IS NULL OR completed_at >= started_at),
    INDEX idx_maintenance_room_status (room_id, maintenance_status),
    INDEX idx_maintenance_complaint_id (complaint_id),
    INDEX idx_maintenance_assigned_to (assigned_to)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE complaint_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    old_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    changed_by BIGINT NULL,
    remarks VARCHAR(500) NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_complaint_history_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON DELETE RESTRICT,
    CONSTRAINT fk_complaint_history_changed_by FOREIGN KEY (changed_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_complaint_history_complaint_time (complaint_id, changed_at),
    INDEX idx_complaint_history_actor (changed_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
