# SafeTrack Incident Reporting System - Database Architecture Summary

## Quick Overview

**SafeTrack** is a role-based incident and observation tracking system with 7 core tables, supporting a complete workflow from incident creation through investigation, corrective action management, and final closure approval.

---

## Tables at a Glance

| Table | Purpose | Records | Key Fields |
|-------|---------|---------|-----------|
| **roles** | User role definitions | 4 static | id, name |
| **users** | System users & authentication | Dynamic | id, email, role_id, password |
| **incidents** | Safety incidents | Dynamic | id, reference_id, status, severity |
| **observations** | Near-miss/hazard observations | Dynamic | id, reference_id, hazard_category |
| **attachments** | File attachments to incidents | Dynamic | id, file_name, incident_id |
| **corrective_actions** | Assigned action items | Dynamic | id, title, status, assigned_user_id |
| **audit_logs** | Complete change history | Heavy volume | id, entity_type, action, created_at |

---

## Database Architecture Diagram

### Relationship Overview

```
                    ┌─────────────┐
                    │    roles    │
                    └──────┬──────┘
                           │
                           │ 1:N
                           ▼
                    ┌─────────────┐
                    │    users    │
                    └──────┬──────┘
                    ┌──────┼──────┐
                    │      │      │
                    │1:N   │1:N   │1:N
                    ▼      ▼      ▼
            ┌─────────────┐   ┌──────────────┐
            │ incidents   │   │ observations │
            └──────┬──────┘   └──────────────┘
                   │
          ┌────────┴────────┐
          │                 │
         1:N               1:N
          ▼                 ▼
    ┌──────────────┐  ┌──────────────────┐
    │ attachments  │  │ corrective_actions
    └──────────────┘  └──────────────────┘


          All entities tracked by:
                    │
                    ▼
            ┌──────────────────┐
            │   audit_logs     │
            └──────────────────┘
```

---

## Core Data Flow

### Incident Lifecycle

```
EMPLOYEE                    SAFETY OFFICER               MANAGER
   │                             │                          │
   │──– Report Incident ────────►│                          │
   │    (NEW status)              │                          │
   │                              │◄── Triage ──────┐       │
   │                              │    (TRIAGED)    │       │
   │                              │                 │       │
   │                              │◄─ Assign Me ────┤       │
   │                              │   (INVESTIGATING)       │
   │                              │                 │       │
   │                      INVESTIGATOR              │       │
   │                          │                      │       │
   │                          │──Findings───────────┤       │
   │                          │  (root cause)       │       │
   │                          │                     │       │
   │                          │◄─ Create Actions ───┤       │
   │                          │  (ACTIONS_IN...)    │       │
   │                          │                     │       │
   │                          │──Update Progress──┐ │       │
   │                          │  (IN_PROGRESS)    │ │       │
   │                          │                   │ │       │
   │                          │──Mark Complete──┐ │ │       │
   │                          │  (COMPLETED)    │ │ │       │
   │                          └────────┬────────┘ │ │       │
   │                                   │          │ │       │
   │                     (PENDING_CLOSURE)       │ │       │
   │                                   └─ Ready for Approval ─────────►│
   │                                              │                    │
   │                                              │         Manager reviews
   │                                              │         (APPROVED/REJECTED)
   │                                              │                    │
   │                                         ◄───────────────────(CLOSED)
```

---

## Entity Relationship Details

### ROLES → USERS (1:N)
```sql
One role has many users
Example: ROLE_EMPLOYEE role has employee@safetrack.com, john.doe@, etc.
```

### USERS → INCIDENTS (1:N - Dual Role)
```sql
User can be:
  1. Reporter (reported_by field)
  2. Investigator (assigned_to field)

One user can report multiple incidents
One user can be assigned multiple investigations
```

### USERS → OBSERVATIONS (1:N)
```sql
User reports observations
One user can submit many observations
```

### USERS → CORRECTIVE_ACTIONS (1:N)
```sql
User is assigned corrective_actions
One user can own multiple action items
```

### INCIDENTS → ATTACHMENTS (1:N with Cascade)
```sql
One incident has many attachments
Cascade delete: Remove attachments when incident is deleted
```

### INCIDENTS → CORRECTIVE_ACTIONS (1:N with Cascade)
```sql
One incident has many corrective actions
Cascade delete: Remove actions when incident is deleted
Important system rule:
  - Incident cannot be CLOSED unless all actions are COMPLETED
```

### ALL ENTITIES → AUDIT_LOGS (N:1)
```sql
Every change is logged:
  - Incident created/updated/status changed
  - Observation created
  - Corrective action updated
  - Assignment made
  - Closure approved/rejected

Audit trail includes:
  - Who made the change (actor_email, actor_name)
  - When (created_at timestamp)
  - What changed (action, details)
  - Which entity (entity_type, entity_id)
```

---

## Status Workflows

### Incident Status Lifecycle
```
NEW
  ↓ [Safety Officer triages]
TRIAGED
  ↓ [Assign investigator]
INVESTIGATING
  ↓ [Document findings]
ACTIONS_IN_PROGRESS
  ↓ [Complete corrective actions]
PENDING_CLOSURE
  ↓ [Manager approves]
CLOSED

Alternative:
INVESTIGATING / TRIAGED
  ↓ [Safety Officer rejects]
REJECTED
```

### Corrective Action Status
```
OPEN (newly created)
  ↓ [Action owner starts work]
IN_PROGRESS
  ↓ [All items completed]
COMPLETED
```

---

## Key Constraints & Validations

### Primary Key Constraints
- All tables use `BIGINT` auto-increment primary keys
- Ensures scalability for large datasets

