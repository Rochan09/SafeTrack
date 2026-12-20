# SafeTrack - Complete Application Implementation Guide

## 🚀 QUICK START

### Prerequisites Installed
- ✅ Java 17
- ✅ MySQL
- ✅ Node.js + Angular

---

## 📋 PART 1: BACKEND SETUP & RUN

### Step 1: Start Backend

```bash
# Navigate to backend
cd d:\projects\ssafe_track_incident\backend

# Build and run
java -jar target/safetrack-incident-1.0.0.jar
```

**Expected Output:**
```
Started SafeTrackApplication in 14.427 seconds
Tomcat started on port 8081 (http) with context path '/api'
```

✅ **Backend Running:** http://localhost:8081/api/swagger-ui.html

---

## 👥 PART 2: TEST CREDENTIALS

### Login Accounts (Password: Admin@123 or Officer@123 or Employee@123)

| Email | Password | Role |
|-------|----------|------|
| admin@safetrack.com | Admin@123 | ROLE_ADMIN |
| officer@safetrack.com | Officer@123 | ROLE_SAFETY_OFFICER |
| employee@safetrack.com | Employee@123 | ROLE_EMPLOYEE |

### Create New Manager (via API or Registration)
```
Email: manager@safetrack.com
Role: ROLE_MANAGER
```

---

## 🎯 PART 3: COMPLETE FEATURE BREAKDOWN

### ✅ FULLY IMPLEMENTED

#### 1. **Authentication**
- **Endpoint:** `POST /api/auth/login`
- **Request:**
```json
{
  "email": "admin@safetrack.com",
  "password": "Admin@123"
}
```
- **Response:** JWT token + user object stored in localStorage

#### 2. **Report Incident**
- **Endpoint:** `POST /api/incidents`
- **Request:**
```json
{
  "title": "Fire Exit Blocked",
  "description": "Emergency exit on 2nd floor blocked by boxes",
  "location": "Building A, 2nd Floor",
  "severity": "HIGH"
}
```

#### 3. **Get All Incidents (with Filters)**
- **Endpoint:** `GET /api/incidents/search`
- **Query Params:**
  - `searchTerm=fire` - Search title/description/location
  - `status=NEW` - Filter by status
  - `severity=HIGH` - Filter by severity
  - `page=0` - Page number
  - `pageSize=10` - Records per page

#### 4. **Assign Investigator to Incident**
- **NEW Feature** ✨
- **Endpoint:** `POST /api/incidents/{id}/assign`
- **Request:**
```json
{
  "assignedToUserId": 5,
  "investigationDueDate": "2026-04-25T18:00:00"
}
```

#### 5. **Change Incident Status**
- **Endpoint:** `PATCH /api/incidents/{id}/status`
- **Request:**
```json
{
  "status": "TRIAGED"
}
```
- **Valid Statuses:** NEW | TRIAGED | INVESTIGATING | ACTIONS_IN_PROGRESS | PENDING_CLOSURE | CLOSED | REJECTED

#### 6. **Corrective Actions**
- **NEW Feature** ✨
- **Create:** `POST /api/corrective-actions`
```json
{
  "title": "Remove boxes from fire exit",
  "description": "Coordinate with warehouse to relocate storage boxes",
  "incidentId": 1,
  "dueDate": "2026-04-25T18:00:00",
  "assignedUserId": 5
}
```

- **Get by Incident:** `GET /api/corrective-actions/incident/{incidentId}`
- **Get My Tasks:** `GET /api/corrective-actions/my-actions`
- **Update:** `PUT /api/corrective-actions/{id}`
- **Complete:** `POST /api/corrective-actions/{id}/complete`

#### 7. **Export to CSV**
- **NEW Feature** ✨
- **Endpoint:** `GET /api/export/incidents-csv`
- **Response:** CSV file download
- **Auth:** Admin & Safety Officer only

#### 8. **Dashboard Summary**
- **Endpoint:** `GET /api/reports/summary`
- **Returns:** Incident counts by status, total observations, user count

#### 9. **Observations**
- **Submit:** `POST /api/observations`
- **List:** `GET /api/observations`
- **Get Mine:** `GET /api/observations/my`

#### 10. **Audit Trail**
- **Logs all:** Incident created, status changed, assigned, approved, rejected
- **User can view:** Check API responses for audit fields

