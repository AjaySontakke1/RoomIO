-- RoomIO – Database Creation Script
-- Run this ONCE in MySQL Workbench or MySQL CLI before starting Spring Boot.
-- Tables are automatically created/updated by Hibernate (ddl-auto=update) from Java @Entity classes.

CREATE DATABASE IF NOT EXISTS roomio_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE roomio_db;
