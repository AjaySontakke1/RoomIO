# 04 – Database Design (MySQL 8.0)

RoomIO uses **MySQL 8.0** (`roomio_db`) with **Spring Data JPA (Hibernate)** and **UTF-8 (`utf8mb4`)** encoding.

> **Updated Development Approach:** All **56 tables** are finalized as design blueprints in **DB Tasks 1–15**. Rather than executing 15 manual `CREATE TABLE` scripts, RoomIO uses **Entity-driven JPA + Hibernate (`ddl-auto=update`)** during development (Flyway recommended for production). Minimal SQL scripts for `roomio_db` creation and seed data are stored in [`database/`](../../database/).

## Completed Database Design Documents
- [DB-Task-01-Entity-Inventory.md](DB-Task-01-Entity-Inventory.md) — **Finalized** (14 domains, 46 planned tables, global DB standards, `1 Owner → N Properties → N Rooms`)
- [DB-Task-02-User-Auth-Design.md](DB-Task-02-User-Auth-Design.md) — **Finalized** (`users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens`, constraints, indexes, ER diagram & draft DDL)
- [DB-Task-03-Student-Owner-Verification.md](DB-Task-03-Student-Owner-Verification.md) — **Finalized** (`student_profiles`, `owner_profiles`, `owner_verification_documents`, constraints, security rules, workflow & draft DDL)
- [DB-Task-04-Property-Room-Amenities.md](DB-Task-04-Property-Room-Amenities.md) — **Finalized** (`properties`, `rooms` incl. `listing_status`, `room_images`, `amenities`, `room_amenities`, availability rules, constraints, indexes & draft DDL)
- [DB-Task-05-Listing-Approval-Audit.md](DB-Task-05-Listing-Approval-Audit.md) — **Finalized** (`listing_approvals`, `listing_audit_logs`, `reported_listings`, status transitions, constraints & draft DDL)
- [DB-Task-06-Search-Wishlist-Preferences.md](DB-Task-06-Search-Wishlist-Preferences.md) — **Finalized** (`student_preferences`, `wishlists`, Haversine distance & search workflow, constraints & draft DDL)
- [DB-Task-07-Booking-Availability.md](DB-Task-07-Booking-Availability.md) — **Finalized** (`bookings`, `booking_status_history`, overlap formula, pessimistic locking, state machine & draft DDL)
- [DB-Task-08-Payments-Receipts-Refunds.md](DB-Task-08-Payments-Receipts-Refunds.md) — **Finalized** (`payments`, `payment_transactions`, `receipts`, `refunds`, Razorpay verification, idempotency & draft DDL)
- [DB-Task-09-Rent-Reminders.md](DB-Task-09-Rent-Reminders.md) — **Finalized** (`rents`, `rent_reminders`, 2-day reminder duplicate guard, partial-payment link & draft DDL)
- [DB-Task-10-Complaints-Maintenance.md](DB-Task-10-Complaints-Maintenance.md) — **Finalized** (`complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history`, lifecycle & draft DDL)
- [DB-Task-11-Agreement-Leave-Replacement.md](DB-Task-11-Agreement-Leave-Replacement.md) — **Finalized** (9 tables: agreements, leave, replacement, mutual concession, settlement, inspections + `bookings.replaces_booking_id`)
- [DB-Task-12-Reviews-Checklists.md](DB-Task-12-Reviews-Checklists.md) — **Finalized** (`reviews`, `stay_checklists`, `checklist_items`, rating `1..5` checks & draft DDL)
- [DB-Task-13-AI-Management.md](DB-Task-13-AI-Management.md) — **Finalized** (6 tables covering all 7 AI features, deterministic budget checks & draft DDL)
- [DB-Task-14-Notifications-Admin.md](DB-Task-14-Notifications-Admin.md) — **Finalized** (7 tables incl. templates, logs, announcements & `reported_reviews`, `event_key` dedupe & draft DDL)
- [DB-Task-15-Complete-ER-Integration.md](DB-Task-15-Complete-ER-Integration.md) — **Finalized** (verified **56-table** audit, integrated ER diagrams, `payment_allocations`, canonical `replacement_candidates`, deferred FKs & `database/` script plan)

## Next Database Design Task
- **DB Task 16:** Generate `database/01..15_*.sql` scripts, execute in MySQL `roomio_db`, seed initial data, and verify all 56 tables & foreign keys!

## Local Setup (No `.properties` Files Committed)
1. Do **not** commit `application.properties` or any `.properties` files to GitHub (all `*.properties` and `*.properties.example` files are gitignored).
2. Create `backend/src/main/resources/application.properties` locally using the template in [backend/README.md](../../backend/README.md).
3. Enter your local MySQL username and password (or set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables).
