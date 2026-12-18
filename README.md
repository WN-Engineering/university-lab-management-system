# University Laboratory Management System

A Java desktop application for managing university laboratories, equipment, laboratory sessions, staff assignments, and maintenance operations. The system uses PostgreSQL for persistent data storage and provides role-based access for administrators and laboratory staff.

## Overview

The University Laboratory Management System is designed to organize laboratory resources and administrative operations through a centralized desktop application.

It provides administrators with a comprehensive view of the university's laboratories and allows staff members to access and manage only the laboratories assigned to them.

The application is developed using Java Swing and PostgreSQL, with a layered architecture that separates the graphical interface, business logic, data access, and database configuration.

## Features

### Dashboard
- Overview of laboratory statistics.
- Summary of laboratory sessions, catalog items, and maintenance issues.
- Role-aware dashboard information.

### Laboratory Management
- Manage university laboratories.
- Store laboratory names and room numbers.
- View laboratory information.

### Laboratory Tables
- Manage tables within each laboratory.
- Associate each table with its corresponding laboratory.
- Track maintenance issues reported for individual tables.

### Equipment and Item Catalog
- Maintain an inventory catalog of laboratory items.
- Store item names, descriptions, and units.
- Define the required quantities of items for each laboratory.

### Laboratory Sessions
- Manage laboratory sessions.
- Associate sessions with laboratories and instructors.
- Store session dates, start times, and end times.

### Maintenance Management
- Record maintenance issues associated with laboratory tables.
- Optionally associate an issue with a specific item.
- Track issue descriptions, reporting dates, and resolution status.
- Distinguish between open and resolved issues.

### User Management
- Support two user roles:
  - **ADMIN:** Administrative access across the system.
  - **STAFF:** Access limited to assigned laboratories.
- Create and manage staff accounts.
- Update usernames and passwords.
- Securely store passwords using BCrypt hashing.

### Staff Assignments
- Assign staff members to one or more laboratories.
- Support multiple staff members assigned to the same laboratory.
- Enforce laboratory-level access restrictions.

### Reports
The application includes PDF reporting through JasperReports.

Available reports:
- Laboratory Report
- Items Report
- Maintenance Issues Report

Report data is filtered according to the authenticated user's laboratory access permissions.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Java Swing | Desktop graphical interface |
| PostgreSQL 18 | Relational database |
| JDBC | Database connectivity |
| Maven | Dependency and build management |
| JUnit 5 | Automated testing |
| jBCrypt | Password hashing and verification |
| JasperReports 6.21.5 | PDF report generation |
| Docker Compose | PostgreSQL environment management |
| NetBeans | Development environment |

## Architecture

The application follows a layered architecture:

```text
edu.najah.labmanagement
│
├── config
│   └── Database configuration and connections
│
├── dao
│   └── Database access operations
│
├── gui
│   └── Swing interface and application screens
│
├── model
│   └── Application entities and data models
│
├── service
│   └── Business logic, authentication,
│       authorization, and reporting
│
├── setup
│   └── Initial administrator account setup
│
└── util
    └── Shared utilities, password handling,
        and session management
```

The main responsibilities are separated as follows:

- **GUI:** Handles user interaction and presentation.
- **Service:** Implements application rules and authorization.
- **DAO:** Handles database operations.
- **Model:** Represents application entities.
- **Config:** Manages database connectivity.
- **Util:** Provides shared functionality.

## Database Design

The database contains nine main tables:

| Table | Description |
|---|---|
| `laboratory` | Stores laboratory information. |
| `lab_table` | Stores tables belonging to laboratories. |
| `item` | Stores the equipment and item catalog. |
| `table_requirement` | Defines required item quantities for laboratories. |
| `instructor` | Stores instructor information. |
| `lab_session` | Stores scheduled laboratory sessions. |
| `app_user` | Stores application users and roles. |
| `maintenance_issue` | Stores reported maintenance issues. |
| `lab_staff_assignment` | Associates staff members with laboratories. |

