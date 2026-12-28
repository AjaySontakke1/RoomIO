# DB Task 4 – Property, Room & Amenities Database Design

> **Status:** Finalized (Design Only – SQL not executed in MySQL yet; executed in DB Task 16)
> **Tables (5):** `properties`, `rooms`, `room_images`, `amenities`, `room_amenities`

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    OWNER_PROFILES ||--o{ PROPERTIES : "1:N owns"
    PROPERTIES ||--o{ ROOMS : "1:N contains"
    ROOMS ||--o{ ROOM_IMAGES : "1:N has"
    ROOMS ||--o{ ROOM_AMENITIES : "M:N"
    AMENITIES ||--o{ ROOM_AMENITIES : "M:N"

    PROPERTIES {
        BIGINT id PK
        BIGINT owner_id FK
        VARCHAR property_name
        VARCHAR property_type
        TEXT description
        VARCHAR address
        VARCHAR area
        VARCHAR city
        VARCHAR state
        VARCHAR pincode
        DECIMAL latitude
        DECIMAL longitude
        VARCHAR status
        DATETIME created_at
        DATETIME updated_at
    }
    ROOMS {
        BIGINT id PK
        BIGINT property_id FK
        VARCHAR room_number
        VARCHAR title
        VARCHAR room_type
        VARCHAR bhk_type
        DECIMAL monthly_rent
        DECIMAL security_deposit
        INT capacity
        INT available_beds
        BOOLEAN furnished
        TEXT description
        VARCHAR availability_status
        VARCHAR listing_status
        DATETIME created_at
        DATETIME updated_at
    }
    ROOM_IMAGES {
        BIGINT id PK
        BIGINT room_id FK
        VARCHAR image_url
        BOOLEAN is_primary
        INT display_order
        DATETIME uploaded_at
    }
    AMENITIES {
        BIGINT id PK
        VARCHAR amenity_name UK
        VARCHAR description
        VARCHAR icon_name
        BOOLEAN active
    }
    ROOM_AMENITIES {
        BIGINT id PK
        BIGINT room_id FK
        BIGINT amenity_id FK
    }
```

## 2. Detailed Table Specifications & Constraints

### 2.1 `properties`
Stores building/accommodation details owned by a property owner (`1 Owner → N Properties`).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `owner_id` | `BIGINT` | NO | – | `FK → owner_profiles(id) ON DELETE RESTRICT` |
| `property_name` | `VARCHAR(150)` | NO | – | Building/PG/hostel name |
| `property_type` | `VARCHAR(30)` | NO | – | `CHECK (property_type IN ('PG', 'HOSTEL', 'APARTMENT', 'FLAT', 'INDEPENDENT_HOUSE', 'SHARED_ROOM', 'OTHER'))` |
| `description` | `TEXT` | YES | `NULL` | Property description |
| `address` | `VARCHAR(255)` | NO | – | Full street address |
| `area` | `VARCHAR(100)` | YES | `NULL` | Locality/area for college-nearby filtering (e.g., Kothrud, Karve Nagar) |
| `city` | `VARCHAR(100)` | NO | – | City name |
| `state` | `VARCHAR(100)` | NO | – | State name |
| `pincode` | `VARCHAR(10)` | NO | – | Postal code |
| `latitude` | `DECIMAL(10,7)` | YES | `NULL` | `CHECK (latitude IS NULL OR (latitude >= -90 AND latitude <= 90))` |
| `longitude` | `DECIMAL(10,7)` | YES | `NULL` | `CHECK (longitude IS NULL OR (longitude >= -180 AND longitude <= 180))` |
| `status` | `VARCHAR(30)` | NO | `'ACTIVE'` | `CHECK (status IN ('ACTIVE', 'INACTIVE'))` |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Indexes:** `idx_properties_owner_id` (`owner_id`), `idx_properties_city_area_status` (`city`, `area`, `status`), `idx_properties_coords` (`latitude`, `longitude`).

---

### 2.2 `rooms`
Individual rooms inside a property (`1 Property → N Rooms`). Listing moderation/approval state lives separately in `listing_approvals` (DB Task 5).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `property_id` | `BIGINT` | NO | – | `FK → properties(id) ON DELETE RESTRICT` |
| `room_number` | `VARCHAR(30)` | NO | – | Unique per property (`uk_rooms_property_room_number`) |
| `title` | `VARCHAR(150)` | NO | – | Search/display title (e.g., *"Spacious Double Room near Garware College"*) |
| `room_type` | `VARCHAR(30)` | NO | – | `CHECK (room_type IN ('SINGLE', 'DOUBLE', 'SHARED', 'STUDIO', 'PRIVATE'))` |
| `bhk_type` | `VARCHAR(20)` | YES | `NULL` | Optional (`1BHK`, `2BHK`, `1RK`, etc.) |
| `monthly_rent` | `DECIMAL(12,2)` | NO | – | `CHECK (monthly_rent >= 0)` |
| `security_deposit` | `DECIMAL(12,2)` | NO | `0.00` | `CHECK (security_deposit >= 0)` |
| `capacity` | `INT` | NO | `1` | Physical maximum occupants; `CHECK (capacity >= 1)` |
| `available_beds` | `INT` | NO | `1` | Transactional available count; `CHECK (available_beds >= 0 AND available_beds <= capacity)` |
| `furnished` | `BOOLEAN` | NO | `FALSE` | Furnishing flag |
| `description` | `TEXT` | YES | `NULL` | Editable room description (manual or AI-assisted draft) |
| `availability_status` | `VARCHAR(30)` | NO | `'AVAILABLE'` | `CHECK (availability_status IN ('AVAILABLE', 'RESERVED', 'FULL', 'UNAVAILABLE'))` |
| `listing_status` | `VARCHAR(30)` | NO | `'DRAFT'` | `CHECK (listing_status IN ('DRAFT', 'PENDING_APPROVAL', 'PUBLISHED', 'REJECTED', 'UNPUBLISHED', 'SUSPENDED'))` *(added per DB Task 5)* |
| `created_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Created timestamp |
| `updated_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Updated timestamp |

**Constraints & Indexes:**
- `UNIQUE (property_id, room_number)` (`uk_rooms_property_room_number`)
- `idx_rooms_property_id` (`property_id`)
- `idx_rooms_status_rent` (`availability_status`, `monthly_rent`)
- `idx_rooms_search` (`listing_status`, `availability_status`, `monthly_rent`)
- `idx_rooms_room_type` (`room_type`)

**Room Availability Rule:**
- `capacity` is the room's physical max occupancy.
- For shared rooms, `available_beds` is updated **transactionally from confirmed active bookings** (DB Task 7), never trusted solely from client-submitted input.
- When `available_beds = 0` due to confirmed stays, `availability_status` becomes `FULL`.

---

### 2.3 `room_images`
Stores metadata and storage paths for multiple photos per room (no binary image BLOBs in MySQL).

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE CASCADE` |
| `image_url` | `VARCHAR(500)` | NO | – | Storage path/URL (server-generated unique filename) |
| `is_primary` | `BOOLEAN` | NO | `FALSE` | Main card thumbnail flag (enforced single-primary per room in service transaction) |
| `display_order` | `INT` | NO | `0` | `CHECK (display_order >= 0)` |
| `uploaded_at` | `DATETIME` | NO | `CURRENT_TIMESTAMP` | Upload timestamp |

**Indexes:** `idx_room_images_room_order` (`room_id`, `display_order`).

---

### 2.4 `amenities`
Master catalog of selectable room facilities.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `amenity_name` | `VARCHAR(100)` | NO | – | `UNIQUE` (`uk_amenities_name`) |
| `description` | `VARCHAR(255)` | YES | `NULL` | Optional tooltip/explanation |
| `icon_name` | `VARCHAR(50)` | YES | `NULL` | Frontend icon key |
| `active` | `BOOLEAN` | NO | `TRUE` | Allows disabling without deleting historical links |

**Initial Seed Examples:** `Wi-Fi`, `Air Conditioning`, `Parking`, `Washing Machine`, `Attached Bathroom`, `Water Supply`, `CCTV`, `Security`, `Refrigerator`, `Furnished`.

---

### 2.5 `room_amenities`
Junction table resolving `rooms M:N amenities`.

| Column | Type | Null | Default | Constraints / Notes |
|---|---|---|---|---|
| `id` | `BIGINT` | NO | `AUTO_INCREMENT` | `PRIMARY KEY` |
| `room_id` | `BIGINT` | NO | – | `FK → rooms(id) ON DELETE CASCADE` |
| `amenity_id` | `BIGINT` | NO | – | `FK → amenities(id) ON DELETE RESTRICT` |

**Constraints & Indexes:**
- `UNIQUE (room_id, amenity_id)` (`uk_room_amenities_room_amenity`) — prevents duplicate amenity assignment.
- `idx_room_amenities_amenity_id` (`amenity_id`) — speeds up amenity-filtered room searches.

## 3. Refinements Applied During Finalization
1. **Added `area` on `properties`** (locality search near colleges) and **bounds `CHECK` constraints on `latitude`/`longitude`**.
2. **Added `title` and `UNIQUE (property_id, room_number)` on `rooms`** so display titles are supported and duplicate room numbers within the same property are blocked.
3. **Hardened `available_beds` integrity** with `CHECK (available_beds >= 0 AND available_beds <= capacity)` and documented transactional sync with active bookings.
4. **Included `RESERVED` in `availability_status`** to stay aligned with the frozen blueprint (booking approved, advance pending).
5. **Protected historical data:** Used `ON DELETE RESTRICT` on `properties.owner_id`, `rooms.property_id`, and `room_amenities.amenity_id` so bookings/payments/history are never wiped by accidental deletes.
6. **Added `UNIQUE (amenity_name)`** on `amenities` and composite search indexes (`city, area, status` and `availability_status, monthly_rent`).

## 4. Draft MySQL 8.0 DDL Reference *(Not Executed Yet – DB Task 16)*

```sql
CREATE TABLE properties (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    property_name VARCHAR(150) NOT NULL,
    property_type VARCHAR(30) NOT NULL,
    description TEXT NULL,
    address VARCHAR(255) NOT NULL,
    area VARCHAR(100) NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    latitude DECIMAL(10,7) NULL,
    longitude DECIMAL(10,7) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_properties_owner FOREIGN KEY (owner_id) REFERENCES owner_profiles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_property_type CHECK (property_type IN ('PG', 'HOSTEL', 'APARTMENT', 'FLAT', 'INDEPENDENT_HOUSE', 'SHARED_ROOM', 'OTHER')),
    CONSTRAINT chk_property_lat CHECK (latitude IS NULL OR (latitude >= -90 AND latitude <= 90)),
    CONSTRAINT chk_property_lng CHECK (longitude IS NULL OR (longitude >= -180 AND longitude <= 180)),
    CONSTRAINT chk_property_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    INDEX idx_properties_owner_id (owner_id),
    INDEX idx_properties_city_area_status (city, area, status),
    INDEX idx_properties_coords (latitude, longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    room_number VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    room_type VARCHAR(30) NOT NULL,
    bhk_type VARCHAR(20) NULL,
    monthly_rent DECIMAL(12,2) NOT NULL,
    security_deposit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    capacity INT NOT NULL DEFAULT 1,
    available_beds INT NOT NULL DEFAULT 1,
    furnished BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT NULL,
    availability_status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    listing_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_rooms_property_room_number UNIQUE (property_id, room_number),
    CONSTRAINT fk_rooms_property FOREIGN KEY (property_id) REFERENCES properties (id) ON DELETE RESTRICT,
    CONSTRAINT chk_room_type CHECK (room_type IN ('SINGLE', 'DOUBLE', 'SHARED', 'STUDIO', 'PRIVATE')),
    CONSTRAINT chk_room_rent CHECK (monthly_rent >= 0),
    CONSTRAINT chk_room_deposit CHECK (security_deposit >= 0),
    CONSTRAINT chk_room_capacity CHECK (capacity >= 1),
    CONSTRAINT chk_room_available_beds CHECK (available_beds >= 0 AND available_beds <= capacity),
    CONSTRAINT chk_room_availability_status CHECK (availability_status IN ('AVAILABLE', 'RESERVED', 'FULL', 'UNAVAILABLE')),
    CONSTRAINT chk_room_listing_status CHECK (listing_status IN ('DRAFT', 'PENDING_APPROVAL', 'PUBLISHED', 'REJECTED', 'UNPUBLISHED', 'SUSPENDED')),
    INDEX idx_rooms_property_id (property_id),
    INDEX idx_rooms_status_rent (availability_status, monthly_rent),
    INDEX idx_rooms_search (listing_status, availability_status, monthly_rent),
    INDEX idx_rooms_room_type (room_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE room_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 0,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_room_images_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    CONSTRAINT chk_room_image_order CHECK (display_order >= 0),
    INDEX idx_room_images_room_order (room_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE amenities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    amenity_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    icon_name VARCHAR(50) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_amenities_name UNIQUE (amenity_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE room_amenities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    amenity_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_room_amenities_room_amenity UNIQUE (room_id, amenity_id),
    CONSTRAINT fk_room_amenities_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    CONSTRAINT fk_room_amenities_amenity FOREIGN KEY (amenity_id) REFERENCES amenities (id) ON DELETE RESTRICT,
    INDEX idx_room_amenities_amenity_id (amenity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
