# RoomIO Backend (Spring Boot 3.5.5 + Java 21 + Maven + MySQL 8.0)

Modular monolith backend for RoomIO.

## Current Status
- **Task 1.1 (Project Setup):** Completed & verified (`RoomIoApplicationTests` passed).
- **Task 1.4 (MySQL Config):** Configured securely in `application.properties` using environment variables + optional gitignored `application-local.properties`.
- **Task 1.5 (Live MySQL Connection Test):** Pending local `application-local.properties` credentials (`DB_PASSWORD`).

## Quick MySQL Setup
1. Ensure MySQL 8.0 (`MySQL80`) is running on `localhost:3306`.
2. Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` and set your local MySQL password.
3. Start the backend:
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
   *(Or run with Maven `mvn spring-boot:run` if Maven is installed globally.)*

## Modular Package Structure (`src/main/java/com/roomio/`)

- `config/` – Global configuration (CORS, OpenAPI, app beans)
- `common/` – Shared response wrappers, exceptions, constants, utilities
- `security/` – Spring Security, JWT service/filter, UserDetailsService
- `authentication/` – Registration, login, email verification, password reset
- `user/`, `student/`, `owner/` – User accounts, profiles, owner verification
- `property/`, `room/`, `listing/` – Properties, rooms, images, amenities, hybrid approval
- `search/`, `wishlist/` – Discovery, filters, location search, saved rooms, comparison
- `booking/`, `payment/`, `rent/` – Bookings, Razorpay payments, receipts, monthly rent
- `complaint/`, `leave/`, `replacement/`, `agreement/`, `review/` – Stay management
- `notification/`, `admin/`, `analytics/` – Alerts, admin moderation, reports
- `ai/` – All 7 AI features (search, recommendation, listing, complaint, budget, assistant)

> Empty module folders contain `.gitkeep` placeholders and will be implemented one module/task at a time.
