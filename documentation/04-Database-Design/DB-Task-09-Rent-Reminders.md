# DB Task 9 – Monthly Rent & Rent Reminders Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (2):** `rents`, `rent_reminders`

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    BOOKINGS ||--o{ RENTS : "1:N monthly bills"
    STUDENT_PROFILES ||--o{ RENTS : "1:N owes"
    RENTS ||--o{ PAYMENTS : "1:N paid_by (via payments.rent_id)"
    RENTS ||--o{ RENT_REMINDERS : "1:N reminds"
    STUDENT_PROFILES ||--o{ RENT_REMINDERS : "1:N receives"

    RENTS {
        BIGINT id PK
        BIGINT booking_id FK
        BIGINT student_id FK
        VARCHAR rent_reference UK
        DATE billing_month
        DECIMAL rent_amount
        DECIMAL additional_charges
        DECIMAL discount_amount
        DECIMAL total_amount
        DATE due_date
        DECIMAL paid_amount
        VARCHAR rent_status
        DATETIME paid_at
        DATETIME created_at
        DATETIME updated_at
    }
    RENT_REMINDERS {
        BIGINT id PK
        BIGINT rent_id FK
        BIGINT student_id FK
        VARCHAR reminder_type
        VARCHAR reminder_window
        DATETIME scheduled_at
        DATETIME sent_at
        VARCHAR reminder_status
        VARCHAR failure_reason
        DATETIME created_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `rents`
Stores one recurring monthly rent bill per booking per billing month. Rent amount comes from the **booking/rental agreement snapshot** (not the room's latest advertised price).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `booking_id` | `BIGINT` | NO | – | `FK → bookings(id) ON DELETE RESTRICT` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `rent_reference` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_rents_reference`), e.g., `RIO-RNT-2027-01-001` |
| `billing_month` | `DATE` | NO | – | First day of month (`CHECK (DAY(billing_month) = 1)`) |
| `rent_amount` | `DECIMAL(12,2)` | NO | – | Base monthly rent snapshot; `CHECK (rent_amount >= 0)` |
| `additional_charges` | `DECIMAL(12,2)` | NO | `0.00` | Approved extras (e.g., electricity); `CHECK (additional_charges >= 0)` |
| `discount_amount` | `DECIMAL(12,2)` | NO | `0.00` | Agreed discount/concession; `CHECK (discount_amount >= 0)` |
| `total_amount` | `DECIMAL(12,2)` | NO | – | `CHECK (total_amount >= 0 AND total_amount = rent_amount + additional_charges - discount_amount)` |
| `due_date` | `DATE` | NO | – | Payment deadline |
| `paid_amount` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (paid_amount >= 0 AND paid_amount <= total_amount)` |
| `rent_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (rent_status IN ('PENDING', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'CANCELLED'))` |
| `paid_at` | `DATETIME` | YES | `NULL` | Timestamp when fully `PAID` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last update timestamp |

**Constraints & Indexes:**
- `UNIQUE (booking_id, billing_month)` (`uk_rents_booking_month`) — prevents duplicate monthly billing.
- `idx_rents_student_status` (`student_id`, `rent_status`)
- `idx_rents_status_due_date` (`rent_status`, `due_date`) — optimizes 2-day reminder & overdue schedulers.

**Partial-Payment Allocation Rule (linked with DB Task 8 `payments.rent_id`):**
- One `rents` row can be paid via one or more `payments` rows referencing `payments.rent_id`.
- On verified payment `SUCCESS`, backend locks the `rents` row (`SELECT ... FOR UPDATE`), validates `paid_amount + new_amount <= total_amount`, updates `paid_amount`, and sets `rent_status = 'PARTIALLY_PAID'` or `'PAID'` (setting `paid_at` when full balance is cleared).

---

### 2.2 `rent_reminders`
Tracks per-channel reminder delivery with **duplicate-send protection** (finalized rule: **2 days before due date**).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `rent_id` | `BIGINT` | NO | – | `FK → rents(id) ON DELETE RESTRICT` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `reminder_type` | `VARCHAR(30)` | NO | – | `CHECK (reminder_type IN ('EMAIL', 'IN_APP'))` *(extensible for WhatsApp later)* |
| `reminder_window` | `VARCHAR(30)` | NO | `'TWO_DAYS_BEFORE'` | Window label (`TWO_DAYS_BEFORE`, extensible later) |
| `scheduled_at` | `DATETIME` | NO | – | Scheduled execution timestamp |
| `sent_at` | `DATETIME` | YES | `NULL` | Actual delivery timestamp |
| `reminder_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (reminder_status IN ('PENDING', 'SENT', 'FAILED', 'SKIPPED'))` |
| `failure_reason` | `VARCHAR(500)` | YES | `NULL` | Delivery error details |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Record creation timestamp |

**Constraints & Indexes:**
- `UNIQUE (rent_id, reminder_type, reminder_window)` (`uk_rent_reminders_slot`) — guarantees at most one reminder per rent, channel, and window even if `@Scheduled` fires twice.
- `idx_rent_reminders_status_sched` (`reminder_status`, `scheduled_at`).

## 3. Automated Reminder Flow (Spring `@Scheduled`)

```mermaid
flowchart TD
    A["Daily @Scheduled Job (09:00 AM)"] --> B["Query rents WHERE due_date = TODAY + 2 DAYS"]
    B --> C{"rent_status = PAID or CANCELLED?"}
    C -->|"Yes"| D["Skip (Log SKIPPED if needed)"]
    C -->|"No"| E["Insert rent_reminders Slot (Unique Constraint Guard)"]
    E --> F["Send EMAIL & IN_APP Notification"]
    F --> G["Update reminder_status = SENT or FAILED"]
```

## 4. Refinements Applied During Finalization
1. **Added `CHECK (DAY(billing_month) = 1)`** and deterministic total formula `CHECK (total_amount = rent_amount + additional_charges - discount_amount)` on `rents`.
2. **Added `reminder_window` + `UNIQUE (rent_id, reminder_type, reminder_window)`** on `rent_reminders` to enforce DB-level duplicate reminder protection across channels and multi-instance runs.
3. **Closed payment-to-rent link:** Connected directly to `payments.rent_id` (prepared in DB Task 8) with row-locked partial-payment accumulation rules.
4. **Protected history:** `ON DELETE RESTRICT` on all financial/reminder foreign keys.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE rents (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    rent_reference VARCHAR(50) NOT NULL,
    billing_month DATE NOT NULL,
    rent_amount DECIMAL(12,2) NOT NULL,
    additional_charges DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(12,2) NOT NULL,
    due_date DATE NOT NULL,
    paid_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    rent_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    paid_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_rents_reference UNIQUE (rent_reference),
    CONSTRAINT uk_rents_booking_month UNIQUE (booking_id, billing_month),
    CONSTRAINT fk_rents_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE RESTRICT,
    CONSTRAINT fk_rents_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_rents_billing_first_day CHECK (DAY(billing_month) = 1),
    CONSTRAINT chk_rents_rent_amount CHECK (rent_amount >= 0),
    CONSTRAINT chk_rents_additional_charges CHECK (additional_charges >= 0),
    CONSTRAINT chk_rents_discount_amount CHECK (discount_amount >= 0),
    CONSTRAINT chk_rents_total_amount CHECK (total_amount >= 0 AND total_amount = rent_amount + additional_charges - discount_amount),
    CONSTRAINT chk_rents_paid_amount CHECK (paid_amount >= 0 AND paid_amount <= total_amount),
    CONSTRAINT chk_rents_status CHECK (rent_status IN ('PENDING', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'CANCELLED')),
    INDEX idx_rents_student_status (student_id, rent_status),
    INDEX idx_rents_status_due_date (rent_status, due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rent_reminders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rent_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    reminder_type VARCHAR(30) NOT NULL,
    reminder_window VARCHAR(30) NOT NULL DEFAULT 'TWO_DAYS_BEFORE',
    scheduled_at DATETIME NOT NULL,
    sent_at DATETIME NULL,
    reminder_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    failure_reason VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_rent_reminders_slot UNIQUE (rent_id, reminder_type, reminder_window),
    CONSTRAINT fk_rent_reminders_rent FOREIGN KEY (rent_id) REFERENCES rents (id) ON DELETE RESTRICT,
    CONSTRAINT fk_rent_reminders_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_rent_reminder_type CHECK (reminder_type IN ('EMAIL', 'IN_APP')),
    CONSTRAINT chk_rent_reminder_status CHECK (reminder_status IN ('PENDING', 'SENT', 'FAILED', 'SKIPPED')),
    INDEX idx_rent_reminders_status_sched (reminder_status, scheduled_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
