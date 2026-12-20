# SafeTrack - Complete Data Dictionary

## Table of Contents
1. [roles](#roles)
2. [users](#users)
3. [incidents](#incidents)
4. [observations](#observations)
5. [attachments](#attachments)
6. [corrective_actions](#corrective_actions)
7. [audit_logs](#audit_logs)

---

## roles

**Purpose:** Define system roles for role-based access control

**Table Definition:**
```sql
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique role identifier |
| name | VARCHAR(50) | NO | - | UNIQUE | Role name (e.g., ROLE_ADMIN) |

**Valid Values for `name`:**
- `ROLE_ADMIN` - Full system access, user management
- `ROLE_SAFETY_OFFICER` - Can triage, assign, approve closures, view analytics
- `ROLE_MANAGER` - Can approve incident closures, view reports
- `ROLE_EMPLOYEE` - Can report incidents/observations, view own reports

**Sample Data:**
```sql
INSERT INTO roles VALUES 
(1, 'ROLE_ADMIN'),
(2, 'ROLE_SAFETY_OFFICER'),
(3, 'ROLE_MANAGER'),
(4, 'ROLE_EMPLOYEE');
```

**Related Tables:**
- users (has many)

---

## users

**Purpose:** Store system user accounts and authentication credentials

**Table Definition:**
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(id)
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique user identifier |
| name | VARCHAR(100) | NO | - | - | User's full name |
| email | VARCHAR(150) | NO | - | UNIQUE | Email address, primary login identifier |
| password | VARCHAR(255) | NO | - | - | BCrypt-hashed password |
| department | VARCHAR(100) | YES | NULL | - | User's department/team |
| role_id | BIGINT | NO | - | FOREIGN KEY | Link to roles table |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | - | Account creation timestamp |

**Field Validation Rules:**
- `email`: Must be valid email format, unique across system
- `password`: BCrypt-encoded, minimum 8 characters before hashing
- `name`: Cannot be empty, max 100 characters
- `role_id`: Must reference valid role in roles table

**Roles & Responsibilities:**
- **ROLE_ADMIN**: Can manage users, view all incidents, access system settings
- **ROLE_SAFETY_OFFICER**: Triages incidents, assigns investigators, creates actions
- **ROLE_MANAGER**: Approves/rejects incident closures
- **ROLE_EMPLOYEE**: Reports incidents, submits observations

**Sample Data:**
```sql
INSERT INTO users VALUES 
(1, 'System Admin', 'admin@safetrack.com', '$2a$10$...', 'IT', 1, NOW()),
(2, 'Safety Officer', 'officer@safetrack.com', '$2a$10$...', 'Safety', 2, NOW()),
(3, 'Manager User', 'manager@safetrack.com', '$2a$10$...', 'Management', 3, NOW()),
(4, 'John Employee', 'employee@safetrack.com', '$2a$10$...', 'Operations', 4, NOW());
```

**Related Tables:**
- Reporting: Many incidents (reported_by)
- Investigation: Many incidents (assigned_to)
- Actions: Many corrective_actions (assigned_user_id)
- Observations: Many observations (reported_by)
- Audit: Many audit_logs (actor_email)

---

## incidents

**Purpose:** Core incident tracking with complete lifecycle from report to closure

**Table Definition:**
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
    FOREIGN KEY (reported_by) REFERENCES users(id),
    FOREIGN KEY (assigned_to) REFERENCES users(id),
    CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CHECK (status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 
                      'PENDING_CLOSURE', 'CLOSED', 'REJECTED'))
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique incident identifier |
| reference_id | VARCHAR(20) | YES | - | UNIQUE | Human-readable ID (INC-0001) |
| title | VARCHAR(200) | NO | - | - | Incident title/summary |
| description | TEXT | NO | - | - | Detailed incident description |
| category | VARCHAR(100) | YES | NULL | - | Incident category/type |
| location | VARCHAR(200) | NO | - | INDEX | Site/location where incident occurred |
| incident_date_time | DATETIME | YES | NULL | - | When the incident actually occurred |
| immediate_action_taken | TEXT | YES | NULL | - | Actions taken immediately at scene |
| severity | VARCHAR(20) | NO | - | CHECK, INDEX | Severity level |
| status | VARCHAR(30) | NO | 'NEW' | CHECK, INDEX | Workflow status |
| reported_date | TIMESTAMP | NO | CURRENT_TIMESTAMP | INDEX | When incident was reported |
| reported_by | BIGINT | NO | - | FOREIGN KEY, INDEX | User who reported (FK to users) |
| assigned_to | BIGINT | YES | NULL | FOREIGN KEY, INDEX | Investigator assigned (FK to users) |
| investigation_due_date | DATETIME | YES | NULL | - | Investigation target completion date |
| root_cause | TEXT | YES | NULL | - | Root cause analysis findings |
| investigation_notes | TEXT | YES | NULL | - | Investigation details and findings |
| closure_rejection_reason | TEXT | YES | NULL | - | Reason if manager rejected closure |

**Severity Levels:**
| Value | Meaning | Response Time |
|-------|---------|----------------|
| LOW | Minor incident, minimal impact | 7 days |
| MEDIUM | Moderate incident, needs investigation | 3 days |
| HIGH | Serious incident, significant impact | 1 day |
| CRITICAL | Critical incident, immediate action required | 4 hours |

**Status Workflow:**
| Status | Description | Who Transitions | Next Status |
|--------|-------------|-----------------|------------|
| NEW | Incident just reported | Employee | TRIAGED (by Safety Officer) |
| TRIAGED | Severity assessed, prioritized | Safety Officer | INVESTIGATING |
| INVESTIGATING | Formal investigation underway | Investigator | ACTIONS_IN_PROGRESS |
| ACTIONS_IN_PROGRESS | Corrective actions being executed | Action owners | PENDING_CLOSURE |
| PENDING_CLOSURE | Investigation complete, awaiting approval | Safety Officer | CLOSED (Manager) or REJECTED |
| CLOSED | Incident formally closed | Manager | - |
| REJECTED | Closure rejected by manager | Manager | ACTIONS_IN_PROGRESS (for rework) |

**Business Rules:**
- Reference ID automatically generated on creation (INC-NNNN)
- Incident cannot progress to CLOSED unless all corrective_actions are COMPLETED
- Only ROLE_SAFETY_OFFICER, ROLE_MANAGER, ROLE_ADMIN can change status
- Employees can only view/edit their own incidents (except admins/safety officers)

**Typical Data Example:**
```sql
INSERT INTO incidents VALUES (
    1,
    'INC-0001',
    'Slip hazard in warehouse area',
    'Employee slipped on wet floor near packaging station...',
    'Slip/Trip/Fall',
    'Warehouse Building A',
    '2026-04-20 14:30:00',
    'Area isolated, warning signs placed',
    'HIGH',
    'INVESTIGATING',
    '2026-04-20 15:00:00',
    4,  -- reported_by (employee@safetrack.com)
    2,  -- assigned_to (officer@safetrack.com)
    '2026-04-23',  -- due by
    'Floor was wet from cleaning, no warning signs',
    'Investigating cleaning procedures...',
    NULL
);
```

**Related Tables:**
- users (reported_by, assigned_to)
- attachments (has many)
- corrective_actions (has many)
- audit_logs (tracked by)

---

## observations

**Purpose:** Track near-misses and safety hazards proactively

**Table Definition:**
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
    FOREIGN KEY (reported_by) REFERENCES users(id)
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique observation identifier |
| reference_id | VARCHAR(20) | YES | - | UNIQUE | Human-readable ID (OBS-0001) |
| description | TEXT | NO | - | - | Description of hazard/observation |
| hazard_category | VARCHAR(100) | YES | NULL | INDEX | Type of hazard observed |
| suggested_improvement | TEXT | YES | NULL | - | Proposed corrective measures |
| location | VARCHAR(200) | NO | - | INDEX | Site/location where observed |
| observation_date_time | DATETIME | YES | NULL | - | When the hazard was observed |
| status | VARCHAR(30) | YES | 'NEW' | INDEX | Status (NEW, REVIEWED, CLOSED, etc.) |
| reported_date | TIMESTAMP | NO | CURRENT_TIMESTAMP | INDEX | When submission was made |
| reported_by | BIGINT | NO | - | FOREIGN KEY, INDEX | User who reported (FK to users) |

**Hazard Categories (Examples):**
- Slip/Trip/Fall
- Chemical Exposure
- Electrical Hazard
- Equipment/Machinery
- Ergonomic Issue
- Fire Risk
- Environmental (Heat, Cold, Noise)
- Sanitation
- Other

**Sample Data:**
```sql
INSERT INTO observations VALUES (
    1,
    'OBS-0001',
    'Loose guardrail on stairwell',
    'Equipment/Machinery',
    'Secure guardrail bolts',
    'Office Building Stairwell',
    '2026-04-20 10:15:00',
    'NEW',
    '2026-04-20 10:30:00',
    4  -- reported_by
);
```

**Related Tables:**
- users (reported_by)
- audit_logs (tracked by)

---

## attachments

**Purpose:** Store metadata for files attached to incidents

**Table Definition:**
```sql
CREATE TABLE attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    incident_id BIGINT NOT NULL,
    FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique attachment identifier |
| file_name | VARCHAR(255) | NO | - | - | Original filename |
| file_type | VARCHAR(100) | YES | NULL | - | MIME type (image/png, application/pdf) |
| incident_id | BIGINT | NO | - | FOREIGN KEY, CASCADE DELETE | Link to parent incident |

**Supported File Types:**
- Images: image/png, image/jpeg, image/gif, image/webp
- Documents: application/pdf
- Spreadsheets: application/vnd.ms-excel, application/vnd.openxmlformats

**File Handling Rules:**
- Maximum file size: 10 MB
- Files stored in application file system (not in database)
- File path stored separately in application configuration
- When incident is deleted, all attachments are removed (cascade delete)

**Sample Data:**
```sql
INSERT INTO attachments VALUES (
    1,
    'incident_photo_20260420.jpg',
    'image/jpeg',
    1  -- incident_id
);
```

**Related Tables:**
- incidents (belongs to)

---

## corrective_actions

**Purpose:** Track corrective action items linked to incidents

**Table Definition:**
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
    FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_user_id) REFERENCES users(id),
    CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED'))
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique action identifier |
| title | VARCHAR(200) | NO | - | - | Action title/summary |
| description | TEXT | NO | - | - | Detailed action description |
| status | VARCHAR(30) | NO | 'OPEN' | CHECK, INDEX | Action status |
| progress_notes | TEXT | YES | NULL | - | Progress updates and notes |
| due_date | DATETIME | YES | NULL | INDEX | Target completion date |
| completed_at | DATETIME | YES | NULL | - | Actual completion timestamp |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | INDEX | Creation timestamp |
| incident_id | BIGINT | NO | - | FOREIGN KEY, CASCADE DELETE | Parent incident (FK) |
| assigned_user_id | BIGINT | YES | NULL | FOREIGN KEY, INDEX | Assigned owner (FK to users) |

**Status Transitions:**
| From | To | Who | Conditions |
|------|-----|-----|-----------|
| OPEN | IN_PROGRESS | Action owner | Action owner starts work |
| IN_PROGRESS | COMPLETED | Action owner | All items done, evidence provided |
| COMPLETED | - | - | Terminal state |

**Business Rules:**
- Incident cannot be CLOSED if any action is not COMPLETED
- Overdue actions (due_date < today) require priority attention
- Can be assigned or unassigned (assigned_user_id can be NULL)
- Progress updates should be recorded in progress_notes

**Sample Data:**
```sql
INSERT INTO corrective_actions VALUES (
    1,
    'Install floor warning signs',
    'Place wet floor warning signs in warehouse...',
    'IN_PROGRESS',
    'Signs ordered, expected to arrive tomorrow',
    '2026-04-22',
    NULL,
    NOW(),
    1,  -- incident_id
    2   -- assigned_user_id (manager)
);
```

**Related Tables:**
- incidents (belongs to)
- users (assigned_user_id)
- audit_logs (tracked by)

---

## audit_logs

**Purpose:** Comprehensive audit trail for compliance and accountability

**Table Definition:**
```sql
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    actor_email VARCHAR(150) NOT NULL,
    actor_name VARCHAR(100) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
)
```

| Column | Type | Nullable | Default | Constraints | Description |
|--------|------|----------|---------|-------------|-------------|
| id | BIGINT | NO | Auto-increment | PRIMARY KEY | Unique log entry identifier |
| entity_type | VARCHAR(50) | NO | - | INDEX | Type of entity changed |
| entity_id | BIGINT | NO | - | INDEX | ID of the changed entity |
| action | VARCHAR(50) | NO | - | - | Type of action performed |
| actor_email | VARCHAR(150) | NO | - | INDEX | Email of user making change |
| actor_name | VARCHAR(100) | NO | - | - | Name of user making change |
| details | TEXT | YES | NULL | - | Human-readable summary of change |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | INDEX | Timestamp of action |

**Entity Types:**
| Value | Description |
|-------|-------------|
| INCIDENT | Changes to incidents |
| OBSERVATION | Changes to observations |
| CORRECTIVE_ACTION | Changes to corrective actions |
| USER | User account changes (admin) |

**Valid Actions by Entity Type:**

**INCIDENT:**
- CREATED - Incident reported
- UPDATED - Incident details modified
- STATUS_CHANGED - Status transitioned
- ASSIGNED - Assigned to investigator
- APPROVED - Closure approved by manager
- REJECTED - Closure rejected by manager
- DELETED - Incident deleted

**CORRECTIVE_ACTION:**
- CREATED - Action created
- UPDATED - Action details modified
- STATUS_CHANGED - Status changed
- COMPLETED - Action marked complete

**Sample Data:**
```sql
INSERT INTO audit_logs VALUES (
    1,
    'INCIDENT',
    1,
    'CREATED',
    'employee@safetrack.com',
    'John Employee',
    'Incident created: Slip hazard in warehouse area',
    NOW()
);

INSERT INTO audit_logs VALUES (
    2,
    'INCIDENT',
    1,
    'STATUS_CHANGED',
    'officer@safetrack.com',
    'Safety Officer',
    'Status changed from NEW to TRIAGED (severity: HIGH)',
    NOW()
);
```

**Compliance Features:**
- **Immutable**: Audit logs cannot be modified or deleted
- **Complete**: Every change is logged
- **Traceable**: Shows who, what, when, and why
- **Queryable**: Full-text search on details column
- **Archivable**: Can archive old entries to separate storage

**Related Tables:**
- incidents (entity_id reference)
- observations (entity_id reference)
- corrective_actions (entity_id reference)
- audit_logs (tracks changes to all entities)

---

## Summary Statistics

| Table | Primary Keys | Foreign Keys | Indexes | Max Rows/Year |
|-------|--------------|--------------|---------|----------------|
| roles | 1 | 0 | 1 | ~10 |
| users | 1 | 1 | 2 | ~500 |
| incidents | 1 | 2 | 6 | ~2,000 |
| observations | 1 | 1 | 3 | ~3,000 |
| attachments | 1 | 1 | 1 | ~500 |
| corrective_actions | 1 | 2 | 3 | ~2,500 |
| audit_logs | 1 | 0 | 3 | ~20,000 |

**Total Estimated Fields:** 89 columns across 7 tables

---

## Export/Reporting Fields

**CSV Export Includes:**
- incidents.id
- incidents.reference_id
- incidents.title
- incidents.description
- incidents.location
- incidents.severity
- incidents.status
- incidents.reported_date
- users.name (reported_by)
- users.name (assigned_to)
- incidents.investigation_due_date

---

End of Data Dictionary
