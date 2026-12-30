# RoomIO – College Project Report & Live Progress Document

> **How to use this file:** This is your ready-to-present **academic project report** for college reviews, weekly guide submissions, viva preparation, and final report compilation. Export it to PDF/Word (or view directly on GitHub) anytime you need to submit an update.
>
> **Companion technical log:** For exact file-level changes, raw test logs, and the full commit tracker, see [PROJECT_MASTER_LOG.md](PROJECT_MASTER_LOG.md).

---

## Project Profile

| Field | Details |
|---|---|
| **Project Title** | **RoomIO** – AI-Powered Student Accommodation and Rental Management Platform |
| **Tagline** | *Find. Book. Stay. Manage.* |
| **Developer** | Ajay Sontakke (`sontakkeajay05@gmail.com`) |
| **GitHub Repository** | https://github.com/AjaySontakke1/RoomIO.git |
| **Platform** | Web Application (Backend First → React Frontend) · **Target Market:** Independent PG owners, small-to-medium accommodation providers, and students |
| **Architecture** | Modular Monolith (REST API + Layered Services) |
| **Tech Stack** | Java 21 target, Spring Boot `3.5.5`, Maven, MySQL `8.0`, Spring Security + JWT, React.js + Vite + Bootstrap 5, Razorpay, OpenAI/LLM Provider |
| **Current Phase** | Phase 1 – **Module 2–3 Coding (`register` + `verify-email` Built; Resend/Login/JWT Pending)** |
| **Report Last Updated** | 2026-12-28 |
| **Academic Guide / Mentor** | *`[Add Faculty Guide Name]`* |
| **College / Department** | *`[Add College & Department Name]`* |

---

## 1. Abstract / Executive Summary

**RoomIO** is a centralized, AI-assisted student accommodation and rental management web platform designed to replace fragmented manual room-hunting and rent-tracking workflows. It connects **students**, **property owners**, and a lean central **administrator** in one transparent system covering room discovery, verification, hybrid listing approval, booking, server-verified online payments, monthly rent billing, automated reminders, maintenance complaints, structured leave/replacement/settlement workflows, and **seven practical AI-powered capabilities**.

Unlike basic CRUD room-booking demos, RoomIO enforces real-world software engineering safeguards: server-side ownership checks, JWT role-based access control, Razorpay signature verification, deterministic scoring and budget math, AI output validation with human final decision-making, configurable notice periods per rental agreement, mutual concession auditing, and honest evidence-based academic tracking.

---

## 2. Problems We Solve (Problem Statement & Comparison)

### 2.1 Problems Faced by Students
- Difficulty finding affordable, verified rooms close to their college or preferred area.
- Hard to compare multiple rooms fairly (rent, deposit, amenities, total monthly living expenses).
- Unclear room availability, hidden utility/transport expenses, and misleading or incomplete listings.
- Manual tracking of rent due dates, advance payments, receipts, rental agreements, and maintenance issues.
- Rigid or unfair room-exit situations when needing to leave early without clear notice-period or replacement tracking.

### 2.2 Problems Faced by Property Owners
- Difficult to advertise rooms effectively and write clear, accurate descriptions.
- Manual handling of booking requests, tenant records, active occupancy, and availability updates.
- Missed or delayed monthly rent tracking, receipt generation, and payment history errors.
- Disorganized maintenance complaints and difficulty judging urgency.
- No transparent digital process for early-exit notice periods, replacement tenants, or deposit settlements.

### 2.3 Platform, Trust & Administration Problems
- Unverified owners or duplicate/incomplete/misleading listings reduce student trust.
- No centralized authority to verify owners, review flagged listings, monitor escalated complaints, moderate reported reviews, or track audit logs.

### 2.4 Existing Manual Process vs. Proposed RoomIO System

| Area | Existing Manual / Fragmented Process | Proposed RoomIO Solution |
|---|---|---|
| **Room Discovery** | Brokers, WhatsApp groups, physical visits | Smart filters + AI natural-language search + nearby search + wishlist & room comparison |
| **Listing Trust** | No verification; missing or misleading info | Owner verification + hybrid listing approval + AI listing quality & risk flags + audit logs |
| **Cost Transparency** | Only base rent advertised | Deterministic Smart Budget Planner (rent + electricity + internet + transport) |
| **Booking & Payments** | Cash/UPI screenshots, manual receipts | Owner-approved bookings + server-verified Razorpay payments + automatic receipts |
| **Monthly Rent** | Notebook/memory tracking, late payments | Automated monthly rent records + scheduled reminders 2 days before due date |
| **Maintenance** | Informal calls/texts, no status history | Trackable complaints + AI category & priority suggestions + maintenance history |
| **Leaving a Room** | Disputes over notice period & deposits | Configurable notice period per agreement + student/owner replacement proposals + mutual concession record + final settlement |
| **Support** | Calling owner for basic rules/status | AI Student Assistant grounded in platform policies and authenticated user data |
| **Platform Oversight** | No central audit trail | Lean central Admin panel with moderation, analytics, and `AdminActionLog` |

---

## 2.5 Why RoomIO Is Different (HOD / Viva Comparison & Answer)

> **Honest Positioning:** Many platforms already handle parts of room discovery, roommate matching, or PG operations (e.g., Stanza Living, Roomy, NestSpace, Roomrr). RoomIO does **not** claim to be the first room-booking app or rely on "we use AI" as its pitch. Its uniqueness is **connecting the complete shared-accommodation lifecycle in one system** focused on **independent PG owners and small-to-medium providers**.

### Six Defining Differentiators
1. **Seat-level room availability** — individual numbered seats (`A1`, `A2`, `B1`, `B2`), `Available = Total − Occupied − Active Reservations`, released only on valid handover/cancellation.
2. **Smart group search & atomic group booking** — groups search both completely vacant rooms (e.g., `3/3`) and partially occupied rooms (e.g., `3/6` with compatible existing roommates); either **all** requested seats are reserved or **none**.
3. **Consent-based AI roommate compatibility** — lifestyle matching (budget, food, cleanliness, sleep, study habits — never caste/religion); contact info stays private until both sides consent.
4. **Transparent rental & payment tracking** — advances, deposits, monthly rent, partial payments, dues, receipts, and shared expenses in one consistent ledger.
5. **Digital agreement, replacement & settlement workflow** — configurable notice period, student/owner replacement proposals, owner approval, mutual concession record, and move-in/move-out inspections.
6. **Complete owner + lean admin dashboards** — multi-property seat-level management for owners; verification, moderation, and `admin_activity_logs` oversight for Admin.

### HOD / Viva Ready Spoken Answer
> *"Sir, RoomIO is not claiming to be the first room-booking platform. Existing apps mostly focus on room discovery or one slice of management. RoomIO connects the entire shared-accommodation lifecycle for students and independent PG owners — numbered seat availability, atomic group booking, consent-based lifestyle roommate matching, verified payments, monthly rent reminders, maintenance complaints, and replacement/settlement workflows — with practical AI features backed by real database validation."*

