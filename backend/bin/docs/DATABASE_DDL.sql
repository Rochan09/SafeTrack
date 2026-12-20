-- ============================================================================
-- SafeTrack Incident Reporting System - Complete Database DDL Script
-- Database: safetrack_db
-- Engine: InnoDB
-- Character Set: utf8mb4
-- ============================================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS safetrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE safetrack_db;

-- ============================================================================
-- Table: roles
-- ============================================================================
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    
    CONSTRAINT uk_role_name UNIQUE (name),
    INDEX idx_role_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: users
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT uk_user_email UNIQUE (email),
    INDEX idx_user_email (email),
    INDEX idx_user_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: incidents
-- ============================================================================
CREATE TABLE IF NOT EXISTS incidents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reference_id VARCHAR(20) UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(100),
    location VARCHAR(200) NOT NULL,
    incident_date_time DATETIME,
    immediate_action_taken TEXT,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    reported_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reported_by BIGINT NOT NULL,
    assigned_to BIGINT,
    investigation_due_date DATETIME,
    root_cause TEXT,
    investigation_notes TEXT,
    closure_rejection_reason TEXT,
    
    CONSTRAINT fk_incident_reported_by FOREIGN KEY (reported_by) REFERENCES users(id),
    CONSTRAINT fk_incident_assigned_to FOREIGN KEY (assigned_to) REFERENCES users(id),
    CONSTRAINT uk_incident_ref UNIQUE (reference_id),
    CONSTRAINT ck_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_status CHECK (status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE', 'CLOSED', 'REJECTED')),
    
    INDEX idx_incident_reference_id (reference_id),
    INDEX idx_incident_status (status),
    INDEX idx_incident_severity (severity),
    INDEX idx_incident_location (location),
    INDEX idx_incident_reported_by (reported_by),
    INDEX idx_incident_assigned_to (assigned_to),
    INDEX idx_incident_reported_date (reported_date),
    INDEX idx_incident_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: observations
-- ============================================================================
CREATE TABLE IF NOT EXISTS observations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reference_id VARCHAR(20) UNIQUE,
    description TEXT NOT NULL,
    hazard_category VARCHAR(100),
    suggested_improvement TEXT,
    location VARCHAR(200) NOT NULL,
    observation_date_time DATETIME,
    status VARCHAR(30) DEFAULT 'NEW',
    reported_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reported_by BIGINT NOT NULL,
    
    CONSTRAINT fk_obs_reported_by FOREIGN KEY (reported_by) REFERENCES users(id),
    CONSTRAINT uk_obs_ref UNIQUE (reference_id),
    
    INDEX idx_obs_reference_id (reference_id),
    INDEX idx_obs_reported_by (reported_by),
    INDEX idx_obs_location (location),
    INDEX idx_obs_reported_date (reported_date),
    INDEX idx_obs_hazard_category (hazard_category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: attachments
-- ============================================================================
CREATE TABLE IF NOT EXISTS attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    incident_id BIGINT NOT NULL,
    
    CONSTRAINT fk_attachment_incident FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE,
    
    INDEX idx_attachment_incident_id (incident_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: corrective_actions
-- ============================================================================
CREATE TABLE IF NOT EXISTS corrective_actions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    progress_notes TEXT,
    due_date DATETIME,
    completed_at DATETIME,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    incident_id BIGINT NOT NULL,
    assigned_user_id BIGINT,
    
    CONSTRAINT fk_ca_incident FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE,
    CONSTRAINT fk_ca_assigned_user FOREIGN KEY (assigned_user_id) REFERENCES users(id),
    CONSTRAINT ck_ca_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED')),
    
    INDEX idx_ca_incident_id (incident_id),
    INDEX idx_ca_assigned_user_id (assigned_user_id),
    INDEX idx_ca_status (status),
    INDEX idx_ca_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: audit_logs
-- ============================================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    actor_email VARCHAR(150) NOT NULL,
    actor_name VARCHAR(100) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_actor (actor_email),
    INDEX idx_audit_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Initial Sample Data
-- ============================================================================

-- Insert Roles
INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO roles (id, name) VALUES (2, 'ROLE_SAFETY_OFFICER');
INSERT IGNORE INTO roles (id, name) VALUES (3, 'ROLE_MANAGER');
INSERT IGNORE INTO roles (id, name) VALUES (4, 'ROLE_EMPLOYEE');

-- Insert Sample Users
-- Password: Admin@1234 (BCrypt hashed)
INSERT IGNORE INTO users (id, name, email, password, department, role_id, created_at) 
VALUES 
(1, 'System Admin', 'admin@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'IT', 1, NOW()),
(2, 'Safety Officer', 'officer@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'Safety', 2, NOW()),
(3, 'Manager User', 'manager@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'Management', 3, NOW()),
(4, 'John Employee', 'employee@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'Operations', 4, NOW());

-- Normalize legacy incident statuses to current enum values
UPDATE incidents SET status = 'NEW' WHERE status = 'OPEN';
UPDATE incidents SET status = 'TRIAGED' WHERE status = 'UNDER_REVIEW';
UPDATE incidents SET status = 'ACTIONS_IN_PROGRESS' WHERE status = 'IN_PROGRESS';
UPDATE incidents SET status = 'CLOSED' WHERE status = 'RESOLVED';

-- Alter incidents table to ensure status column is proper size
ALTER TABLE incidents MODIFY COLUMN status VARCHAR(30) NOT NULL DEFAULT 'NEW';

-- ============================================================================
-- Database Views (Optional - for reporting convenience)
-- ============================================================================

-- View: Open Incidents Summary
CREATE OR REPLACE VIEW vw_open_incidents AS
SELECT 
    i.id,
    i.reference_id,
    i.title,
    i.location,
    i.severity,
    i.status,
    i.reported_date,
    r.name AS reported_by_role,
    u_reporter.name AS reported_by_name,
    u_assigned.name AS assigned_to_name,
    (SELECT COUNT(*) FROM corrective_actions ca WHERE ca.incident_id = i.id AND ca.status != 'COMPLETED') AS pending_actions_count
FROM incidents i
JOIN users u_reporter ON i.reported_by = u_reporter.id
LEFT JOIN users u_assigned ON i.assigned_to = u_assigned.id
LEFT JOIN roles r ON u_reporter.role_id = r.id
WHERE i.status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE');

-- View: Incident Statistics
CREATE OR REPLACE VIEW vw_incident_statistics AS
SELECT 
    DATE(i.reported_date) AS report_date,
    i.location,
    i.severity,
    i.status,
    COUNT(*) AS incident_count,
    COUNT(CASE WHEN i.assigned_to IS NOT NULL THEN 1 END) AS assigned_count
FROM incidents i
GROUP BY DATE(i.reported_date), i.location, i.severity, i.status;

-- View: Overdue Corrective Actions
CREATE OR REPLACE VIEW vw_overdue_actions AS
SELECT 
    ca.id,
    ca.title,
    ca.due_date,
    ca.status,
    i.reference_id AS incident_reference,
    u.email AS assigned_to_email,
    u.name AS assigned_to_name,
    DATEDIFF(NOW(), ca.due_date) AS days_overdue
FROM corrective_actions ca
JOIN incidents i ON ca.incident_id = i.id
LEFT JOIN users u ON ca.assigned_user_id = u.id
WHERE ca.status != 'COMPLETED' AND ca.due_date < NOW();

-- ============================================================================
-- Grants (Optional - for user management)
-- ============================================================================

-- Create application user (replace password with secure one)
-- GRANT ALL PRIVILEGES ON safetrack_db.* TO 'safetrack_app'@'localhost' IDENTIFIED BY 'secure_password';
-- GRANT ALL PRIVILEGES ON safetrack_db.* TO 'safetrack_app'@'%' IDENTIFIED BY 'secure_password';
-- FLUSH PRIVILEGES;

-- ============================================================================
-- End of DDL Script
-- ============================================================================
