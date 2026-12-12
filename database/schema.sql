-- MediBook schema (MySQL 8).
-- NOTE: the application creates these tables automatically on startup
-- (see DatabaseInitializer.java). This file is for documentation / manual setup.

CREATE DATABASE IF NOT EXISTS hospital_db;
USE hospital_db;

CREATE TABLE IF NOT EXISTS patients (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  phone         VARCHAR(15)  NOT NULL,
  age           INT          NOT NULL,
  gender        VARCHAR(10)  NOT NULL,
  created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS doctors (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  name             VARCHAR(100) NOT NULL,
  email            VARCHAR(120) NOT NULL UNIQUE,
  password_hash    VARCHAR(100) NOT NULL,
  specialization   VARCHAR(60)  NOT NULL,
  experience_years INT NOT NULL DEFAULT 0,
  consultation_fee DECIMAL(8,2) NOT NULL,
  available        BOOLEAN NOT NULL DEFAULT TRUE
);

-- slot_key is NULL for cancelled appointments, so a cancelled slot can be booked again,
-- while two ACTIVE appointments for the same doctor/date/time are rejected by the UNIQUE key.
CREATE TABLE IF NOT EXISTS appointments (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  patient_id       INT NOT NULL,
  doctor_id        INT NOT NULL,
  appointment_date DATE NOT NULL,
  time_slot        VARCHAR(5) NOT NULL,
  reason           VARCHAR(255),
  status           ENUM('BOOKED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'BOOKED',
  created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  slot_key VARCHAR(40) GENERATED ALWAYS AS
     (IF(status = 'CANCELLED', NULL, CONCAT(doctor_id, '|', appointment_date, '|', time_slot))) STORED,
  UNIQUE KEY uq_active_slot (slot_key),
  FOREIGN KEY (patient_id) REFERENCES patients(id),
  FOREIGN KEY (doctor_id)  REFERENCES doctors(id)
);
