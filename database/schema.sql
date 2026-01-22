-- BooknPlay Database Schema
-- Database: booknplay_db

CREATE DATABASE IF NOT EXISTS booknplay_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE booknplay_db;

-- Users table
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  name VARCHAR(255),
  role ENUM('USER','OWNER','ADMIN') NOT NULL DEFAULT 'USER',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_email (email),
  INDEX idx_role (role)
);

-- Turfs table
CREATE TABLE turfs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  owner_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  address VARCHAR(500),
  latitude DECIMAL(10,7) NOT NULL,
  longitude DECIMAL(10,7) NOT NULL,
  is_indoor BOOLEAN NOT NULL DEFAULT FALSE,
  sport_types VARCHAR(255),
  status ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (owner_id) REFERENCES users(id),
  INDEX idx_owner (owner_id),
  INDEX idx_status (status),
  INDEX idx_location (latitude, longitude)
);

-- Turf slots table
CREATE TABLE turf_slots (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  turf_id BIGINT NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  is_available BOOLEAN DEFAULT TRUE,
  FOREIGN KEY (turf_id) REFERENCES turfs(id) ON DELETE CASCADE,
  INDEX idx_turf_time (turf_id, start_time, end_time),
  INDEX idx_available (is_available)
);

-- Bookings table
CREATE TABLE bookings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  turf_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status ENUM('CREATED','CONFIRMED','CANCELLED','FAILED') DEFAULT 'CREATED',
  total_price DECIMAL(10,2),
  payment_id VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  version BIGINT DEFAULT 0,
  UNIQUE KEY ux_turf_slot (turf_id, start_time, end_time),
  FOREIGN KEY (turf_id) REFERENCES turfs(id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_user (user_id),
  INDEX idx_status (status),
  INDEX idx_time (start_time, end_time)
);

-- Payments table
CREATE TABLE payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  currency VARCHAR(3) DEFAULT 'USD',
  payment_method VARCHAR(50) NOT NULL,
  gateway VARCHAR(50) NOT NULL,
  gateway_transaction_id VARCHAR(255),
  status ENUM('PENDING','SUCCESS','FAILED','REFUNDED') DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (booking_id) REFERENCES bookings(id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_booking (booking_id),
  INDEX idx_user (user_id),
  INDEX idx_status (status)
);