### Explicit Scope Exclusions (Intentionally Dropped / Deferred)
- **Dropped:** **Owner-to-Student Discovery & Owner-Initiated Invitations** (`student_discovery_preferences`, `room_invitations`) — removed because live available seats already surface automatically on student search dashboards, avoiding duplicate complexity.
- **Out of Scope for V1:** Native Android/iOS apps, social media feeds, blockchain/crypto, microservices, automated identity/payment decisions, caste/religion matching, and unverified safety guarantees.

---

## 3. Project Objectives

1. Simplify student room discovery, filtering, comparison, and expense planning.
2. Improve transparency in rent, security deposit, amenities, availability, and notice-period terms.
3. Provide secure online booking and server-verified payment processing via Razorpay.
4. Streamline property, room, tenant, rent, and maintenance management for property owners.
5. Automate monthly rent records, reminders, and in-app/email notifications.
6. Strengthen trust and safety through owner verification, hybrid listing approval, and audit trails.
7. Integrate seven useful, validated AI features where humans retain final decision authority.
8. Deliver a lean centralized Admin panel alongside complete college academic documentation.

---

## 4. Complete Modules & Features Overview

### 4.1 Public Website & Shared Entry
- Home page, Room Discovery & Search, Room Details, About, Contact, Student/Owner Registration, Login, Email Verification, Forgot/Reset Password.

### 4.2 Role-Based Panels (3 Panels)

#### A. Student Panel
| Feature Area | Detailed Functionality |
|---|---|
| Authentication & Security | Register, login, mandatory email verification, BCrypt password hashing, JWT login, forgot/reset password |
| Profile & Preferences | Personal details, college, course, preferred city/location, budget, recommendation preferences |
| Room Discovery & Smart Search | Browse listings, images, facilities, filter by location/rent/type/amenities, sorting, pagination, nearby calculation |
| AI Search & Recommendations | Natural-language search; personalized ranked recommendations with AI explanations |
| Comparison & Budget | Side-by-side room comparison; Smart Budget Planner (rent + utilities + internet + transport) |
| Wishlist & Trust | Save favorite rooms; view owner verification status/badge; report suspicious listings |
| Booking | Request booking, cancel, track status, view history, availability calendar |
| Payments & Monthly Rent | Advance payment (after owner approval), Razorpay payment history, monthly rent due dates, receipts |
| Maintenance Complaints | Submit complaints with images, track status, AI category & priority suggestions |
| Leave & Replacement | Submit leave request using agreement notice period or propose replacement student; review mutual concession; track settlement & handover |
| Reviews & Stay Records | Submit eligible completed-stay reviews; report reviews; view stored rental agreements; move-in/move-out checklists |
| Notifications & Assistant | In-app/email booking, payment, and rent alerts; authenticated AI Student Assistant |

#### B. Owner Panel
| Feature Area | Detailed Functionality |
|---|---|
| Authentication & Verification | Owner registration, login, profile management, separate owner verification document upload & status |
| Property Management | Add, update, delete, and list properties with address and map coordinates |
| Room & Image Management | Add/update/delete rooms, rent, deposit, amenities, multiple images, availability status (`available`, `reserved`, `occupied`, `unavailable`) |
| Listing & AI Listing Tools | Draft/pending/approved/rejected/published statuses; AI listing description generator; AI listing quality & inconsistency check |
| Booking & Tenant Management | Approve/reject booking requests; manage active tenants; prevent overlapping confirmed bookings |
| Rent, Payments & Receipts | Monitor advance payments, monthly rent, pending dues, payment records, transactions, and receipts |
| Maintenance & History | View complaints, confirm/override AI priority suggestions, resolve complaints, track property maintenance history |
| Leave, Replacement & Settlement | Review leave requests, propose/approve replacement candidates, negotiate mutual concessions, finalize rent/deposit settlement & move-out inspection |
| Reviews, Agreements & Analytics | View student feedback; store/manage rental agreements; performance dashboard (occupancy, income, bookings); notifications |

#### C. Admin Panel (Lean Central Management)
Admin oversees platform-level trust, moderation, and escalations without micromanaging routine owner/student operations:
- **Included:** Admin auth, platform dashboard & analytics, student view/block/unblock, owner view & verification document review, hybrid listing approval (for unverified/new owners), AI risk review of flagged listings, monitoring rooms/bookings/payments/refunds/escalated complaints, reported listings & reviews moderation, platform announcements, audit logs (`AdminActionLog`), configurable system settings (`PlatformSetting`).
- **Intentionally NOT done by Admin:** Normal booking approvals, ordinary maintenance resolution, student self-profile management.

---

### 4.2b Smart Seat Availability, Group Booking & Roommate Matching *(Finalized Core Extension)*
- **Seat-Level Management (`room_seats`, `seat_assignments`):** Owners configure numbered seats (`A1`, `A2`, `B1`...). Search displays **both** count (`3 / 6 available`) and individual seat numbers. Leaving request alone never frees a seat — only completed handover or cancellation does.
- **Smart Group Room Search:** A group leader invites members (`roommate_group_members`) and submits one combined request. Results clearly separate **Category A (completely vacant, e.g. `3/3`)** and **Category B (partially occupied, e.g. `3/6` with existing roommates)**. Group bookings reserve seats **atomically** (all or nothing).
- **AI Roommate Matching (`roommate_preferences`, `roommate_match_requests`, `roommate_consents`):** Matches lifestyle compatibility (budget, food, cleanliness, sleep, study habits — **never caste/religion**). In-app messaging unlocks only after mutual consent.
- **Admin Hard Restrictions:** Admin **cannot** view/change plaintext passwords, book on behalf of students, assign seats without booking, alter agreed rent arbitrarily, silently modify payments, or read private messages without authorized reason. All Admin APIs enforce `@PreAuthorize("hasRole('ADMIN')")` and log to `admin_activity_logs`.

### 4.2c Security, Verified Owner Program & Privacy-First Policy *(Finalized)*
- **Role-Locked Registration:** Public registration allows **only** `ROLE_STUDENT` and `ROLE_OWNER` (never `ROLE_ADMIN`). Role stays fixed; student-to-owner upgrade requires a controlled request and verification.
- **RoomIO Verified Owner Program (V1):** Layered self-registration + Admin review (separate from email verification) using statuses: `NOT_SUBMITTED`, `PENDING`, `UNDER_REVIEW`, `VERIFIED`, `REJECTED`, `MORE_INFO_REQUIRED`, `SUSPENDED`. No mandatory Aadhaar collection; private file storage outside `static/`; owner verification and property verification stay independent. Verification badge confirms document review only (never guarantees zero fraud).
- **Privacy First & Anti-IDOR Access Control Matrix:**

