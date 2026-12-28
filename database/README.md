# RoomIO – Database Scripts (`roomio_db`)

RoomIO uses **Entity-driven schema creation via Spring Data JPA + Hibernate (`ddl-auto=update`)** during development, guided by the finalized 56-table blueprint in [documentation/04-Database-Design/](../documentation/04-Database-Design/).

> *(For production deployment later, controlled migrations such as Flyway are recommended instead of `ddl-auto=update`.)*

## Scripts Included
1. **[01_create_database.sql](01_create_database.sql)** — Run once to create `roomio_db` (`utf8mb4` / `utf8mb4_unicode_ci`).
2. **[02_seed_data.sql](02_seed_data.sql)** — Safe, re-runnable (`INSERT IGNORE`) seed data for `roles`, `amenities`, `system_settings`, and `notification_templates`. Run each section **after** Hibernate creates the corresponding table from Java `@Entity` classes.
