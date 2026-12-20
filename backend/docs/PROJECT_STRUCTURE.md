# SafeTrack Incident Management - Project Structure

## Directory Organization

```
ssafe_track_incident/
├── backend/                          # Spring Boot REST API (Java 17, Spring Boot 3.2.4)
│   ├── src/main/
│   │   ├── java/com/safetrack/
│   │   │   ├── SafeTrackApplication.java         # Main Spring Boot entry point
│   │   │   ├── config/                           # Spring configuration
│   │   │   │   ├── SecurityConfig.java           # JWT & role-based security
│   │   │   │   ├── CorsConfig.java               # Cross-origin configuration
│   │   │   │   ├── ModelMapperConfig.java        # DTO mapping
│   │   │   │   └── DataSourceConfig.java         # Database connection pool
│   │   │   ├── controller/                       # REST API endpoints
│   │   │   │   ├── AuthController.java           # /api/auth/* (login, register)
│   │   │   │   ├── IncidentController.java       # /api/incidents/* (CRUD)
│   │   │   │   ├── ObservationController.java    # /api/observations/*
│   │   │   │   ├── CorrectiveActionController.java
│   │   │   │   ├── DashboardController.java      # /api/dashboard/*
│   │   │   │   ├── ExportController.java         # /api/export/* (CSV)
│   │   │   │   └── AuditLogController.java       # /api/audit-logs/*
│   │   │   ├── dto/                              # Data Transfer Objects
│   │   │   │   ├── request/                      # Inbound payloads
│   │   │   │   ├── response/                     # Outbound responses
│   │   │   │   └── UserDto.java
│   │   │   ├── entity/                           # JPA entity classes (DB models)
│   │   │   │   ├── Incident.java                 # Core incident entity
│   │   │   │   ├── Observation.java              # Safety observation entity
│   │   │   │   ├── User.java                     # User account entity
│   │   │   │   ├── Role.java                     # Role definition entity
│   │   │   │   ├── Attachment.java               # File attachment metadata
│   │   │   │   ├── CorrectiveAction.java         # Action item entity
│   │   │   │   ├── AuditLog.java                 # Compliance audit trail
│   │   │   │   └── enums/                        # Entity enumerations
│   │   │   │       ├── IncidentStatus.java       # NEW, TRIAGED, INVESTIGATING...
│   │   │   │       ├── SeverityLevel.java        # LOW, MEDIUM, HIGH, CRITICAL
│   │   │   │       └── CorrectiveActionStatus.java
│   │   │   ├── exception/                        # Custom exceptions
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── UnauthorizedException.java
│   │   │   │   └── GlobalExceptionHandler.java   # Centralized error handling
│   │   │   ├── repository/                       # Data Access Layer (JPA)
│   │   │   │   ├── UserRepository.java           # User queries
│   │   │   │   ├── IncidentRepository.java       # Incident search & filters
│   │   │   │   ├── ObservationRepository.java    # Observation queries
│   │   │   │   ├── CorrectiveActionRepository.java
│   │   │   │   ├── AttachmentRepository.java
│   │   │   │   └── AuditLogRepository.java
│   │   │   ├── security/                         # Security & auth
│   │   │   │   ├── JwtTokenProvider.java         # JWT generation & validation
│   │   │   │   ├── CustomUserDetailsService.java # Spring Security user provider
│   │   │   │   └── SecurityUtils.java            # Auth helper utilities
│   │   │   ├── service/                          # Business Logic Layer
│   │   │   │   ├── IncidentService.java          # Interface
│   │   │   │   ├── impl/
│   │   │   │   │   ├── IncidentServiceImpl.java   # Core incident logic
│   │   │   │   │   ├── AuthServiceImpl.java       # Login, JWT, password hash
│   │   │   │   │   ├── ObservationServiceImpl.java
│   │   │   │   │   ├── CorrectiveActionServiceImpl.java
│   │   │   │   │   ├── DashboardServiceImpl.java  # Analytics & KPIs
│   │   │   │   │   ├── ExportServiceImpl.java     # CSV generation
│   │   │   │   │   └── AuditLogServiceImpl.java   # Compliance logging
│   │   │   └── util/                             # Utility functions
│   │   │       ├── ReferenceIdGenerator.java     # INC-0001, OBS-0001 format
│   │   │       ├── DateTimeUtils.java
│   │   │       └── EncryptionUtils.java
│   │   └── resources/
│   │       ├── application.yml                    # Spring Boot config
│   │       └── data.sql                           # Startup data & migrations
│   ├── target/                                    # Compiled output (mvn clean package)
│   ├── pom.xml                                    # Maven dependencies & build config
│   ├── mvnw.cmd / mvnw                           # Maven wrapper scripts
│   └── setup-maven.ps1                           # Development setup script
│
├── frontend/                         # Angular 21 SPA (TypeScript, Standalone Components)
│   ├── src/
│   │   ├── main.ts                              # Angular bootstrap
│   │   ├── index.html                           # Root HTML
│   │   ├── styles.scss                          # Global styles
│   │   └── app/
│   │       ├── app.ts                           # Root component
│   │       ├── app.routes.ts                    # Route definitions
│   │       ├── app.config.ts                    # Angular config (providers, etc.)
│   │       ├── core/                             # Singleton services & guards
│   │       │   ├── core-module.ts               # Module bundler
│   │       │   ├── guards/
│   │       │   │   ├── auth.guard.ts            # Protect routes if not authenticated
│   │       │   │   └── role.guard.ts            # Protect routes by role
│   │       │   ├── interceptors/
│   │       │   │   ├── jwt.interceptor.ts       # Add JWT token to all requests
│   │       │   │   └── error.interceptor.ts     # Handle HTTP errors
│   │       │   ├── models/
│   │       │   │   ├── api-response.model.ts    # Generic API response wrapper
│   │       │   │   ├── auth.model.ts            # Auth DTOs (login, token)
│   │       │   │   ├── incident.model.ts        # Incident DTOs (request/response)
│   │       │   │   ├── observation.model.ts     # Observation DTOs
│   │       │   │   ├── dashboard.model.ts       # Dashboard analytics DTOs
│   │       │   │   ├── index.ts                 # Barrel export
│   │       │   │   └── user.model.ts
│   │       │   └── services/
│   │       │       ├── auth.service.ts          # Login, register, JWT storage
│   │       │       ├── incident.service.ts      # Incident API calls
│   │       │       ├── observation.service.ts   # Observation API calls
│   │       │       ├── dashboard.service.ts     # Dashboard data fetch
│   │       │       └── user.service.ts
│   │       ├── layout/
│   │       │   ├── main-layout/
│   │       │   │   ├── main-layout.component.ts         # Master layout wrapper
│   │       │   │   ├── main-layout.component.html
│   │       │   │   └── main-layout.component.scss
│   │       │   ├── navbar/
│   │       │   │   ├── navbar.component.ts              # Top navigation bar
│   │       │   │   └── navbar.component.html
│   │       │   └── sidebar/
│   │       │       ├── sidebar.component.ts             # Left navigation menu
│   │       │       └── sidebar.component.html
│   │       ├── modules/                          # Feature modules (lazy-loaded)
│   │       │   ├── modules-module.ts             # Module declarations
│   │       │   ├── auth/
│   │       │   │   ├── login/                    # Login form UI
│   │       │   │   ├── register/                 # User registration form
│   │       │   │   └── auth.routes.ts
│   │       │   ├── dashboard/
│   │       │   │   ├── dashboard.component.ts    # Analytics dashboard
│   │       │   │   ├── dashboard-list.component.ts
│   │       │   │   └── dashboard.routes.ts
│   │       │   ├── incidents/
│   │       │   │   ├── incident-list/            # Paginated incident list
│   │       │   │   ├── incident-form/            # Create/edit incident form
│   │       │   │   ├── incident-detail/          # View incident details
│   │       │   │   ├── incident-triage/          # Triage form (severity, assign)
│   │       │   │   └── incidents.routes.ts
│   │       │   ├── observations/
│   │       │   │   ├── observation-list/         # Hazard observation list
│   │       │   │   ├── observation-form/         # Submit observation form
│   │       │   │   └── observations.routes.ts
│   │       │   ├── corrective-actions/
│   │       │   │   ├── actions-list/             # Track action items
│   │       │   │   ├── action-form/              # Create/update action
│   │       │   │   └── correct-actions.routes.ts
│   │       │   ├── manager-approval/
│   │       │   │   ├── approval-list/            # Pending closure requests
│   │       │   │   ├── approval-detail/          # Review & approve/reject
│   │       │   │   └── approval.routes.ts
│   │       │   ├── export-reports/
│   │       │   │   ├── export-list/              # Generate & download reports
│   │       │   │   ├── export-filters/           # Select date range, type
│   │       │   │   └── export.routes.ts
│   │       │   ├── analytics/
│   │       │   │   ├── analytics.component.ts    # Charts & trends
│   │       │   │   └── analytics.routes.ts
│   │       │   └── shared/
│   │       │       ├── shared-module.ts          # Shared components/pipes
│   │       │       ├── common/                   # Reusable components
│   │       │       ├── pipes/                    # Custom pipes
│   │       │       └── directives/               # Custom directives
│   ├── environments/
│   │   └── environment.ts                        # API base URL, config flags
│   ├── public/                                   # Static assets (icons, images)
│   ├── angular.json                              # Angular CLI build config
│   ├── tsconfig.json                             # TypeScript compiler config
│   ├── package.json                              # npm dependencies
│   └── README.md
│
├── Documentation/
│   ├── DATABASE_SCHEMA.md                         # Table definitions & constraints
│   ├── DATABASE_DDL.sql                           # Production-ready SQL script
│   ├── DATABASE_ARCHITECTURE.md                   # Architecture & patterns
│   ├── DATA_DICTIONARY.md                         # Field-level reference
│   ├── PROJECT_STRUCTURE.md                       # This file
│   └── API_SPECIFICATION.md                       # REST endpoint reference (optional)
│
└── Root Configuration Files
    ├── pom.xml (backend)
    ├── package.json (frontend)
    ├── .gitignore
    └── README.md
```

