-- Create database and use it
CREATE DATABASE IF NOT EXISTS school CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE school;

-- Students table
CREATE TABLE IF NOT EXISTS student (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  mobile VARCHAR(50),
  studentclass VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Teachers table
CREATE TABLE IF NOT EXISTS teacher (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  mobile VARCHAR(50),
  subjects TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Principals (admin) table
CREATE TABLE IF NOT EXISTS principal (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  mobile VARCHAR(50),
  role VARCHAR(50) NOT NULL DEFAULT 'admin',
  password VARCHAR(512) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY ux_principal_email (email)
);

-- Sample data (students)
INSERT INTO student (name, email, mobile, studentclass) VALUES
  ('Alice Johnson','alice@example.com','555-0101','Class 1'),
  ('Bob Smith','bob@example.com','555-0102','Class 2');

-- Sample data (teachers)
INSERT INTO teacher (name, email, mobile, subjects) VALUES
  ('Mrs. Adams','adams@example.com','555-0201','Math,Physics'),
  ('Mr. Brown','brown@example.com','555-0202','English,History');

-- Create admin principal (stored as SHA-256 hash) - recommended
INSERT INTO principal (name, email, mobile, role, password)
VALUES ('Admin','admin@example.com','555-0000','admin', SHA2('admin123',256));
