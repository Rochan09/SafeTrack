# SafeTrack Incident Reporting System - Database Schema

## Overview
The SafeTrack database consists of 7 core tables managing incident reporting, observations, user roles, corrective actions, and audit trails. The system supports role-based access and maintains complete audit history for compliance.

---

## Table Definitions

### 1. **roles**
Management of user roles for role-based access control.

```sql
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    CONSTRAINT uk_role_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `name` (VARCHAR 50) - Role name (ROLE_ADMIN, ROLE_SAFETY_OFFICER, ROLE_MANAGER, ROLE_EMPLOYEE)

**Indexes:**
- PRIMARY KEY: id
- UNIQUE: name

---

### 2. **users**
System users with authentication and role information.

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT uk_user_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `name` (VARCHAR 100) - User full name
- `email` (VARCHAR 150) - Email address (unique)
- `password` (VARCHAR 255) - BCrypt-hashed password
- `department` (VARCHAR 100) - User's department
- `role_id` (BIGINT) - Foreign Key to roles table
- `created_at` (TIMESTAMP) - Account creation timestamp

**Indexes:**
- PRIMARY KEY: id
- FOREIGN KEY: role_id → roles(id)
- UNIQUE: email

---

### 3. **incidents**
Core incident reporting with status lifecycle and investigation tracking.

```sql
CREATE TABLE incidents (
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
    CONSTRAINT ck_status CHECK (status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE', 'CLOSED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `reference_id` (VARCHAR 20) - Human-readable reference (INC-0001)
- `title` (VARCHAR 200) - Incident title
- `description` (TEXT) - Detailed description
- `category` (VARCHAR 100) - Incident category (Slip/Trip/Fall, Chemical Exposure, etc.)
- `location` (VARCHAR 200) - Site/location where incident occurred
- `incident_date_time` (DATETIME) - When the incident actually occurred
- `immediate_action_taken` (TEXT) - Actions taken immediately at the scene
- `severity` (VARCHAR 20) - Severity level (LOW, MEDIUM, HIGH, CRITICAL)
- `status` (VARCHAR 30) - Workflow status (NEW, TRIAGED, INVESTIGATING, ACTIONS_IN_PROGRESS, PENDING_CLOSURE, CLOSED, REJECTED)
- `reported_date` (TIMESTAMP) - When the incident was reported
- `reported_by` (BIGINT) - Foreign Key to users (reporter)
- `assigned_to` (BIGINT) - Foreign Key to users (investigator)
- `investigation_due_date` (DATETIME) - Investigation deadline
- `root_cause` (TEXT) - Root cause analysis
- `investigation_notes` (TEXT) - Investigation findings
- `closure_rejection_reason` (TEXT) - Manager rejection reason

**Indexes:**
- PRIMARY KEY: id
- FOREIGN KEY: reported_by → users(id)
- FOREIGN KEY: assigned_to → users(id)
- UNIQUE: reference_id

---

### 4. **observations**
Near-miss and safety observation tracking separate from incidents.

```sql
CREATE TABLE observations (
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
    CONSTRAINT uk_obs_ref UNIQUE (reference_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `reference_id` (VARCHAR 20) - Human-readable reference (OBS-0001)
- `description` (TEXT) - Observation details
- `hazard_category` (VARCHAR 100) - Type of hazard
- `suggested_improvement` (TEXT) - Proposed improvements
- `location` (VARCHAR 200) - Site/location
- `observation_date_time` (DATETIME) - When observed
- `status` (VARCHAR 30) - Status (NEW, etc.)
- `reported_date` (TIMESTAMP) - Submission timestamp
- `reported_by` (BIGINT) - Foreign Key to users

**Indexes:**
- PRIMARY KEY: id
- FOREIGN KEY: reported_by → users(id)
- UNIQUE: reference_id

---

### 5. **attachments**
File attachments linked to incidents.

```sql
CREATE TABLE attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    incident_id BIGINT NOT NULL,
    CONSTRAINT fk_attachment_incident FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `file_name` (VARCHAR 255) - Original filename
- `file_type` (VARCHAR 100) - MIME type
- `incident_id` (BIGINT) - Foreign Key to incidents

**Indexes:**
- PRIMARY KEY: id
- FOREIGN KEY: incident_id → incidents(id) ON DELETE CASCADE

---

### 6. **corrective_actions**
Corrective actions linked to incidents with ownership and tracking.

```sql
CREATE TABLE corrective_actions (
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
    CONSTRAINT ck_ca_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `title` (VARCHAR 200) - Action title
- `description` (TEXT) - Action description
- `status` (VARCHAR 30) - Status (OPEN, IN_PROGRESS, COMPLETED)
- `progress_notes` (TEXT) - Progress updates
- `due_date` (DATETIME) - Completion deadline
- `completed_at` (DATETIME) - Actual completion timestamp
- `created_at` (TIMESTAMP) - Creation timestamp
- `incident_id` (BIGINT) - Foreign Key to incidents
- `assigned_user_id` (BIGINT) - Foreign Key to users (owner)

**Indexes:**
- PRIMARY KEY: id
- FOREIGN KEY: incident_id → incidents(id)
- FOREIGN KEY: assigned_user_id → users(id)

---

### 7. **audit_logs**
Complete audit trail of all changes for compliance.

```sql
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    actor_email VARCHAR(150) NOT NULL,
    actor_name VARCHAR(100) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_actor (actor_email),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Fields:**
- `id` (BIGINT) - Primary Key, Auto-increment
- `entity_type` (VARCHAR 50) - Type of entity (INCIDENT, OBSERVATION, CORRECTIVE_ACTION)
- `entity_id` (BIGINT) - ID of the entity
- `action` (VARCHAR 50) - Action performed (CREATED, UPDATED, STATUS_CHANGED, ASSIGNED, APPROVED, REJECTED)
- `actor_email` (VARCHAR 150) - Email of user who made the change
- `actor_name` (VARCHAR 100) - Name of user who made the change
- `details` (TEXT) - Human-readable summary of the change
- `created_at` (TIMESTAMP) - Timestamp of the action

**Indexes:**
- PRIMARY KEY: id
- INDEX: entity (entity_type, entity_id)
- INDEX: actor (actor_email)
- INDEX: created (created_at)

---

## Entity Relationships

### One-to-Many Relationships:
1. **roles → users** (1:N)
   - One role can have multiple users

2. **users → incidents** (1:N)
   - User as reporter: One user can report multiple incidents
   - User as investigator: One user can be assigned multiple incidents

3. **users → observations** (1:N)
   - One user can report multiple observations

4. **users → corrective_actions** (1:N)
   - One user can be assigned multiple corrective actions

5. **incidents → attachments** (1:N)
   - One incident can have multiple attachments (Cascade delete enabled)

6. **incidents → corrective_actions** (1:N)
   - One incident can have multiple corrective actions (Cascade delete enabled)

### Key Constraints:
- **Referential Integrity:** Foreign key constraints enforce data integrity
- **Cascade Delete:** Attachments and corrective actions are deleted when incident is deleted
- **Check Constraints:** Severity, status, and action status validate allowed values

---

## Data Types & Lengths

| Field Type | Usage | MySQL Type |
|-----------|-------|-----------|
| Identifiers | Primary/Foreign Keys | BIGINT |
| Names/Titles | User/Action/Incident names | VARCHAR(100-200) |
| Emails | User email addresses | VARCHAR(150) |
| Descriptions | Long text content | TEXT |
| Statuses | Workflow states | VARCHAR(30) |
| Timestamps | Creation/modification dates | TIMESTAMP |
| DateTime | Incident/observation dates | DATETIME |

---

## Query Performance Considerations

### Recommended Indexes:
```sql
-- Existing indexes:
CREATE INDEX idx_incidents_status ON incidents(status);
CREATE INDEX idx_incidents_severity ON incidents(severity);
CREATE INDEX idx_incidents_location ON incidents(location);
CREATE INDEX idx_incidents_reported_by ON incidents(reported_by);
CREATE INDEX idx_incidents_assigned_to ON incidents(assigned_to);
CREATE INDEX idx_incidents_reported_date ON incidents(reported_date);

CREATE INDEX idx_observations_reported_by ON observations(reported_by);
CREATE INDEX idx_observations_location ON observations(location);

CREATE INDEX idx_corrective_actions_incident ON corrective_actions(incident_id);
CREATE INDEX idx_corrective_actions_assigned ON corrective_actions(assigned_user_id);
CREATE INDEX idx_corrective_actions_status ON corrective_actions(status);

CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_actor ON audit_logs(actor_email);
CREATE INDEX idx_audit_logs_created ON audit_logs(created_at);
```

---

## Enumerations

### Severity Levels
- `LOW` - Minor incidents with minimal impact
- `MEDIUM` - Moderate incidents requiring investigation
- `HIGH` - Serious incidents with significant impact
- `CRITICAL` - Critical incidents requiring immediate action

### Incident Status Workflow
```
NEW → TRIAGED → INVESTIGATING → ACTIONS_IN_PROGRESS → PENDING_CLOSURE → CLOSED
                        ↓
                    REJECTED
```

- `NEW` - Initial report submitted
- `TRIAGED` - Safety officer has reviewed and prioritized
- `INVESTIGATING` - Formal investigation underway
- `ACTIONS_IN_PROGRESS` - Corrective actions are being executed
- `PENDING_CLOSURE` - All actions complete, awaiting manager approval
- `CLOSED` - Manager has approved closure
- `REJECTED` - Manager rejected closure with reason

### Corrective Action Status
- `OPEN` - Action created, not yet started
- `IN_PROGRESS` - Action is being worked on
- `COMPLETED` - Action has been finished

### Audit Log Actions
- `CREATED` - Entity was created
- `UPDATED` - Entity was modified
- `STATUS_CHANGED` - Status was changed
- `ASSIGNED` - Incident assigned to investigator
- `APPROVED` - Closure approved
- `REJECTED` - Closure rejected

---

## Sample Data Initialization

```sql
-- Roles
INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO roles (id, name) VALUES (2, 'ROLE_SAFETY_OFFICER');
INSERT IGNORE INTO roles (id, name) VALUES (3, 'ROLE_MANAGER');
INSERT IGNORE INTO roles (id, name) VALUES (4, 'ROLE_EMPLOYEE');

-- Sample Users
INSERT IGNORE INTO users (id, name, email, password, department, role_id) VALUES
(1, 'System Admin', 'admin@safetrack.com', '$2a$10$...', 'IT', 1),
(2, 'Safety Officer', 'officer@safetrack.com', '$2a$10$...', 'Safety', 2),
(3, 'Manager User', 'manager@safetrack.com', '$2a$10$...', 'Management', 3),
(4, 'John Employee', 'employee@safetrack.com', '$2a$10$...', 'Operations', 4);
```

---

## Database Configuration

- **Server:** MySQL 5.7+
- **Character Set:** utf8mb4 (supports emojis and international characters)
- **Collation:** utf8mb4_unicode_ci
- **Storage Engine:** InnoDB (supports transactions and foreign keys)
- **Timezone:** UTC
