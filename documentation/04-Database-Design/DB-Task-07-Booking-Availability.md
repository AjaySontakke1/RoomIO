# DB Task 7 – Booking & Room Availability Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (2):** `bookings`, `booking_status_history`

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    STUDENT_PROFILES ||--o{ BOOKINGS : "1:N requests"
    ROOMS ||--o{ BOOKINGS : "1:N booked_for"
    BOOKINGS ||--o{ BOOKING_STATUS_HISTORY : "1:N tracks"
    USERS ||--o{ BOOKING_STATUS_HISTORY : "changed_by"

    BOOKINGS {
        BIGINT id PK
        BIGINT student_id FK
        BIGINT room_id FK
        BIGINT replaces_booking_id FK
        VARCHAR booking_reference UK
        DATE start_date
        DATE end_date
        INT occupants
        DECIMAL monthly_rent
        DECIMAL security_deposit
        DECIMAL advance_amount
        VARCHAR booking_status
        DATETIME payment_expires_at
        VARCHAR owner_remarks
        VARCHAR cancellation_reason
        DATETIME requested_at
        DATETIME approved_at
        DATETIME rejected_at
        DATETIME confirmed_at
        DATETIME cancelled_at
        DATETIME completed_at
        DATETIME created_at
        DATETIME updated_at
    }
    BOOKING_STATUS_HISTORY {
        BIGINT id PK
        BIGINT booking_id FK
        VARCHAR old_status
        VARCHAR new_status
        BIGINT changed_by FK
        VARCHAR remarks
        DATETIME changed_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `bookings`
Stores student booking requests and **financial term snapshots** (`monthly_rent`, `security_deposit`, `advance_amount`) so later room-price changes never alter existing agreements/bookings.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `replaces_booking_id` | `BIGINT` | YES | `NULL` | Self-referencing `FK → bookings(id) ON DELETE SET NULL` *(added per DB Task 11 – links replacement booking to outgoing booking)* |
| `booking_reference` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_bookings_reference`), human-readable ID (e.g., `RIO-BK-2026-0001`) |
| `start_date` | `DATE` | NO | – | Expected move-in date |
| `end_date` | `DATE` | YES | `NULL` | Expected move-out date (`NULL` = open-ended stay) |
| `occupants` | `INT` | NO | `1` | `CHECK (occupants >= 1)` |
| `monthly_rent` | `DECIMAL(12,2)` | NO | – | Snapshot at booking time; `CHECK (monthly_rent >= 0)` |
| `security_deposit` | `DECIMAL(12,2)` | NO | `0.00` | Snapshot at booking time; `CHECK (security_deposit >= 0)` |
| `advance_amount` | `DECIMAL(12,2)` | NO | `0.00` | Required advance payment; `CHECK (advance_amount >= 0)` |
| `booking_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (booking_status IN ('PENDING','APPROVED','REJECTED','PAYMENT_PENDING','CONFIRMED','CANCELLED','COMPLETED','EXPIRED'))` |
| `payment_expires_at` | `DATETIME` | YES | `NULL` | Deadline for advance payment while `PAYMENT_PENDING` |
| `owner_remarks` | `VARCHAR(500)` | YES | `NULL` | Optional owner approval/rejection note |
| `cancellation_reason` | `VARCHAR(500)` | YES | `NULL` | Optional student/owner cancellation reason |
| `requested_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Request creation timestamp |
| `approved_at` | `DATETIME` | YES | `NULL` | Owner approval timestamp |
| `rejected_at` | `DATETIME` | YES | `NULL` | Owner rejection timestamp |
| `confirmed_at` | `DATETIME` | YES | `NULL` | Confirmed after verified advance payment |
| `cancelled_at` | `DATETIME` | YES | `NULL` | Cancellation timestamp |
| `completed_at` | `DATETIME` | YES | `NULL` | Stay completion timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Record creation timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last update timestamp |

**Constraints & Indexes:**
- `CHECK (end_date IS NULL OR start_date < end_date)` (`chk_bookings_dates`)
- `uk_bookings_reference` (`booking_reference`)
- `idx_bookings_student_status` (`student_id`, `booking_status`)
- `idx_bookings_room_status_dates` (`room_id`, `booking_status`, `start_date`, `end_date`) — optimizes overlap & capacity queries
- `idx_bookings_payment_expiry` (`booking_status`, `payment_expires_at`) — optimizes expiry scheduler

---

### 2.2 `booking_status_history`
Append-only audit trail recording every booking lifecycle transition.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `booking_id` | `BIGINT` | NO | – | `FK → bookings(id) ON DELETE RESTRICT` |
| `old_status` | `VARCHAR(30)` | YES | `NULL` | Previous status (`NULL` on initial creation) |
| `new_status` | `VARCHAR(30)` | NO | – | New `booking_status` |
| `changed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (`NULL` allowed for automated expiry/webhook actions) |
| `remarks` | `VARCHAR(500)` | YES | `NULL` | Reason or note |
| `changed_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Transition timestamp |

**Indexes:** `idx_booking_history_booking_time` (`booking_id`, `changed_at`), `idx_booking_history_actor` (`changed_by`).

## 3. Booking Lifecycle State Diagram

```mermaid
stateDiagram-v2
    [*] --> PENDING : Student submits request
    PENDING --> REJECTED : Owner rejects
    PENDING --> CANCELLED : Student cancels
    PENDING --> EXPIRED : Request timeout
    PENDING --> APPROVED : Owner approves
    APPROVED --> PAYMENT_PENDING : Advance order created
    PAYMENT_PENDING --> CONFIRMED : Payment verified server-side
    PAYMENT_PENDING --> EXPIRED : payment_expires_at passed
    PAYMENT_PENDING --> CANCELLED : Student cancels
    CONFIRMED --> COMPLETED : Leave handover / stay ended
    CONFIRMED --> CANCELLED : Authorized cancellation
```

## 4. Date-Overlap & Double-Booking Prevention Rules

### 4.1 Exact Date-Overlap Condition (Handles Open-Ended Stays)
Two bookings `A` and `B` for the same `room_id` overlap when:
```sql
A.start_date < COALESCE(B.end_date, '9999-12-31')
AND B.start_date < COALESCE(A.end_date, '9999-12-31')
```
- Capacity-holding bookings: `booking_status = 'CONFIRMED'` **or** (`booking_status = 'PAYMENT_PENDING'` AND `payment_expires_at > NOW()`).
- Eligibility check: `SUM(overlapping.occupants) + new_booking.occupants <= rooms.capacity`.

### 4.2 Concurrency Locking Flow (Prevent Simultaneous Overbooking)
1. Start `@Transactional` database transaction.
2. Acquire pessimistic write lock on the target room row (`SELECT * FROM rooms WHERE id = ? FOR UPDATE` via `@Lock(LockModeType.PESSIMISTIC_WRITE)`).
3. Recheck `rooms.listing_status = 'PUBLISHED'`, `rooms.capacity`, and overlapping capacity-holding bookings.
4. Reject immediately if capacity is insufficient.
5. Otherwise insert/update booking, append `booking_status_history`, and synchronize `rooms.available_beds` & `rooms.availability_status`.
6. Commit transaction (releases row lock).

## 5. Refinements Applied During Finalization
1. **Added `payment_expires_at` (`DATETIME NULL`)** on `bookings` so abandoned checkout holds expire cleanly via `@Scheduled` job without permanently locking beds.
2. **Added `rejected_at` and `completed_at`** for complete lifecycle timestamp coverage.
3. **Defined explicit open-ended date-overlap SQL formula** using `COALESCE(end_date, '9999-12-31')` + `PAYMENT_PENDING` active-hold window.
4. **Specified MySQL InnoDB pessimistic row lock (`FOR UPDATE`)** + composite index `idx_bookings_room_status_dates` for safe concurrency.
5. **Protected history:** `ON DELETE RESTRICT` on `bookings` and `booking_status_history` foreign keys; nullable `changed_by` (`ON DELETE SET NULL`) for automated expiry/webhook transitions.

## 6. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    replaces_booking_id BIGINT NULL,
    booking_reference VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    occupants INT NOT NULL DEFAULT 1,
    monthly_rent DECIMAL(12,2) NOT NULL,
    security_deposit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    advance_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    booking_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_expires_at DATETIME NULL,
    owner_remarks VARCHAR(500) NULL,
    cancellation_reason VARCHAR(500) NULL,
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_at DATETIME NULL,
    rejected_at DATETIME NULL,
    confirmed_at DATETIME NULL,
    cancelled_at DATETIME NULL,
    completed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_bookings_reference UNIQUE (booking_reference),
    CONSTRAINT fk_bookings_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_replaces FOREIGN KEY (replaces_booking_id) REFERENCES bookings (id) ON DELETE SET NULL,
    CONSTRAINT chk_bookings_dates CHECK (end_date IS NULL OR start_date < end_date),
    CONSTRAINT chk_bookings_occupants CHECK (occupants >= 1),
    CONSTRAINT chk_bookings_rent CHECK (monthly_rent >= 0),
    CONSTRAINT chk_bookings_deposit CHECK (security_deposit >= 0),
    CONSTRAINT chk_bookings_advance CHECK (advance_amount >= 0),
    CONSTRAINT chk_bookings_status CHECK (booking_status IN ('PENDING', 'APPROVED', 'REJECTED', 'PAYMENT_PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'EXPIRED')),
    INDEX idx_bookings_student_status (student_id, booking_status),
    INDEX idx_bookings_room_status_dates (room_id, booking_status, start_date, end_date),
    INDEX idx_bookings_payment_expiry (booking_status, payment_expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    old_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    changed_by BIGINT NULL,
    remarks VARCHAR(500) NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_booking_history_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_history_changed_by FOREIGN KEY (changed_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_booking_history_booking_time (booking_id, changed_at),
    INDEX idx_booking_history_actor (changed_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
