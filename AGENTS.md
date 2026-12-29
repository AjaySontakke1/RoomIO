# RoomIO Workspace Rules & Persistent Reminders

These instructions apply to every development session in this repository.

1. **Always maintain `PROJECT_MASTER_LOG.md` and `COLLEGE_PROJECT_REPORT.md`**:
   - After **every** completed task, feature change, database update, test run, or Git commit, update `PROJECT_MASTER_LOG.md` (technical commit/test log) **and** keep `COLLEGE_PROJECT_REPORT.md` (college-ready report with modules, features, problems solved, progress, and weekly reports) synchronized in the same step/commit.
   - Record: exact files changed, summary of changes, test result/evidence, module/task tracker status, weekly college progress report entry, and Git commit hash/message.
   - **Never** mark a task, test, or feature as `Completed` unless it has actually been implemented and verified.

2. **Follow the Frozen RoomIO Blueprint & Development Style**:
   - **Repo folders:** `backend/` (Spring Boot), `frontend/` (React + Vite), `database/` (minimal DB creation + seed scripts), `documentation/` (college docs).
   - **Tech stack:** Java 21 (`<java.version>21</java.version>`), Spring Boot 3.5.x, Maven, MySQL, Spring Security + JWT, React.js + Vite + Bootstrap 5, Axios, Razorpay, OpenAI/LLM provider.
   - **Always keep `spring-boot-devtools`** in `backend/pom.xml` (`runtime`, `optional=true`) for automatic restarts during development.
   - **Entity-driven database schema:** Use Java `@Entity` classes + Hibernate (`ddl-auto=update` in dev; Flyway noted for prod) guided by the finalized 56-table design in `documentation/04-Database-Design/`. Keep SQL scripts only for `roomio_db` creation and seed data.
   - **Always show what you build/write & keep code simple:** In every response after writing or updating code, display the actual code clearly in plain, beginner-friendly style (avoid complex/overengineered logic).
   - **10-step simple-code task format:** For every coding task, clearly present: (1) What we're building, (2) Why it's needed, (3) Step-by-step file locations, (4) Complete simple code, (5) Code explanation (annotations/methods), (6) Request-to-DB flow, (7) Testing steps, (8) Expected output, (9) Common errors & fixes, (10) Git commit. Also explain Java/Spring Boot concepts for interview prep.
   - **Architecture:** Modular Monolith (`com.roomio.<module>`). Implement one module/task at a time; placeholder folders use `.gitkeep` until code is written.
   - **Approach:** Backend first, then React frontend. One task at a time.
   - **Three panels:** Student, Owner, and lean central Admin.
   - **All 7 AI features** are in scope; AI suggests/flags and must be validated — humans make final decisions.
   - **Strict Owner Approval Gate (Updated):** Without Admin verification (`OwnerVerificationStatus.VERIFIED`), an owner can **only** view verification status and upload documents — **no** property, room, seat, listing, booking, payment, or complaint actions until verified.
   - **Notification Channels (V1):** In-app + Email only; WhatsApp/SMS stay in future enhancements.
   - **Leave & replacement policy:** Configurable notice period stored per rental agreement; both outgoing student and owner can propose replacements; mutual concession required (never overwrite original agreement).
   - **Unresolved rule:** Do NOT implement the ₹100 cashback / 10-day rule until the user explicitly clarifies the exact condition.

3. **Security, Secrets & Properties Rule**:
   - **Do NOT commit `.properties` files** (`application.properties`, `application-local.properties`, `*.properties.example`, etc.) to the Git repository — keep them gitignored and local only.
   - Never commit API keys, database passwords, JWT secrets, email credentials, or payment keys.
   - Use environment variables / local ignored config files (`application.properties` / `application-local.properties`).

4. **College Academic Documentation**:
   - Keep `documentation/` organized (`01-Synopsis` through `10-Final-Report`).
   - Update weekly progress reports honestly with actual evidence and commit references.
