-- ============================================================================
-- SafeTrack Incident Reporting System - Complete Database DDL Script
-- Database: safetrack_db
-- MySQL 8+ / InnoDB / utf8mb4
-- ============================================================================

DROP DATABASE IF EXISTS safetrack_db;
CREATE DATABASE safetrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE safetrack_db;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- Table: roles
-- ============================================================================
CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: users
-- ============================================================================
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_role_id (role_id),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: incidents
-- ============================================================================
CREATE TABLE incidents (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reference_id VARCHAR(20),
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
    assigned_to BIGINT DEFAULT NULL,
    investigation_due_date DATETIME DEFAULT NULL,
    root_cause TEXT,
    investigation_notes TEXT,
    closure_rejection_reason TEXT,
    PRIMARY KEY (id),
    UNIQUE KEY uk_incidents_reference_id (reference_id),
    KEY idx_incidents_status (status),
    KEY idx_incidents_severity (severity),
    KEY idx_incidents_location (location),
    KEY idx_incidents_reported_by (reported_by),
    KEY idx_incidents_assigned_to (assigned_to),
    KEY idx_incidents_reported_date (reported_date),
    KEY idx_incidents_category (category),
    CONSTRAINT fk_incidents_reported_by FOREIGN KEY (reported_by) REFERENCES users (id),
    CONSTRAINT fk_incidents_assigned_to FOREIGN KEY (assigned_to) REFERENCES users (id),
    CONSTRAINT ck_incidents_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT ck_incidents_status CHECK (status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE', 'CLOSED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: observations
-- ============================================================================
CREATE TABLE observations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reference_id VARCHAR(20),
    description TEXT NOT NULL,
    hazard_category VARCHAR(100),
    suggested_improvement TEXT,
    location VARCHAR(200) NOT NULL,
    observation_date_time DATETIME,
    status VARCHAR(30) DEFAULT 'NEW',
    reported_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reported_by BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_observations_reference_id (reference_id),
    KEY idx_observations_reported_by (reported_by),
    KEY idx_observations_location (location),
    KEY idx_observations_reported_date (reported_date),
    KEY idx_observations_hazard_category (hazard_category),
    CONSTRAINT fk_observations_reported_by FOREIGN KEY (reported_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: corrective_actions
-- ============================================================================
CREATE TABLE corrective_actions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    progress_notes TEXT,
    due_date DATETIME,
    completed_at DATETIME,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    incident_id BIGINT NOT NULL,
    assigned_user_id BIGINT DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_corrective_actions_incident_id (incident_id),
    KEY idx_corrective_actions_assigned_user_id (assigned_user_id),
    KEY idx_corrective_actions_status (status),
    KEY idx_corrective_actions_due_date (due_date),
    CONSTRAINT fk_corrective_actions_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
    CONSTRAINT fk_corrective_actions_assigned_user FOREIGN KEY (assigned_user_id) REFERENCES users (id),
    CONSTRAINT ck_corrective_actions_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: attachments
-- ============================================================================
CREATE TABLE attachments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    file_size BIGINT,
    storage_path VARCHAR(500) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    incident_id BIGINT DEFAULT NULL,
    corrective_action_id BIGINT DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_attachments_incident_id (incident_id),
    KEY idx_attachments_corrective_action_id (corrective_action_id),
    CONSTRAINT fk_attachments_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
    CONSTRAINT fk_attachments_corrective_action FOREIGN KEY (corrective_action_id) REFERENCES corrective_actions (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: audit_logs
-- ============================================================================
CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    actor_email VARCHAR(150) NOT NULL,
    actor_name VARCHAR(100) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_audit_logs_entity (entity_type, entity_id),
    KEY idx_audit_logs_actor (actor_email),
    KEY idx_audit_logs_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: notifications
-- ============================================================================
CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    action_url VARCHAR(255),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME DEFAULT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_notifications_user_id (user_id),
    KEY idx_notifications_is_read (is_read),
    KEY idx_notifications_created_at (created_at),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- Seed Data
-- ============================================================================

INSERT INTO roles (id, name) VALUES
(1, 'ROLE_ADMIN'),
(2, 'ROLE_SAFETY_OFFICER'),
(3, 'ROLE_MANAGER'),
(4, 'ROLE_EMPLOYEE')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO users (id, name, email, password, department, role_id, created_at) VALUES
(1, 'System Admin', 'admin@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'IT', 1, NOW()),
(2, 'Safety Officer', 'officer@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'Safety', 2, NOW()),
(3, 'Manager User', 'manager@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'Management', 3, NOW()),
(4, 'John Employee', 'employee@safetrack.com', '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu', 'Operations', 4, NOW())
ON DUPLICATE KEY UPDATE
name = VALUES(name),
email = VALUES(email),
password = VALUES(password),
department = VALUES(department),
role_id = VALUES(role_id);

-- Seed notifications so the new table is available immediately after setup.
INSERT INTO notifications (id, title, message, type, action_url, is_read, created_at, read_at, user_id) VALUES
(1, 'Welcome to SafeTrack', 'Your account is ready. Start by reporting incidents or observations.', 'SYSTEM', '/dashboard', FALSE, NOW(), NULL, 4),
(2, 'New incident reported', 'An incident has been submitted and is waiting for review.', 'INCIDENT_CREATED', '/incidents', FALSE, NOW(), NULL, 2)
ON DUPLICATE KEY UPDATE
title = VALUES(title),
message = VALUES(message),
type = VALUES(type),
action_url = VALUES(action_url),
is_read = VALUES(is_read),
read_at = VALUES(read_at),
user_id = VALUES(user_id);

-- ============================================================================
-- Optional helper views
-- ============================================================================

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
    (SELECT COUNT(*)
       FROM corrective_actions ca
      WHERE ca.incident_id = i.id
        AND ca.status != 'COMPLETED') AS pending_actions_count
FROM incidents i
JOIN users u_reporter ON i.reported_by = u_reporter.id
LEFT JOIN users u_assigned ON i.assigned_to = u_assigned.id
LEFT JOIN roles r ON u_reporter.role_id = r.id
WHERE i.status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE');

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
-- End of DDL Script
-- ============================================================================