| Data / Resource | Student | Owner | Admin |
|---|---|---|---|
| Public room listings | View | Manage own | Moderate |
| Other owners' private data | No | No | Authorized need |
| Own bookings | Yes | Related bookings only | Oversight |
| Other students' private data | No (consent-only roommate info) | Related tenants only | Authorized need |
| Own / tenant payment records | Own only | Related tenant records only | Oversight |
| Owner verification docs | No | Own submission | Review |
| Platform settings | No | No | Yes (logged) |

- **Strict Owner Approval Gate (Updated 2026-12-29):** Without Admin approval (`OwnerVerificationStatus.VERIFIED`), an owner can **only** view verification status and upload documents. **All** other owner operations (properties, rooms, seats, listings, bookings, tenant payments, complaints) are blocked in the backend until verified. Verified owners may still be `SUSPENDED` later.
- **Duplicate Email / Multi-Account Handling:** Email verification alone cannot block separate emails; RoomIO relies on layered verification (email/phone + identity & property authorization + Admin review + duplicate property/document checks). Existing students wanting owner access use a controlled upgrade request rather than creating duplicate accounts.
- **Notification Channels (V1 Finalized):** **In-app + Email** in V1 (incl. rent reminders 2 days before due date with duplicate-send guard). **WhatsApp & SMS** are future enhancements.
- **Enforcement:** Resolve user/owner IDs strictly from the authenticated JWT security context (never trusting frontend `ownerId`), use DTOs exposing only permitted fields, and run mandatory **IDOR URL-ID tampering tests** on all sensitive endpoints.

### 4.3 All Seven AI-Powered Features (Frozen Scope)

> **Core AI Safety Principle:** AI **suggests, extracts, explains, or flags** — it never invents room facts, bypasses authorization, or makes final approval/rejection/financial decisions.

| # | AI Feature | Problem Solved | How RoomIO Implements It | Validation / Human Control |
|---|---|---|---|---|
| 1 | **Natural-Language Room Search** | Students struggle with complex filters | LLM converts plain sentence (e.g., *"Furnished room near Garware College under ₹7,000 with Wi-Fi"*) into structured JSON criteria; backend queries MySQL | Backend validates extracted criteria; AI never invents listings |
| 2 | **Personalized Room Recommendations** | Too many rooms make choosing hard | Deterministic Java scoring ranks eligible rooms; AI explains *why* a room fits the student | Score is strictly rule-based (**table below**), not guessed by AI |
| 3 | **Listing Quality & Risk Detection** | Incomplete, duplicate, or misleading listings | Analyzes descriptions/fields for missing info, duplicates, inconsistencies, suspicious claims; stores `ai_listing_analyses` | AI only flags potential risk (not proven fraud); human reviews |
| 3b | **AI Roommate Compatibility** *(Core Extension)* | Students struggle to share safely with strangers | Compares lifestyle factors (budget, food, cleanliness, sleep, study habits) with consent | Never uses caste/religion; both sides must accept before sharing contact |
| 4 | **Maintenance Complaint Assistant** | Students don't know category/priority | Suggests category (e.g., Plumbing), suggested priority (e.g., High), and clearer summary | Owner confirms or overrides actual priority & resolution |
| 5 | **Smart Budget Planner** | Students ignore extra living costs | Student enters rent, electricity, internet, transport; Java calculates exact totals & room comparisons; AI summarizes | Math is **100% deterministic Java** — not AI-estimated |
| 6 | **AI Listing Description Generator** | Owners struggle to write clear ads | Owner enters facts (size, rent, facilities, landmarks); AI creates editable description | Must **not** invent amenities or location claims |
| 7 | **AI Student Assistant** | Users need help with policies & account status | Answers platform policy FAQs and authorized user queries (booking status, next rent due, complaint/leave steps) | Authenticated via JWT; user data retrieved only after backend authorization |

**Recommendation Scoring Weights (Deterministic Java Logic):**

| Factor | Weight |
|---|---|
| Budget match | 30% |
| Location match | 30% |
| Room type | 15% |
| Amenities | 15% |
| Rating | 10% |
| **Total** | **100%** |

---

### 4.4 Hybrid Listing Approval Workflow

```mermaid
flowchart TD
    A["Owner Registers"] --> B["Email Verification (Mandatory)"]
    B --> C["Owner Verification (Separate Process)"]
    C --> D{"Verified Owner?"}
    D -->|"Yes"| E["Create Listing + AI Quality Check"]
    D -->|"No / New"| F["Create Listing + AI Quality Check"]
    E --> G["Publish Directly if Valid"]
    F --> H["Admin Review Required"]
    H --> I{"Admin Decision"}
    I -->|"Approve"| G
    I -->|"Reject"| J["Return Listing for Correction"]
    G --> K["Visible to Students (Audit Logged)"]
```

- Verified owners can publish valid listings directly; new/unverified owners require Admin approval.
- AI flags risks/missing fields, **never** auto-approves or permanently rejects.
- All decisions are logged in `ListingAuditLog`.

---

### 4.5 Leave, Replacement & Mutual Concession Workflow

```mermaid
flowchart TD
    A["Student Submits Leave Request"] --> B{"Exit Method"}
    B -->|"Normal Leave"| C["Read Configurable Notice Period from RentalAgreement"]
    B -->|"Replacement"| D["Outgoing Student OR Owner Proposes Candidate"]
    C --> E["Owner Reviews Request"]
    D --> F{"Owner Approves Candidate?"}
    F -->|"No"| G["Submit Another Candidate or Continue Notice Terms"]
    F -->|"Yes"| H["Candidate Registers, Signs Agreement & Completes Payment"]
    E --> I["Mutual Concession Agreement (Optional, Separate Record)"]
    H --> I
    I --> J["Final Settlement (Rent + Deposit + Concession)"]
    J --> K["Move-Out Inspection & Handover"]
    K --> L["Close Old Booking & Update Room Availability / Activate Replacement"]
```

**Frozen Rules:**
1. **Configurable Notice Period:** Stored per `RentalAgreement` (e.g., 15, 30, or 45 days). Existing agreements keep their original notice period even if owner updates future policies.
2. **Replacement Source:** **Both** outgoing student and owner can propose a replacement candidate. Owner holds final approval authority.
3. **No Automatic Release:** Submitting a candidate never cancels the old student's obligations until approval, registration, new agreement, payment, and handover complete.
4. **Mutual Concession:** Never overwrites the original agreement. Stored separately in `LeaveConcession` with original amount, proposed concession, final agreed concession, owner acceptance, student acceptance, timestamps, and remarks.

---

### 4.6 Additional Practical Features (Roadmap Scope)
- Owner verification badge, report suspicious listing, room availability calendar, digital rental agreement document storage, move-in/move-out checklists, maintenance history, multilingual UI resources (later), WhatsApp reminders (later), AI review summaries (later), AI room image quality checks (later).

