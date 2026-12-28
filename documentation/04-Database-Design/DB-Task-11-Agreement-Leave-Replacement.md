# DB Task 11 – Rental Agreement, Leave, Replacement & Final Settlement Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (9):** `rental_agreements`, `leave_requests`, `replacement_candidates`, `replacement_proposals`, `replacement_approvals`, `leave_concessions`, `final_settlements`, `move_out_inspections`, `move_out_inspection_images`
> **Cross-task update:** Added nullable self-referencing FK `replaces_booking_id` on `bookings` in [DB-Task-07-Booking-Availability.md](DB-Task-07-Booking-Availability.md). Updated total planned tables from `47` to **`48`**.

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    BOOKINGS ||--o| RENTAL_AGREEMENTS : "1:0..1 governs"
    BOOKINGS ||--o{ LEAVE_REQUESTS : "1:N may_have"
    RENTAL_AGREEMENTS ||--o{ LEAVE_REQUESTS : "1:N defines notice"
    LEAVE_REQUESTS ||--o{ REPLACEMENT_PROPOSALS : "1:N receives"
    REPLACEMENT_CANDIDATES ||--o{ REPLACEMENT_PROPOSALS : "1:N proposed_in"
    REPLACEMENT_PROPOSALS ||--o{ REPLACEMENT_APPROVALS : "1:N decisions"
    LEAVE_REQUESTS ||--o{ LEAVE_CONCESSIONS : "1:N negotiations"
    LEAVE_REQUESTS ||--o| FINAL_SETTLEMENTS : "1:0..1 settles"
    LEAVE_REQUESTS ||--o| MOVE_OUT_INSPECTIONS : "1:0..1 inspects"
    MOVE_OUT_INSPECTIONS ||--o{ MOVE_OUT_INSPECTION_IMAGES : "1:N photos"
    BOOKINGS ||--o| BOOKINGS : "replaces_booking_id"
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `rental_agreements`
Official rental agreement storing the **per-agreement configurable notice period** (never overwritten if owner changes future policy).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `booking_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_agreements_booking_id`), `FK → bookings(id) ON DELETE RESTRICT` |
| `agreement_reference` | `VARCHAR(50)` | NO | – | `UNIQUE` (`uk_agreements_reference`) |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `owner_id` | `BIGINT` | NO | – | `FK → owner_profiles(id) ON DELETE RESTRICT` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `start_date` | `DATE` | NO | – | Agreement start |
| `end_date` | `DATE` | YES | `NULL` | Agreement end (`NULL` if open-ended; `> start_date` when present) |
| `monthly_rent` | `DECIMAL(12,2)` | NO | – | `CHECK (monthly_rent >= 0)` |
| `security_deposit` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (security_deposit >= 0)` |
| `notice_period_days` | `INT` | NO | `30` | Configurable per agreement; `CHECK (notice_period_days >= 0)` |
| `agreement_file_path` | `VARCHAR(500)` | YES | `NULL` | Protected storage path to signed document |
| `agreement_status` | `VARCHAR(30)` | NO | `'DRAFT'` | `CHECK (agreement_status IN ('DRAFT','PENDING_SIGNATURE','ACTIVE','COMPLETED','TERMINATED'))` |
| `signed_at` | `DATETIME` | YES | `NULL` | Signature timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

---

### 2.2 `leave_requests`
Outgoing student's leave request (supports normal notice exit and early replacement exit).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `agreement_id` | `BIGINT` | NO | – | `FK → rental_agreements(id) ON DELETE RESTRICT` |
| `booking_id` | `BIGINT` | NO | – | `FK → bookings(id) ON DELETE RESTRICT` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `exit_method` | `VARCHAR(20)` | NO | `'NOTICE'` | `CHECK (exit_method IN ('NOTICE', 'REPLACEMENT'))` |
| `leave_reason` | `VARCHAR(100)` | NO | – | Reason category |
| `leave_description` | `TEXT` | YES | `NULL` | Additional details |
| `requested_leave_date` | `DATE` | NO | – | Student's requested exit date |
| `earliest_permitted_date` | `DATE` | NO | – | Calculated server-side from `rental_agreements.notice_period_days` |
| `actual_leave_date` | `DATE` | YES | `NULL` | Actual handover date |
| `leave_status` | `VARCHAR(30)` | NO | `'REQUESTED'` | `CHECK (leave_status IN ('REQUESTED','APPROVED','REJECTED','REPLACEMENT_PENDING','HANDOVER_PENDING','COMPLETED','CANCELLED'))` |
| `owner_remarks` | `TEXT` | YES | `NULL` | Owner response |
| `requested_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Request timestamp |
| `approved_at` | `DATETIME` | YES | `NULL` | Approval timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

---

### 2.3 `replacement_candidates`
References a registered RoomIO student eligible to replace an outgoing student (no duplicate personal info stored).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_rep_cand_user_id`), `FK → users(id) ON DELETE RESTRICT` |
| `student_profile_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_rep_cand_student_id`), `FK → student_profiles(id) ON DELETE RESTRICT` |
| `preferred_joining_date` | `DATE` | YES | `NULL` | Expected joining date |
| `candidate_status` | `VARCHAR(30)` | NO | `'REGISTERED'` | `CHECK (candidate_status IN ('REGISTERED','AVAILABLE','UNDER_REVIEW','APPROVED','REJECTED','WITHDRAWN'))` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

---

### 2.4 `replacement_proposals`
Tracks replacement proposals submitted by **either** the outgoing **STUDENT** or the **OWNER**.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `leave_request_id` | `BIGINT` | NO | – | `FK → leave_requests(id) ON DELETE RESTRICT` |
| `candidate_id` | `BIGINT` | NO | – | `FK → replacement_candidates(id) ON DELETE RESTRICT` |
| `proposed_by` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `proposer_type` | `VARCHAR(20)` | NO | – | `CHECK (proposer_type IN ('STUDENT', 'OWNER'))` |
| `proposed_joining_date` | `DATE` | NO | – | Proposed handover/joining date |
| `proposal_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (proposal_status IN ('PENDING','ACCEPTED_FOR_REVIEW','REJECTED','WITHDRAWN','APPROVED'))` |
| `remarks` | `TEXT` | YES | `NULL` | Proposal explanation |
| `proposed_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Proposal timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Constraint:** `UNIQUE (leave_request_id, candidate_id)` (`uk_rep_proposals_leave_cand`) prevents proposing the same candidate twice for one leave request.

---

### 2.5 `replacement_approvals`
Preserves owner's final approval/rejection decision history for replacement proposals.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `proposal_id` | `BIGINT` | NO | – | `FK → replacement_proposals(id) ON DELETE RESTRICT` |
| `owner_id` | `BIGINT` | NO | – | `FK → owner_profiles(id) ON DELETE RESTRICT` |
| `decision` | `VARCHAR(30)` | NO | – | `CHECK (decision IN ('APPROVED', 'REJECTED'))` |
| `remarks` | `VARCHAR(500)` | YES | `NULL` | Decision explanation |
| `reviewed_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Decision timestamp |

---

### 2.6 `leave_concessions`
Stores **mutually agreed** concessions separately — **never overwrites** the original `rental_agreements` terms.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `leave_request_id` | `BIGINT` | NO | – | `FK → leave_requests(id) ON DELETE RESTRICT` |
| `original_amount` | `DECIMAL(12,2)` | NO | – | `CHECK (original_amount >= 0)` |
| `proposed_concession` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (proposed_concession >= 0 AND proposed_concession <= original_amount)` |
| `final_concession` | `DECIMAL(12,2)` | YES | `NULL` | `CHECK (final_concession IS NULL OR (final_concession >= 0 AND final_concession <= original_amount))` |
| `final_amount` | `DECIMAL(12,2)` | YES | `NULL` | `CHECK (final_amount IS NULL OR final_amount = original_amount - COALESCE(final_concession, 0))` |
| `proposed_by` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `owner_accepted` | `BOOLEAN` | NO | `FALSE` | Owner acceptance flag |
| `student_accepted` | `BOOLEAN` | NO | `FALSE` | Student acceptance flag |
| `owner_accepted_at` | `DATETIME` | YES | `NULL` | Owner acceptance timestamp |
| `student_accepted_at` | `DATETIME` | YES | `NULL` | Student acceptance timestamp |
| `concession_status` | `VARCHAR(30)` | NO | `'PROPOSED'` | `CHECK (concession_status IN ('PROPOSED','PARTIALLY_ACCEPTED','AGREED','REJECTED','CANCELLED'))` |
| `remarks` | `TEXT` | YES | `NULL` | Concession reason/conditions |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

*Service rule:* Transition to `AGREED` only when `owner_accepted = TRUE AND student_accepted = TRUE` on the exact same `final_concession` / `final_amount`.

---

### 2.7 `final_settlements`
Deterministic final settlement calculation linked to actual `payments` (`payment_type = 'SETTLEMENT'`) and `refunds` (`leave_request_id`) — never duplicates transaction rows.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `leave_request_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_settlements_leave_id`), `FK → leave_requests(id) ON DELETE RESTRICT` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE RESTRICT` |
| `agreement_id` | `BIGINT` | NO | – | `FK → rental_agreements(id) ON DELETE RESTRICT` |
| `outstanding_rent` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (outstanding_rent >= 0)` |
| `other_charges` | `DECIMAL(12,2)` | NO | `0.00` | Approved damages/utilities; `CHECK (other_charges >= 0)` |
| `security_deposit` | `DECIMAL(12,2)` | NO | `0.00` | Deposit held; `CHECK (security_deposit >= 0)` |
| `agreed_concession` | `DECIMAL(12,2)` | NO | `0.00` | Mutually agreed reduction; `CHECK (agreed_concession >= 0)` |
| `total_payable` | `DECIMAL(12,2)` | NO | `0.00` | Amount owed to owner; `CHECK (total_payable >= 0)` |
| `refund_amount` | `DECIMAL(12,2)` | NO | `0.00` | Amount refundable to student; `CHECK (refund_amount >= 0)` |
| `settlement_status` | `VARCHAR(30)` | NO | `'DRAFT'` | `CHECK (settlement_status IN ('DRAFT','PENDING','APPROVED','PARTIALLY_SETTLED','SETTLED','DISPUTED'))` |
| `calculated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Calculation timestamp |
| `settled_at` | `DATETIME` | YES | `NULL` | Completion timestamp |
| `remarks` | `TEXT` | YES | `NULL` | Settlement notes |

**Exact Settlement Formula (Enforced in Java + DB Check):**
- `net = (outstanding_rent + other_charges - agreed_concession) - security_deposit`
- If `net > 0` → `total_payable = net`, `refund_amount = 0.00`
- If `net < 0` → `total_payable = 0.00`, `refund_amount = ABS(net)`
- If `net = 0` → `total_payable = 0.00`, `refund_amount = 0.00`
- DB Check: `CHECK (total_payable = 0 OR refund_amount = 0)`.
- *Unresolved rule note:* Separate `₹100 cashback / 10-day` policy remains excluded until user clarifies exact condition.

---

### 2.8 `move_out_inspections`
Records room condition and key handover at student departure.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `leave_request_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_inspection_leave_id`), `FK → leave_requests(id) ON DELETE RESTRICT` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `inspected_by` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `inspection_date` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Inspection timestamp |
| `room_condition` | `VARCHAR(30)` | NO | – | `CHECK (room_condition IN ('GOOD', 'DAMAGE', 'NEEDS_REPAIR'))` |
| `damage_description` | `TEXT` | YES | `NULL` | Damage notes |
| `keys_returned` | `BOOLEAN` | NO | `FALSE` | Keys handover flag |
| `handover_completed` | `BOOLEAN` | NO | `FALSE` | Handover completion flag |
| `remarks` | `TEXT` | YES | `NULL` | Additional notes |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |

---

### 2.9 `move_out_inspection_images` *(Added Refinement)*
Supports multiple inspection photos per departure inspection (protected file storage, UUID paths).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `inspection_id` | `BIGINT` | NO | – | `FK → move_out_inspections(id) ON DELETE CASCADE` |
| `image_path` | `VARCHAR(500)` | NO | – | Private server-generated UUID path |
| `uploaded_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Upload timestamp |

## 3. Refinements Applied During Finalization
1. **Added `bookings.replaces_booking_id`** (nullable self-referencing FK in DB Task 7) linking replacement bookings to outgoing bookings.
2. **Added `move_out_inspection_images`** (9th table in DB Task 11; total planned tables `48`) replacing single `inspection_image_path`.
3. **Added `exit_method` (`NOTICE` / `REPLACEMENT`)** on `leave_requests`.
4. **Enforced `1:0..1` uniqueness** on `rental_agreements.booking_id`, `final_settlements.leave_request_id`, `move_out_inspections.leave_request_id`, and `UNIQUE (leave_request_id, candidate_id)` on `replacement_proposals`.
5. **Added deterministic settlement formula & mutual-exclusion check** (`total_payable = 0 OR refund_amount = 0`); settlement payments/refunds link directly to existing `payments`/`refunds` tables.
6. **Added `ON DELETE RESTRICT` across all agreements, leave, concession, and settlement FKs** to preserve complete audit history.

## 4. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE rental_agreements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    agreement_reference VARCHAR(50) NOT NULL,
    student_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    monthly_rent DECIMAL(12,2) NOT NULL,
    security_deposit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    notice_period_days INT NOT NULL DEFAULT 30,
    agreement_file_path VARCHAR(500) NULL,
    agreement_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    signed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_agreements_booking_id UNIQUE (booking_id),
    CONSTRAINT uk_agreements_reference UNIQUE (agreement_reference),
    CONSTRAINT fk_agreements_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE RESTRICT,
    CONSTRAINT fk_agreements_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_agreements_owner FOREIGN KEY (owner_id) REFERENCES owner_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_agreements_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT chk_agreements_dates CHECK (end_date IS NULL OR start_date < end_date),
    CONSTRAINT chk_agreements_rent CHECK (monthly_rent >= 0),
    CONSTRAINT chk_agreements_deposit CHECK (security_deposit >= 0),
    CONSTRAINT chk_agreements_notice CHECK (notice_period_days >= 0),
    CONSTRAINT chk_agreements_status CHECK (agreement_status IN ('DRAFT', 'PENDING_SIGNATURE', 'ACTIVE', 'COMPLETED', 'TERMINATED')),
    INDEX idx_agreements_student (student_id),
    INDEX idx_agreements_owner_status (owner_id, agreement_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE leave_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    agreement_id BIGINT NOT NULL,
    booking_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    exit_method VARCHAR(20) NOT NULL DEFAULT 'NOTICE',
    leave_reason VARCHAR(100) NOT NULL,
    leave_description TEXT NULL,
    requested_leave_date DATE NOT NULL,
    earliest_permitted_date DATE NOT NULL,
    actual_leave_date DATE NULL,
    leave_status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    owner_remarks TEXT NULL,
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_leave_agreement FOREIGN KEY (agreement_id) REFERENCES rental_agreements (id) ON DELETE RESTRICT,
    CONSTRAINT fk_leave_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE RESTRICT,
    CONSTRAINT fk_leave_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_leave_exit_method CHECK (exit_method IN ('NOTICE', 'REPLACEMENT')),
    CONSTRAINT chk_leave_status CHECK (leave_status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'REPLACEMENT_PENDING', 'HANDOVER_PENDING', 'COMPLETED', 'CANCELLED')),
    INDEX idx_leave_booking_status (booking_id, leave_status),
    INDEX idx_leave_student_status (student_id, leave_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE replacement_candidates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    student_profile_id BIGINT NOT NULL,
    preferred_joining_date DATE NULL,
    candidate_status VARCHAR(30) NOT NULL DEFAULT 'REGISTERED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_rep_cand_user_id UNIQUE (user_id),
    CONSTRAINT uk_rep_cand_student_id UNIQUE (student_profile_id),
    CONSTRAINT fk_rep_cand_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_rep_cand_student FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_rep_cand_status CHECK (candidate_status IN ('REGISTERED', 'AVAILABLE', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'WITHDRAWN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE replacement_proposals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    leave_request_id BIGINT NOT NULL,
    candidate_id BIGINT NOT NULL,
    proposed_by BIGINT NOT NULL,
    proposer_type VARCHAR(20) NOT NULL,
    proposed_joining_date DATE NOT NULL,
    proposal_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    remarks TEXT NULL,
    proposed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_rep_proposals_leave_cand UNIQUE (leave_request_id, candidate_id),
    CONSTRAINT fk_rep_prop_leave FOREIGN KEY (leave_request_id) REFERENCES leave_requests (id) ON DELETE RESTRICT,
    CONSTRAINT fk_rep_prop_candidate FOREIGN KEY (candidate_id) REFERENCES replacement_candidates (id) ON DELETE RESTRICT,
    CONSTRAINT fk_rep_prop_user FOREIGN KEY (proposed_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_rep_proposer_type CHECK (proposer_type IN ('STUDENT', 'OWNER')),
    CONSTRAINT chk_rep_proposal_status CHECK (proposal_status IN ('PENDING', 'ACCEPTED_FOR_REVIEW', 'REJECTED', 'WITHDRAWN', 'APPROVED')),
    INDEX idx_rep_prop_leave_status (leave_request_id, proposal_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE replacement_approvals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    proposal_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    decision VARCHAR(30) NOT NULL,
    remarks VARCHAR(500) NULL,
    reviewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_rep_appr_proposal FOREIGN KEY (proposal_id) REFERENCES replacement_proposals (id) ON DELETE RESTRICT,
    CONSTRAINT fk_rep_appr_owner FOREIGN KEY (owner_id) REFERENCES owner_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_rep_appr_decision CHECK (decision IN ('APPROVED', 'REJECTED')),
    INDEX idx_rep_appr_proposal (proposal_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE leave_concessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    leave_request_id BIGINT NOT NULL,
    original_amount DECIMAL(12,2) NOT NULL,
    proposed_concession DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    final_concession DECIMAL(12,2) NULL,
    final_amount DECIMAL(12,2) NULL,
    proposed_by BIGINT NOT NULL,
    owner_accepted BOOLEAN NOT NULL DEFAULT FALSE,
    student_accepted BOOLEAN NOT NULL DEFAULT FALSE,
    owner_accepted_at DATETIME NULL,
    student_accepted_at DATETIME NULL,
    concession_status VARCHAR(30) NOT NULL DEFAULT 'PROPOSED',
    remarks TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_concession_leave FOREIGN KEY (leave_request_id) REFERENCES leave_requests (id) ON DELETE RESTRICT,
    CONSTRAINT fk_concession_user FOREIGN KEY (proposed_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_concession_orig CHECK (original_amount >= 0),
    CONSTRAINT chk_concession_prop CHECK (proposed_concession >= 0 AND proposed_concession <= original_amount),
    CONSTRAINT chk_concession_final CHECK (final_concession IS NULL OR (final_concession >= 0 AND final_concession <= original_amount)),
    CONSTRAINT chk_concession_final_amt CHECK (final_amount IS NULL OR final_amount = original_amount - COALESCE(final_concession, 0)),
    CONSTRAINT chk_concession_status CHECK (concession_status IN ('PROPOSED', 'PARTIALLY_ACCEPTED', 'AGREED', 'REJECTED', 'CANCELLED')),
    INDEX idx_concession_leave_status (leave_request_id, concession_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE final_settlements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    leave_request_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    agreement_id BIGINT NOT NULL,
    outstanding_rent DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    other_charges DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    security_deposit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    agreed_concession DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_payable DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    refund_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    settlement_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    settled_at DATETIME NULL,
    remarks TEXT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_settlements_leave_id UNIQUE (leave_request_id),
    CONSTRAINT fk_settlement_leave FOREIGN KEY (leave_request_id) REFERENCES leave_requests (id) ON DELETE RESTRICT,
    CONSTRAINT fk_settlement_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_settlement_agreement FOREIGN KEY (agreement_id) REFERENCES rental_agreements (id) ON DELETE RESTRICT,
    CONSTRAINT chk_settlement_outstanding CHECK (outstanding_rent >= 0),
    CONSTRAINT chk_settlement_other CHECK (other_charges >= 0),
    CONSTRAINT chk_settlement_deposit CHECK (security_deposit >= 0),
    CONSTRAINT chk_settlement_concession CHECK (agreed_concession >= 0),
    CONSTRAINT chk_settlement_payable CHECK (total_payable >= 0),
    CONSTRAINT chk_settlement_refund CHECK (refund_amount >= 0),
    CONSTRAINT chk_settlement_mutual_excl CHECK (total_payable = 0 OR refund_amount = 0),
    CONSTRAINT chk_settlement_status CHECK (settlement_status IN ('DRAFT', 'PENDING', 'APPROVED', 'PARTIALLY_SETTLED', 'SETTLED', 'DISPUTED')),
    INDEX idx_settlement_student_status (student_id, settlement_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE move_out_inspections (
    id BIGINT NOT NULL AUTO_INCREMENT,
    leave_request_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    inspected_by BIGINT NOT NULL,
    inspection_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    room_condition VARCHAR(30) NOT NULL,
    damage_description TEXT NULL,
    keys_returned BOOLEAN NOT NULL DEFAULT FALSE,
    handover_completed BOOLEAN NOT NULL DEFAULT FALSE,
    remarks TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_inspection_leave_id UNIQUE (leave_request_id),
    CONSTRAINT fk_inspection_leave FOREIGN KEY (leave_request_id) REFERENCES leave_requests (id) ON DELETE RESTRICT,
    CONSTRAINT fk_inspection_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_inspection_user FOREIGN KEY (inspected_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_inspection_condition CHECK (room_condition IN ('GOOD', 'DAMAGE', 'NEEDS_REPAIR')),
    INDEX idx_inspection_room (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE move_out_inspection_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    inspection_id BIGINT NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_inspection_img_inspection FOREIGN KEY (inspection_id) REFERENCES move_out_inspections (id) ON DELETE CASCADE,
    INDEX idx_inspection_img_inspection_id (inspection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
