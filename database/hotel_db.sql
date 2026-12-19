-- Run once in MySQL Workbench before starting the application (MySQL 8+).
-- Safe to run again: creates missing objects without dropping existing data.
CREATE DATABASE IF NOT EXISTS hotel_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_db;

CREATE TABLE IF NOT EXISTS rooms (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(15) NOT NULL UNIQUE,
    room_type ENUM('Single', 'Double', 'Deluxe', 'Suite') NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_room_price CHECK (price > 0),
    CONSTRAINT chk_room_available CHECK (available IN (0, 1))
);

-- Optional sample rows: remove these statements if you want an empty hotel.
-- Existing room numbers are not overwritten.
INSERT INTO rooms (room_number, room_type, price, available) VALUES
    ('101', 'Single', 1500.00, TRUE),
    ('102', 'Double', 2400.00, FALSE),
    ('201', 'Deluxe', 4200.00, TRUE),
    ('202', 'Suite', 6500.00, TRUE)
ON DUPLICATE KEY UPDATE room_number = rooms.room_number;

SELECT * FROM rooms ORDER BY room_number;


CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  deleted_at TIMESTAMP NULL DEFAULT NULL,
  role ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER'
);

CREATE TABLE IF NOT EXISTS bookings (
  id INT AUTO_INCREMENT PRIMARY KEY,
  room_id INT NULL,
  customer_id INT NOT NULL,
  room_number VARCHAR(15) NOT NULL,
  room_type ENUM('Single','Double','Deluxe','Suite') NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  status ENUM('BOOKED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'BOOKED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  closed_at TIMESTAMP NULL DEFAULT NULL,
  active_room_id INT NULL,
  CONSTRAINT chk_booking_active CHECK ((status='BOOKED' AND active_room_id IS NOT NULL) OR (status<>'BOOKED' AND active_room_id IS NULL)),
  UNIQUE KEY one_active_booking_per_room (active_room_id),
  FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL,
  FOREIGN KEY (customer_id) REFERENCES users(id)
);

-- Local coursework administrator. No plaintext credential is stored in MySQL.
-- Rerunning the SQL will not reset an existing account or promote a customer.
INSERT INTO users (name,email,password_hash,role)
VALUES ('Hotel Administrator','admin@havenhotel.local','210000:MFOP9YDF3xrAZWOEj4T4LQ==:lJpyYfftHasLaBVPoXIJbTUhNbqNO0P4hc/x6jnoA0M=','ADMIN')
ON DUPLICATE KEY UPDATE email=users.email;

-- ============================================================
-- EXISTING V6 DATABASE UPGRADE (run this complete section only)
-- ============================================================
-- Back up hotel_db first. Run this section before deploying the updated V6 project.
-- Safe to run again. No existing room, booking or customer rows are deleted.
USE hotel_db;
ALTER TABLE users MODIFY COLUMN email VARCHAR(120) NULL;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='users' AND column_name='deleted_at')=0,
  'ALTER TABLE users ADD COLUMN deleted_at TIMESTAMP NULL DEFAULT NULL','SELECT ''deleted_at already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='bookings' AND column_name='closed_at')=0,
  'ALTER TABLE bookings ADD COLUMN closed_at TIMESTAMP NULL DEFAULT NULL','SELECT ''closed_at already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
-- Existing closed V6 bookings had no completion timestamp. Start their retention interval at migration,
-- not at the booking creation date; this avoids premature deletion.
UPDATE bookings SET closed_at=CURRENT_TIMESTAMP WHERE status IN ('COMPLETED','CANCELLED') AND closed_at IS NULL;

