# DB Task 14 – Notifications & Admin Management Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (7):** `notifications`, `notification_templates`, `notification_logs`, `admin_activity_logs`, `system_settings`, `admin_announcements`, `reported_reviews`
> *(Retained `reported_reviews` from DB Task 1 so Admin review moderation stays supported. Renamed `notification_deliveries` → `notification_logs`, `admin_action_logs` → `admin_activity_logs`, `platform_settings` → `system_settings`; added `notification_templates` and `admin_announcements`. Updated total planned tables from `50` to **`52`**.)*

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ NOTIFICATIONS : "1:N receives"
    NOTIFICATION_TEMPLATES ||--o{ NOTIFICATION_LOGS : "0..1:N formats"
    USERS ||--o{ NOTIFICATION_LOGS : "1:N sent_to"
    NOTIFICATIONS ||--o{ NOTIFICATION_LOGS : "0..1:N tracks_delivery"
    USERS ||--o{ ADMIN_ACTIVITY_LOGS : "1:N performs"
    USERS ||--o{ SYSTEM_SETTINGS : "0..1:N updates"
    USERS ||--o{ ADMIN_ANNOUNCEMENTS : "1:N publishes"
    REVIEWS ||--o{ REPORTED_REVIEWS : "1:N flagged_in"
    USERS ||--o{ REPORTED_REVIEWS : "reported_by / reviewed_by"
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `notifications`
In-app notifications for Students, Owners, and Admins.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `title` | `VARCHAR(150)` | NO | – | Notification title |
| `message` | `TEXT` | NO | – | Notification message |
| `notification_type` | `VARCHAR(50)` | NO | – | `CHECK (notification_type IN ('BOOKING','PAYMENT','RENT','COMPLAINT','LEAVE','LISTING','ANNOUNCEMENT','SYSTEM'))` |
| `reference_type` | `VARCHAR(50)` | YES | `NULL` | Polymorphic module key (validated in backend) |
| `reference_id` | `BIGINT` | YES | `NULL` | Polymorphic record ID (validated in backend) |
| `event_key` | `VARCHAR(100)` | YES | `NULL` | Optional idempotency key (e.g., `RENT_REMINDER:2:TWO_DAYS_BEFORE`) |
| `is_read` | `BOOLEAN` | NO | `FALSE` | Read status |
| `read_at` | `DATETIME` | YES | `NULL` | Timestamp read |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |

**Constraints & Indexes:**
- `UNIQUE (user_id, event_key)` (`uk_notifications_user_event`) — prevents duplicate notifications for the same business event (MySQL allows multiple `NULL`s).
- `idx_notifications_user_read_time` (`user_id`, `is_read`, `created_at`).

---

### 2.2 `notification_templates`
Reusable parameterized templates (`{{studentName}}`, `{{roomName}}`, etc.).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `template_code` | `VARCHAR(100)` | NO | – | `UNIQUE` (`uk_notif_tpl_code`), e.g., `BOOKING_APPROVED` |
| `notification_type` | `VARCHAR(50)` | NO | – | Category |
| `channel` | `VARCHAR(20)` | NO | – | `CHECK (channel IN ('EMAIL', 'IN_APP', 'WHATSAPP'))` |
| `subject` | `VARCHAR(200)` | NO | – | Email subject or in-app title |
| `message_template` | `TEXT` | NO | – | Template with placeholders |
| `is_active` | `BOOLEAN` | NO | `TRUE` | Active flag |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

---

### 2.3 `notification_logs`
External channel delivery audit (never stores SMTP passwords or API keys).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `user_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `template_id` | `BIGINT` | YES | `NULL` | `FK → notification_templates(id) ON DELETE SET NULL` |
| `notification_id` | `BIGINT` | YES | `NULL` | `FK → notifications(id) ON DELETE SET NULL` |
| `channel` | `VARCHAR(20)` | NO | `'EMAIL'` | `CHECK (channel IN ('EMAIL', 'IN_APP', 'WHATSAPP'))` |
| `recipient` | `VARCHAR(150)` | NO | – | Target email/address |
| `subject` | `VARCHAR(200)` | YES | `NULL` | Rendered subject |
| `delivery_status` | `VARCHAR(20)` | NO | `'PENDING'` | `CHECK (delivery_status IN ('PENDING', 'SENT', 'FAILED'))` |
| `provider_reference` | `VARCHAR(150)` | YES | `NULL` | Provider message ID |
| `failure_reason` | `TEXT` | YES | `NULL` | Failure details for retries |
| `sent_at` | `DATETIME` | YES | `NULL` | Delivery timestamp |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |

**Indexes:** `idx_notif_logs_user_status` (`user_id`, `delivery_status`), `idx_notif_logs_notification_id` (`notification_id`), `idx_notif_logs_status_created` (`delivery_status`, `created_at`).

---

### 2.4 `admin_activity_logs`
Append-only administrative audit history (no edits/deletes in normal app operations).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `admin_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `action_type` | `VARCHAR(100)` | NO | – | e.g., `OWNER_VERIFIED`, `LISTING_REJECTED`, `USER_BLOCKED` |
| `module_name` | `VARCHAR(50)` | NO | – | e.g., `OWNER`, `LISTING`, `USER`, `REVIEW` |
| `reference_id` | `BIGINT` | YES | `NULL` | Target record ID |
| `description` | `TEXT` | YES | `NULL` | Action details |
| `ip_address` | `VARCHAR(45)` | YES | `NULL` | IPv4/IPv6 address |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Action timestamp |

**Indexes:** `idx_admin_logs_admin_time` (`admin_id`, `created_at`), `idx_admin_logs_module_ref` (`module_name`, `reference_id`).

---

### 2.5 `system_settings`
Configurable non-secret business rules (never stores API keys, DB passwords, or Razorpay secrets).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `setting_key` | `VARCHAR(100)` | NO | – | `UNIQUE` (`uk_system_settings_key`) |
| `setting_value` | `TEXT` | NO | – | Configured value |
| `description` | `VARCHAR(255)` | YES | `NULL` | Setting purpose |
| `updated_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Last updated timestamp |

*Seed examples:* `PLATFORM_NAME=RoomIO`, `DEFAULT_CURRENCY=INR`, `DEFAULT_NOTICE_PERIOD_DAYS=30` *(copied to new agreements only)*, `RENT_REMINDER_DAYS=2`, `LISTING_APPROVAL_REQUIRED=true`.

---

### 2.6 `admin_announcements`
Platform-wide or role-targeted announcements published by Admins.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `admin_id` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `title` | `VARCHAR(150)` | NO | – | Announcement title |
| `message` | `TEXT` | NO | – | Announcement content |
| `target_role` | `VARCHAR(30)` | NO | `'ALL'` | `CHECK (target_role IN ('ALL', 'STUDENT', 'OWNER'))` |
| `announcement_status` | `VARCHAR(20)` | NO | `'DRAFT'` | `CHECK (announcement_status IN ('DRAFT', 'PUBLISHED', 'EXPIRED'))` |
| `publish_at` | `DATETIME` | YES | `NULL` | Publish timestamp |
| `expires_at` | `DATETIME` | YES | `NULL` | Expiry timestamp (`> publish_at` when both present) |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `idx_announcements_status_role` (`announcement_status`, `target_role`, `publish_at`).

---

### 2.7 `reported_reviews` *(Retained from DB Task 1)*
Supports Admin review moderation alongside `reported_listings` (DB Task 5).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `review_id` | `BIGINT` | NO | – | `FK → reviews(id) ON DELETE RESTRICT` |
| `reported_by` | `BIGINT` | NO | – | `FK → users(id) ON DELETE RESTRICT` |
| `reason` | `VARCHAR(100)` | NO | – | e.g., `ABUSIVE_LANGUAGE`, `SPAM`, `FAKE_REVIEW`, `PERSONAL_INFO`, `OTHER` |
| `description` | `TEXT` | YES | `NULL` | Detailed report explanation |
| `report_status` | `VARCHAR(30)` | NO | `'PENDING'` | `CHECK (report_status IN ('PENDING', 'UNDER_REVIEW', 'RESOLVED', 'DISMISSED'))` |
| `reviewed_by` | `BIGINT` | YES | `NULL` | `FK → users(id) ON DELETE SET NULL` |
| `admin_remarks` | `VARCHAR(500)` | YES | `NULL` | Moderation note |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Report timestamp |
| `reviewed_at` | `DATETIME` | YES | `NULL` | Review timestamp |

**Indexes:** `idx_reported_reviews_review_id` (`review_id`), `idx_reported_reviews_status_date` (`report_status`, `created_at`).

## 3. Refinements Applied During Finalization
1. **Added `event_key` + `UNIQUE (user_id, event_key)`** on `notifications` to guarantee DB-level duplicate-event protection (pairs cleanly with `rent_reminders`).
2. **Retained `reported_reviews`** from DB Task 1 so Admin review moderation is fully covered (52 tables total across 14 domains).
3. **Used `ON DELETE RESTRICT` on user/audit FKs** (users are soft-blocked via `account_status`, preserving notification and admin audit history).
4. **Added date-order `CHECK`** on `admin_announcements` (`expires_at > publish_at`) and extensible `channel` (`EMAIL`, `IN_APP`, `WHATSAPP`).

## 4. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    reference_type VARCHAR(50) NULL,
    reference_id BIGINT NULL,
    event_key VARCHAR(100) NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_notifications_user_event UNIQUE (user_id, event_key),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_notifications_type CHECK (notification_type IN ('BOOKING', 'PAYMENT', 'RENT', 'COMPLAINT', 'LEAVE', 'LISTING', 'ANNOUNCEMENT', 'SYSTEM')),
    INDEX idx_notifications_user_read_time (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notification_templates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    template_code VARCHAR(100) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message_template TEXT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_notif_tpl_code UNIQUE (template_code),
    CONSTRAINT chk_notif_tpl_channel CHECK (channel IN ('EMAIL', 'IN_APP', 'WHATSAPP'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notification_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    template_id BIGINT NULL,
    notification_id BIGINT NULL,
    channel VARCHAR(20) NOT NULL DEFAULT 'EMAIL',
    recipient VARCHAR(150) NOT NULL,
    subject VARCHAR(200) NULL,
    delivery_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    provider_reference VARCHAR(150) NULL,
    failure_reason TEXT NULL,
    sent_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_notif_logs_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_notif_logs_template FOREIGN KEY (template_id) REFERENCES notification_templates (id) ON DELETE SET NULL,
    CONSTRAINT fk_notif_logs_notification FOREIGN KEY (notification_id) REFERENCES notifications (id) ON DELETE SET NULL,
    CONSTRAINT chk_notif_logs_channel CHECK (channel IN ('EMAIL', 'IN_APP', 'WHATSAPP')),
    CONSTRAINT chk_notif_logs_status CHECK (delivery_status IN ('PENDING', 'SENT', 'FAILED')),
    INDEX idx_notif_logs_user_status (user_id, delivery_status),
    INDEX idx_notif_logs_notification_id (notification_id),
    INDEX idx_notif_logs_status_created (delivery_status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE admin_activity_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    action_type VARCHAR(100) NOT NULL,
    module_name VARCHAR(50) NOT NULL,
    reference_id BIGINT NULL,
    description TEXT NULL,
    ip_address VARCHAR(45) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_admin_logs_admin FOREIGN KEY (admin_id) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_admin_logs_admin_time (admin_id, created_at),
    INDEX idx_admin_logs_module_ref (module_name, reference_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE system_settings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    setting_key VARCHAR(100) NOT NULL,
    setting_value TEXT NOT NULL,
    description VARCHAR(255) NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_system_settings_key UNIQUE (setting_key),
    CONSTRAINT fk_system_settings_user FOREIGN KEY (updated_by) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE admin_announcements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    target_role VARCHAR(30) NOT NULL DEFAULT 'ALL',
    announcement_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    publish_at DATETIME NULL,
    expires_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_announcements_admin FOREIGN KEY (admin_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_announcements_role CHECK (target_role IN ('ALL', 'STUDENT', 'OWNER')),
    CONSTRAINT chk_announcements_status CHECK (announcement_status IN ('DRAFT', 'PUBLISHED', 'EXPIRED')),
    CONSTRAINT chk_announcements_dates CHECK (expires_at IS NULL OR publish_at IS NULL OR expires_at > publish_at),
    INDEX idx_announcements_status_role (announcement_status, target_role, publish_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reported_reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    review_id BIGINT NOT NULL,
    reported_by BIGINT NOT NULL,
    reason VARCHAR(100) NOT NULL,
    description TEXT NULL,
    report_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    reviewed_by BIGINT NULL,
    admin_remarks VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reported_reviews_review FOREIGN KEY (review_id) REFERENCES reviews (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reported_reviews_reporter FOREIGN KEY (reported_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reported_reviews_reviewer FOREIGN KEY (reviewed_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_reported_reviews_status CHECK (report_status IN ('PENDING', 'UNDER_REVIEW', 'RESOLVED', 'DISMISSED')),
    INDEX idx_reported_reviews_review_id (review_id),
    INDEX idx_reported_reviews_status_date (report_status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
