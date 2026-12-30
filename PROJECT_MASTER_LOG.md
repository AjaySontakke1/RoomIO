# RoomIO – Master Project Log, Blueprint & College Progress Report

> **SINGLE SOURCE OF TRUTH**
>
> This is the **one master file** for the entire RoomIO project. It stores the frozen project blueprint, folder structure, module-by-module progress tracker, weekly college progress reports, test evidence, open decisions, and **every Git commit and change**.
>
> **Persistent Reminder:** Whenever ANY code, folder, config, documentation, test, or Git commit changes in RoomIO, update this file (technical tracker) and [COLLEGE_PROJECT_REPORT.md](COLLEGE_PROJECT_REPORT.md) (formal college report) in the same step/commit. **Never mark incomplete or untested work as Completed.**

---

## 1. Project Overview & Identity

- **Project Title:** RoomIO – AI-Powered Student Accommodation and Rental Management Platform
- **Tagline:** *Find. Book. Stay.*
- **Platform:** Web application first (Backend first → React frontend)
- **Architecture Style:** Modular Monolith (Spring Boot + REST APIs + MySQL + React.js)
- **Repository:** https://github.com/AjaySontakke1/RoomIO.git
- **Developer:** Ajay Sontakke (`sontakkeajay05@gmail.com`)
- **Dual Goal:**
  1. Resume & interview-ready software engineering project.
  2. Complete college academic project with weekly reports, diagrams, test evidence, and final report.

### 1.1 Problem Statement
Students face difficulties finding affordable accommodation near their colleges, comparing rooms, checking availability, understanding total rental expenses, and managing their stay. Property owners face difficulties advertising rooms, managing booking requests, collecting rent, maintaining tenant records, and handling maintenance complaints. Manual processes cause communication gaps, inaccurate information, missed payments, and disputes.

**Proposed Solution:** One centralized web platform connecting students, property owners, and platform administrators — enhanced with 7 practical AI capabilities, hybrid listing trust controls, automated reminders, and transparent leave/replacement settlement workflows.

### 1.2 Objectives
1. Simplify room discovery and comparison for students.
2. Improve transparency in rent, deposit, notice period, and room details.
3. Provide secure online booking and server-verified Razorpay payments.
4. Simplify property, room, tenant, and rent management for owners.
5. Automate rent reminders and in-app/email notifications.
6. Strengthen listing trust through owner verification and hybrid listing approval.
7. Integrate 7 practical AI features with strict validation and human final decisions.
8. Provide lean, centralized administrative oversight and audit logs.

---

## 2. Frozen Scope & Business Rules

### 2.1 User Roles & Panels (3 Panels + Public Site)
- **Public Website:** Home, Search, Room Details, About, Contact, Login, Registration
- **Student Panel:** Auth, Profile, Discovery/Smart Search, AI Natural-Language Search, AI Recommendations, Room Comparison, Budget Planner, Wishlist, Booking, Payments, Monthly Rent & Receipts, Complaints + AI Complaint Assistant, Leave/Replacement Requests, Reviews, Notifications, AI Student Assistant, Rental Agreements, Move-in/out Checklists
- **Owner Panel:** Auth, Profile & Verification, Property & Room Management, Image Management, Location, Listing Status, AI Listing Generator, AI Listing Quality Check, Availability, Booking Approval, Active Tenants, Advance/Monthly Rent & Payments, Complaints, Leave/Replacement/Concession Management, Reviews, Performance Dashboard, Maintenance History, Agreements, Notifications
- **Admin Panel (Lean Central Management):** Admin Auth, Dashboard Stats, Student & Owner Management, Owner Verification Review, Hybrid Listing Approval, AI Risk Review, Room/Booking/Payment/Refund Monitoring, Escalated Complaints, Reported Listings/Reviews Moderation, Reports & Analytics, Announcements, Audit Logs, System Settings

### 2.2 Hybrid Listing Approval Workflow
- **Email verification** is mandatory and separate from **Owner verification**.
- **Verified owners:** Valid listings publish immediately (still checked by AI quality/risk analysis).
- **New / unverified owners:** Listings require Admin approval before becoming visible to students.
- **AI role:** Flags potential risks, missing details, duplicates, and inconsistencies. **AI never approves or permanently rejects listings.**
- All approval decisions are recorded in `ListingAuditLog`.

### 2.3 All 7 Frozen AI Features
1. **AI Natural-Language Room Search** – Extracts validated structured search criteria from plain English; backend queries MySQL (AI never invents rooms).
2. **Personalized Room Recommendations** – Deterministic Java scoring (**Budget 30%, Location 30%, Room Type 15%, Amenities 15%, Rating 10%**) + AI explanation.
3. **Listing Quality & Risk Detection** – Flags missing info, duplicates, inconsistencies, misleading claims for human review.
4. **Maintenance Complaint Assistant** – Suggests complaint category and priority; owner confirms actual priority/resolution.
5. **Smart Budget Planner** – Deterministic Java calculation of total monthly cost (rent + electricity + internet + transport) + AI comparison summary.
6. **AI Listing Description Generator** – Generates editable descriptions strictly from owner-provided facts (no invented amenities).
7. **AI Student Assistant** – Answers policy/platform questions and authenticated user-specific queries after JWT & backend authorization checks.

### 2.4 Final Leave, Replacement & Mutual Concession Policy
- **Configurable Notice Period:** Stored per `RentalAgreement` (e.g., 15, 30, 45 days). Existing agreements keep their agreed notice period even if owner updates future policy.
- **Replacement Source:** **Both** the outgoing student and the owner can propose a replacement candidate.
- **Replacement Rules:** Owner has final approval; candidate must register on RoomIO, sign new agreement, and complete payment before old booking closes. Unsuccessful proposals do not cancel the original leave request.
- **Mutual Concession Policy:** Stored separately in `LeaveConcession` (never overwrites original agreement). Records original amount, proposed concession, final agreed concession, owner acceptance, student acceptance, timestamps, and remarks.
- **Settlement & Handover:** Final rent, deposit settlement, move-out inspection, refund record, old booking closure, replacement booking activation, and room availability update.

### 2.5 Frozen Core Business Rules
- Student & Owner support public registration; Admin account creation is controlled.
- Passwords hashed with BCrypt; stateless JWT authentication.
- Room ownership enforced server-side (owners manage only their own rooms).
- Advance payment happens only after owner booking approval.
- Payment status verified server-side (Razorpay signature + webhook + duplicate protection).
- Rent reminders sent 2 days before due date.
- Reviews allowed only for eligible completed stays.
- Refunds must tie to an eligible leave/payment record.

