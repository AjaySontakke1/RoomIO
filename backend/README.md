# RoomIO Backend (Spring Boot 3.5.5 + Java 21 + Maven)

Modular monolith backend for RoomIO.

## Current Status
- **Task 1.1 (Project Setup):** Spring Boot project scaffolded in `backend/`.
- **MySQL Connection (Task 1.4):** Not configured yet (`DataSourceAutoConfiguration` and `HibernateJpaAutoConfiguration` are temporarily excluded in `application.properties` so the app boots cleanly before Task 1.4).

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

## Run Locally

```bash
cd backend
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