### Database Constraints

The database uses relational constraints to preserve data integrity, including:

- Primary keys and foreign keys.
- Unique usernames.
- Unique laboratory table numbers within each laboratory.
- Unique item requirements per laboratory.
- Positive required item quantities.
- Valid user roles (`ADMIN` and `STAFF`).
- Valid laboratory session time ranges.
- Unique staff-to-laboratory assignments.
- A partial unique index that allows at most one ADMIN account.

Foreign-key relationships use restrictive deletion rules to prevent accidental removal of referenced records.

## Role-Based Access Control

The system enforces access restrictions through its authorization layer.

### ADMIN
- Access to all laboratories.
- Access to administrative modules.
- Management of users and staff assignments.
- Access to reports covering all laboratories.

### STAFF
- Access only to assigned laboratories.
- Laboratory-level restrictions on accessible data.
- Restricted report results based on assigned laboratories.

Authorization is enforced in the service layer rather than relying exclusively on the graphical interface.

## Getting Started

### Prerequisites

Install the following:

- Java Development Kit (JDK) 21.
- Apache NetBeans or another Java IDE.
- Docker Desktop with Docker Compose.
- Maven 3.9 or later if building from the command line.

### 1. Clone the Repository

```bash
git clone https://github.com/WN-Engineering/university-lab-management-system.git
cd university-lab-management-system
```

### 2. Configure the Database Environment

The project includes an `.env.example` file.

Create a local `.env` file:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace the placeholder with a database password:

```env
DB_PASSWORD=your_database_password
```

Do not commit your actual database password.

### 3. Start PostgreSQL

Run:

```bash
docker compose up -d
```

Docker Compose starts PostgreSQL 18 and maps the database port as follows:

| Setting | Value |
|---|---|
| Database | `university_lab_management` |
| Username | `postgres` |
| Host | `localhost` |
| Port | `5433` |
| Container port | `5432` |

The initial database schema is loaded from:

```text
database/schema.sql
```

### 4. Insert Sample Data

After PostgreSQL is running, execute the seed script.

**Windows PowerShell:**

```powershell
Get-Content .\database\seed.sql -Raw |
docker compose exec -T postgres psql -U postgres -d university_lab_management -v ON_ERROR_STOP=1
```

The seed script inserts sample data for testing the application's functionality.

It includes:

- 6 laboratories.
- 18 laboratory tables.
- 31 catalog items.
- 6 instructors.
- 31 laboratory item requirements.
- 6 laboratory sessions.
- 3 STAFF accounts.
- 7 staff-to-laboratory assignments.
- 18 maintenance issues.

The seed script is designed to avoid duplicating existing sample records when executed again.

### Alternative: Complete Database SQL Script

The repository also provides:

```text
database/university_lab_management.sql
```

This is a standalone database initialization script containing both the database schema and sample data.

Use it when initializing an empty database from the complete SQL file instead of using the separate `schema.sql` and `seed.sql` workflow.

**Important:** Do not execute this complete script on a database that already contains the project tables. It is intended for a fresh database.

The PostgreSQL `pgcrypto` extension is required for generating the sample STAFF password hashes.

### 5. Configure the Application Database Connection

Create the following local file:

```text
src/main/resources/database.properties
```

Add the database connection settings:

```properties
db.url=jdbc:postgresql://localhost:5433/university_lab_management
db.username=postgres
db.password=your_database_password
```

Replace `your_database_password` with the same password configured in `.env`.

Keep this file local and do not commit real database credentials.

### 6. Create the Administrator Account

The database initialization scripts do not create an administrator account.

The application provides a dedicated setup class:

```text
edu.najah.labmanagement.setup.CreateAdmin
```

Run this class from a real terminal with the project's compiled classes and dependencies on the Java classpath.

The program will interactively request:

1. An administrator username.
2. A password.
3. Password confirmation.

The application checks whether an administrator already exists before creating a new account.