### 2.6 Open / Unresolved Rule (Do NOT Silently Assume)
- **₹100 cashback / 10-day rule:** Still requires user clarification before coding refund eligibility — does it mean leaving within the first 10 days after moving in, or leaving at least 10 days before the agreement ends?

---

## 3. Frozen Technology Stack & Architecture

| Layer | Technology |
|---|---|
| Language | Java 21 target (`<java.version>21</java.version>`; local JDK detected: `22.0.2`) |
| Backend | Spring Boot `3.5.5`, REST API |
| Security | Spring Security, JWT, BCrypt (added in Module 2) |
| ORM / Data Access | Hibernate / Spring Data JPA |
| Database | MySQL (`8.0.43` installed locally; connected in Task 1.4) |
| Frontend | React.js, Vite, Bootstrap 5, React Router, Axios (Phase 7) |
| AI | OpenAI API / suitable LLM provider with structured validated output |
| Payments | Razorpay |
| Email & Scheduling | Spring Boot Mail, Spring `@Scheduled` |
| Maps | Google Maps integration |
| Testing | JUnit 5, Mockito, Postman |
| Build & VCS | Maven (`3.9.11` cached locally), Git & GitHub |

---

## 4. Repository Folder Structure

```text
RoomIO/
├── backend/                          # Spring Boot 3.5.5 + Maven (Java 21 target)
│   ├── .gitignore
│   ├── README.md
│   ├── pom.xml
│   ├── uploads/.gitkeep
│   └── src/
│       ├── main/
│       │   ├── java/com/roomio/
│       │   │   ├── RoomIoApplication.java
│       │   │   ├── config/
│       │   │   ├── common/{response,exception,util,constants}/
│       │   │   ├── security/
│       │   │   ├── authentication/
│       │   │   ├── user/
│       │   │   ├── student/
│       │   │   ├── owner/
│       │   │   ├── property/
│       │   │   ├── room/
│       │   │   ├── listing/
│       │   │   ├── search/
│       │   │   ├── wishlist/
│       │   │   ├── booking/
│       │   │   ├── payment/
│       │   │   ├── rent/
│       │   │   ├── complaint/
│       │   │   ├── leave/
│       │   │   ├── replacement/
│       │   │   ├── agreement/
│       │   │   ├── review/
│       │   │   ├── notification/
│       │   │   ├── admin/
│       │   │   ├── analytics/
│       │   │   └── ai/{config,service,dto,search,recommendation,listing,complaint,budget,assistant}/
│       │   └── resources/
│       │       ├── application.properties
│       │       └── static/
│       └── test/java/com/roomio/
│           └── RoomIoApplicationTests.java
│
├── frontend/                         # React.js + Vite + Bootstrap 5 (Phase 7)
│   ├── README.md
│   ├── public/
│   └── src/
│       ├── assets/{images,icons}/
│       ├── components/{common,navbar,footer,cards}/
│       ├── layouts/
│       ├── pages/{public,student,owner,admin}/
│       ├── features/{authentication,rooms,bookings,payments,complaints,ai}/
│       ├── services/
│       ├── context/
│       ├── hooks/
│       ├── routes/
│       └── utils/
│
├── documentation/                    # College Academic Documentation
│   ├── 01-Synopsis/
│   ├── 02-SRS/
│   ├── 03-System-Design/{UseCaseDiagram,DFD,ERDiagram,ClassDiagram,SequenceDiagram}/
│   ├── 04-Database-Design/
│   ├── 05-API-Documentation/
│   ├── 06-Weekly-Reports/
│   ├── 07-Test-Cases/
│   ├── 08-Screenshots/
│   ├── 09-User-Manual/
│   └── 10-Final-Report/
│
├── PROJECT_MASTER_LOG.md             # THIS FILE (all info, commits, progress report)
├── AGENTS.md                         # Persistent reminder rules
├── .gitignore
└── README.md
```

---

## 5. Master 30-Module Progress Tracker

| Module | Phase | Description | Status | Tests | Docs | Commit |
|---|---|---|---|---|---|---|
| **M1** | P1 | **Project Setup (Tasks 1.1 & 1.4 Done; 1.2, 1.3, 1.5 Pending)** | `In Progress` | `Task 1.1 & 1.4 PASS; 1.5 Pending DB Password` | `Updated` | `7d8bd57` |
| M2 | P1 | User & Authentication (`User`, `Role`, `DataInitializer`, `register`, `verify-email` coded; resend/login/JWT pending) | `In Progress` | `TC-1.3..2.7 PASS` | `Updated` | `694bc00` |
| M3 | P1 | Profile Management & Owner Verification (`StudentProfile`, `OwnerProfile`, enums coded; repos/API/docs pending) | `In Progress` | `TC-2.5 PASS` | `Updated` | `f2f5691` |
| M4 | P2 | Property Management | `Pending` | – | – | – |
| M5 | P2 | Room Management, Images, Amenities | `Pending` | – | – | – |
| M6 | P2 | Hybrid Listing Approval & Audit History | `Pending` | – | – | – |
| M7 | P2 | Room Discovery, Filters, Nearby, Wishlist, Compare | `Pending` | – | – | – |
| M8 | P3 | AI Integration Foundation & Controls | `Pending` | – | – | – |
| M9 | P3 | AI Natural-Language Search | `Pending` | – | – | – |
| M10 | P3 | AI Personalized Recommendation Engine | `Pending` | – | – | – |
| M11 | P3 | AI Listing Assistant (Generator + Risk Flags) | `Pending` | – | – | – |
| M12 | P3 | AI Complaint Assistant | `Pending` | – | – | – |
| M13 | P3 | AI Student Assistant | `Pending` | – | – | – |
| M14 | P3 | Smart Budget Planner | `Pending` | – | – | – |
| M15 | P4 | Booking Management | `Pending` | – | – | – |
| M16 | P4 | Razorpay Payment Gateway & Receipts | `Pending` | – | – | – |
| M17 | P5 | Monthly Rent Management | `Pending` | – | – | – |
| M18 | P5 | Notifications & Scheduled Reminders | `Pending` | – | – | – |
| M19 | P5 | Maintenance & Complaint Management | `Pending` | – | – | – |
| M20 | P5 | Leave, Replacement, Mutual Concession & Settlement | `Pending` | – | – | – |
| M21 | P5 | Reviews, Agreements & Checklists | `Pending` | – | – | – |
| M22 | P6 | Admin Management (Lean Central Panel) | `Pending` | – | – | – |
| M23 | P6 | Analytics & Reports | `Pending` | – | – | – |
| M24 | P7 | React + Vite + Bootstrap Foundation | `Pending` | – | – | – |
| M25 | P7 | Public Website Frontend | `Pending` | – | – | – |
| M26 | P7 | Student Panel Frontend | `Pending` | – | – | – |
| M27 | P7 | Owner Panel Frontend | `Pending` | – | – | – |
| M28 | P7 | Admin Panel Frontend | `Pending` | – | – | – |
| M29 | P8 | Quality, Security & End-to-End Testing | `Pending` | – | – | – |
| M30 | P8 | Deployment & Final College Documentation | `Pending` | – | – | – |

