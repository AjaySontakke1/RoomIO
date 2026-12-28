# DB Task 6 – Search, Wishlist & Student Preferences Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (2):** `student_preferences`, `wishlists`
> *(Room comparison and search results are computed dynamically — no separate tables needed.)*

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    STUDENT_PROFILES ||--o| STUDENT_PREFERENCES : "1:1 has"
    STUDENT_PROFILES ||--o{ WISHLISTS : "1:N saves"
    ROOMS ||--o{ WISHLISTS : "1:N saved_in"

    STUDENT_PREFERENCES {
        BIGINT id PK
        BIGINT student_id UK,FK
        VARCHAR preferred_city
        VARCHAR preferred_location
        DECIMAL preferred_latitude
        DECIMAL preferred_longitude
        DECIMAL min_budget
        DECIMAL max_budget
        VARCHAR preferred_room_type
        VARCHAR preferred_bhk_type
        VARCHAR preferred_gender
        BOOLEAN furnished_preferred
        JSON preferred_amenities
        DATETIME created_at
        DATETIME updated_at
    }
    WISHLISTS {
        BIGINT id PK
        BIGINT student_id FK
        BIGINT room_id FK
        DATETIME created_at
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `student_preferences`
Stores each student's accommodation preferences for personalized search and the **AI Recommendation Engine** (**Budget 30%, Location 30%, Room Type 15%, Amenities 15%, Rating 10%**).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `student_id` | `BIGINT` | NO | – | `UNIQUE` (`uk_student_prefs_student_id`), `FK → student_profiles(id) ON DELETE CASCADE` |
| `preferred_city` | `VARCHAR(100)` | YES | `NULL` | Preferred city (e.g., Pune) |
| `preferred_location` | `VARCHAR(150)` | YES | `NULL` | Preferred locality / landmark (e.g., Erandwane, near Garware College) |
| `preferred_latitude` | `DECIMAL(10,7)` | YES | `NULL` | Optional coordinates for Haversine distance scoring (`-90..90`) |
| `preferred_longitude` | `DECIMAL(10,7)` | YES | `NULL` | Optional coordinates for Haversine distance scoring (`-180..180`) |
| `min_budget` | `DECIMAL(12,2)` | YES | `NULL` | `CHECK (min_budget IS NULL OR min_budget >= 0)` |
| `max_budget` | `DECIMAL(12,2)` | YES | `NULL` | `CHECK (max_budget IS NULL OR max_budget >= 0)` and `min_budget <= max_budget` |
| `preferred_room_type` | `VARCHAR(30)` | YES | `NULL` | `CHECK (preferred_room_type IS NULL OR preferred_room_type IN ('SINGLE', 'DOUBLE', 'SHARED', 'STUDIO', 'PRIVATE'))` |
| `preferred_bhk_type` | `VARCHAR(20)` | YES | `NULL` | Optional (`1RK`, `1BHK`, `2BHK`, etc.) |
| `preferred_gender` | `VARCHAR(20)` | YES | `NULL` | Optional accommodation preference |
| `furnished_preferred` | `BOOLEAN` | YES | `NULL` | Optional furnishing preference (`NULL` = no preference) |
| `preferred_amenities` | `JSON` | YES | `NULL` | Optional JSON array of preferred `amenities.id` values (supports 15% amenity weight cleanly without extra table) |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `uk_student_prefs_student_id` (unique), `idx_student_prefs_city` (`preferred_city`).

---

### 2.2 `wishlists`
Stores rooms saved by students for quick viewing and comparison later.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `student_id` | `BIGINT` | NO | – | `FK → student_profiles(id) ON DELETE CASCADE` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE CASCADE` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Date added |

**Constraints & Indexes:**
- `UNIQUE (student_id, room_id)` (`uk_wishlists_student_room`) — prevents duplicate saves.
- `idx_wishlists_room_id` (`room_id`) — supports popularity/save-count lookups.

## 3. Search & Nearby Distance Strategy

```mermaid
flowchart TD
    A["Student Enters Filters or NL Query"] --> B["Spring Boot Search API"]
    B --> C["Validate Criteria (AI Output Validated if NL Search)"]
    C --> D["Query MySQL: properties + rooms + amenities + room_amenities"]
    D --> E["Filter: listing_status = 'PUBLISHED' AND property.status = 'ACTIVE'"]
    E --> F["Optional Haversine Distance Calculation in Java"]
    F --> G["Return Paginated Matching Rooms"]
```

- Uses `properties.latitude` / `properties.longitude` + Java **Haversine formula** for approximate distances (no separate location table needed).
- Saved wishlist rooms remain visible to the student even if availability changes later (with current status badge shown).
- Unpublished/rejected/suspended rooms are excluded from public search results.

## 4. Refinements Applied During Finalization
1. **Added optional `preferred_latitude`/`preferred_longitude`, `furnished_preferred`, and `preferred_amenities (JSON)`** on `student_preferences` to directly support the frozen AI Recommendation scoring weights (Budget 30%, Location 30%, Room Type 15%, Amenities 15%, Rating 10%) while keeping the schema lean at 2 tables.
2. **Added DB-level `CHECK` constraints** for non-negative budgets, `min_budget <= max_budget`, lat/lng bounds, and valid `preferred_room_type`.
3. **Added `idx_wishlists_room_id`** for fast analytics and popularity counts.

## 5. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE student_preferences (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    preferred_city VARCHAR(100) NULL,
    preferred_location VARCHAR(150) NULL,
    preferred_latitude DECIMAL(10,7) NULL,
    preferred_longitude DECIMAL(10,7) NULL,
    min_budget DECIMAL(12,2) NULL,
    max_budget DECIMAL(12,2) NULL,
    preferred_room_type VARCHAR(30) NULL,
    preferred_bhk_type VARCHAR(20) NULL,
    preferred_gender VARCHAR(20) NULL,
    furnished_preferred BOOLEAN NULL,
    preferred_amenities JSON NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_student_prefs_student_id UNIQUE (student_id),
    CONSTRAINT fk_student_prefs_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_pref_lat CHECK (preferred_latitude IS NULL OR (preferred_latitude >= -90 AND preferred_latitude <= 90)),
    CONSTRAINT chk_pref_lng CHECK (preferred_longitude IS NULL OR (preferred_longitude >= -180 AND preferred_longitude <= 180)),
    CONSTRAINT chk_pref_min_budget CHECK (min_budget IS NULL OR min_budget >= 0),
    CONSTRAINT chk_pref_max_budget CHECK (max_budget IS NULL OR max_budget >= 0),
    CONSTRAINT chk_pref_budget_range CHECK (min_budget IS NULL OR max_budget IS NULL OR min_budget <= max_budget),
    CONSTRAINT chk_pref_room_type CHECK (preferred_room_type IS NULL OR preferred_room_type IN ('SINGLE', 'DOUBLE', 'SHARED', 'STUDIO', 'PRIVATE')),
    INDEX idx_student_prefs_city (preferred_city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE wishlists (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_wishlists_student_room UNIQUE (student_id, room_id),
    CONSTRAINT fk_wishlists_student FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_wishlists_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    INDEX idx_wishlists_room_id (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