### 4.7 Unresolved Policy Clarification
- **₹100 cashback / 10-day rule:** Kept open intentionally until clarified whether it applies to leaving within the first 10 days after move-in or at least 10 days before agreement end. Will **not** be hardcoded without confirmation.

---

## 5. Master 30-Module Breakdown & Current Status

| Module | Phase | Module Name | Core Deliverable | Status |
|---|---|---|---|---|
| **M1** | P1 | Project Setup | Spring Boot `3.5.5`, Maven, folder layout, MySQL config & test | **In Progress** (1.1 & 1.4 Done) |
| M2 | P1 | User & Authentication | `User`, `Role`, `DataInitializer`, `register`, `verify-email` (Gmail SMTP, SHA-256 24h token) built (resend/login/JWT pending) | **In Progress** |
| M3 | P1 | Profile Management | `StudentProfile`, `OwnerProfile`, `OwnerType`, `OwnerVerificationStatus` created (repos/API/docs pending) | **In Progress** |
| M4 | P2 | Property Management | Property CRUD, address & map coordinates | Pending |
| M5 | P2 | Room Management | Room CRUD, images, amenities, availability | Pending |
| M6 | P2 | Listing Approval | Hybrid approval policy, Admin API, audit history | Pending |
| M7 | P2 | Room Discovery | Search, filters, pagination, nearby calc, wishlist, comparison | Pending |
| M8 | P3 | AI Integration Foundation | Provider setup, secure keys, DTOs, error handling & validation | Pending |
| M9 | P3 | AI Natural-Language Search | Prompt extraction, validation, MySQL search integration | Pending |
| M10 | P3 | AI Recommendation Engine | Student preferences, Java scoring, AI explanations | Pending |
| M11 | P3 | AI Listing Assistant | Description generator, completeness, duplicates, risk flags | Pending |
| M12 | P3 | AI Complaint Assistant | Category & priority suggestions, owner confirmation, history | Pending |
| M13 | P3 | AI Student Assistant | Policy knowledge, authorized user-specific Q&A | Pending |
| M14 | P3 | Smart Budget Planner | Deterministic expense math, comparison, AI summary | Pending |
| M15 | P4 | Booking Management | Requests, owner approval, overlap prevention, history | Pending |
| M16 | P4 | Payment Gateway | Razorpay order, signature verification, webhooks, receipts | Pending |
| M17 | P5 | Monthly Rent | Billing generation, payment, history, due tracking, receipts | Pending |
| M18 | P5 | Notifications & Reminders | In-app, email, `@Scheduled` reminders (2 days prior), delivery log | Pending |
| M19 | P5 | Maintenance | Complaints, images, status, maintenance history, AI integration | Pending |
| M20 | P5 | Leave & Replacement | Configurable notice, dual-source replacement, mutual concession, settlement | Pending |
| M21 | P5 | Reviews & Agreements | Verified reviews, ratings, reports, agreements, checklists | Pending |
| M22 | P6 | Admin Management | Dashboard, users, verification, moderation, escalations, audit logs | Pending |
| M23 | P6 | Analytics & Reports | Owner occupancy/income, Admin platform stats, exports | Pending |
| M24 | P7 | React Frontend Foundation | Vite, Bootstrap 5, Axios, Auth context, protected routes, layouts | Pending |
| M25 | P7 | Public Website Frontend | Home, search, room detail, auth, about, contact | Pending |
| M26 | P7 | Student Panel Frontend | Dashboard, AI search/recs/assistant, budget, booking, rent, leave | Pending |
| M27 | P7 | Owner Panel Frontend | Dashboard, rooms, AI listing, bookings, rent, complaints, leave | Pending |
| M28 | P7 | Admin Panel Frontend | Dashboard, verification, listing/AI risk review, monitoring, reports | Pending |
| M29 | P8 | Testing & Quality | Unit, integration, security, payment sandbox, AI validation, E2E | Pending |
| M30 | P8 | Deployment & Final Docs | Production config, deployment, final report, user manual, slides | Pending |

---

## 6. System Architecture & Technology Stack

```mermaid
flowchart LR
    U["Students / Owners / Admins"] --> FE["React Web App (frontend/)"]
    FE --> API["Spring Boot REST API (backend/)"]
    API --> SEC["Spring Security + JWT"]
    SEC --> MOD["Modular Monolith Services"]
    MOD --> DB["MySQL 8.0 (roomio_db)"]
    MOD --> AI["External LLM Provider (Validated)"]
    MOD --> PAY["Razorpay Payment Gateway"]
    MOD --> MAIL["Email & @Scheduled Jobs"]
```

| Layer | Technology |
|---|---|
| Backend Language & Framework | Java 21 bytecode target (local JDK `22.0.2`), Spring Boot `3.5.5`, Maven `3.9.11` |
| Security & Auth | Spring Security, JWT (stateless), BCrypt |
| Data Access | Spring Data JPA / Hibernate, MySQL `8.0.43` |
| Frontend (Phase 7) | React.js, Vite, Bootstrap 5, React Router, Axios |
| External Integrations | OpenAI/LLM API, Razorpay, Spring Boot Mail, Google Maps |
| Testing & VCS | JUnit 5, Mockito, Postman, Git & GitHub |

**Modular Repository Layout:** `backend/` (Spring Boot modular monolith), `frontend/` (React + Vite planned layout), `documentation/` (`01-Synopsis` through `10-Final-Report`), `PROJECT_MASTER_LOG.md`, `COLLEGE_PROJECT_REPORT.md`, `AGENTS.md`.

**Security Hygiene:** All `.properties` files (`application.properties`, `application-local.properties`, `*.properties.example`) and secrets are strictly gitignored and never committed to GitHub.

---

## 7. Database Design Progress & Summary (`roomio_db` – MySQL 8.0)

> **Development Order Update:** Full database design (**DB Tasks 1–16**) is being finalized **before** writing JPA entities, repositories, and REST APIs. **No SQL tables have been executed in MySQL yet** (scheduled for DB Task 16).
> **Confirmed Structural Rule:** **1 Owner → N Properties → N Rooms** · PK: `BIGINT AUTO_INCREMENT` · Money: `DECIMAL(12,2)` · Dates: `DATE` / `DATETIME`.