Only one ADMIN account is permitted by the database.

### 7. Run the Application

Open the project in NetBeans:

1. Open the project folder.
2. Allow Maven to resolve the dependencies.
3. Ensure the database is running and configured.
4. Run the project.

The application entry point is:

```text
edu.najah.labmanagement.gui.LoginFrame
```

The application opens the login screen before displaying the dashboard.

## Demo Accounts

The sample seed data creates three STAFF accounts:

| Username | Password |
|---|---|
| `demo_staff_ahmad` | `Staff123!` |
| `demo_staff_lina` | `Staff123!` |
| `demo_staff_samer` | `Staff123!` |

These are demonstration credentials intended exclusively for local testing.

Their laboratory assignments are:

| Staff Account | Assigned Laboratories |
|---|---|
| `demo_staff_ahmad` | Digital Systems, Microprocessors |
| `demo_staff_lina` | Electronics, Circuits, Digital Systems |
| `demo_staff_samer` | Networking, Architecture |

The administrator account must be created separately using `CreateAdmin`.

**Security notice:** Never use the demonstration credentials in a production environment.

## Testing

The project uses JUnit 5 for automated testing.

Tests are organized by application feature under:

```text
src/test/java/edu/najah/labmanagement/
```

The test suite covers areas including:

- Authentication.
- Database integrity.
- DAO operations.
- Laboratory sessions.
- Staff assignments.
- Maintenance issues.
- Reporting.
- Report access control.

### Test Database

Tests use a separate database:

```text
university_lab_management_test
```

The configured test JDBC URL is:

```text
jdbc:postgresql://localhost:5433/university_lab_management_test
```

Create the test database and initialize its schema before running the database-dependent tests.

For example:

```powershell
docker compose exec postgres createdb -U postgres university_lab_management_test
```

Then initialize its schema:

```powershell
Get-Content .\database\schema.sql -Raw |
docker compose exec -T postgres psql -U postgres -d university_lab_management_test -v ON_ERROR_STOP=1
```

### Run Tests

From a terminal with Maven configured:

```bash
mvn clean verify
```

Alternatively, in NetBeans, run the Maven goal:

```text
clean verify
```

The Maven configuration sets the test database URL separately from the application's normal database URL.

## Reports

The report templates are stored under:

```text
src/main/resources/reports/
```

Available JRXML files:

```text
LaboratoryReport.jrxml
ItemsReport.jrxml
MaintenanceIssuesReport.jrxml
```

The `ReportService` is responsible for:

1. Validating the requested report file.
2. Requiring an authenticated user.
3. Retrieving the laboratories accessible to that user.
4. Passing the accessible laboratory IDs to the report query.
5. Compiling and filling the JasperReport.
6. Exporting the generated report to PDF.

The report service accepts only the predefined report templates.

## Project Structure

```text
university-lab-management-system/
│
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   └── university_lab_management.sql
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── edu/najah/labmanagement/
│   │   │       ├── config/
│   │   │       ├── dao/
│   │   │       ├── gui/
│   │   │       ├── model/
│   │   │       ├── service/
│   │   │       ├── setup/
│   │   │       └── util/
│   │   │
│   │   └── resources/
│   │       └── reports/
│   │
│   └── test/
│       └── java/
│           └── edu/najah/labmanagement/
│
├── .env.example
├── .gitignore
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Security Considerations

- Passwords are stored as BCrypt hashes rather than plaintext.
- User roles are validated during authentication.
- Administrative operations require ADMIN authorization.
- Staff access is restricted to assigned laboratories.
- Report generation requires an authenticated user.
- Report queries are filtered by accessible laboratory IDs.
- Database constraints enforce important integrity rules.

The demonstration accounts and local database configuration are intended for development and academic evaluation, not production deployment.

## License

This project was developed as an academic university project.

No separate open-source license is specified in this repository.

---

**University Laboratory Management System**  
Java 21 · Swing · PostgreSQL · Maven · JasperReports
