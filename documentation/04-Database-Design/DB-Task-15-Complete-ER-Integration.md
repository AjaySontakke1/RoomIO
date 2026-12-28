# DB Task 15 – Complete RoomIO ER Diagram & Relationship Integration

> **Status:** Finalized (Logical Design Integrated – SQL scripts generated & executed in **DB Task 16**)
> **Verified Grand Total:** **56 tables** across **14 domains** (organized into **15 ordered SQL scripts** under `database/`).

## 1. Final Verified Table Count Audit

| Domain | Tables | Count | Design Doc |
|---|---|---|---|
| 1. Auth & Users | `users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens` | 5 | [DB-Task-02](DB-Task-02-User-Auth-Design.md) |
| 2. Profiles & Verification | `student_profiles`, `owner_profiles`, `owner_verification_documents` | 3 | [DB-Task-03](DB-Task-03-Student-Owner-Verification.md) |
| 3. Property, Room & Amenities | `properties`, `rooms`, `room_images`, `amenities`, `room_amenities` | 5 | [DB-Task-04](DB-Task-04-Property-Room-Amenities.md) |
| 4. Listing Approval & Moderation | `listing_approvals`, `listing_audit_logs`, `reported_listings` | 3 | [DB-Task-05](DB-Task-05-Listing-Approval-Audit.md) |
| 5. Search & Preferences | `student_preferences`, `wishlists` | 2 | [DB-Task-06](DB-Task-06-Search-Wishlist-Preferences.md) |
| 6. Booking & Availability | `bookings`, `booking_status_history` | 2 | [DB-Task-07](DB-Task-07-Booking-Availability.md) |
| 7. Payments & Allocations | `payments`, `payment_transactions`, **`payment_allocations`**, `receipts`, `refunds` | 5 | [DB-Task-08](DB-Task-08-Payments-Receipts-Refunds.md) |
| 8. Monthly Rent & Reminders | `rents`, `rent_reminders` | 2 | [DB-Task-09](DB-Task-09-Rent-Reminders.md) |
| 9. Complaints & Maintenance | `complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history` | 4 | [DB-Task-10](DB-Task-10-Complaints-Maintenance.md) |
| 10. Agreement, Leave & Replacement | `rental_agreements`, `leave_requests`, `replacement_candidates`, `replacement_proposals`, `replacement_approvals`, `leave_concessions`, `final_settlements`, `move_out_inspections`, `move_out_inspection_images` | 9 | [DB-Task-11](DB-Task-11-Agreement-Leave-Replacement.md) |
| 11. Reviews & Stay Checklists | `reviews`, `stay_checklists`, `checklist_items` | 3 | [DB-Task-12](DB-Task-12-Reviews-Checklists.md) |
| 12. AI Management | `ai_interactions`, `ai_recommendations`, `ai_listing_analyses`, `ai_complaint_analyses`, `ai_saved_budgets`, `ai_generated_descriptions` | 6 | [DB-Task-13](DB-Task-13-AI-Management.md) |
| 13. Notifications | `notifications`, `notification_templates`, `notification_logs` | 3 | [DB-Task-14](DB-Task-14-Notifications-Admin.md) |
| 14. Admin Management | `admin_activity_logs`, `system_settings`, `admin_announcements`, `reported_reviews` | 4 | [DB-Task-14](DB-Task-14-Notifications-Admin.md) |
| **Grand Total** | **All 14 Domains Integrated** | **56** | **Ready for DB Task 16** |

*(Integration audit fixed an earlier running-text drift where totals were undercounted; the true sum above is exactly **56 tables**.)*