### Database Design Task Status
| Task | Focus | Status | Reference |
|---|---|---|---|
| **DB Task 1** | Entity inventory & DB standards (14 domains, 56 verified tables) | **Completed (Design Finalized)** | [DB-Task-01-Entity-Inventory.md](documentation/04-Database-Design/DB-Task-01-Entity-Inventory.md) |
| **DB Task 2** | Auth tables (`users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens`) | **Completed (Design Finalized)** | [DB-Task-02-User-Auth-Design.md](documentation/04-Database-Design/DB-Task-02-User-Auth-Design.md) |
| **DB Task 3** | Student, owner & verification profiles (`student_profiles`, `owner_profiles`, `owner_verification_documents`) | **Completed (Design Finalized)** | [DB-Task-03-Student-Owner-Verification.md](documentation/04-Database-Design/DB-Task-03-Student-Owner-Verification.md) |
| **DB Task 4** | Property, room, images & amenities (`properties`, `rooms`, `room_images`, `amenities`, `room_amenities`) | **Completed (Design Finalized)** | [DB-Task-04-Property-Room-Amenities.md](documentation/04-Database-Design/DB-Task-04-Property-Room-Amenities.md) |
| **DB Task 5** | Listing approval, audit & reported listings (`listing_approvals`, `listing_audit_logs`, `reported_listings` + `rooms.listing_status`) | **Completed (Design Finalized)** | [DB-Task-05-Listing-Approval-Audit.md](documentation/04-Database-Design/DB-Task-05-Listing-Approval-Audit.md) |
| **DB Task 6** | Search, wishlist & student preferences (`student_preferences`, `wishlists`) | **Completed (Design Finalized)** | [DB-Task-06-Search-Wishlist-Preferences.md](documentation/04-Database-Design/DB-Task-06-Search-Wishlist-Preferences.md) |
| **DB Task 7** | Booking & status history (`bookings`, `booking_status_history` + overlap & locking) | **Completed (Design Finalized)** | [DB-Task-07-Booking-Availability.md](documentation/04-Database-Design/DB-Task-07-Booking-Availability.md) |
| **DB Task 8** | Payments, transactions, allocations, receipts & refunds (5 tables incl. `payment_allocations`) | **Completed (Design Finalized)** | [DB-Task-08-Payments-Receipts-Refunds.md](documentation/04-Database-Design/DB-Task-08-Payments-Receipts-Refunds.md) |
| **DB Task 9** | Monthly rent & reminders (`rents`, `rent_reminders`, 2-day rule & duplicate guard) | **Completed (Design Finalized)** | [DB-Task-09-Rent-Reminders.md](documentation/04-Database-Design/DB-Task-09-Rent-Reminders.md) |
| **DB Task 10** | Complaints & maintenance (`complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history`) | **Completed (Design Finalized)** | [DB-Task-10-Complaints-Maintenance.md](documentation/04-Database-Design/DB-Task-10-Complaints-Maintenance.md) |
| **DB Task 11** | Rental agreement, leave, replacement & settlement (9 tables + `bookings.replaces_booking_id`) | **Completed (Design Finalized)** | [DB-Task-11-Agreement-Leave-Replacement.md](documentation/04-Database-Design/DB-Task-11-Agreement-Leave-Replacement.md) |
| **DB Task 12** | Reviews & stay checklists (`reviews`, `stay_checklists`, `checklist_items`) | **Completed (Design Finalized)** | [DB-Task-12-Reviews-Checklists.md](documentation/04-Database-Design/DB-Task-12-Reviews-Checklists.md) |
| **DB Task 13** | AI-related tables (6 tables covering all 7 AI features) | **Completed (Design Finalized)** | [DB-Task-13-AI-Management.md](documentation/04-Database-Design/DB-Task-13-AI-Management.md) |
| **DB Task 14** | Notifications & admin tables (7 tables incl. templates, logs, announcements, `reported_reviews`) | **Completed (Design Finalized)** | [DB-Task-14-Notifications-Admin.md](documentation/04-Database-Design/DB-Task-14-Notifications-Admin.md) |
| **DB Task 15** | Final ER diagram & relationship integration (all **56 tables** audited, deferred FKs) | **Completed (Design Finalized)** | [DB-Task-15-Complete-ER-Integration.md](documentation/04-Database-Design/DB-Task-15-Complete-ER-Integration.md) |
| **DB Task 16** | Minimal SQL (`01_create_database.sql`, `02_seed_data.sql`); tables auto-created by JPA/Hibernate (`ddl-auto=update` in dev; Flyway noted for prod) | **Completed (Scripts Ready)** | [database/README.md](database/README.md) |