---

## 🛠️ PART 4: API ENDPOINTS REFERENCE

### Authentication Endpoints
```
POST   /api/auth/register               - Register new user
POST   /api/auth/login                  - Login and get JWT token
```

### Incident Endpoints
```
POST   /api/incidents                   - Create incident
GET    /api/incidents                   - List all incidents
GET    /api/incidents/search            - Search with filters & pagination ⭐ NEW
GET    /api/incidents/{id}              - Get incident by ID
GET    /api/incidents/my                - Get my incidents
PUT    /api/incidents/{id}              - Update incident
PATCH  /api/incidents/{id}/status       - Change status
POST   /api/incidents/{id}/assign       - Assign investigator ⭐ NEW
DELETE /api/incidents/{id}              - Delete incident
```

### Corrective Actions Endpoints
```
POST   /api/corrective-actions          - Create action ⭐ NEW
GET    /api/corrective-actions/{id}     - Get by ID ⭐ NEW
GET    /api/corrective-actions/incident/{id}  - Get by incident ⭐ NEW
GET    /api/corrective-actions/my-actions     - Get my tasks ⭐ NEW
PUT    /api/corrective-actions/{id}     - Update action ⭐ NEW
POST   /api/corrective-actions/{id}/complete - Mark complete ⭐ NEW
DELETE /api/corrective-actions/{id}     - Delete action ⭐ NEW
```

### Export Endpoints
```
GET    /api/export/incidents-csv        - Download CSV ⭐ NEW
```

### Observation Endpoints
```
POST   /api/observations                - Submit observation
GET    /api/observations                - List observations
GET    /api/observations/{id}           - Get observation
GET    /api/observations/my             - My observations
DELETE /api/observations/{id}           - Delete observation
```

### Report Endpoints
```
GET    /api/reports/summary             - Summary statistics
GET    /api/reports/severity-stats      - Severity breakdown
```

---

## 📝 PART 5: EXAMPLE WORKFLOWS

### Workflow 1: Complete Incident Lifecycle

**Step 1: Employee Reports Incident**
```bash
curl -X POST http://localhost:8081/api/incidents \
  -H "Authorization: Bearer <employee_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Chemical Spill",
    "description": "Small chemical spill in lab area",
    "location": "Lab 201",
    "severity": "MEDIUM"
  }'
```

**Step 2: Safety Officer Triages (Changes Status)**
```bash
curl -X PATCH http://localhost:8081/api/incidents/1/status \
  -H "Authorization: Bearer <officer_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "TRIAGED"
  }'
```

**Step 3: Manager Assigns Investigator**
```bash
curl -X POST http://localhost:8081/api/incidents/1/assign \
  -H "Authorization: Bearer <manager_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "assignedToUserId": 5,
    "investigationDueDate": "2026-04-25T18:00:00"
  }'
```

**Step 4: Investigator Creates Corrective Actions**
```bash
curl -X POST http://localhost:8081/api/corrective-actions \
  -H "Authorization: Bearer <investigator_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean and dispose spill",
    "description": "Follow hazmat protocol for chemical cleanup",
    "incidentId": 1,
    "dueDate": "2026-04-22T18:00:00",
    "assignedUserId": 6
  }'
```

**Step 5: Worker Completes Action**
```bash
curl -X POST http://localhost:8081/api/corrective-actions/1/complete \
  -H "Authorization: Bearer <worker_token>"
```

**Step 6: Manager Exports Report**
```bash
curl -X GET http://localhost:8081/api/export/incidents-csv \
  -H "Authorization: Bearer <manager_token>" \
  -o incidents.csv
```

---

## 🧪 PART 6: TESTING WITH CURL

### Get Summary
```bash
curl http://localhost:8081/api/reports/summary \
  -H "Authorization: Bearer <token>"
```

### Search Incidents
```bash
curl "http://localhost:8081/api/incidents/search?searchTerm=chemical&status=TRIAGED&page=0&pageSize=10" \
  -H "Authorization: Bearer <token>"
```

### List Corrective Actions for Incident
```bash
curl http://localhost:8081/api/corrective-actions/incident/1 \
  -H "Authorization: Bearer <token>"
```

---

