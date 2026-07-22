-- MySQL Database Schema for Telemedicine Portal
-- Database Name: telemedicine_db

CREATE DATABASE IF NOT EXISTS telemedicine_db;
USE telemedicine_db;

-- 1. Table users
CREATE TABLE IF NOT EXISTS users (
  id VARCHAR(50) NOT NULL PRIMARY KEY,
  role VARCHAR(50) NOT NULL,
  name VARCHAR(255) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(255) DEFAULT '',
  aadhar VARCHAR(20) DEFAULT '',
  address TEXT DEFAULT NULL,
  password VARCHAR(255) NOT NULL,
  age INT DEFAULT NULL,
  gender VARCHAR(20) DEFAULT NULL,
  doctor_type VARCHAR(100) DEFAULT NULL,
  state VARCHAR(100) DEFAULT NULL,
  district VARCHAR(100) DEFAULT NULL,
  health_history TEXT DEFAULT NULL,
  profile_photo VARCHAR(255) DEFAULT NULL,
  document_url VARCHAR(255) DEFAULT NULL,
  status VARCHAR(50) DEFAULT 'Pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert Default Admin
INSERT INTO users (id, role, name, phone, email, password, status)
VALUES ('admin@telemedicine.com', 'ADMIN', 'System Admin', '9999999999', 'admin@telemedicine.com', '$2y$10$tZptc2o6bH7gqLSwg5J8nOyf8GZ9hKq7/oO2wH0Bv.D8rMvB2vCgS', 'Approved')
ON DUPLICATE KEY UPDATE id=id;

-- Insert Mock Patient
INSERT INTO users (id, role, name, phone, email, aadhar, password, status)
VALUES ('P1001', 'PATIENT', 'John Patient', '9876543210', 'john@patient.com', '123456789012', '$2y$10$vN0Zz.TqL1m.O/9N0uTfPee0cI4497eW1x3O5u0F4W8P6G1T4mGZ2', 'Approved')
ON DUPLICATE KEY UPDATE id=id;

-- 2. Table consultation_requests
CREATE TABLE IF NOT EXISTS consultation_requests (
  id VARCHAR(50) NOT NULL PRIMARY KEY,
  patient_id VARCHAR(50) NOT NULL,
  patient_name VARCHAR(255) NOT NULL,
  patient_age INT DEFAULT 0,
  specialty VARCHAR(100) NOT NULL,
  mode VARCHAR(20) NOT NULL,
  status VARCHAR(50) DEFAULT 'Pending',
  notes TEXT DEFAULT NULL,
  prescription TEXT DEFAULT NULL,
  doctor_id VARCHAR(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Table pharmacy_orders
CREATE TABLE IF NOT EXISTS pharmacy_orders (
  id VARCHAR(50) NOT NULL PRIMARY KEY,
  patient_name VARCHAR(255) NOT NULL,
  medicines TEXT NOT NULL,
  requester_id VARCHAR(50) NOT NULL,
  email VARCHAR(255) DEFAULT NULL,
  status VARCHAR(50) DEFAULT 'Pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
