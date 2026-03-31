-- Student Complaint Tracking System - Database Schema
-- Run this script in MySQL to set up the database

CREATE DATABASE IF NOT EXISTS student_complaint_db;
USE student_complaint_db;

-- Users table (Admin + Students)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    role ENUM('ADMIN', 'STUDENT') NOT NULL DEFAULT 'STUDENT',
    department VARCHAR(100),
    student_id VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Complaints table
CREATE TABLE IF NOT EXISTS complaints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_no VARCHAR(20) UNIQUE NOT NULL,
    student_id INT NOT NULL,
    category_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') DEFAULT 'MEDIUM',
    status ENUM('PENDING', 'IN_PROGRESS', 'RESOLVED', 'REJECTED', 'CLOSED') DEFAULT 'PENDING',
    assigned_to INT,
    attachment_path VARCHAR(500),
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (assigned_to) REFERENCES users(id)
);

-- Complaint responses / comments table
CREATE TABLE IF NOT EXISTS complaint_responses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    responder_id INT NOT NULL,
    message TEXT NOT NULL,
    is_internal BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE,
    FOREIGN KEY (responder_id) REFERENCES users(id)
);

-- Audit log table
CREATE TABLE IF NOT EXISTS audit_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT,
    user_id INT,
    action VARCHAR(100) NOT NULL,
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Insert default categories
INSERT INTO categories (name, description) VALUES
('Academic', 'Issues related to academic matters, grading, curriculum'),
('Administrative', 'Administrative and registration issues'),
('Faculty', 'Complaints regarding faculty or teaching staff'),
('Facilities', 'Campus facilities, labs, library, infrastructure'),
('Financial', 'Fee, scholarship, financial aid issues'),
('Harassment', 'Harassment, bullying, or misconduct'),
('Technical', 'IT systems, portal, internet access issues'),
('Other', 'Other miscellaneous complaints');

-- Insert default admin user (password: admin123)
INSERT INTO users (username, password, full_name, email, role, department) VALUES
('admin', 'admin123', 'System Administrator', 'admin@university.edu', 'ADMIN', 'Administration');

-- Insert sample student (password: student123)
INSERT INTO users (username, password, full_name, email, role, department, student_id) VALUES
('john.doe', 'student123', 'John Doe', 'john.doe@student.edu', 'STUDENT', 'Computer Science', 'STU-2024-001'),
('jane.smith', 'student123', 'Jane Smith', 'jane.smith@student.edu', 'STUDENT', 'Engineering', 'STU-2024-002');

-- Insert sample complaints
INSERT INTO complaints (complaint_no, student_id, category_id, title, description, priority, status) VALUES
('CMP-2024-0001', 2, 1, 'Grade dispute in Mathematics', 'I believe my final exam grade was incorrectly calculated. I scored well in all assignments but my final grade does not reflect this.', 'HIGH', 'PENDING'),
('CMP-2024-0002', 3, 4, 'Library AC not working', 'The air conditioning in the main library has been broken for 2 weeks causing discomfort during study sessions.', 'MEDIUM', 'IN_PROGRESS'),
('CMP-2024-0003', 2, 5, 'Scholarship payment delayed', 'My merit scholarship for this semester has not been credited to my account despite submitting all required documents.', 'URGENT', 'PENDING');

SELECT 'Database setup completed successfully!' AS Message;