### Key DB Task 2, 3 & 4 Refinements
- Standardized roles to `ROLE_STUDENT`, `ROLE_OWNER`, `ROLE_ADMIN` (Spring Security convention).
- Stored SHA-256 `token_hash` (not raw tokens) for both email verification and password reset tables.
- Added `NOT NULL`, `DEFAULT`, `CHECK (account_status IN ('PENDING', 'ACTIVE', 'BLOCKED'))`, foreign key `ON DELETE` rules, and lookup indexes.
- Added `verified_by` (nullable FK → `users.id`) on `owner_profiles` for overall verification auditing; private UUID-based `document_path` storage; `ON DELETE SET NULL` to preserve review history.
- Added `area` & coordinate bounds on `properties`; `title`, `UNIQUE (property_id, room_number)`, `RESERVED`, and `available_beds <= capacity` `CHECK` on `rooms`; `ON DELETE RESTRICT` to protect booking/payment history.
- Added `rooms.listing_status` (`DRAFT`, `PENDING_APPROVAL`, `PUBLISHED`, `REJECTED`, `UNPUBLISHED`, `SUSPENDED`) + composite search index; added `approval_mode` (`AUTO_VERIFIED_OWNER` vs `ADMIN_REVIEW`) on `listing_approvals` and append-only `listing_audit_logs`.
- Added optional `preferred_latitude`/`preferred_longitude`, `furnished_preferred`, and `preferred_amenities` (`JSON`) + budget range `CHECK`s on `student_preferences` to power the AI recommendation scoring weights.
- Added `payment_expires_at`, `rejected_at`, `completed_at`, open-ended date-overlap formula, and InnoDB `FOR UPDATE` pessimistic locking strategy on `bookings` to prevent simultaneous double-booking.
- Added deferred FKs `rent_id` on `payments` & `leave_request_id` on `refunds`, `signature_verified` flag, `UNIQUE (payment_id)` idempotent receipts, and indexed (non-unique) `gateway_order_id` for Razorpay retry support.
- Added `DAY(billing_month) = 1`, exact total formula & `paid_amount <= total_amount` `CHECK`s on `rents`, plus `reminder_window` + `UNIQUE (rent_id, reminder_type, reminder_window)` duplicate guard on `rent_reminders`.
- Added append-only `complaint_status_history` (47 tables total), nullable `maintenance_records.complaint_id` (preventive maintenance), and `external_vendor_name`.
- Added `bookings.replaces_booking_id`, `move_out_inspection_images` (48 tables total), `exit_method`, `1:0..1` uniqueness, and deterministic settlement formula (`total_payable = 0 OR refund_amount = 0`).
- Added `BETWEEN 1 AND 5` rating `CHECK`s, `UNIQUE (booking_id)` on `reviews`, `UNIQUE (booking_id, checklist_type)` on `stay_checklists`, and `ON DELETE RESTRICT` to preserve dispute evidence.
- Finalized 6 AI tables covering all 7 AI features (50 tables total): `ai_interactions`, `ai_recommendations`, `ai_listing_analyses`, `ai_complaint_analyses`, `ai_saved_budgets`, `ai_generated_descriptions`.
- Finalized 7 notification/admin tables (52 tables total) with `UNIQUE (user_id, event_key)` notification deduplication, `admin_announcements`, and retained `reported_reviews` moderation.
- **DB Task 15 Integration Audit:** Added `payment_allocations` (removed redundant `payments.rent_id`), removed duplicate `user_id` from `replacement_candidates`, verified exact grand total of **56 tables**, and mapped deferred FKs for error-free MySQL creation order.

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : assigned
    ROLES ||--o{ USER_ROLES : granted_to
    USERS ||--o{ EMAIL_VERIFICATION_TOKENS : has
    USERS ||--o{ PASSWORD_RESET_TOKENS : has
    USER ||--o| STUDENT_PROFILE : has
    USER ||--o| OWNER_PROFILE : has
    OWNER_PROFILE ||--o{ PROPERTY : owns
    PROPERTY ||--o{ ROOM : contains
    ROOM ||--o{ ROOM_IMAGE : has
    ROOM ||--o{ LISTING_APPROVAL : reviewed_by
    ROOM ||--o{ AI_ANALYSIS : analyzed_by
    STUDENT_PROFILE ||--o{ BOOKING : requests
    ROOM ||--o{ BOOKING : assigned
    BOOKING ||--o| RENTAL_AGREEMENT : follows
    BOOKING ||--o{ RENT : generates
    BOOKING ||--o{ PAYMENT : paid_by
    BOOKING ||--o{ LEAVE_REQUEST : may_have
    LEAVE_REQUEST ||--o{ REPLACEMENT_PROPOSAL : receives
    LEAVE_REQUEST ||--o{ LEAVE_CONCESSION : records
    LEAVE_REQUEST ||--o| FINAL_SETTLEMENT : generates
```

- **Auth & Users (Finalized):** `users`, `roles`, `user_roles`, `email_verification_tokens`, `password_reset_tokens`
- **Student & Owner Profiles (Finalized – DB Task 3):** `student_profiles`, `owner_profiles`, `owner_verification_documents`
- **Property & Rooms (Finalized – DB Task 4):** `properties`, `rooms`, `room_images`, `amenities`, `room_amenities`
- **Listing Approval (Finalized – DB Task 5):** `listing_approvals`, `listing_audit_logs`, `reported_listings` (+ `rooms.listing_status`)
- **Search & Preferences (Finalized – DB Task 6):** `student_preferences`, `wishlists`
- **Booking & Payments (Finalized – DB Tasks 7, 8 & 15):** `bookings`, `booking_status_history`, `payments`, `payment_transactions`, `payment_allocations`, `receipts`, `refunds`
- **Rent (Finalized – DB Task 9):** `rents`, `rent_reminders`
- **Complaints & Maintenance (Finalized – DB Task 10):** `complaints`, `complaint_images`, `maintenance_records`, `complaint_status_history`
- **Agreement, Leave & Replacement (Finalized – DB Task 11):** `rental_agreements`, `leave_requests`, `replacement_candidates`, `replacement_proposals`, `replacement_approvals`, `leave_concessions`, `final_settlements`, `move_out_inspections`, `move_out_inspection_images` (+ `bookings.replaces_booking_id`)
- **Reviews & Checklists (Finalized – DB Task 12):** `reviews`, `stay_checklists`, `checklist_items`
- **AI (Finalized – DB Task 13):** `ai_interactions`, `ai_recommendations`, `ai_listing_analyses`, `ai_complaint_analyses`, `ai_saved_budgets`, `ai_generated_descriptions`
- **Notifications & Admin (Finalized – DB Task 14):** `notifications`, `notification_templates`, `notification_logs`, `admin_activity_logs`, `system_settings`, `admin_announcements`, `reported_reviews`

---

## 8. Feasibility Study & Non-Functional Requirements

| Feasibility Type | Assessment |
|---|---|
| **Technical Feasibility** | Uses mature, widely supported open-source tools (Java 21, Spring Boot 3.5.x, MySQL 8.0, React, Bootstrap 5) with clean modular monolith architecture suitable for solo/student development and deployment. |
| **Economic Feasibility** | Development relies on free/open-source tools, local MySQL, GitHub, and sandbox/test modes for Razorpay. AI API usage is bounded with validation and usage controls. |
| **Operational Feasibility** | Role-based web panels simplify daily tasks for students, owners, and admins without requiring technical expertise. |

**Key Non-Functional Requirements:**
- **Security:** BCrypt password hashing, JWT auth, server-side RBAC & ownership checks, no committed secrets/properties, Razorpay signature verification.
- **Reliability & Auditability:** Duplicate payment/reminder protection, transactional booking overlap prevention, `ListingAuditLog`, `AdminActionLog`, separate `LeaveConcession` records.
- **Maintainability:** Modular monolith package layout, consistent DTO separation, Javadoc/documentation per task, Git history per milestone.
- **Usability & Honesty:** Responsive web UI (Bootstrap 5), clear error validation, explainable AI recommendations.

---

## 9. 16-Week College Development & Documentation Schedule

| Week | Development Focus | Academic Deliverable | Status |
|---|---|---|---|
| 1 | Requirement analysis & blueprint | Synopsis, problem statement, objectives | Blueprint Ready |
| 2 | System design | ER, DFD, Use Case, Architecture diagrams | Planned |
| 3 | Backend setup & repo foundation | Setup report, DB config, initial tests | **In Progress** |
| 4 | Security, JWT & profiles | Auth flowchart, security design, tests | Pending |
| 5 | Property & rooms | Entity/API docs, screenshots | Pending |
| 6 | Hybrid listing approval & discovery | Workflow & search testing | Pending |
| 7 | AI foundation & NL search | AI architecture & search samples | Pending |
| 8 | Recommendations & listing AI | Scoring algorithm & risk analysis | Pending |
| 9 | Booking management | Sequence diagram & tests | Pending |
| 10 | Razorpay payments | Payment workflow & sandbox records | Pending |
| 11 | Monthly rent & reminders | Rent schema & scheduler tests | Pending |
| 12 | Complaints & AI assistant | Complaint workflow & AI test cases | Pending |
| 13 | Leave, replacement & concession | Notice, replacement & settlement diagrams | Pending |
| 14 | Reviews, notifications & admin | Admin use cases & reports | Pending |
| 15 | React frontend integration | UI screenshots & integration tests | Pending |
| 16 | Final testing & submission | Final report, user manual & slides | Pending |

---

## 10. Current Actual Progress, Evidence & Commit Summary

*(Updated honestly as of **2026-12-28** — only implemented and verified work is marked completed.)*

### Completed & Verified Work
- **Blueprint & Policies Finalized:** Complete frozen scope covering 3 user panels, all 7 AI features, hybrid listing approval, configurable notice period, dual-source replacement, and mutual concession policy.
- **GitHub Repository Structure (`AjaySontakke1/RoomIO`):** Clean `backend/`, `frontend/`, and `documentation/` (`01-Synopsis` to `10-Final-Report`) folders created with 60 structured `.gitkeep` placeholders.
- **Task 1.1 – Spring Boot Project Setup (`Completed`):** Spring Boot `3.5.5` Maven backend scaffolded (`pom.xml`, `RoomIoApplication.java`, `RoomIoApplicationTests.java`).
  - *Verification (`TC-1.1-01`):* `mvn -f backend/pom.xml -o test` → **`BUILD SUCCESS`** (`Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, context started in `1.869 s`, total `3.035 s`).
- **Task 1.4 – MySQL 8.0 Configuration (`Completed`):** Configured local MySQL `8.0.43` (`MySQL80` confirmed `Running`) targeting `roomio_db`; enforced repository rule to keep **all `.properties` files gitignored and out of Git**.
  - *Verification (`TC-1.4-01`):* `mvn -f backend/pom.xml -o compile` → **`BUILD SUCCESS`** (`1.647 s`).
  - *Verification:* `git ls-files "*properties*"` returned **empty** (0 tracked `.properties` files).
- **Documentation & Tracking Setup:** Created [PROJECT_MASTER_LOG.md](PROJECT_MASTER_LOG.md), [COLLEGE_PROJECT_REPORT.md](COLLEGE_PROJECT_REPORT.md), and [AGENTS.md](AGENTS.md).
- **Module 2 – `User`, `Role`, `user_roles` & Default Role Seeding (`In Progress`):** `UserStatus.java` & `User.java` (`users` table verified in MySQL), `RoleName.java` & `Role.java` (`roles` table), unidirectional `@ManyToMany` `user_roles` join table mapping, `RoleRepository.java` (`existsByName`, `findByName`), and idempotent `DataInitializer.java`.
- **Module 2 – Registration API (`POST /api/auth/register`, `In Progress`):** Added `spring-security-crypto` (BCrypt), `PasswordConfig`, `RegistrationRequest`/`RegistrationResponse` DTOs, `UserRepository`, `StudentProfileRepository`, `OwnerProfileRepository`, `RegistrationService` (`@Transactional`, blocks `ROLE_ADMIN`, creates matching profile automatically), and `RegistrationController`. Compiled cleanly (`TC-2.6-01`: exit code `0`).
- **Module 2 – Email Verification (`GET /api/auth/verify-email`, `In Progress – Code Ready, Runtime Pending`):** Added `spring-boot-starter-mail` (Gmail SMTP via `MAIL_USERNAME` / `MAIL_APP_PASSWORD` env vars), `EmailVerificationToken` (`token_hash` SHA-256, 24h expiry, single-use `used_at`), `EmailVerificationTokenRepository`, `EmailVerificationService`, `EmailVerificationController`, and wired `sendVerificationEmail` into `RegistrationService`. Compiled cleanly (`TC-2.7-01`: exit code `0`). **Runtime Status (`TC-2.7-02`):** `Pending – Not tested` (Gmail App Password setup, registration email send, link click, `email_verified = true`, and owner-stays-`PENDING` checks pending before Task 1.10).
- **Module 3 – `StudentProfile` & `OwnerProfile` Entities (`In Progress`):** Added `OwnerType` (`PROPERTY_OWNER`, `AUTHORIZED_MANAGER`), `OwnerVerificationStatus` (`PENDING`, `UNDER_REVIEW`, `VERIFIED`, `REJECTED`, `MORE_INFO_REQUIRED`, `SUSPENDED`), `OwnerProfile.java`, and `StudentProfile.java` (unidirectional `@OneToOne` with unique `user_id`). Compiled cleanly (`TC-2.5-01`: exit code `0`). *Runtime table verification pending next MySQL checkpoint.*
- **Database Design – DB Task 1–16 (`Completed – Entity-Driven Approach`):** All **14 domains / 56 exact tables** finalized across [DB-Task-01](documentation/04-Database-Design/DB-Task-01-Entity-Inventory.md) through [DB-Task-15](documentation/04-Database-Design/DB-Task-15-Complete-ER-Integration.md). Pivoted to **JPA/Hibernate entity-driven table creation** (`ddl-auto=update` in dev, `spring-boot-devtools` enabled) with minimal SQL setup scripts in [database/](database/) (`01_create_database.sql`, `02_seed_data.sql`). *Tables will be generated & verified in MySQL Workbench as entities are built starting in Module 2.*

### Verified Git Commit Milestones (`main`)
| Commit | Summary |
|---|---|
| `6f585e8` | `chore: initialize RoomIO backend/frontend structure, Task 1.1, and master log` |
| `148dbd1` | `docs: record initial commit hash 6f585e8 in master log` |
| `8fadbc1` | `feat(config): configure MySQL 8.0 datasource securely (Task 1.4)` |
| `2723ce5` | `docs: record Task 1.4 commit hash 8fadbc1 in master log` |
| `7d8bd57` | `chore: exclude all .properties files from git tracking` |
| `b111456` | `docs: record commit hash 7d8bd57 in master log` |
| `d4e86d6` | `docs: add comprehensive COLLEGE_PROJECT_REPORT.md for college submissions` |
| `17a559d` | `docs: record commit hash d4e86d6 in master log` |
| `158979c` | `docs(db): finalize DB Task 1 entity inventory and DB Task 2 auth schema` |
| `b42c471` | `docs: record commit hash 158979c in master log and college report` |
| `4921f32` | `docs(db): finalize DB Task 3 student, owner, and verification schema` |
| `549deff` | `docs: record commit hash 4921f32 in master log and college report` |
| `c049023` | `docs(db): finalize DB Task 4 property, room, and amenities schema` |
| `974d03e` | `docs: record commit hash c049023 in master log and college report` |
| `1f3d3ae` | `docs(db): finalize DB Task 5 listing approval and audit schema` |
| `3f69307` | `docs: record commit hash 1f3d3ae in master log and college report` |
| `fc7eb85` | `docs(db): finalize DB Task 6 search, wishlist, and preferences schema` |
| `12ee90a` | `docs: record commit hash fc7eb85 in master log and college report` |
| `1787f2c` | `docs(db): finalize DB Task 7 booking and availability schema` |
| `a13d897` | `docs: record commit hash 1787f2c in master log and college report` |
| `492e536` | `docs(db): finalize DB Task 8 payments, receipts, and refunds schema` |
| `0bd9045` | `docs: record commit hash 492e536 in master log and college report` |
| `6747f53` | `docs(db): finalize DB Task 9 monthly rent and reminders schema` |
| `7080c67` | `docs: record commit hash 6747f53 in master log and college report` |
| `81de20c` | `docs(db): finalize DB Task 10 complaints and maintenance schema` |
| `fca852e` | `docs: record commit hash 81de20c in master log and college report` |
| `9426731` | `docs(db): finalize DB Task 11 agreement, leave, and replacement schema` |
| `d1d2c7f` | `docs: record commit hash 9426731 in master log and college report` |
| `e92bc0e` | `docs(db): finalize DB Task 12 reviews and stay checklists schema` |
| `653d547` | `docs: record commit hash e92bc0e in master log and college report` |
| `773d359` | `docs(db): finalize DB Task 13 AI management schema` |
| `26f2735` | `docs: record commit hash 773d359 in master log and college report` |
| `4689c43` | `docs(db): finalize DB Task 14 notifications and admin schema` |
| `616830d` | `docs: record commit hash 4689c43 in master log and college report` |
| `c7d96ec` | `docs(db): finalize DB Task 15 ER integration and 56-table audit` |
| `2e546eb` | `docs: record commit hash c7d96ec in master log and college report` |
| `6a0437e` | `feat(db): switch to entity-driven JPA/Hibernate and add minimal SQL scripts` |
| `697cf3b` | `docs: record commit hash 6a0437e in master log and college report` |
| `62a9136` | `docs(config): use strict DB_USERNAME/DB_PASSWORD placeholders in README` |
| `526ce4f` | `docs: record commit hash 62a9136 in master log and college report` |
| `20d2205` | `feat(user): add User entity and UserStatus enum` |
| `6b02f99` | `docs: record commit hash 20d2205 in master log and college report` |
| `fa5aeea` | `docs: lock final RoomIO positioning, seat/group scope, and exclusions` |
| `adc15a8` | `docs: record commit hash fa5aeea and fix report table row` |
| `a5013f3` | `docs: add rule to always show written code in simple style` |
| `7d31ade` | `feat(role): add Role entity and RoleName enum` |
| `1dc000b` | `docs: record commit hash 7d31ade in master log and college report` |
| `c93d04a` | `feat(user): add User-Role many-to-many relationship (user_roles)` |
| `6befaaa` | `docs: record commit hash c93d04a in master log and college report` |
| `a79d7b1` | `feat(role): add RoleRepository and idempotent DataInitializer` |
| `8827302` | `docs: record commit hash a79d7b1 in master log and college report` |
| `0d67ba7` | `docs(security): record role-lock, Verified Owner Program, and privacy policies` |
| `f0100dd` | `docs: record commit hash 0d67ba7 in master log and college report` |
| `f2f5691` | `feat(profile): add StudentProfile, OwnerProfile, and owner enums` |
| `dcfaac0` | `docs: record commit hash f2f5691 in master log and college report` |
| `aa8a23b` | `feat(auth): add registration DTOs, repos, BCrypt config, service, and API` |
| `41af0f3` | `docs: record commit hash aa8a23b in master log and college report` |
| `fdb54f8` | `docs(policy): enforce strict owner approval gate and V1 notification scope` |
| `f8eae1d` | `docs: record commit hash fdb54f8 in master log and college report` |
| `694bc00` | `feat(auth): add Gmail SMTP email verification (Task 1.9)` |
| `f76892c` | `docs: record commit hash 694bc00 in master log and college report` |
| `be60130` | `docs(test): record Task 1.9 runtime verification as Pending - Not tested` |

---

## 11. Weekly Progress Report Log (Printable Faculty Format)

### Weekly Report #1 – Project Initialization & Foundation (Period: Up to 2026-12-28)
1. **Objectives:** Finalize architecture & policies; initialize GitHub repo with `backend/`, `frontend/`, `documentation/`; set up Spring Boot backend & MySQL config; establish ongoing progress report.
2. **Activities Performed:** Cloned repo; audited JDK (`22.0.2`), Maven (`3.9.11` cached), Node (`v24.13.0`), MySQL (`8.0.43`), Git (`2.55.0`); built repo structure; implemented Task 1.1 & Task 1.4; enforced no-`.properties`-in-Git rule; wrote `PROJECT_MASTER_LOG.md` and `COLLEGE_PROJECT_REPORT.md`.
3. **Technologies Used:** Java 21 target, Spring Boot `3.5.5`, Maven, MySQL `8.0`, Git/GitHub, Markdown/Mermaid.
4. **Implementation Details:** `backend/pom.xml`, `RoomIoApplication.java`, `RoomIoApplicationTests.java`, modular package folders, `frontend/` layout, `documentation/` folders, `.gitignore` rules.
5. **Results Achieved:** Clean compiling Spring Boot project; verified unit test; clean GitHub structure with zero secrets or `.properties` tracked.
6. **Problems Faced & Solutions:**
   - Global `mvn` missing → used cached Apache Maven `3.9.11` in `~/.m2/wrapper/dists/`.
   - JDK `22.0.2` installed instead of JDK 21 → kept `<java.version>21</java.version>` for Java 21 bytecode compatibility.
   - No `.properties` files wanted in repo → untracked `application.properties`, removed `.example`, updated `.gitignore` & `AGENTS.md`.
7. **Testing Performed:** `TC-1.1-01` (`RoomIoApplicationTests.contextLoads`) **PASS**; `TC-1.4-01` (`mvn -o compile`) **PASS**; `TC-1.5-01` (live MySQL connection) **Pending** local MySQL password.
8. **Pending Work:** Task 1.5 live MySQL connection verification; formal diagrams (Use Case, DFD, ER) in `documentation/03-System-Design/`; Module 2 (Auth & JWT); clarify ₹100 cashback / 10-day rule.
9. **Plan for Next Update:** Complete Task 1.5 (`roomio_db` live connection), then start Module 2 (User entity, Role enum, registration & BCrypt/JWT).
10. **Guide / Mentor Remarks & Signature:**

| Remarks | Signature | Date |
|---|---|---|
| `_____________________________________________` | `___________________` | `____/____/2026` |

---

### Reusable Blank Template *(Copy for Week 4, Week 5, ...)*
```markdown
### Weekly Report #[N] – [Title] (Period: [Start] to [End])
1. **Objectives:**
2. **Activities Performed:**
3. **Technologies Used:**
4. **Implementation Details (Modules/APIs/DB/Commits):**
5. **Results Achieved (with screenshots/links):**
6. **Problems Faced & Solutions:**
7. **Testing Performed (Test ID / Expected / Actual / Status):**
8. **Pending Work:**
9. **Plan for Next Week:**
10. **Guide / Mentor Remarks & Signature:**
```

---

## 12. Future Scope & Conclusion *(Updated Upon Completion)*

- **Future Scope:** Mobile app (React Native/Flutter), WhatsApp reminders, regional multilingual UI, AI image-quality moderation, AI review summaries, advanced analytics exports.
- **Conclusion:** *To be completed in Week 16 after full backend, AI, frontend, payment, and end-to-end testing verification.*

---

*Maintained continuously alongside [PROJECT_MASTER_LOG.md](PROJECT_MASTER_LOG.md). Last updated: `2026-12-28`.*
