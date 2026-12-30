# RoomIO Backend (Spring Boot 3.5.5 + Java 21 + Maven + MySQL 8.0)

Modular monolith backend for RoomIO.

## Current Status
- **Task 1.1 (Project Setup):** Completed & verified (`RoomIoApplicationTests` passed).
- **Task 1.4 (MySQL Config):** Configured locally; **`.properties` files are excluded from Git** (gitignored) per project rule.
- **Task 1.5 (Live MySQL Connection Test):** Pending local MySQL password configuration.

## Quick Local MySQL Setup
1. Ensure MySQL 8.0 (`MySQL80`) is running on `localhost:3306`.
2. Create `backend/src/main/resources/application.properties` locally *(gitignored — never committed)*:
   ```properties
   spring.application.name=RoomIO
   server.port=8080

   spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/roomio_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
   spring.datasource.username=${DB_USERNAME}
   spring.datasource.password=${DB_PASSWORD}
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   spring.jpa.properties.hibernate.format_sql=true
   spring.jpa.open-in-view=false

   # Gmail SMTP (set Windows env vars MAIL_USERNAME & MAIL_APP_PASSWORD)
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.username=${MAIL_USERNAME}
   spring.mail.password=${MAIL_APP_PASSWORD}
   spring.mail.properties.mail.smtp.auth=true
   spring.mail.properties.mail.smtp.starttls.enable=true

   app.base-url=${APP_BASE_URL:http://localhost:8080}
   ```
3. Run the backend using Maven from `backend/`.

## Modular Package Structure (`src/main/java/com/roomio/`)

- `config/`, `common/`, `security/`, `authentication/`
- `user/`, `student/`, `owner/`, `property/`, `room/`, `listing/`
- `search/`, `wishlist/`, `booking/`, `payment/`, `rent/`
- `complaint/`, `leave/`, `replacement/`, `agreement/`, `review/`
- `notification/`, `admin/`, `analytics/`, `ai/`

> Empty module folders contain `.gitkeep` placeholders and will be implemented one module/task at a time.