## 🎨 PART 7: FRONTEND (ANGULAR) SETUP

### Navigate to Frontend
```bash
cd d:\projects\ssafe_track_incident\frontend
```

### Start Frontend Development Server
```bash
npm install  # If needed
ng serve     # or npm start
```

**Expected Output:**
```
Application bundle generation complete. [3.245 seconds]
Watch mode enabled. Watching for file changes...
⠙ Building...
```

✅ **Frontend Running:** http://localhost:4200

### Frontend Features Available
- ✅ Login/Register with role selection
- ✅ Dashboard with incident summary
- ✅ Report Incident form
- ✅ View Incidents with filters
- ✅ Incident Detail view
- ✅ Triage workflow (change status)
- ✅ Investigation workflow
- ✅ Manager approval workflow
- ✅ Analytics dashboard
- ✅ Report observations
- ✅ User role-based navigation

---

## 🐛 TROUBLESHOOTING

### Backend Won't Start
- **Issue:** Port 8081 already in use
- **Fix:** 
```bash
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### Database Connection Error
- **Issue:** MySQL not running
- **Fix:** Ensure MySQL is running and `application.yml` has correct credentials

### JWT Token Invalid
- **Issue:** Token expired or corrupted
- **Fix:** Login again to get new token

### CORS Error in Frontend
- **Issue:** Frontend can't connect to backend
- **Fix:** Ensure backend is running on 8081 and CORS is configured (already done)

---

## ✨ COMPLETE FEATURE CHECKLIST

### Phase 1: Foundation ✅
- [x] ROLE_MANAGER added
- [x] Incident entity with all fields
- [x] Observation entity with all fields
- [x] CorrectiveAction entity
- [x] AuditLog entity
- [x] Assign Investigator API
- [x] Filter/Pagination on incidents

### Phase 2: New Features ✅
- [x] CSV Export endpoint
- [x] Corrective Actions CRUD
- [x] Audit trail logging

### Phase 3: Future Enhancements (Optional)
- [ ] File attachments upload
- [ ] Email notifications
- [ ] Advanced analytics
- [ ] Mobile app

---

## 📊 DATABASE STRUCTURE

### Tables
- `roles` - User roles (ADMIN, SAFETY_OFFICER, MANAGER, EMPLOYEE)
- `users` - User accounts with role assignments
- `incidents` - Incident reports with status tracking
- `observations` - Safety observations
- `corrective_actions` - Action items for incidents
- `attachments` - File attachments for incidents
- `audit_logs` - Complete audit trail of all changes

---

## 🔐 SECURITY

- ✅ JWT-based authentication
- ✅ Role-based access control
- ✅ BCrypt password encryption
- ✅ Method-level security annotations
- ✅ CORS configured for frontend
- ✅ Stateless API design
- ✅ Complete audit logging

---

## 📞 API DOCUMENTATION

**Live Swagger UI:** http://localhost:8081/api/swagger-ui.html
- Explore all endpoints
- Try requests directly
- See request/response schemas
- View field validations

---

## ⚡ NEXT STEPS

1. **Start Backend:**
   ```bash
   java -jar d:\projects\ssafe_track_incident\backend\target\safetrack-incident-1.0.0.jar
   ```

2. **Start Frontend:**
   ```bash
   cd frontend && ng serve
   ```

3. **Login:** http://localhost:4200
   - Email: admin@safetrack.com
   - Password: Admin@123

4. **Test Workflows:** Follow Part 5 examples above

5. **View API Docs:** http://localhost:8081/api/swagger-ui.html

---

## 🎓 CODE STRUCTURE

```
Backend (Spring Boot)
├── entity/           - Database entities
├── repository/       - Data access layer
├── service/          - Business logic
├── controller/       - REST endpoints (NEW: ExportController, CorrectiveActionController)
├── dto/              - Request/Response objects
├── security/         - JWT & authentication
├── config/           - Spring configuration
└── util/             - Helper utilities

Frontend (Angular)
├── app.routes        - Route definitions
├── core/
│   ├── services/     - API calls
│   ├── guards/       - Route protection
│   └── models/       - Data types
├── layout/           - Navigation shell
├── modules/          - Feature modules
└── shared/           - Reusable components
```

---

**That's it! Your complete SafeTrack application is ready to use! 🚀**
