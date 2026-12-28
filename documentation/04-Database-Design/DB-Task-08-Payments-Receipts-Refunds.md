# DB Task 8 – Payments, Transactions, Receipts & Refunds Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (5):** `payments`, `payment_transactions`, `payment_allocations`, `receipts`, `refunds`
> *(DB Task 15 integration update: Added `payment_allocations` and removed redundant `payments.rent_id` so one payment can cleanly allocate across `ADVANCE`, `RENT`, `DEPOSIT`, `SETTLEMENT`, or `OTHER`.)*

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    BOOKINGS ||--o{ PAYMENTS : "1:N obligations"
    STUDENT_PROFILES ||--o{ PAYMENTS : "1:N pays"
    PAYMENTS ||--o{ PAYMENT_TRANSACTIONS : "1:N attempts"
    PAYMENTS ||--o{ PAYMENT_ALLOCATIONS : "1:N splits"
    PAYMENTS ||--o| RECEIPTS : "1:0..1 issues"
    PAYMENTS ||--o{ REFUNDS : "1:N refunds"
    USERS ||--o{ REFUNDS : "initiated_by"

    PAYMENTS {
        BIGINT id PK
        BIGINT booking_id FK
        BIGINT student_id FK
        VARCHAR payment_reference UK
        VARCHAR payment_type
        DECIMAL amount
        VARCHAR currency
        VARCHAR payment_status
        VARCHAR payment_method
        DATETIME paid_at
        DATETIME created_at
        DATETIME updated_at
    }
    PAYMENT_TRANSACTIONS {
        BIGINT id PK
        BIGINT payment_id FK
        VARCHAR gateway_name
        VARCHAR gateway_order_id
        VARCHAR gateway_payment_id UK
        VARCHAR gateway_signature
        BOOLEAN signature_verified
        VARCHAR transaction_status
        DECIMAL amount
        VARCHAR failure_reason
        VARCHAR idempotency_key UK
        DATETIME created_at
    }
    RECEIPTS {
        BIGINT id PK
        BIGINT payment_id UK,FK
        VARCHAR receipt_number UK
        VARCHAR receipt_file_path
        DATETIME issued_at
    }
    REFUNDS {
        BIGINT id PK
        BIGINT payment_id FK
        BIGINT leave_request_id FK_later
        BIGINT initiated_by FK
        VARCHAR refund_reference UK
        VARCHAR gateway_refund_id UK
        DECIMAL refund_amount
        VARCHAR refund_reason
        VARCHAR refund_status
        DATETIME processed_at
        DATETIME created_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `payments`
Core financial obligation & payment status record (never deleted when bookings cancel).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `booking_id` | `BIGINT` | NO | – | `FK → bookings(id) ON DELETE RESTRICT` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `payment_reference` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_payments_reference`), e.g., `RIO-PAY-2026-0001` |
| `payment_type` | `VARCHAR(30)` | NO | – | `CHECK (payment_type IN ('ADVANCE', 'RENT', 'DEPOSIT', 'SETTLEMENT', 'OTHER'))` |
| `amount` | `DECIMAL(12,2)` | NO | – | `CHECK (amount > 0)` |
| `currency` | `VARCHAR(10)` | NO | `'INR'` | ISO currency code |
| `payment_status` | `VARCHAR(30)` | NO | `'CREATED'` | `CHECK (payment_status IN ('CREATED','PENDING','SUCCESS','FAILED','REFUND_PENDING','PARTIALLY_REFUNDED','REFUNDED'))` |
| `payment_method` | `VARCHAR(30)` | YES | `NULL` | e.g., `UPI`, `CARD`, `NETBANKING`, `WALLET` |
| `paid_at` | `DATETIME` | YES | `NULL` | Verified payment success timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last updated timestamp |

**Indexes:** `uk_payments_reference` (unique), `idx_payments_booking_type` (`booking_id`, `payment_type`), `idx_payments_student_status` (`student_id`, `payment_status`).

---

### 2.2 `payment_transactions`
Tracks every Razorpay gateway attempt, server-side signature verification, and webhook idempotency.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `payment_id` | `BIGINT` | NO | – | `FK → payments(id) ON DELETE RESTRICT` |
| `gateway_name` | `VARCHAR(30)` | NO | `'RAZORPAY'` | Payment gateway identifier |
| `gateway_order_id` | `VARCHAR(100)` | YES | `NULL` | Indexed (not unique — retries can reuse the same Razorpay order ID) |
| `gateway_payment_id` | `VARCHAR(100)` | YES | `NULL` | `UNIQUE` (`uk_pay_tx_gateway_payment_id`); MySQL allows multiple `NULL`s |
| `gateway_signature` | `VARCHAR(255)` | YES | `NULL` | Returned HMAC-SHA256 signature |
| `signature_verified` | `BOOLEAN` | NO | `FALSE` | `TRUE` only after backend cryptographic verification |
| `transaction_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (transaction_status IN ('PENDING', 'SUCCESS', 'FAILED'))` |
| `amount` | `DECIMAL(12,2)` | NO | – | `CHECK (amount > 0)` (must match `payments.amount` server-side) |
| `failure_reason` | `VARCHAR(500)` | YES | `NULL` | Gateway error/decline reason |
| `idempotency_key` | `VARCHAR(100)` | YES | `NULL` | `UNIQUE` (`uk_pay_tx_idempotency_key`) — blocks duplicate webhook/API processing |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Attempt timestamp |

**Indexes:** `idx_pay_tx_payment_id` (`payment_id`), `idx_pay_tx_gateway_order_id` (`gateway_order_id`), `uk_pay_tx_gateway_payment_id` (unique), `uk_pay_tx_idempotency_key` (unique).

---

### 2.2b `payment_allocations` *(Added in DB Task 15 Integration)*
Splits any verified payment cleanly across one or more obligations (`ADVANCE`, `RENT`, `DEPOSIT`, `SETTLEMENT`, `OTHER`).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `payment_id` | `BIGINT` | NO | – | `FK → payments(id) ON DELETE RESTRICT` |
| `rent_id` | `BIGINT` | YES | `NULL` | `FK → rents(id) ON DELETE RESTRICT` (deferred until after DB Task 9; required when `allocation_type = 'RENT'`) |
| `allocation_type` | `VARCHAR(30)` | NO | – | `CHECK (allocation_type IN ('ADVANCE', 'RENT', 'DEPOSIT', 'SETTLEMENT', 'OTHER'))` |
| `allocated_amount` | `DECIMAL(12,2)` | NO | – | `CHECK (allocated_amount > 0)` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Allocation timestamp |

**Indexes:** `idx_pay_alloc_payment_id` (`payment_id`), `idx_pay_alloc_rent_id` (`rent_id`).
**Service Rule:** `SUM(allocated_amount)` per `payment_id` must never exceed `payments.amount`.

---

### 2.3 `receipts`
Official receipt for each verified successful payment (`1:0..1`, idempotent generation).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `payment_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_receipts_payment_id`), `FK → payments(id) ON DELETE RESTRICT` |
| `receipt_number` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_receipts_number`), e.g., `ROOMIO-REC-0001` |
| `receipt_file_path` | `VARCHAR(500)` | YES | `NULL` | Protected storage path to generated PDF |
| `issued_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Generation timestamp |

---

### 2.4 `refunds`
Tracks full and partial refunds linked to original successful payments (and optionally to a `leave_request`).
*(Note: The unresolved ₹100 cashback / 10-day rule is NOT hardcoded here — pending user clarification.)*

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `payment_id` | `BIGINT` | NO | – | `FK → payments(id) ON DELETE RESTRICT` |
| `leave_request_id` | `BIGINT` | YES | `NULL` | Linked to `leave_requests(id)` via `ALTER TABLE` after DB Task 11 |
| `initiated_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` (Admin/Owner/system initiator) |
| `refund_reference` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_refunds_reference`) |
| `gateway_refund_id` | `VARCHAR(100)` | YES | `NULL` | `UNIQUE` (`uk_refunds_gateway_id`); nullable |
| `refund_amount` | `DECIMAL(12,2)` | NO | – | `CHECK (refund_amount > 0)` |
| `refund_reason` | `VARCHAR(500)` | NO | – | Mandatory reason |
| `refund_status` | `VARCHAR(30)` | NO | `'REQUESTED'` | `CHECK (refund_status IN ('REQUESTED','PENDING','PROCESSED','FAILED','CANCELLED'))` |
| `processed_at` | `DATETIME` | YES | `NULL` | Completion timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Request timestamp |

**Indexes:** `idx_refunds_payment_id` (`payment_id`), `idx_refunds_status` (`refund_status`), `idx_refunds_leave_request` (`leave_request_id`).

## 3. Razorpay Payment Verification Flow

```mermaid
flowchart TD
    A["Owner Approves Booking"] --> B["Backend Creates payments Row + Razorpay Order"]
    B --> C["Student Pays via Razorpay Checkout"]
    C --> D["Razorpay Callback / Webhook Hits Backend"]
    D --> E["Verify Idempotency Key + HMAC-SHA256 Signature + Amount & Currency"]
    E -->|"Invalid"| F["Record FAILED Attempt (Booking Stays Unconfirmed)"]
    E -->|"Valid"| G["Transactional Update: Transaction SUCCESS + Payment SUCCESS + Generate Receipt + Confirm Booking"]
```

## 4. Refinements Applied During Finalization
1. **Added `rent_id` (nullable FK deferred to DB Task 9)** on `payments` and **`leave_request_id` (nullable FK deferred to DB Task 11) + `initiated_by`** on `refunds` to keep payments/refunds tied to their real purpose.
2. **Kept `gateway_order_id` indexed (NOT unique)** because Razorpay retries reuse the same order ID; enforced `UNIQUE` on `gateway_payment_id` and `idempotency_key` instead.
3. **Added `signature_verified`** boolean flag on `payment_transactions` to prove server-side verification.
4. **Enforced strict `amount > 0` / `refund_amount > 0` checks** and `UNIQUE (payment_id)` on `receipts` for idempotent `1:0..1` receipt issuance.
5. **Partial refund guard (service transaction with row lock on `payments`):** `SUM(pending + processed refunds) + new_refund <= payments.amount`.
6. **Zero card/CVV storage**, `ON DELETE RESTRICT` on all financial FKs.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    payment_reference VARCHAR(50) NOT NULL,
    payment_type VARCHAR(30) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    payment_status VARCHAR(30) NOT NULL DEFAULT 'CREATED',
    payment_method VARCHAR(30) NULL,
    paid_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_payments_reference UNIQUE (payment_reference),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE RESTRICT,
    CONSTRAINT fk_payments_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_payments_type CHECK (payment_type IN ('ADVANCE', 'RENT', 'DEPOSIT', 'SETTLEMENT', 'OTHER')),
    CONSTRAINT chk_payments_amount CHECK (amount > 0),
    CONSTRAINT chk_payments_status CHECK (payment_status IN ('CREATED', 'PENDING', 'SUCCESS', 'FAILED', 'REFUND_PENDING', 'PARTIALLY_REFUNDED', 'REFUNDED')),
    INDEX idx_payments_booking_type (booking_id, payment_type),
    INDEX idx_payments_student_status (student_id, payment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE payment_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    payment_id BIGINT NOT NULL,
    gateway_name VARCHAR(30) NOT NULL DEFAULT 'RAZORPAY',
    gateway_order_id VARCHAR(100) NULL,
    gateway_payment_id VARCHAR(100) NULL,
    gateway_signature VARCHAR(255) NULL,
    signature_verified BOOLEAN NOT NULL DEFAULT FALSE,
    transaction_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    amount DECIMAL(12,2) NOT NULL,
    failure_reason VARCHAR(500) NULL,
    idempotency_key VARCHAR(100) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_pay_tx_gateway_payment_id UNIQUE (gateway_payment_id),
    CONSTRAINT uk_pay_tx_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT fk_pay_tx_payment FOREIGN KEY (payment_id) REFERENCES payments (id) ON DELETE RESTRICT,
    CONSTRAINT chk_pay_tx_status CHECK (transaction_status IN ('PENDING', 'SUCCESS', 'FAILED')),
    CONSTRAINT chk_pay_tx_amount CHECK (amount > 0),
    INDEX idx_pay_tx_payment_id (payment_id),
    INDEX idx_pay_tx_gateway_order_id (gateway_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE receipts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    payment_id BIGINT NOT NULL,
    receipt_number VARCHAR(50) NOT NULL,
    receipt_file_path VARCHAR(500) NULL,
    issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_receipts_payment_id UNIQUE (payment_id),
    CONSTRAINT uk_receipts_number UNIQUE (receipt_number),
    CONSTRAINT fk_receipts_payment FOREIGN KEY (payment_id) REFERENCES payments (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refunds (
    id BIGINT NOT NULL AUTO_INCREMENT,
    payment_id BIGINT NOT NULL,
    leave_request_id BIGINT NULL,
    initiated_by BIGINT NULL,
    refund_reference VARCHAR(50) NOT NULL,
    gateway_refund_id VARCHAR(100) NULL,
    refund_amount DECIMAL(12,2) NOT NULL,
    refund_reason VARCHAR(500) NOT NULL,
    refund_status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    processed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_refunds_reference UNIQUE (refund_reference),
    CONSTRAINT uk_refunds_gateway_id UNIQUE (gateway_refund_id),
    CONSTRAINT fk_refunds_payment FOREIGN KEY (payment_id) REFERENCES payments (id) ON DELETE RESTRICT,
    CONSTRAINT fk_refunds_initiated_by FOREIGN KEY (initiated_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_refunds_amount CHECK (refund_amount > 0),
    CONSTRAINT chk_refunds_status CHECK (refund_status IN ('REQUESTED', 'PENDING', 'PROCESSED', 'FAILED', 'CANCELLED')),
    INDEX idx_refunds_payment_id (payment_id),
    INDEX idx_refunds_status (refund_status),
    INDEX idx_refunds_leave_request (leave_request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE payment_allocations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    payment_id BIGINT NOT NULL,
    rent_id BIGINT NULL,
    allocation_type VARCHAR(30) NOT NULL,
    allocated_amount DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_pay_alloc_payment FOREIGN KEY (payment_id) REFERENCES payments (id) ON DELETE RESTRICT,
    CONSTRAINT chk_pay_alloc_type CHECK (allocation_type IN ('ADVANCE', 'RENT', 'DEPOSIT', 'SETTLEMENT', 'OTHER')),
    CONSTRAINT chk_pay_alloc_amount CHECK (allocated_amount > 0),
    INDEX idx_pay_alloc_payment_id (payment_id),
    INDEX idx_pay_alloc_rent_id (rent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Deferred FKs executed in DB Task 16 after rents (DB Task 9) and leave_requests (DB Task 11):
-- ALTER TABLE payment_allocations ADD CONSTRAINT fk_pay_alloc_rent FOREIGN KEY (rent_id) REFERENCES rents (id) ON DELETE RESTRICT;
-- ALTER TABLE refunds ADD CONSTRAINT fk_refunds_leave_request FOREIGN KEY (leave_request_id) REFERENCES leave_requests (id) ON DELETE RESTRICT;
```