## 2. Integration Corrections Applied in DB Task 15
1. **Added `payment_allocations`** in [DB-Task-08](DB-Task-08-Payments-Receipts-Refunds.md) and removed redundant `payments.rent_id` so one payment can cleanly allocate across `ADVANCE`, `RENT`, `DEPOSIT`, `SETTLEMENT`, or `OTHER` (with partial payments & reconciliation!).
2. **Removed duplicate `user_id` from `replacement_candidates`** in [DB-Task-11](DB-Task-11-Agreement-Leave-Replacement.md) — `student_profile_id` (`UNIQUE`, FK → `student_profiles.id`) is now the single canonical link (zero risk of mismatched user vs. profile IDs).
3. **Verified previously added integration tables/columns:**
   - `rooms.listing_status` (DB Task 4/5) ✅
   - `bookings.replaces_booking_id` self-FK (DB Task 7/11) ✅
   - `complaint_status_history` (DB Task 10) ✅
   - `move_out_inspection_images` (DB Task 11) ✅
   - `notifications.event_key` + `UNIQUE (user_id, event_key)` (DB Task 14) ✅
   - `reported_reviews` (DB Task 14) ✅

## 3. Integrated ER Diagrams (Grouped for Readability)

### 3.1 High-Level Core Platform Flow
```mermaid
erDiagram
    USERS ||--o| STUDENT_PROFILES : "1:1"
    USERS ||--o| OWNER_PROFILES : "1:1"
    OWNER_PROFILES ||--o{ PROPERTIES : "1:N"
    PROPERTIES ||--o{ ROOMS : "1:N"
    STUDENT_PROFILES ||--o{ BOOKINGS : "1:N"
    ROOMS ||--o{ BOOKINGS : "1:N"
    BOOKINGS ||--o| BOOKINGS : "replaces"
    BOOKINGS ||--o| RENTAL_AGREEMENTS : "1:0..1"
    BOOKINGS ||--o{ PAYMENTS : "1:N"
    BOOKINGS ||--o{ RENTS : "1:N"
    BOOKINGS ||--o{ COMPLAINTS : "1:N"
    BOOKINGS ||--o{ LEAVE_REQUESTS : "1:N"
    BOOKINGS ||--o| REVIEWS : "1:0..1"
```

### 3.2 Authentication & Profiles
```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : assigned
    ROLES ||--o{ USER_ROLES : grants
    USERS ||--o{ EMAIL_VERIFICATION_TOKENS : verifies
    USERS ||--o{ PASSWORD_RESET_TOKENS : resets
    USERS ||--o| STUDENT_PROFILES : has
    USERS ||--o| OWNER_PROFILES : has
    OWNER_PROFILES ||--o{ OWNER_VERIFICATION_DOCUMENTS : uploads
```

### 3.3 Booking, Payments, Allocations & Rent
```mermaid
erDiagram
    BOOKINGS ||--o{ BOOKING_STATUS_HISTORY : tracks
    BOOKINGS ||--o{ PAYMENTS : paid_by
    PAYMENTS ||--o{ PAYMENT_TRANSACTIONS : attempts
    PAYMENTS ||--o{ PAYMENT_ALLOCATIONS : splits_into
    PAYMENTS ||--o| RECEIPTS : issues
    PAYMENTS ||--o{ REFUNDS : refunds
    BOOKINGS ||--o{ RENTS : bills
    RENTS ||--o{ PAYMENT_ALLOCATIONS : settled_by
    RENTS ||--o{ RENT_REMINDERS : reminds
```

### 3.4 Leave, Replacement, Settlement & Checklists
```mermaid
erDiagram
    RENTAL_AGREEMENTS ||--o{ LEAVE_REQUESTS : governs
    LEAVE_REQUESTS ||--o{ REPLACEMENT_PROPOSALS : receives
    STUDENT_PROFILES ||--o| REPLACEMENT_CANDIDATES : registers
    REPLACEMENT_CANDIDATES ||--o{ REPLACEMENT_PROPOSALS : proposed_in
    REPLACEMENT_PROPOSALS ||--o{ REPLACEMENT_APPROVALS : decided_by
    LEAVE_REQUESTS ||--o{ LEAVE_CONCESSIONS : negotiates
    LEAVE_REQUESTS ||--o| FINAL_SETTLEMENTS : settles
    LEAVE_REQUESTS ||--o| MOVE_OUT_INSPECTIONS : inspects
    MOVE_OUT_INSPECTIONS ||--o{ MOVE_OUT_INSPECTION_IMAGES : attaches
    BOOKINGS ||--o{ STAY_CHECKLISTS : has
    STAY_CHECKLISTS ||--o{ CHECKLIST_ITEMS : contains
```

