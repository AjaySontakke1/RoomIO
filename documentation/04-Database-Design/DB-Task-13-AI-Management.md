# DB Task 13 – AI Management Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (6):** `ai_interactions`, `ai_recommendations`, `ai_listing_analyses`, `ai_complaint_analyses`, `ai_saved_budgets`, `ai_generated_descriptions`
> **Covers all 7 frozen AI features.** Updated total planned tables from `48` to **`50`** (renamed `ai_analyses` → `ai_listing_analyses`; added `ai_saved_budgets` and `ai_generated_descriptions`).

## 1. AI Feature-to-Table Mapping

| # | AI Feature | Table | Core Safety / Validation Rule |
|---|---|---|---|
| 1 | Natural-language room search | `ai_interactions` (optional history) | Criteria validated; MySQL queried (never invents rooms) |
| 2 | Personalized room recommendations | `ai_recommendations` | Deterministic Java scoring; revalidated for live availability |
| 3 | Listing quality & risk detection | `ai_listing_analyses` | Flags risks only; Admin/human decides final listing approval |
| 4 | Maintenance complaint assistant | `ai_complaint_analyses` | Suggests category/priority; owner decides final complaint values |
| 5 | Smart budget planner | `ai_saved_budgets` | Arithmetic strictly deterministic in Java & DB `CHECK` |
| 6 | AI listing description generator | `ai_generated_descriptions` | Editable draft grounded in real facts (no invented amenities) |
| 7 | AI student assistant | `ai_interactions` | Authenticated via JWT; never overrides backend authorization |

