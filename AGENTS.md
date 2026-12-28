# RoomIO Workspace Rules & Persistent Reminders

These instructions apply to every development session in this repository.

1. **Always maintain `PROJECT_MASTER_LOG.md` and `COLLEGE_PROJECT_REPORT.md`**:
   - After **every** completed task, feature change, database update, test run, or Git commit, update `PROJECT_MASTER_LOG.md` (technical commit/test log) **and** keep `COLLEGE_PROJECT_REPORT.md` (college-ready report with modules, features, problems solved, progress, and weekly reports) synchronized in the same step/commit.
   - Record: exact files changed, summary of changes, test result/evidence, module/task tracker status, weekly college progress report entry, and Git commit hash/message.
   - **Never** mark a task, test, or feature as `Completed` unless it has actually been implemented and verified.

2. **Follow the Frozen RoomIO Blueprint**:
   - **Repo folders:** `backend/` (Spring Boot), `frontend/` (React + Vite), `documentation/` (college docs).
   - **Tech stack:** Java 21 (`<java.version>21</java.version>`), Spring Boot 3.5.x, Maven, MySQL, Spring Security + JWT, React.js + Vite + Bootstrap 5, Axios, Razorpay, OpenAI/LLM provider.
   - **Architecture:** Modular Monolith (`com.roomio.<module>`). Implement one module/task at a time; placeholder folders use `.gitkeep` until code is written.
   - **Approach:** Backend first, then React frontend. One task at a time.
   - **Three panels:** Student, Owner, and lean central Admin.
   - **All 7 AI features** are in scope; AI suggests/flags and must be validated — humans make final decisions.
   - **Hybrid listing approval:** Verified owners publish valid listings directly; unverified/new owners require Admin approval.
   - **Leave & replacement policy:** Configurable notice period stored per rental agreement; both outgoing student and owner can propose replacements; mutual concession required (never overwrite original agreement).
   - **Unresolved rule:** Do NOT implement the ₹100 cashback / 10-day rule until the user explicitly clarifies the exact condition.

3. **Security, Secrets & Properties Rule**:
   - **Do NOT commit `.properties` files** (`application.properties`, `application-local.properties`, `*.properties.example`, etc.) to the Git repository — keep them gitignored and local only.
   - Never commit API keys, database passwords, JWT secrets, email credentials, or payment keys.
   - Use environment variables / local ignored config files (`application.properties` / `application-local.properties`).

4. **College Academic Documentation**:
   - Keep `documentation/` organized (`01-Synopsis` through `10-Final-Report`).
   - Update weekly progress reports honestly with actual evidence and commit references.