### 3.5 AI, Notifications & Admin
```mermaid
erDiagram
    USERS ||--o{ AI_INTERACTIONS : chats
    STUDENT_PROFILES ||--o{ AI_RECOMMENDATIONS : receives
    STUDENT_PROFILES ||--o{ AI_SAVED_BUDGETS : saves
    OWNER_PROFILES ||--o{ AI_GENERATED_DESCRIPTIONS : drafts
    ROOMS ||--o{ AI_LISTING_ANALYSES : flagged
    COMPLAINTS ||--o{ AI_COMPLAINT_ANALYSES : classified
    USERS ||--o{ NOTIFICATIONS : receives
    NOTIFICATION_TEMPLATES ||--o{ NOTIFICATION_LOGS : formats
    NOTIFICATIONS ||--o{ NOTIFICATION_LOGS : delivers
    USERS ||--o{ ADMIN_ACTIVITY_LOGS : audits
    USERS ||--o{ SYSTEM_SETTINGS : configures
    USERS ||--o{ ADMIN_ANNOUNCEMENTS : posts
    REVIEWS ||--o{ REPORTED_REVIEWS : moderated
```

## 4. Planned `database/` SQL Folder & Exact FK Execution Order (DB Task 16)

```text
RoomIO/database/
├── 01_create_database.sql
├── 02_users_authentication.sql      (5 tables)
├── 03_profiles.sql                  (3 tables)
├── 04_properties_rooms.sql          (5 tables)
├── 05_listing_management.sql        (3 tables)
├── 06_search_wishlist.sql           (2 tables)
├── 07_booking.sql                   (2 tables)
├── 08_payments.sql                  (5 tables – payment_allocations.rent_id FK deferred)
├── 09_rent_management.sql           (2 tables)
├── 10_complaints.sql                (4 tables)
├── 11_leave_replacement.sql         (9 tables)
├── 12_reviews.sql                   (3 tables)
├── 13_ai_management.sql             (6 tables)
├── 14_notifications_admin.sql       (7 tables + deferred cross-module FKs)
└── 15_seed_data.sql                 (roles, amenities, settings, templates)
```

### Deferred Cross-Module Foreign Keys (Zero Circular Errors)
Executed in `14_notifications_admin.sql` (or a final `ALTER TABLE` block) after all referenced tables exist:
1. `ALTER TABLE payment_allocations ADD CONSTRAINT fk_pay_alloc_rent FOREIGN KEY (rent_id) REFERENCES rents (id) ON DELETE RESTRICT;`
2. `ALTER TABLE refunds ADD CONSTRAINT fk_refunds_leave_request FOREIGN KEY (leave_request_id) REFERENCES leave_requests (id) ON DELETE RESTRICT;`

## 5. Cross-Row Business Rules Enforced in Transactional Services
Where MySQL `CHECK` constraints cannot enforce cross-row invariants:
1. **Booking overbooking:** `SELECT ... FOR UPDATE` on `rooms` inside `@Transactional` + open-ended date-overlap formula.
2. **Payment allocation cap:** `SUM(payment_allocations.allocated_amount) <= payments.amount`; `allocation_type = 'RENT'` requires `rent_id IS NOT NULL`.
3. **Refund cap:** `SUM(pending + processed refunds) <= payments.amount`.
4. **Mutual concession:** `AGREED` only when `owner_accepted = TRUE AND student_accepted = TRUE` on identical `final_concession`.
5. **Single primary room image:** At most one `room_images.is_primary = TRUE` per room inside transaction.
6. **Review eligibility:** Allowed only when linked booking is `COMPLETED` and belongs to the student.
7. **Duplicate active reports:** Block duplicate `PENDING`/`UNDER_REVIEW` reports by same reporter on same room/review.
8. **AI authority boundary:** AI outputs never overwrite `rooms.listing_status`, `complaints.priority`, `payments.payment_status`, or booking records.
9. **Unresolved rule reminder:** `₹100 cashback / 10-day` condition stays intentionally uncoded until clarified.