---

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                        CLIENT TIER                                   │
│                      (Browser - Angular)                             │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │  Angular 21 SPA                                              │   │
│  │  ├─ Standalone Components                                   │   │
│  │  ├─ Reactive Forms                                          │   │
│  │  ├─ Route Guards (Auth, Role-based)                         │   │
│  │  ├─ HTTP Interceptors (JWT, Error Handling)                 │   │
│  │  └─ Typed Models/Interfaces                                 │   │
│  └──────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
                                │
                    HTTPS REST API on :8080
                                │
┌─────────────────────────────────────────────────────────────────────┐
│                       API TIER                                       │
│                  (Spring Boot - Java 17)                             │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ REST Controllers (/api/*)                                    │   │
│  │ ├─ AuthController          → JWT Authentication             │   │
│  │ ├─ IncidentController       → Core incident CRUD            │   │
│  │ ├─ ObservationController    → Hazard observations           │   │
│  │ ├─ CorrectiveActionCtrl     → Action tracking               │   │
│  │ ├─ DashboardController      → Analytics/KPIs                │   │
│  │ ├─ ExportController         → CSV export                    │   │
│  │ └─ AuditLogController       → Compliance logs               │   │
│  └┬─────────────────────────────────────────────────────────────┘   │
│   │                                                                   │
│  ┌▼─────────────────────────────────────────────────────────────┐   │
│  │ Security Layer                                               │   │
│  │ ├─ JWT Token Provider (Validation/Generation)               │   │
│  │ ├─ Role-Based Access Control @Secured                       │   │
│  │ ├─ CustomUserDetailsService                                 │   │
│  │ └─ SecurityUtils (Current User Context)                     │   │
│  └┬─────────────────────────────────────────────────────────────┘   │
│   │                                                                   │
│  ┌▼─────────────────────────────────────────────────────────────┐   │
│  │ Service Layer (Business Logic)                               │   │
│  │ ├─ IncidentServiceImpl       → Incident workflows            │   │
│  │ ├─ AuthServiceImpl           → User auth & password          │   │
│  │ ├─ CorrectiveActionSvcImpl   → Action lifecycle              │   │
│  │ ├─ DashboardServiceImpl      → Analytics computation         │   │
│  │ ├─ AuditLogServiceImpl       → Compliance tracking           │   │
│  │ ├─ ExportServiceImpl         → Report generation             │   │
│  │ └─ ObservationServiceImpl    → Hazard tracking               │   │
│  └┬─────────────────────────────────────────────────────────────┘   │
│   │                                                                   │
│  ┌▼─────────────────────────────────────────────────────────────┐   │
│  │ Data Access Layer (Spring Data JPA)                          │   │
│  │ ├─ UserRepository           → User queries                  │   │
│  │ ├─ IncidentRepository       → Incident search/filters       │   │
│  │ ├─ ObservationRepository    → Observation queries           │   │
│  │ ├─ CorrectiveActionRepo     → Action tracking               │   │
│  │ ├─ AttachmentRepository     → File metadata                 │   │
│  │ └─ AuditLogRepository       → Compliance audit              │   │
│  └┬─────────────────────────────────────────────────────────────┘   │
│   │                                                                   │
│  ┌▼─────────────────────────────────────────────────────────────┐   │
│  │ Utility & Config                                             │   │
│  │ ├─ ModelMapper Config       → DTO ↔ Entity mapping          │   │
│  │ ├─ SecurityConfig           → JWT & CORS setup              │   │
│  │ ├─ ReferenceIdGenerator     → INC-0001, OBS-0001            │   │
│  │ └─ GlobalExceptionHandler   → Centralized error handling    │   │
│  └──────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
                                │
                    Hibernate ORM + JDBC
                                │
┌─────────────────────────────────────────────────────────────────────┐
│                       DATA TIER                                      │
│                   (MySQL 8.0 Database)                               │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ 7 Tables:                                                    │   │
│  │ ├─ roles                    │ ├─ observations                │   │
│  │ ├─ users                    │ ├─ attachments                 │   │
│  │ ├─ incidents                │ ├─ corrective_actions          │   │
│  │                             ├─ audit_logs                    │   │
│  │ Relationships: 1:N (cascade delete where appropriate)        │   │
│  │ Enumerations: IncidentStatus, SeverityLevel, etc.            │   │
│  │ Indexes: On foreign keys, status, severity, reported_date    │   │
│  └──────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Technology Stack

| Layer | Technology | Version | Purpose |
|-------|-----------|---------|---------|
| **Frontend** | Angular | 21 | SPA framework, standalone components |
| | TypeScript | 5.2+ | Type-safe JavaScript |
| | RxJS | 7.8+ | Reactive programming, observables |
| | Bootstrap/SCSS | Latest | Responsive styling |
| **Backend** | Spring Boot | 3.2.4 | REST API framework |
| | Spring Data JPA | 3.2.x | ORM abstraction layer |
| | Spring Security | 6.2.x | Authentication & authorization |
| | Hibernate | 6.4.4 | JPA implementation |
| | Java | 17 | Language runtime |
| | Lombok | 1.18.30 | Code generation (annotations) |
| | ModelMapper | 3.1.1 | DTO ↔ Entity conversion |
| | JWT (jjwt) | 0.11.5+ | Token-based authentication |
| | BCrypt | Spring Security | Password hashing |
| **Database** | MySQL | 8.0+ | Relational database |
| **Build/Deploy** | Maven | 3.8+ | Dependency management (Backend) |
| | npm | 10+ | Package manager (Frontend) |
| | Node.js | 18+ | JavaScript runtime |
| **Development** | Git | Latest | Version control |
| | VS Code | Latest | IDE |

---

## Key Design Patterns

### 1. **MVC Architecture (Backend)**
- **Models**: Entity classes (Incident, User, Observation, etc.)
- **Views**: REST responses (DTOs)
- **Controllers**: REST endpoints handle HTTP requests

### 2. **Service Layer Pattern**
- Business logic separated from controllers
- Reusable across multiple endpoints
- Dependency injection via Spring

### 3. **Repository Pattern (Data Access)**
- Spring Data JPA abstracts database queries
- Custom query methods with @Query
- Pagination and filtering at repository level

### 4. **DTO Pattern**
- Request/Response DTOs separate API contracts from internal models
- Prevents over-exposing entity details
- Enables safe refactoring of database schema

### 5. **JWT-based REST Authentication**
- Stateless authentication (no sessions)
- Token stored in Angular localStorage
- Interceptor adds token to every request header

### 6. **Role-Based Access Control (RBAC)**
- 4 Roles: ADMIN, SAFETY_OFFICER, MANAGER, EMPLOYEE
- @Secured annotation on controller methods
- Route guards in frontend prevent unauthorized navigation

### 7. **Audit Logging Pattern**
- Centralized AuditLogService logs all entity changes
- Compliance trail with actor, timestamp, action, details
- Separate from business transaction logic

### 8. **Lazy Loading (Frontend Routes)**
- Feature modules loaded on-demand
- Reduces initial bundle size
- Improves perceived performance

### 9. **Interceptor Pattern (HTTP)**
- JWT interceptor adds authorization headers
- Error interceptor centralizes error handling
- Logging interceptor (optional)

---

## Deployment Architecture

### Development Environment
```
localhost:4200   → Angular dev server (npm start)
localhost:8080   → Spring Boot API (mvn spring-boot:run or java -jar)
localhost:3306   → MySQL database (docker or local install)
```

### Production Environment
```
Nginx/Apache      → Serve Angular SPA (static files)
Tomcat/Jetty      → Host Spring Boot JAR (java -jar)
MySQL Server      → Persistent relational database
```

---

## Data Flow Examples

### 1. Create Incident
```
User Form (Dashboard) 
    → incident-form.component.ts (FormBuilder)
    → IncidentService.createIncident() [HTTP POST /api/incidents]
    → IncidentController.createIncident()
    → JWT Token Validation ✓
    → IncidentService.impl (business rules)
    → IncidentRepository.save()
    → Hibernate → SQL INSERT
    → MySQL incidents table
    → AuditLogService.log("INCIDENT_CREATED")
    → Response DTO sent back
    → UI updates incident list
```

### 2. Triage & Assign
```
Manager UI (incident-detail view)
    → TriageService.triageIncident() [HTTP PATCH /api/incidents/{id}/triage]
    → IncidentController.triageIncident()
    → Security: @Secured("ROLE_SAFETY_OFFICER")
    → Update status: NEW → TRIAGED
    → Assign investigator: assigned_to = userId
    → Repository.update()
    → AuditLogService.log("STATUS_CHANGED", "ASSIGNED")
    → Response sent, UI reflects changes
```

### 3. Export Report
```
Export UI (export-reports view)
    → ExportService.generateCSV(filters)
    → IncidentRepository.findByFilters(status, severity, dateRange)
    → ServiceImpl maps Incident → ExportDTO
    → CSVWriter generates bytes
    → HTTP response with attachment header
    → Browser downloads CSV file
```

---

## File Naming Conventions

| Type | Convention | Example |
|------|-----------|---------|
| Component Class | `{name}.component.ts` | `incident-list.component.ts` |
| Component Template | `{name}.component.html` | `incident-list.component.html` |
| Component Styles | `{name}.component.scss` | `incident-list.component.scss` |
| Service | `{name}.service.ts` | `incident.service.ts` |
| Model/DTO | `{name}.model.ts` | `incident.model.ts` |
| Route Config | `{name}.routes.ts` | `incidents.routes.ts` |
| Module | `{name}.module.ts` or `{name}-module.ts` | `core-module.ts` |
| Pipe | `{name}.pipe.ts` | `safe-html.pipe.ts` |
| Directive | `{name}.directive.ts` | `highlight.directive.ts` |
| Guard | `{name}.guard.ts` | `auth.guard.ts` |
| Interceptor | `{name}.interceptor.ts` | `jwt.interceptor.ts` |
| Entity | `{Name}.java` (PascalCase) | `Incident.java` |
| Repository | `{Name}Repository.java` | `IncidentRepository.java` |
| Service Interface | `{Name}Service.java` | `IncidentService.java` |
| Service Impl | `{Name}ServiceImpl.java` | `IncidentServiceImpl.java` |
| Controller | `{Name}Controller.java` | `IncidentController.java` |
| DTO | `{Name}Dto.java` or `{Name}Request/Response.java` | `CreateIncidentRequest.java` |

---

## Environment Configuration

### Backend (application.yml)
- Database connection string (MySQL host, port, database)
- JWT secret key
- Spring profiles (dev, test, production)
- Logging levels
- CORS allowed origins

### Frontend (environment.ts / environment.prod.ts)
- API base URL
- Feature flags
- Analytics keys
- Timeout settings

---

End of Project Structure Documentation
