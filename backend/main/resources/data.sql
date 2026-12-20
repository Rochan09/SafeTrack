-- SafeTrack Initial Seed Data
-- This file runs on startup to seed roles and sample users
-- Password for all seed users: Admin@1234  (BCrypt-encoded below)

-- Roles
INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO roles (id, name) VALUES (2, 'ROLE_SAFETY_OFFICER');
INSERT IGNORE INTO roles (id, name) VALUES (3, 'ROLE_MANAGER');
INSERT IGNORE INTO roles (id, name) VALUES (4, 'ROLE_EMPLOYEE');

-- Default Admin User  (password: Admin@1234)
INSERT IGNORE INTO users (id, name, email, password, department, created_at, role_id)
VALUES (
    1,
    'System Admin',
    'admin@safetrack.com',
    '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu',
    'IT',
    NOW(),
    1
);

-- Default Safety Officer (password: Admin@1234)
INSERT IGNORE INTO users (id, name, email, password, department, created_at, role_id)
VALUES (
    2,
    'Safety Officer',
    'officer@safetrack.com',
    '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu',
    'Safety',
    NOW(),
    2
);

-- Default Manager (password: Admin@1234)
INSERT IGNORE INTO users (id, name, email, password, department, created_at, role_id)
VALUES (
    3,
    'Manager User',
    'manager@safetrack.com',
    '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu',
    'Management',
    NOW(),
    3
);

-- Default Employee (password: Admin@1234)
INSERT IGNORE INTO users (id, name, email, password, department, created_at, role_id)
VALUES (
    4,
    'John Employee',
    'employee@safetrack.com',
    '$2a$10$TPeu4.Z451AnE.D1hpw8ZuMJcfIMMXHN94EUCxMpp/GrRU3bgWpwu',
    'Operations',
    NOW(),
    4
);

-- Normalize legacy incident statuses to current enum values
ALTER TABLE incidents MODIFY COLUMN status VARCHAR(30) NOT NULL;
UPDATE incidents SET status = 'NEW' WHERE status = 'OPEN';
UPDATE incidents SET status = 'TRIAGED' WHERE status = 'UNDER_REVIEW';
UPDATE incidents SET status = 'ACTIONS_IN_PROGRESS' WHERE status = 'IN_PROGRESS';
UPDATE incidents SET status = 'CLOSED' WHERE status = 'RESOLVED';

