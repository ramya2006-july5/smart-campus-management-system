-- Smart Campus Management System - MySQL Schema & Seed Script
-- Run this script in MySQL Workbench or mysql CLI before starting the Java app.

CREATE DATABASE IF NOT EXISTS smart_campus
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_campus;

-- 1. Users Table (Authentication & Role-Based Access)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'STUDENT') NOT NULL DEFAULT 'STUDENT',
    linked_student_id VARCHAR(20) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Students Table (Student Management Module)
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    year INT NOT NULL CHECK (year BETWEEN 1 AND 6),
    email VARCHAR(120) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Link users.linked_student_id -> students.student_id when applicable
ALTER TABLE users
    ADD CONSTRAINT fk_users_student
    FOREIGN KEY (linked_student_id) REFERENCES students(student_id)
    ON DELETE SET NULL
    ON UPDATE CASCADE;

-- 3. Lost & Found Table
CREATE TABLE IF NOT EXISTS lost_found (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    report_type ENUM('LOST', 'FOUND') NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(120) NOT NULL,
    reported_date DATE NOT NULL,
    contact_info VARCHAR(120) NOT NULL,
    status ENUM('PENDING', 'CLAIMED') NOT NULL DEFAULT 'PENDING',
    reported_by_user_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lost_found_user
        FOREIGN KEY (reported_by_user_id) REFERENCES users(user_id)
        ON DELETE SET NULL
);

-- 4. Skill Sharing Table
CREATE TABLE IF NOT EXISTS skills (
    skill_id INT AUTO_INCREMENT PRIMARY KEY,
    skill_name VARCHAR(100) NOT NULL,
    category ENUM('TECHNICAL', 'NON_TECHNICAL') NOT NULL DEFAULT 'TECHNICAL',
    description TEXT NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    contact_details VARCHAR(120) NOT NULL,
    posted_by_user_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_skills_user
        FOREIGN KEY (posted_by_user_id) REFERENCES users(user_id)
        ON DELETE SET NULL
);

-- 5. Emergency Alerts Table
CREATE TABLE IF NOT EXISTS emergency_alerts (
    alert_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    alert_date DATE NOT NULL,
    priority ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    created_by_user_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alerts_user
        FOREIGN KEY (created_by_user_id) REFERENCES users(user_id)
        ON DELETE SET NULL
);

-- ============================================================================
-- Initial Sample Data for Testing (Salted SHA-256 Hashes)
-- Admin login:   admin / admin123
-- Student login: student1 / student123
-- ============================================================================

INSERT INTO students (student_id, name, department, year, email, phone_number) VALUES
('CS2024001', 'Aarav Sharma', 'Computer Science', 3, 'aarav.sharma@campus.edu', '+1-555-0101'),
('EC2024014', 'Maya Lin', 'Electronics & Comm.', 2, 'maya.lin@campus.edu', '+1-555-0102'),
('ME2023008', 'Lucas Bennett', 'Mechanical Engineering', 4, 'lucas.bennett@campus.edu', '+1-555-0103'),
('BT2025019', 'Sofia Alvarez', 'Biotechnology', 1, 'sofia.alvarez@campus.edu', '+1-555-0104')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO users (username, password_hash, full_name, role, linked_student_id) VALUES
('admin', 'a1b2c3d4e5f60718293a4b5c6d7e8f90:281e66a51f43debfd0ee80c0ebb6491a60a8fd701130f5ff0aad726ba2219964', 'Ramya A', 'ADMIN', NULL),
('student1', '11223344556677889900aabbccddeeff:dfc862006ea1e110f385689be3d1e513241fcf8e08e74d3489453dced6ecd317', 'Aarav Sharma', 'STUDENT', 'CS2024001')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

INSERT INTO lost_found (report_type, item_name, description, location, reported_date, contact_info, status, reported_by_user_id) VALUES
('LOST', 'TI-84 Plus Graphing Calculator', 'Black protective cover with CS2024001 sticker inside battery door.', 'Science Library Floor 2', '2026-11-28', 'aarav.sharma@campus.edu', 'PENDING', 2),
('FOUND', 'Silver Hydro Flask 32oz', 'Found near Engineering Hall B lecture theatre 204 after morning seminar.', 'Engineering Hall B, Rm 204', '2026-11-29', 'campus.desk@campus.edu', 'PENDING', 1),
('LOST', 'Blue Campus ID Lanyard & Keys', 'Includes brass dorm key and library access card.', 'Main Cafeteria Courtyard', '2026-11-25', 'maya.lin@campus.edu', 'CLAIMED', 2);

INSERT INTO skills (skill_name, category, description, student_name, contact_details, posted_by_user_id) VALUES
('Java Swing & MySQL JDBC', 'TECHNICAL', '1-on-1 coaching on building desktop GUIs, DAO layers, and prepared statements.', 'Aarav Sharma', 'aarav.sharma@campus.edu', 2),
('CAD & SolidWorks Modeling', 'TECHNICAL', '3D assembly constraints, stress simulation basics, and drafting standards.', 'Lucas Bennett', 'lucas.bennett@campus.edu', 2),
('Technical Presentation & Public Speaking', 'NON_TECHNICAL', 'Slide structuring, vocal pacing, and capstone defense rehearsal sessions.', 'Maya Lin', 'maya.lin@campus.edu', 2),
('Academic LaTeX Typesetting', 'TECHNICAL', 'Formatting research papers, BibTeX citations, and equation layouts.', 'Sofia Alvarez', 'sofia.alvarez@campus.edu', 2);

INSERT INTO emergency_alerts (title, description, alert_date, priority, created_by_user_id) VALUES
('North Gate Roadway Closure — Utility Repair', 'Emergency water main repair at North Gate. Use East Gate shuttle stop until 18:00 today.', '2026-12-02', 'HIGH', 1),
('Scheduled Campus Wi-Fi Maintenance', 'Academic Block C wireless access points will undergo firmware updates between 01:00 and 03:00.', '2026-12-03', 'MEDIUM', 1),
('Winter Library Extended Study Hours', 'Central Library remains open 24/7 through final exam week with ID card access.', '2026-12-01', 'LOW', 1);