### Unique Constraints
- **users.email** - No duplicate email addresses
- **incidents.reference_id** - Human-readable references like INC-0001
- **observations.reference_id** - Human-readable references like OBS-0001
- **roles.name** - No duplicate role names

### Foreign Key Constraints
- **users.role_id** → roles.id
- **incidents.reported_by** → users.id
- **incidents.assigned_to** → users.id (nullable)
- **observations.reported_by** → users.id
- **attachments.incident_id** → incidents.id (cascade delete)
- **corrective_actions.incident_id** → incidents.id (cascade delete)
- **corrective_actions.assigned_user_id** → users.id (nullable)

### Check Constraints
```sql
-- Severity levels
incidents.severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')

-- Incident status
incidents.status IN ('NEW', 'TRIAGED', 'INVESTIGATING', 
                     'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE', 
                     'CLOSED', 'REJECTED')

-- Action status
corrective_actions.status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED')
```

---

## Performance Optimizations

### Indexes by Purpose

**Search & Filtering:**
- incidents(status) - Common filter
- incidents(severity) - Analytics queries
- incidents(location) - Location-based reports
- incidents(category) - Category reports
- observations(hazard_category) - Observation filtering

**Relationship Lookups:**
- incidents(reported_by) - Find incidents by reporter
- incidents(assigned_to) - Find assigned incidents
- observations(reported_by) - Find observations by user
- corrective_actions(incident_id) - Get actions for incident
- corrective_actions(assigned_user_id) - Get assigned actions
- attachments(incident_id) - Get file attachments

**Audit & Compliance:**
- audit_logs(entity_type, entity_id) - Query changes for entity
- audit_logs(actor_email) - Query user actions
- audit_logs(created_at) - Query by date range

**Time-Based Queries:**
- incidents(reported_date) - Date-range reports
- corrective_actions(due_date) - Find overdue actions
- observations(reported_date) - Observation history

---

## Sample Queries

### Find All Open Incidents with Pending Actions
```sql
SELECT 
    i.reference_id,
    i.title,
    COUNT(ca.id) AS pending_actions
FROM incidents i
LEFT JOIN corrective_actions ca ON i.id = ca.incident_id 
    AND ca.status != 'COMPLETED'
WHERE i.status IN ('INVESTIGATING', 'ACTIONS_IN_PROGRESS')
GROUP BY i.id, i.reference_id, i.title
HAVING COUNT(ca.id) > 0;
```

### Find Overdue Corrective Actions
```sql
SELECT 
    ca.id,
    ca.title,
    ca.due_date,
    u.name AS assigned_to,
    i.reference_id AS incident_ref,
    DATEDIFF(NOW(), ca.due_date) AS days_overdue
FROM corrective_actions ca
JOIN incidents i ON ca.incident_id = i.id
LEFT JOIN users u ON ca.assigned_user_id = u.id
WHERE ca.status != 'COMPLETED' AND ca.due_date < NOW()
ORDER BY ca.due_date ASC;
```

### Get Audit Trail for Incident
```sql
SELECT 
    al.created_at,
    al.action,
    al.actor_name,
    al.actor_email,
    al.details
FROM audit_logs al
WHERE al.entity_type = 'INCIDENT' AND al.entity_id = ?
ORDER BY al.created_at DESC;
```

### Incident Statistics by Location
```sql
SELECT 
    location,
    severity,
    status,
    COUNT(*) AS count,
    AVG(DATEDIFF(CURDATE(), reported_date)) AS avg_age_days
FROM incidents
GROUP BY location, severity, status
ORDER BY location, count DESC;
```

---

## Data Volumes & Sizing

### Expected Data Growth
```
Small Deployment (1 site, 100 employees):
- Incidents: ~50-100/month = 600-1,200/year
- Observations: ~100-200/month
- Audit logs: ~500-1,000/month

Medium Deployment (5 sites, 500 employees):
- Incidents: ~300-500/month = 3,600-6,000/year
- Observations: ~500-1,000/month
- Audit logs: ~2,000-5,000/month

Large Deployment (20 sites, 2,000+ employees):
- Incidents: ~1,000-2,000/month = 12,000-24,000/year
- Observations: ~2,000-5,000/month
- Audit logs: ~10,000-20,000+/month
```

### Storage Estimates
```
Incident record: ~1-2 KB
Observation record: ~500 bytes
Corrective action: ~500 bytes
Audit log entry: ~300 bytes

1 year of data (medium deployment):
- Incidents: 50 MB
- Observations: 40 MB
- Audit logs: 40 MB
- Total: ~130 MB per year
```

---

## Backup & Recovery Recommendations

1. **Daily incremental backups** - Capture changes daily
2. **Weekly full backups** - Complete database backup
3. **Retention policy** - Keep at least 1 month of backups
4. **Test restores** - Verify backup integrity monthly
5. **Audit log archival** - Archive audit logs older than 2 years to separate storage

---

## Security Considerations

1. **Row-Level Security** - Implemented at application layer based on user role
2. **Encryption** - Passwords stored as BCrypt hash, SSL/TLS for transit
3. **SQL Injection Prevention** - Parameterized queries via JPA/Hibernate
4. **Access Control** - Role-based authorization on all endpoints
5. **Audit Trail** - Complete change history for compliance

---

## Files Generated

1. **DATABASE_SCHEMA.md** - Comprehensive schema documentation
2. **DATABASE_DDL.sql** - Complete SQL DDL script for database creation
3. **ER Diagram** - Visual entity-relationship diagram (Mermaid format)

All files are located in the project root directory: `d:\projects\ssafe_track_incident\`