### Module 1 Task Breakdown
| Task | Description | Status | Evidence |
|---|---|---|---|
| **1.1** | Create Spring Boot project (`backend/`), configure base folders (`backend/`, `frontend/`, `documentation/`), and verify startup/test | `Completed` | `BUILD SUCCESS` – `RoomIoApplicationTests` passed (1/1 in 3.035s) |
| 1.2 | Review & finalize Maven dependencies for Phase 1 | `Pending` | – |
| 1.3 | Refine active package structure as Module 2 starts | `Pending` | (Folder skeleton ready) |
| 1.4 | Configure MySQL database connection (`roomio_db`) locally; keep all `.properties` files gitignored | `Completed` | Local `application.properties` configured (untracked); `*.properties` & `*.properties.example` excluded from Git; `mvn -o compile` `BUILD SUCCESS` (1.647 s) |
| 1.5 | Test live MySQL connection and application startup | `Pending` | `MySQL80` service confirmed `Running`; awaiting user's local `application-local.properties` password |

---

## 6. Database Design Roadmap & Entity Inventory (`roomio_db` – MySQL 8.0)

> **Updated Development Order:** Complete **DB Tasks 1–16** before coding JPA entities, repositories, and APIs. **No SQL tables have been created in MySQL yet** (scheduled for DB Task 16).
> **Confirmed Rule:** **1 Owner → N Properties → N Rooms** · PK: `BIGINT AUTO_INCREMENT` · Money: `DECIMAL(12,2)` · Dates: `DATE` / `DATETIME`.

- **Entity-Driven DB Approach (Dev):** Java `@Entity` + Hibernate (`ddl-auto=update`) guided by the finalized 56-table blueprint; `database/` keeps only `01_create_database.sql` and `02_seed_data.sql` (Flyway recommended for production).
- **DevTools & Explanation Rule:** `spring-boot-devtools` stays in `backend/pom.xml` for automatic dev restarts; every coding task follows the 10-step simple-code explanation format.

- **Finalized Product Positioning (2026-12-29):** *Find. Book. Stay. Manage.* Target market: independent PG owners & small-to-medium providers + students. Priority differentiators: **numbered seat availability** (`room_seats`, `seat_assignments`), **atomic group booking**, **consent-based AI roommate compatibility** (lifestyle only — never caste/religion), and **replacement & settlement**.
- **Explicitly Dropped:** **Owner-to-Student Discovery & Owner Invitations** (`student_discovery_preferences`, `room_invitations` — removed as redundant since available seats show automatically). Also excluded for V1: mobile apps, social feeds, blockchain, microservices.
- **Admin Hard Restrictions:** Admin cannot read/change passwords, book for students, assign seats without booking, edit agreed rent, silently edit payments, or view private messages without reason. Enforced backend-side via `@PreAuthorize("hasRole('ADMIN')")` + `admin_activity_logs`.
- **Role-Locked Registration:** Public registration allows **only** `ROLE_STUDENT` and `ROLE_OWNER` (never `ROLE_ADMIN`). Role stays fixed; upgrading from student to owner requires a controlled upgrade + verification process.
- **RoomIO Verified Owner Program (V1):** Layered self-registration + Admin verification (separate from email verification). Statuses: `NOT_SUBMITTED`, `PENDING`, `UNDER_REVIEW`, `VERIFIED`, `REJECTED`, `MORE_INFO_REQUIRED`, `SUSPENDED`. No mandatory Aadhaar; identity + ownership/authorization proof stored privately outside `static/`. Owner verification ≠ property listing verification (badge never guarantees zero fraud).
- **Privacy First & Anti-IDOR Access Control:** Student sees only own data (roommate info only with mutual consent); Owner sees only own properties/rooms/seats/related tenants resolved from JWT security context (never trusting frontend `ownerId`); Admin sees only authorized oversight info logged in `admin_activity_logs`. Mandatory URL-ID tampering (IDOR) tests during API testing.
- **Strict Owner Approval Gate (2026-12-29 Update):** An owner **cannot perform any owner-side operation** until Admin approves (`OwnerVerificationStatus.VERIFIED`). Before approval: **only** view verification status & upload documents (no properties, rooms, seats, listings, bookings, tenant payments, or complaints). Enforced centrally in backend (both `hasRole('OWNER')` AND `verificationStatus == VERIFIED`). Verified owners can still be `SUSPENDED` later.
- **Notification Channels (V1 Finalized):** **In-app + Email** in V1 (rent reminder 2 days before due date, skip if paid, duplicate-protected). **WhatsApp & SMS** stay in future enhancements.
- **Execution Discipline:** Fast, practical MVP for college submission (docs + PPT generated later from actual working code).

