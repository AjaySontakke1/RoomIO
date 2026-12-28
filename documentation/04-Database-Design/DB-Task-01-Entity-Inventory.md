# DB Task 1 – Entity Inventory & Database Standards

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet)
> **Database:** MySQL `8.0` · **Schema Name:** `roomio_db` · **Charset:** `utf8mb4` / `utf8mb4_unicode_ci`

## 1. Global Database Standards

| Setting | Finalized Decision |
|---|---|
| Database Engine | MySQL `8.0` (`InnoDB`) |
| Database Name | `roomio_db` |
| ORM | Spring Data JPA / Hibernate |
| Primary Key | `BIGINT` (`AUTO_INCREMENT` / `GenerationType.IDENTITY`) |
| Date Format | `DATE` |
| Date & Time | `DATETIME` |
| Money / Currency | `DECIMAL(12,2)` (never `FLOAT` or `DOUBLE`) |
| Passwords | BCrypt hash (`VARCHAR(255)`), never plain text |
| Relationship Rule | **1 Owner → N Properties → N Rooms** (finalized) |

## 2. Design Principles
1. Every table has a primary key (`id BIGINT`).
2. Foreign keys enforce referential integrity.
3. Avoid unnecessary duplication; normalize core relationships.
4. Booking and payment operations execute inside database transactions.
5. Financial/payment records are never deleted when bookings cancel.
6. AI outputs are stored separately and never overwrite verified business data.
7. Workflow status transitions preserve audit history.
8. Sensitive user data is protected by backend RBAC and ownership checks.

## 3. Complete Entity / Table Inventory (14 Domains)

| # | Domain | Planned Tables | Notes |
|---|---|---|---|
| 1 | Authentication & Users | `users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens` | Finalized in **DB Task 2** |
| 2 | Student & Owner Profiles | `student_profiles`, `owner_profiles`, `owner_verification_documents` | Next: **DB Task 3** |
| 3 | Property & Rooms | `properties`, `rooms`, `room_images`, `amenities`, `room_amenities` | DB Task 4 |
| 4 | Listing Approval & Moderation | `listing_approvals`, `listing_audit_logs`, `reported_listings` | DB Task 5 |
| 5 | Search & Preferences | `student_preferences`, `wishlists` | DB Task 6 (comparison computed dynamically) |
| 6 | Booking Management | `bookings`, `booking_status_history` | DB Task 7 |
| 7 | Payment Management | `payments`, `payment_transactions`, `receipts`, `refunds` | DB Task 8 |
| 8 | Monthly Rent Management | `rents`, `rent_reminders` | DB Task 9 |
| 9 | Complaints & Maintenance | `complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history` | Finalized in **DB Task 10** |
| 10 | Rental Agreement, Leave & Replacement | `rental_agreements`, `leave_requests`, `replacement_candidates`, `replacement_proposals`, `replacement_approvals`, `leave_concessions`, `final_settlements`, `move_out_inspections`, `move_out_inspection_images` | Finalized in **DB Task 11** |
| 11 | Reviews & Stay Checklists | `reviews`, `stay_checklists`, `checklist_items` | DB Task 12 |
| 12 | AI Management | `ai_interactions`, `ai_recommendations`, `ai_listing_analyses`, `ai_complaint_analyses`, `ai_saved_budgets`, `ai_generated_descriptions` | Finalized in **DB Task 13** (covers all 7 AI features) |
| 13 | Notifications | `notifications`, `notification_templates`, `notification_logs` | Finalized in **DB Task 14** |
| 14 | Admin Management | `admin_activity_logs`, `system_settings`, `admin_announcements`, `reported_reviews` | Finalized in **DB Task 14** |

**Total planned tables:** **52 tables** across 14 domains (updated from 50 in DB Task 14 after adding `notification_templates` and `admin_announcements` while retaining `reported_reviews`; SQL executed in DB Task 16).
*(Note: `ai_review_summaries` from the earlier high-level blueprint can be added in DB Task 13 if review summary persistence is kept.)*

## 4. Confirmed Structural Decision
- **One owner** can register **multiple properties** (`owners 1 : N properties`).
- **One property** can contain **multiple rooms** (`properties 1 : N rooms`).
- Each room belongs to exactly **one property**, and each property belongs to exactly **one owner**.
