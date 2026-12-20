# SafeTrack

SafeTrack is an incident reporting and workplace safety application. Employees can report incidents and observations; safety officers and managers can triage and investigate incidents, assign corrective actions, review approvals, and view reports.

## Technology

- **Frontend:** Angular 20
- **Backend:** Java 17, Spring Boot 3.5, Spring Security, REST API
- **Database:** MySQL 8+

## Prerequisites

Install Java 17+, Maven 3.8+, Node.js 22+ with npm, and MySQL 8+.

## 1. Set up MySQL

Create a database and an application user in MySQL. Replace the example password with a strong password of your own:

```sql
CREATE DATABASE safetrack_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER 'safetrack_app'@'localhost' IDENTIFIED BY 'replace-with-a-strong-password';
GRANT ALL PRIVILEGES ON safetrack_db.* TO 'safetrack_app'@'localhost';
```

The backend creates or updates the application tables and loads `backend/main/resources/data.sql` when it starts. Configure the database connection using environment variables; never commit real passwords or JWT secrets.

In PowerShell, set the values for the current terminal before starting the backend:

```powershell
$env:DB_USERNAME = "safetrack_app"
$env:DB_PASSWORD = "replace-with-the-password-you-set-in-MySQL"
$env:JWT_SECRET = "replace-with-a-strong-random-secret"
```

The default database URL is `jdbc:mysql://localhost:3306/safetrack_db`. Override it with `DB_URL` if MySQL is hosted elsewhere. `DB_USERNAME` defaults to `root` if omitted; set it to the application user created above.

## 2. Start the backend

From the repository root, open a terminal and run:

```powershell
cd backend
mvn spring-boot:run
```

The API listens at `http://localhost:8081/api`. Swagger UI is at `http://localhost:8081/api/swagger-ui.html`.

To run backend tests or create the packaged JAR:

```powershell
mvn test
mvn package
```

## 3. Start the frontend

Open a second terminal from the repository root:

```powershell
cd frontend
npm ci
npm start
```

Open `http://localhost:4200`. The Angular development server proxies `/api` requests to the backend at `http://localhost:8081`, so start the backend first. To build the frontend, run `npm run build`.

## Configuration and uploads

Backend settings are in `backend/main/resources/application.yml`. Supported environment variables include:

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_URL` | MySQL JDBC connection URL | Local `safetrack_db` database |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | Required |
| `JWT_SECRET` | Key used to sign authentication tokens | Required |
| `ATTACHMENTS_DIR` | Directory for uploaded files | `uploads` |

Uploaded files are stored locally under `backend/uploads` by default and are not tracked by Git. Back up or configure this directory separately if you need to retain uploaded files.

> **Warning:** `backend/docs/DATABASE_DDL.sql` is a manual database setup/reset script. It drops and recreates the `safetrack_db` database, deleting its existing data. Do not run it unless you intend to reset that database.