| DB Task | Scope | Status | Document |
|---|---|---|---|
| **DB Task 1** | Identify all entities & modules (14 domains, 56 verified tables) | `Completed (Design Finalized)` | [DB-Task-01-Entity-Inventory.md](documentation/04-Database-Design/DB-Task-01-Entity-Inventory.md) |
| **DB Task 2** | User, authentication & roles (5 tables, constraints, ER, draft DDL) | `Completed (Design Finalized)` | [DB-Task-02-User-Auth-Design.md](documentation/04-Database-Design/DB-Task-02-User-Auth-Design.md) |
| **DB Task 3** | Student, owner & owner verification (3 tables, constraints, ER, draft DDL) | `Completed (Design Finalized)` | [DB-Task-03-Student-Owner-Verification.md](documentation/04-Database-Design/DB-Task-03-Student-Owner-Verification.md) |
| **DB Task 4** | Property, room, images & amenities (5 tables, constraints, availability rules, draft DDL) | `Completed (Design Finalized)` | [DB-Task-04-Property-Room-Amenities.md](documentation/04-Database-Design/DB-Task-04-Property-Room-Amenities.md) |
| **DB Task 5** | Listing approval, audit & reported listings (3 tables + `rooms.listing_status`) | `Completed (Design Finalized)` | [DB-Task-05-Listing-Approval-Audit.md](documentation/04-Database-Design/DB-Task-05-Listing-Approval-Audit.md) |
| **DB Task 6** | Search, wishlist & student preferences (2 tables, Haversine, AI prefs, draft DDL) | `Completed (Design Finalized)` | [DB-Task-06-Search-Wishlist-Preferences.md](documentation/04-Database-Design/DB-Task-06-Search-Wishlist-Preferences.md) |
| **DB Task 7** | Booking & status history (2 tables, overlap formula, locking, draft DDL) | `Completed (Design Finalized)` | [DB-Task-07-Booking-Availability.md](documentation/04-Database-Design/DB-Task-07-Booking-Availability.md) |
| **DB Task 8** | Payments, transactions, allocations, receipts & refunds (5 tables incl. `payment_allocations`) | `Completed (Design Finalized)` | [DB-Task-08-Payments-Receipts-Refunds.md](documentation/04-Database-Design/DB-Task-08-Payments-Receipts-Refunds.md) |
| **DB Task 9** | Monthly rent & reminders (2 tables, 2-day rule, duplicate guard, draft DDL) | `Completed (Design Finalized)` | [DB-Task-09-Rent-Reminders.md](documentation/04-Database-Design/DB-Task-09-Rent-Reminders.md) |
| **DB Task 10** | Complaints & maintenance (4 tables incl. `complaint_status_history`, draft DDL) | `Completed (Design Finalized)` | [DB-Task-10-Complaints-Maintenance.md](documentation/04-Database-Design/DB-Task-10-Complaints-Maintenance.md) |
| **DB Task 11** | Rental agreement, leave, replacement & settlement (9 tables + `bookings.replaces_booking_id`) | `Completed (Design Finalized)` | [DB-Task-11-Agreement-Leave-Replacement.md](documentation/04-Database-Design/DB-Task-11-Agreement-Leave-Replacement.md) |
| **DB Task 12** | Reviews & stay checklists (3 tables, `1..5` rating checks, draft DDL) | `Completed (Design Finalized)` | [DB-Task-12-Reviews-Checklists.md](documentation/04-Database-Design/DB-Task-12-Reviews-Checklists.md) |
| **DB Task 13** | AI-related tables (6 tables covering all 7 AI features, draft DDL) | `Completed (Design Finalized)` | [DB-Task-13-AI-Management.md](documentation/04-Database-Design/DB-Task-13-AI-Management.md) |
| **DB Task 14** | Notifications & admin tables (7 tables incl. templates, logs, announcements & `reported_reviews`) | `Completed (Design Finalized)` | [DB-Task-14-Notifications-Admin.md](documentation/04-Database-Design/DB-Task-14-Notifications-Admin.md) |
| **DB Task 15** | Final ER diagram & relationship integration (all **56 tables** audited, deferred FKs, `database/` plan) | `Completed (Design Finalized)` | [DB-Task-15-Complete-ER-Integration.md](documentation/04-Database-Design/DB-Task-15-Complete-ER-Integration.md) |
| **DB Task 16** | Minimal SQL setup (`database/01_create_database.sql` + `02_seed_data.sql`); tables auto-created via JPA/Hibernate during Module 2+ | `Completed (Scripts Ready)` | [database/README.md](database/README.md) |

### High-Level Entity Inventory (56 Exact Verified Tables)
- **Auth & Users (DB Task 2 – Finalized):** `users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens`
- **Student & Owner Profiles (DB Task 3 – Finalized):** `student_profiles`, `owner_profiles`, `owner_verification_documents`
- **Property & Rooms (DB Task 4 – Finalized):** `properties`, `rooms`, `room_images`, `amenities`, `room_amenities`
- **Listing Approval (DB Task 5 – Finalized):** `listing_approvals`, `listing_audit_logs`, `reported_listings` (+ `rooms.listing_status`)
- **Search & Preferences (DB Task 6 – Finalized):** `student_preferences`, `wishlists` *(comparison computed dynamically)*
- **Booking (DB Task 7 – Finalized):** `bookings`, `booking_status_history`
- **Payments (DB Task 8 + 15 – Finalized):** `payments`, `payment_transactions`, `payment_allocations`, `receipts`, `refunds`
- **Rent (DB Task 9 – Finalized):** `rents`, `rent_reminders`
- **Complaints & Maintenance (DB Task 10 – Finalized):** `complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history`
- **Agreement, Leave & Replacement (DB Task 11 – Finalized):** `rental_agreements`, `leave_requests`, `replacement_candidates`, `replacement_proposals`, `replacement_approvals`, `leave_concessions`, `final_settlements`, `move_out_inspections`, `move_out_inspection_images` (+ `bookings.replaces_booking_id`)
- **Reviews & Checklists (DB Task 12 – Finalized):** `reviews`, `stay_checklists`, `checklist_items`
- **AI (DB Task 13 – Finalized):** `ai_interactions`, `ai_recommendations`, `ai_listing_analyses`, `ai_complaint_analyses`, `ai_saved_budgets`, `ai_generated_descriptions`
- **Notifications (DB Task 14 – Finalized):** `notifications`, `notification_templates`, `notification_logs`
- **Admin (DB Task 14 – Finalized):** `admin_activity_logs`, `system_settings`, `admin_announcements`, `reported_reviews`

---

## 7. 16-Week College Project Schedule

| Week | Development Focus | Academic Deliverable | Status |
|---|---|---|---|
| 1 | Requirement analysis & blueprint | Synopsis, objectives, problem statement | Blueprint Done; Formal Doc Pending |
| 2 | System design | ER, DFD, Use Case, Architecture diagrams | Planned; Formal Diagrams Pending |
| 3 | Backend setup & repository | Setup report, DB check, initial tests | **In Progress** |
| 4 | Security, JWT & profiles | Auth flowchart, security design, test cases | Pending |
| 5 | Property & rooms | Entity & API docs, screenshots | Pending |
| 6 | Listing approval & discovery | Approval workflow, search tests | Pending |
| 7 | AI foundation & NL search | AI architecture & search examples | Pending |
| 8 | Recommendations & listing AI | Scoring algorithm & analysis | Pending |
| 9 | Booking management | Sequence diagram & test cases | Pending |
| 10 | Razorpay payments | Payment workflow & sandbox evidence | Pending |
| 11 | Monthly rent & reminders | Rent schema & scheduler tests | Pending |
| 12 | Complaints & AI assistant | Complaint workflow & AI classification tests | Pending |
| 13 | Leave, replacement & concession | Notice, replacement & settlement diagrams | Pending |
| 14 | Reviews, notifications & admin | Admin use cases & dashboard reports | Pending |
| 15 | React frontend integration | UI screenshots & integration testing | Pending |
| 16 | Final testing & submission | Final report, user manual & slides | Pending |

---

