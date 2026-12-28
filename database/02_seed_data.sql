-- RoomIO – Initial Seed Data Script
-- Run AFTER Spring Boot / Hibernate has created the tables (roles, amenities, system_settings, notification_templates).
-- Uses INSERT IGNORE so the script is safe to re-run without duplicate errors.

USE roomio_db;

-- 1. Roles (standardized Spring Security names)
INSERT IGNORE INTO roles (role_name, description) VALUES
    ('ROLE_STUDENT', 'Student account for room discovery, booking, and stay management'),
    ('ROLE_OWNER',   'Property owner account for listings, tenants, rent, and maintenance'),
    ('ROLE_ADMIN',   'Central administrator account for verification, moderation, and oversight');

-- 2. Default Amenities
INSERT IGNORE INTO amenities (amenity_name, description, icon_name, active) VALUES
    ('Wi-Fi',              'High-speed wireless internet connection', 'wifi',            TRUE),
    ('Air Conditioning',   'Air-conditioned room',                    'snow',            TRUE),
    ('Parking',            'Two-wheeler / four-wheeler parking',      'car-front',       TRUE),
    ('Washing Machine',    'Shared or private washing machine',       'water',           TRUE),
    ('Attached Bathroom',  'Private bathroom attached to the room',   'droplet',         TRUE),
    ('Water Supply',       '24x7 drinking and utility water supply',  'cup-straw',       TRUE),
    ('CCTV',               'CCTV surveillance on premises',           'camera-video',    TRUE),
    ('Security',           'Gated entry / watchman security',         'shield-check',    TRUE),
    ('Refrigerator',       'Shared or private refrigerator',          'box',             TRUE),
    ('Furnished',          'Bed, table, chair, and wardrobe',         'lamp',            TRUE);

-- 3. Default Non-Secret System Settings (NEVER store API keys or passwords here)
INSERT IGNORE INTO system_settings (setting_key, setting_value, description) VALUES
    ('PLATFORM_NAME',              'RoomIO', 'Application display name'),
    ('DEFAULT_CURRENCY',           'INR',    'Default billing currency'),
    ('DEFAULT_NOTICE_PERIOD_DAYS', '30',     'Default notice period copied into new rental agreements only'),
    ('RENT_REMINDER_DAYS',         '2',      'Days before due date to send automatic rent reminders'),
    ('LISTING_APPROVAL_REQUIRED',  'true',   'Hybrid rule: unverified owners require Admin approval');

-- 4. Core Notification Templates
INSERT IGNORE INTO notification_templates (template_code, notification_type, channel, subject, message_template, is_active) VALUES
    ('BOOKING_APPROVED',
     'BOOKING',
     'EMAIL',
     'Your RoomIO booking is approved',
     'Hello {{studentName}},\n\nYour booking for {{roomName}} has been approved.\n\nPlease complete your advance payment to confirm your booking.\n\nThank you,\nRoomIO Team',
     TRUE),
    ('RENT_DUE_REMINDER',
     'RENT',
     'EMAIL',
     'Reminder: Your RoomIO rent is due in 2 days',
     'Hello {{studentName}},\n\nYour monthly rent of INR {{amount}} for {{billingMonth}} is due on {{dueDate}}.\n\nPlease pay on time via RoomIO.\n\nThank you,\nRoomIO Team',
     TRUE);