## 2. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ AI_INTERACTIONS : "1:N interacts"
    STUDENT_PROFILES ||--o{ AI_RECOMMENDATIONS : "1:N receives"
    ROOMS ||--o{ AI_RECOMMENDATIONS : "1:N recommended"
    ROOMS ||--o{ AI_LISTING_ANALYSES : "1:N analyzed"
    OWNER_PROFILES ||--o{ AI_LISTING_ANALYSES : "1:N owns"
    COMPLAINTS ||--o{ AI_COMPLAINT_ANALYSES : "1:N analyzed"
    STUDENT_PROFILES ||--o{ AI_SAVED_BUDGETS : "1:N saves"
    OWNER_PROFILES ||--o{ AI_GENERATED_DESCRIPTIONS : "1:N generates"
    ROOMS ||--o{ AI_GENERATED_DESCRIPTIONS : "0..1:N drafts"
```

## 3. Detailed Table Specifications & Constraints

### 3.1 `ai_interactions`
Stores AI Student Assistant chats and optional natural-language search logs (subject to privacy clearing & retention policy).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE CASCADE` |
| `interaction_type` | `VARCHAR(30)` | NO | – | `CHECK (interaction_type IN ('ASSISTANT', 'NATURAL_SEARCH'))` |
| `session_reference` | `VARCHAR(100)` | YES | `NULL` | Conversation session grouping key |
| `user_message` | `TEXT` | NO | – | Prompt/query (never store passwords/keys/payment details) |
| `ai_response` | `TEXT` | YES | `NULL` | Generated response (`NULL` if failed) |
| `model_name` | `VARCHAR(100)` | YES | `NULL` | LLM model identifier |
| `interaction_status` | `VARCHAR(20)` | NO | `'SUCCESS'` | `CHECK (interaction_status IN ('SUCCESS', 'FAILED'))` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Timestamp |

**Indexes:** `idx_ai_interactions_user_time` (`user_id`, `created_at`), `idx_ai_interactions_session` (`session_reference`).

---

### 3.2 `ai_recommendations`
Stores personalized recommendations computed via the frozen Java scoring model (**Budget 30%, Location 30%, Room Type 15%, Amenities 15%, Rating 10%**).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE CASCADE` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE CASCADE` |
| `recommendation_score` | `DECIMAL(5,2)` | NO | – | `CHECK (recommendation_score BETWEEN 0 AND 100)` |
| `recommendation_reason` | `TEXT` | YES | `NULL` | AI explanation of why the room matches |
| `recommendation_status` | `VARCHAR(20)` | NO | `'ACTIVE'` | `CHECK (recommendation_status IN ('ACTIVE','VIEWED','DISMISSED','EXPIRED'))` |
| `generated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Generated timestamp |
| `expires_at` | `DATETIME` | YES | `NULL` | `CHECK (expires_at IS NULL OR expires_at > generated_at)` |

**Indexes:** `idx_ai_recs_student_status_score` (`student_id`, `recommendation_status`, `recommendation_score`).

---

### 3.3 `ai_listing_analyses`
Stores AI quality and risk flags for room listings (for human Admin/owner review only).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE RESTRICT` |
| `owner_id` | `BIGINT` | NO | – | `FK → owner_profiles(id) ON DELETE RESTRICT` |
| `quality_score` | `DECIMAL(5,2)` | YES | `NULL` | `CHECK (quality_score IS NULL OR quality_score BETWEEN 0 AND 100)` |
| `risk_level` | `VARCHAR(20)` | NO | `'LOW'` | `CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH'))` |
| `missing_information` | `JSON` | YES | `NULL` | List of missing listing fields |
| `suspicious_content` | `JSON` | YES | `NULL` | Flagged claims/duplicates/inconsistencies |
| `improvement_suggestions` | `TEXT` | YES | `NULL` | Actionable suggestions for owner |
| `model_name` | `VARCHAR(100)` | YES | `NULL` | LLM model identifier |
| `analysis_status` | `VARCHAR(20)` | NO | `'COMPLETED'` | `CHECK (analysis_status IN ('COMPLETED', 'FAILED'))` |
| `analysed_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Analysis timestamp |

**Indexes:** `idx_ai_listing_room_time` (`room_id`, `analysed_at`), `idx_ai_listing_risk_level` (`risk_level`).

---

### 3.4 `ai_complaint_analyses`
Stores AI-suggested complaint categories and priorities (owner keeps final control in `complaints`).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `complaint_id` | `BIGINT` | NO | – | `FK → complaints(id) ON DELETE CASCADE` |
| `suggested_category` | `VARCHAR(50)` | YES | `NULL` | e.g., `PLUMBING`, `ELECTRICAL`, `INTERNET` |
| `suggested_priority` | `VARCHAR(20)` | YES | `NULL` | `CHECK (suggested_priority IS NULL OR suggested_priority IN ('LOW','MEDIUM','HIGH','URGENT'))` |
| `complaint_summary` | `TEXT` | YES | `NULL` | Concise summary |
| `suggested_action` | `TEXT` | YES | `NULL` | Recommended owner step |
| `confidence_score` | `DECIMAL(5,2)` | YES | `NULL` | `CHECK (confidence_score IS NULL OR confidence_score BETWEEN 0 AND 100)` |
| `model_name` | `VARCHAR(100)` | YES | `NULL` | LLM model identifier |
| `analysis_status` | `VARCHAR(20)` | NO | `'COMPLETED'` | `CHECK (analysis_status IN ('COMPLETED', 'FAILED'))` |
| `analysed_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Analysis timestamp |

**Indexes:** `idx_ai_complaint_complaint_id` (`complaint_id`).

---

### 3.5 `ai_saved_budgets`
Stores student accommodation budget plans calculated deterministically in Java (with optional AI summary/suggestions).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE CASCADE` |
| `budget_name` | `VARCHAR(100)` | NO | – | Plan label |
| `monthly_income` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (monthly_income >= 0)` |
| `accommodation_budget` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (accommodation_budget >= 0)` |
| `food_budget` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (food_budget >= 0)` |
| `travel_budget` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (travel_budget >= 0)` |
| `other_expenses` | `DECIMAL(12,2)` | NO | `0.00` | Utilities/internet/misc; `CHECK (other_expenses >= 0)` |
| `total_expenses` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (total_expenses = accommodation_budget + food_budget + travel_budget + other_expenses)` |
| `remaining_amount` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (remaining_amount = monthly_income - total_expenses)` *(may be negative if over budget)* |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `idx_ai_budgets_student_id` (`student_id`).

---

### 3.6 `ai_generated_descriptions`
Saves AI-generated listing description drafts for owners (editable before publishing).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `owner_id` | `BIGINT` | NO | – | `FK → owner_profiles(id) ON DELETE CASCADE` |
| `room_id` | `BIGINT` | YES | `NULL` | `FK → rooms(id) ON DELETE SET NULL` (nullable for pre-creation drafts) |
| `generated_description` | `TEXT` | NO | – | AI-generated editable draft |
| `generation_status` | `VARCHAR(20)` | NO | `'DRAFT'` | `CHECK (generation_status IN ('DRAFT', 'ACCEPTED', 'REJECTED'))` |
| `model_name` | `VARCHAR(100)` | YES | `NULL` | LLM model identifier |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `idx_ai_desc_owner_id` (`owner_id`), `idx_ai_desc_room_id` (`room_id`).

## 4. Refinements Applied During Finalization
1. **Expanded Domain 12 cleanly from 4 → 6 tables** (`ai_listing_analyses`, `ai_saved_budgets`, `ai_generated_descriptions` aligned across inventory; total planned tables `50`).
2. **Added deterministic arithmetic `CHECK`s on `ai_saved_budgets`** while intentionally **allowing negative `remaining_amount`** when expenses exceed income!
3. **Added `0..100` score/confidence `CHECK`s**, `expires_at > generated_at`, and clear `ON DELETE` privacy/audit policies (`CASCADE` for user-deletable chats/drafts, `RESTRICT` for listing risk audit).

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE ai_interactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    interaction_type VARCHAR(30) NOT NULL,
    session_reference VARCHAR(100) NULL,
    user_message TEXT NOT NULL,
    ai_response TEXT NULL,
    model_name VARCHAR(100) NULL,
    interaction_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_interactions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_ai_interaction_type CHECK (interaction_type IN ('ASSISTANT', 'NATURAL_SEARCH')),
    CONSTRAINT chk_ai_interaction_status CHECK (interaction_status IN ('SUCCESS', 'FAILED')),
    INDEX idx_ai_interactions_user_time (user_id, created_at),
    INDEX idx_ai_interactions_session (session_reference)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_recommendations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    recommendation_score DECIMAL(5,2) NOT NULL,
    recommendation_reason TEXT NULL,
    recommendation_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    generated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_recs_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_ai_recs_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    CONSTRAINT chk_ai_recs_score CHECK (recommendation_score BETWEEN 0 AND 100),
    CONSTRAINT chk_ai_recs_status CHECK (recommendation_status IN ('ACTIVE', 'VIEWED', 'DISMISSED', 'EXPIRED')),
    CONSTRAINT chk_ai_recs_expiry CHECK (expires_at IS NULL OR expires_at > generated_at),
    INDEX idx_ai_recs_student_status_score (student_id, recommendation_status, recommendation_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_listing_analyses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    quality_score DECIMAL(5,2) NULL,
    risk_level VARCHAR(20) NOT NULL DEFAULT 'LOW',
    missing_information JSON NULL,
    suspicious_content JSON NULL,
    improvement_suggestions TEXT NULL,
    model_name VARCHAR(100) NULL,
    analysis_status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    analysed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_listing_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE RESTRICT,
    CONSTRAINT fk_ai_listing_owner FOREIGN KEY (owner_id) REFERENCES owner_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_ai_listing_score CHECK (quality_score IS NULL OR quality_score BETWEEN 0 AND 100),
    CONSTRAINT chk_ai_listing_risk CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH')),
    CONSTRAINT chk_ai_listing_status CHECK (analysis_status IN ('COMPLETED', 'FAILED')),
    INDEX idx_ai_listing_room_time (room_id, analysed_at),
    INDEX idx_ai_listing_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_complaint_analyses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    suggested_category VARCHAR(50) NULL,
    suggested_priority VARCHAR(20) NULL,
    complaint_summary TEXT NULL,
    suggested_action TEXT NULL,
    confidence_score DECIMAL(5,2) NULL,
    model_name VARCHAR(100) NULL,
    analysis_status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    analysed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_complaint_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON DELETE CASCADE,
    CONSTRAINT chk_ai_complaint_priority CHECK (suggested_priority IS NULL OR suggested_priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    CONSTRAINT chk_ai_complaint_confidence CHECK (confidence_score IS NULL OR confidence_score BETWEEN 0 AND 100),
    CONSTRAINT chk_ai_complaint_status CHECK (analysis_status IN ('COMPLETED', 'FAILED')),
    INDEX idx_ai_complaint_complaint_id (complaint_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_saved_budgets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    budget_name VARCHAR(100) NOT NULL,
    monthly_income DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    accommodation_budget DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    food_budget DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    travel_budget DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    other_expenses DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_expenses DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    remaining_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_budgets_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_ai_budget_income CHECK (monthly_income >= 0),
    CONSTRAINT chk_ai_budget_accomm CHECK (accommodation_budget >= 0),
    CONSTRAINT chk_ai_budget_food CHECK (food_budget >= 0),
    CONSTRAINT chk_ai_budget_travel CHECK (travel_budget >= 0),
    CONSTRAINT chk_ai_budget_other CHECK (other_expenses >= 0),
    CONSTRAINT chk_ai_budget_total CHECK (total_expenses = accommodation_budget + food_budget + travel_budget + other_expenses),
    CONSTRAINT chk_ai_budget_remaining CHECK (remaining_amount = monthly_income - total_expenses),
    INDEX idx_ai_budgets_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_generated_descriptions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    room_id BIGINT NULL,
    generated_description TEXT NOT NULL,
    generation_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    model_name VARCHAR(100) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_desc_owner FOREIGN KEY (owner_id) REFERENCES owner_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_ai_desc_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE SET NULL,
    CONSTRAINT chk_ai_desc_status CHECK (generation_status IN ('DRAFT', 'ACCEPTED', 'REJECTED')),
    INDEX idx_ai_desc_owner_id (owner_id),
    INDEX idx_ai_desc_room_id (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