## 8. College Weekly Progress Reports

### Report #1 – Project Initialization, Folder Structure & Task 1.1 (Week 1–3 Baseline)
- **Reporting Date:** 2026-12-28
- **1. Objectives:**
  - Finalize RoomIO frozen blueprint (3 panels, 7 AI features, hybrid approval, leave/replacement/mutual concession policy).
  - Initialize GitHub repository (`AjaySontakke1/RoomIO`) with clean `backend/`, `frontend/`, and `documentation/` folder structures.
  - Create Spring Boot 3.5.5 Maven backend project (Task 1.1) and verify compilation/startup.
  - Establish ONE master log (`PROJECT_MASTER_LOG.md`) and persistent reminder (`AGENTS.md`).
- **2. Activities Performed:**
  - Cloned empty repository `https://github.com/AjaySontakke1/RoomIO.git`.
  - Audited local environment (JDK 22.0.2, Node v24.13.0, Git 2.55.0, MySQL 8.0.43, cached Maven 3.9.11 & Spring Boot 3.5.5 artifacts).
  - Created clean repo layout: `backend/` (Spring Boot modular monolith skeleton), `frontend/` (React + Vite planned skeleton), `documentation/` (`01-Synopsis` to `10-Final-Report`).
  - Configured `backend/pom.xml`, `RoomIoApplication.java`, `application.properties`, and `RoomIoApplicationTests.java`.
  - Set up `PROJECT_MASTER_LOG.md`, `AGENTS.md`, `README.md`, and `.gitignore`.
- **3. Technologies Used:** Java 21 bytecode target (compiled on JDK 22.0.2), Spring Boot 3.5.5, Maven 3.9.11, Git/GitHub, Markdown.
- **4. Implementation Details:**
  - `backend/pom.xml`: Parent `spring-boot-starter-parent:3.5.5`, starters (`web`, `data-jpa`, `validation`, `mysql-connector-j`, `lombok`, `devtools`, `test`).
  - `backend/src/main/java/com/roomio/RoomIoApplication.java`: Main entry point.
  - `backend/src/main/resources/application.properties`: Port 8080; DataSource/JPA auto-config temporarily excluded until Task 1.4 MySQL setup.
  - 60 structured placeholder folders created with `.gitkeep` across `backend/` and `frontend/`.
- **5. Results Achieved:**
  - Clean GitHub-ready folder structure created (`backend/`, `frontend/`, `documentation/`).
  - `backend/` compiles and passes Spring Boot context-load test on Spring Boot `3.5.5` (Java 21 bytecode target compiled on JDK `22.0.2`).
  - `PROJECT_MASTER_LOG.md` and `AGENTS.md` established as the persistent single source of truth.
- **6. Problems Faced & Solutions:**
  - *Problem 1:* `mvn` was not available on global PATH. *Solution:* Found cached Apache Maven `3.9.11` under `~/.m2/wrapper/dists/` and verified offline compilation with it.
  - *Problem 2:* JDK 22.0.2 is installed instead of JDK 21. *Solution:* Kept `<java.version>21</java.version>` in `pom.xml` so generated bytecode targets Java 21 cleanly.
  - *Problem 3:* Initial `RoomIoApplication` cannot auto-configure a `DataSource` before MySQL is connected (Task 1.4). *Solution:* Temporarily excluded `DataSourceAutoConfiguration` and `HibernateJpaAutoConfiguration` in `application.properties` with a clear TODO comment for Task 1.4.
- **7. Testing Performed:**
  - `TC-1.1-01`: Executed `mvn -f backend/pom.xml -o test` (`RoomIoApplicationTests.contextLoads`). Result: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.035 s` (`BUILD SUCCESS`). Spring Boot `3.5.5` context started in `1.869 s`.
- **8. Pending Work:**
  - Task 1.2 (Dependency review), Task 1.4–1.5 (MySQL database creation & connection verification).
  - Formal Word/PDF Synopsis, SRS, and Week 2 UML/ER/DFD diagrams in `documentation/`.
  - Clarify unresolved ₹100 cashback / 10-day rule before Module 20 refund coding.
  - Add `mvnw`/`mvnw.cmd` wrapper scripts if desired for one-command execution without global Maven.
- **9. Plan for Next Week / Next Task:**
  - Complete Task 1.4–1.5 (connect Spring Boot backend to local MySQL `roomio_db`).
  - Begin Module 2 (User entity, Role enum, registration, BCrypt, JWT).
- **10. Guide / Mentor Remarks:**
  - *Remarks:* `________________________________________________`
  - *Signature & Date:* `________________________________________`

---

## 9. Test Evidence Log

| Test ID | Date | Module / Task | Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|---|
| TC-1.1-01 | 2026-12-28 | M1 / Task 1.1 | `mvn -f backend/pom.xml -o test` (`RoomIoApplicationTests.contextLoads`) | Build succeeds & Spring context loads | `BUILD SUCCESS` – Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 (3.035 s); context started in 1.869 s | `PASS` |
| TC-1.4-01 | 2026-12-28 | M1 / Task 1.4 | `mvn -f backend/pom.xml -o compile` after removing DataSource exclusion | Project compiles and copies resources cleanly | `BUILD SUCCESS` (1.647 s); copied `application.properties` and `application-local.properties.example` | `PASS` |
| TC-1.5-01 | 2026-12-29 | M1 / Task 1.5 | Live MySQL `roomio_db` connection & Hibernate `users` table | Spring Boot connects and creates `users` | User confirmed Task 1.3 complete — `users` table created in MySQL | `PASS` |
| TC-2.1-01 | 2026-12-29 | M2 / `User` entity | `mvn -f backend/pom.xml -o compile` with `User.java` & `UserStatus.java` | All 3 Java files compile with Lombok & JPA release 21 | `BUILD SUCCESS` (15.463 s); compiled 3 source files with `javac [debug parameters release 21]` | `PASS` |
| TC-2.2-01 | 2026-12-29 | M2 / `Role` entity | `mvn -f backend/pom.xml -o compile` with `Role.java` & `RoleName.java` | All 5 Java files compile with Lombok & JPA release 21 | `BUILD SUCCESS` (15.437 s); compiled 5 source files with `javac [debug parameters release 21]` | `PASS` |
| TC-2.3-01 | 2026-12-29 | M2 / `user_roles` mapping | `mvn -f backend/pom.xml -o -q -DskipTests compile` after `@ManyToMany` in `User.java` | Exit code 0 with zero compile errors | Exit code 0 (zero compile errors) | `PASS` |
| TC-2.4-01 | 2026-12-29 | M2 / Default role seeding | `mvn -f backend/pom.xml -o -q -DskipTests compile` with `RoleRepository` & `DataInitializer` | Exit code 0 with zero compile errors | Exit code 0 (zero compile errors) | `PASS` |
| TC-2.5-01 | 2026-12-29 | M3 / Profile entities | `mvn -f backend/pom.xml -o -q -DskipTests compile` with `StudentProfile`, `OwnerProfile`, `OwnerType`, `OwnerVerificationStatus` | Exit code 0 with zero compile errors | Exit code 0 (zero compile errors) | `PASS` |
| TC-2.6-01 | 2026-12-29 | M2 / Registration API | `mvn -f backend/pom.xml -o -q -DskipTests compile` with DTOs, repos, `PasswordConfig`, `RegistrationService`, `RegistrationController` | Exit code 0 with zero compile errors | Exit code 0 (zero compile errors) | `PASS` |
| TC-2.7-01 | 2026-12-30 | M2 / Email verification (compile) | `mvn -f backend/pom.xml -q -DskipTests compile` with `spring-boot-starter-mail` & verification files | Exit code 0 with zero compile errors | Exit code 0 (zero compile errors) | `PASS` |
| TC-2.7-02 | 2026-12-30 | M2 / Email verification (runtime) | Gmail SMTP config (`MAIL_USERNAME`, `MAIL_APP_PASSWORD`), registration email send, verify link click, `email_verified = true`, owner stays `PENDING` | All 5 runtime checks succeed | Pending – Not tested (Gmail App Password env vars not configured yet) | `Pending` |

---

## 10. Git Commit & Change History Log

> Every commit made to `https://github.com/AjaySontakke1/RoomIO.git` must be logged here.

| # | Date | Commit Hash | Branch | Commit Message | Key Files / Summary of Changes |
|---|---|---|---|---|---|
| 1 | 2026-12-28 | `6f585e8` | `main` | `chore: initialize RoomIO backend/frontend structure, Task 1.1, and master log` | Root `README.md`, `AGENTS.md`, `PROJECT_MASTER_LOG.md`, `.gitignore`, `backend/` (Spring Boot 3.5.5 + modular packages), `frontend/` (planned React structure), `documentation/` (`01`–`10`) — 85 files |
| 2 | 2026-12-28 | `148dbd1` | `main` | `docs: record initial commit hash 6f585e8 in master log` | Updated `PROJECT_MASTER_LOG.md` commit log & Module 1 tracker with verified commit hash `6f585e8` |
| 3 | 2026-12-28 | `8fadbc1` | `main` | `feat(config): configure MySQL 8.0 datasource securely (Task 1.4)` | Updated `backend/src/main/resources/application.properties`, added `application-local.properties.example`, updated `backend/README.md`, `documentation/04-Database-Design/README.md`, and `PROJECT_MASTER_LOG.md` |
| 4 | 2026-12-28 | `2723ce5` | `main` | `docs: record Task 1.4 commit hash 8fadbc1 in master log` | Recorded verified commit hash `8fadbc1` in `PROJECT_MASTER_LOG.md` |
| 5 | 2026-12-28 | `7d8bd57` | `main` | `chore: exclude all .properties files from git tracking` | Untracked `application.properties` (kept locally), removed `application-local.properties.example`, updated `.gitignore`, `backend/.gitignore`, `AGENTS.md`, READMEs, and `PROJECT_MASTER_LOG.md` |
| 6 | 2026-12-28 | `b111456` | `main` | `docs: record commit hash 7d8bd57 in master log` | Recorded verified commit hash `7d8bd57` in `PROJECT_MASTER_LOG.md` |
| 7 | 2026-12-28 | `d4e86d6` | `main` | `docs: add comprehensive COLLEGE_PROJECT_REPORT.md for college submissions` | Added `COLLEGE_PROJECT_REPORT.md` (all modules, features, problems solved, diagrams, feasibility, weekly report template) and linked it from `README.md`, `AGENTS.md`, `PROJECT_MASTER_LOG.md`, and `documentation/10-Final-Report/README.md` |
| 8 | 2026-12-28 | `17a559d` | `main` | `docs: record commit hash d4e86d6 in master log` | Recorded verified commit hash `d4e86d6` in `PROJECT_MASTER_LOG.md` |
| 9 | 2026-12-28 | `158979c` | `main` | `docs(db): finalize DB Task 1 entity inventory and DB Task 2 auth schema` | Added `DB-Task-01-Entity-Inventory.md` and `DB-Task-02-User-Auth-Design.md` (standardized `ROLE_*`, hashed tokens, constraints, indexes, draft DDL); updated `documentation/04-Database-Design/README.md`, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 10 | 2026-12-28 | `b42c471` | `main` | `docs: record commit hash 158979c in master log and college report` | Recorded verified commit hash `158979c` in both tracking files |
| 11 | 2026-12-28 | `4921f32` | `main` | `docs(db): finalize DB Task 3 student, owner, and verification schema` | Added `DB-Task-03-Student-Owner-Verification.md` (added `verified_by` FK audit, UUID storage paths, `CHECK` constraints, indexes, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 12 | 2026-12-28 | `549deff` | `main` | `docs: record commit hash 4921f32 in master log and college report` | Recorded verified commit hash `4921f32` in both tracking files |
| 13 | 2026-12-28 | `c049023` | `main` | `docs(db): finalize DB Task 4 property, room, and amenities schema` | Added `DB-Task-04-Property-Room-Amenities.md` (added `area`, `title`, coordinate/bed `CHECK`s, `UNIQUE (property_id, room_number)`, `RESERVED`, `ON DELETE RESTRICT`, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 14 | 2026-12-28 | `974d03e` | `main` | `docs: record commit hash c049023 in master log and college report` | Recorded verified commit hash `c049023` in both tracking files |
| 15 | 2026-12-28 | `1f3d3ae` | `main` | `docs(db): finalize DB Task 5 listing approval and audit schema` | Added `DB-Task-05-Listing-Approval-Audit.md` (`approval_mode`, state machine, append-only audit log, draft DDL); added `listing_status` + search index to `DB-Task-04`; updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 16 | 2026-12-28 | `3f69307` | `main` | `docs: record commit hash 1f3d3ae in master log and college report` | Recorded verified commit hash `1f3d3ae` in both tracking files |
| 17 | 2026-12-28 | `fc7eb85` | `main` | `docs(db): finalize DB Task 6 search, wishlist, and preferences schema` | Added `DB-Task-06-Search-Wishlist-Preferences.md` (AI recommendation pref coords/amenities JSON, budget `CHECK`s, wishlist unique/index, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 18 | 2026-12-28 | `12ee90a` | `main` | `docs: record commit hash fc7eb85 in master log and college report` | Recorded verified commit hash `fc7eb85` in both tracking files |
| 19 | 2026-12-28 | `1787f2c` | `main` | `docs(db): finalize DB Task 7 booking and availability schema` | Added `DB-Task-07-Booking-Availability.md` (`payment_expires_at`, overlap SQL formula, InnoDB `FOR UPDATE` locking, state machine, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 20 | 2026-12-28 | `a13d897` | `main` | `docs: record commit hash 1787f2c in master log and college report` | Recorded verified commit hash `1787f2c` in both tracking files |
| 21 | 2026-12-28 | `492e536` | `main` | `docs(db): finalize DB Task 8 payments, receipts, and refunds schema` | Added `DB-Task-08-Payments-Receipts-Refunds.md` (`rent_id`/`leave_request_id`, `signature_verified`, idempotent receipts, indexed `gateway_order_id`, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 22 | 2026-12-28 | `0bd9045` | `main` | `docs: record commit hash 492e536 in master log and college report` | Recorded verified commit hash `492e536` in both tracking files |
| 23 | 2026-12-28 | `6747f53` | `main` | `docs(db): finalize DB Task 9 monthly rent and reminders schema` | Added `DB-Task-09-Rent-Reminders.md` (`DAY(billing_month)=1`, total formula `CHECK`, `reminder_window` + unique slot guard, partial-payment link, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 24 | 2026-12-28 | `7080c67` | `main` | `docs: record commit hash 6747f53 in master log and college report` | Recorded verified commit hash `6747f53` in both tracking files |
| 25 | 2026-12-28 | `81de20c` | `main` | `docs(db): finalize DB Task 10 complaints and maintenance schema` | Added `DB-Task-10-Complaints-Maintenance.md` (added `complaint_status_history`, nullable `complaint_id`, `external_vendor_name`, draft DDL); updated `DB-Task-01` count to 47, README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 26 | 2026-12-28 | `fca852e` | `main` | `docs: record commit hash 81de20c in master log and college report` | Recorded verified commit hash `81de20c` in both tracking files |
| 27 | 2026-12-28 | `9426731` | `main` | `docs(db): finalize DB Task 11 agreement, leave, and replacement schema` | Added `DB-Task-11-Agreement-Leave-Replacement.md` (9 tables incl. `move_out_inspection_images`, settlement formula & mutual-excl `CHECK`, draft DDL); added `bookings.replaces_booking_id` in `DB-Task-07`; updated count to 48, README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 28 | 2026-12-28 | `d1d2c7f` | `main` | `docs: record commit hash 9426731 in master log and college report` | Recorded verified commit hash `9426731` in both tracking files |
| 29 | 2026-12-28 | `e92bc0e` | `main` | `docs(db): finalize DB Task 12 reviews and stay checklists schema` | Added `DB-Task-12-Reviews-Checklists.md` (rating `1..5` `CHECK`s, unique booking review, checklist uniqueness, draft DDL); updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 30 | 2026-12-28 | `653d547` | `main` | `docs: record commit hash e92bc0e in master log and college report` | Recorded verified commit hash `e92bc0e` in both tracking files |
| 31 | 2026-12-28 | `773d359` | `main` | `docs(db): finalize DB Task 13 AI management schema` | Added `DB-Task-13-AI-Management.md` (6 tables covering all 7 AI features, `0..100` score checks, deterministic budget checks, draft DDL); updated count to 50, README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 32 | 2026-12-28 | `26f2735` | `main` | `docs: record commit hash 773d359 in master log and college report` | Recorded verified commit hash `773d359` in both tracking files |
| 33 | 2026-12-28 | `4689c43` | `main` | `docs(db): finalize DB Task 14 notifications and admin schema` | Added `DB-Task-14-Notifications-Admin.md` (7 tables incl. `event_key` dedupe, `reported_reviews`, draft DDL); updated count to 52, README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 34 | 2026-12-28 | `616830d` | `main` | `docs: record commit hash 4689c43 in master log and college report` | Recorded verified commit hash `4689c43` in both tracking files |
| 35 | 2026-12-28 | `c7d96ec` | `main` | `docs(db): finalize DB Task 15 ER integration and 56-table audit` | Added `DB-Task-15-Complete-ER-Integration.md`; added `payment_allocations` in `DB-Task-08` (removed `payments.rent_id`); removed duplicate `user_id` from `replacement_candidates` in `DB-Task-11`; reconciled exact total to **56 tables**; updated README, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 36 | 2026-12-28 | `2e546eb` | `main` | `docs: record commit hash c7d96ec in master log and college report` | Recorded verified commit hash `c7d96ec` in both tracking files |
| 37 | 2026-12-28 | `6a0437e` | `main` | `feat(db): switch to entity-driven JPA/Hibernate and add minimal SQL scripts` | Added `database/01_create_database.sql`, `02_seed_data.sql`, `database/README.md`; updated `AGENTS.md` (DevTools + 10-step format + entity-driven DB), `README.md`, `04-Database-Design/README.md`, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 38 | 2026-12-28 | `697cf3b` | `main` | `docs: record commit hash 6a0437e in master log and college report` | Recorded verified commit hash `6a0437e` in both tracking files |
| 39 | 2026-12-29 | `62a9136` | `main` | `docs(config): use strict DB_USERNAME/DB_PASSWORD placeholders in README` | Updated local untracked `application.properties` (kept gitignored) to `${DB_USERNAME}` / `${DB_PASSWORD}` and synced `backend/README.md` snippet |
| 40 | 2026-12-29 | `526ce4f` | `main` | `docs: record commit hash 62a9136 in master log and college report` | Recorded verified commit hash `62a9136` in both tracking files |
| 41 | 2026-12-29 | `20d2205` | `main` | `feat(user): add User entity and UserStatus enum` | Added `com.roomio.user.enums.UserStatus` and `com.roomio.user.entity.User` (`users` table mapping with `password_hash`, `uk_users_email`, `idx_users_phone`, `@PrePersist`/`@PreUpdate`); removed `user/.gitkeep`; synced `DB-Task-02`, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 42 | 2026-12-29 | `6b02f99` | `main` | `docs: record commit hash 20d2205 in master log and college report` | Recorded verified commit hash `20d2205` in both tracking files |
| 43 | 2026-12-29 | `fa5aeea` | `main` | `docs: lock final RoomIO positioning, seat/group scope, and exclusions` | Synced HOD/viva differentiators, numbered seats + atomic group booking + roommate compatibility scope, Admin hard restrictions, and explicit drop of Owner-to-Student Discovery in `COLLEGE_PROJECT_REPORT.md` and `PROJECT_MASTER_LOG.md` |
| 44 | 2026-12-29 | `adc15a8` | `main` | `docs: record commit hash fa5aeea and fix report table row` | Recorded commit hash `fa5aeea` and fixed report profile table formatting |
| 45 | 2026-12-29 | `a5013f3` | `main` | `docs: add rule to always show written code in simple style` | Saved user preference in `AGENTS.md` |
| 46 | 2026-12-29 | `7d31ade` | `main` | `feat(role): add Role entity and RoleName enum` | Added `com.roomio.role.enums.RoleName` and `com.roomio.role.entity.Role` (`roles` table with `id` and unique `name`); updated `PROJECT_MASTER_LOG.md` and `COLLEGE_PROJECT_REPORT.md` |
| 47 | 2026-12-29 | `1dc000b` | `main` | `docs: record commit hash 7d31ade in master log and college report` | Recorded verified commit hash `7d31ade` in both tracking files |
| 48 | 2026-12-29 | `c93d04a` | `main` | `feat(user): add User-Role many-to-many relationship (user_roles)` | Updated `User.java` with `@ManyToMany(fetch = FetchType.LAZY)` + `@JoinTable(name = "user_roles")` + `uk_user_roles`; left `Role.java` unchanged (no `CascadeType.ALL`); updated logs |
| 49 | 2026-12-29 | `6befaaa` | `main` | `docs: record commit hash c93d04a in master log and college report` | Recorded verified commit hash `c93d04a` in both tracking files |
| 50 | 2026-12-29 | `a79d7b1` | `main` | `feat(role): add RoleRepository and idempotent DataInitializer` | Added `RoleRepository.java` (`existsByName`) and `DataInitializer.java` (`CommandLineRunner` seeding `ROLE_STUDENT`, `ROLE_OWNER`, `ROLE_ADMIN`); removed `config/.gitkeep`; updated logs |
| 51 | 2026-12-29 | `8827302` | `main` | `docs: record commit hash a79d7b1 in master log and college report` | Recorded verified commit hash `a79d7b1` in both tracking files |
| 52 | 2026-12-29 | `0d67ba7` | `main` | `docs(security): record role-lock, Verified Owner Program, and privacy policies` | Recorded finalized registration role-lock, RoomIO Verified Owner Program (7 statuses, no mandatory Aadhaar, owner ≠ property verification), and Privacy First / Anti-IDOR access-control matrix across `PROJECT_MASTER_LOG.md`, `COLLEGE_PROJECT_REPORT.md`, and `DB-Task-03` |
| 53 | 2026-12-29 | `f0100dd` | `main` | `docs: record commit hash 0d67ba7 in master log and college report` | Recorded verified commit hash `0d67ba7` in both tracking files |
| 54 | 2026-12-29 | `f2f5691` | `main` | `feat(profile): add StudentProfile, OwnerProfile, and owner enums` | Added `OwnerType`, `OwnerVerificationStatus`, `OwnerProfile`, `StudentProfile` (`1:1` unique `user_id` FK); removed `owner/.gitkeep` & `student/.gitkeep`; updated logs |
| 55 | 2026-12-29 | `dcfaac0` | `main` | `docs: record commit hash f2f5691 in master log and college report` | Recorded verified commit hash `f2f5691` in both tracking files |
| 56 | 2026-12-29 | `aa8a23b` | `main` | `feat(auth): add registration DTOs, repos, BCrypt config, service, and API` | Added `spring-security-crypto` in `pom.xml`, `RoleRepository.findByName`, `PasswordConfig`, `RegistrationRequest`, `RegistrationResponse`, `UserRepository`, `StudentProfileRepository`, `OwnerProfileRepository`, `RegistrationService` (`@Transactional`, role lock blocking `ROLE_ADMIN`), and `POST /api/auth/register` controller; removed `authentication/.gitkeep` |
| 57 | 2026-12-29 | `41af0f3` | `main` | `docs: record commit hash aa8a23b in master log and college report` | Recorded verified commit hash `aa8a23b` in both tracking files |
| 58 | 2026-12-29 | `fdb54f8` | `main` | `docs(policy): enforce strict owner approval gate and V1 notification scope` | Recorded strict no-owner-actions-before-Admin-approval rule (role + `VERIFIED`), duplicate-account identity review notes, and V1 notification channels (In-app + Email; WhatsApp/SMS future) across `AGENTS.md`, `PROJECT_MASTER_LOG.md`, and `COLLEGE_PROJECT_REPORT.md` |
| 59 | 2026-12-30 | `f8eae1d` | `main` | `docs: record commit hash fdb54f8 in master log and college report` | Recorded verified commit hash `fdb54f8` in both tracking files |
| 60 | 2026-12-30 | `694bc00` | `main` | `feat(auth): add Gmail SMTP email verification (Task 1.9)` | Added `spring-boot-starter-mail`, `EmailVerificationToken`, `EmailVerificationTokenRepository`, `EmailVerificationService` (24h UUID + SHA-256 hash), `EmailVerificationController` (`GET /api/auth/verify-email`), wired into `RegistrationService`; updated local gitignored `application.properties` (never committed) |
| 61 | 2026-12-30 | `f76892c` | `main` | `docs: record commit hash 694bc00 in master log and college report` | Recorded verified commit hash `694bc00` in both tracking files |
| 62 | 2026-12-30 | *(pending commit)* | `main` | `docs(test): record Task 1.9 runtime verification as Pending - Not tested` | Recorded honest runtime status (`TC-2.7-02`): Gmail SMTP env vars & live verification tests pending before starting Task 1.10 |

---

## 11. Environment Notes & Open Reminders

- **JDK Note:** `C:\Program Files\Java\jdk-22` (`22.0.2`) and `jdk-24` are installed; no JDK 21 installation detected. `pom.xml` targets Java 21 (`<java.version>21</java.version>`), which works seamlessly on JDK 22.
- **Maven Note:** Global `mvn` is not on PATH. Local cached Maven `3.9.11` is available under `~/.m2/wrapper/dists/`. Install Maven globally or add Maven Wrapper (`mvnw` / `mvnw.cmd`) when convenient.
- **MySQL Note:** MySQL Server `8.0.43` (`MySQL80`) is **Running (Automatic)** on `localhost:3306`. Per repository rule, **no `.properties` files are tracked in Git** — `backend/src/main/resources/application.properties` is kept locally only (gitignored). Enter your local MySQL password in that local file (or set `DB_PASSWORD`) to complete **Task 1.5**.
- **Rule Reminder:** Always update `PROJECT_MASTER_LOG.md` after every task, test, and Git commit!
