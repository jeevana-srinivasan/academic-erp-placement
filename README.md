# Academic ERP — Placement Student Selection

## 1. Project Overview

This project implements Use Case 8.6 of the Academic ERP system.

The application allows authorized employees of the Outreach Department to log in, view organisation placement offers, identify eligible students and applicants, filter students based on academic criteria, and select students for specific placement offers.

The application also provides an administrator interface for managing employee access.

## 2. Project Scope

The implementation focuses on the following requirements:

- Allow authorized Outreach employees to authenticate.
- View all organisation placement offers.
- View academically eligible students and students who have applied.
- Filter students based on grade, specialisation, domain and additional academic criteria.
- View detailed student information and submitted CVs.
- Select eligible applicants for placement offers.
- Enforce placement capacity and prevent multiple final placements.
- Support Administrator and Normal User roles.

Supporting organisation, placement, student and application records are populated using synthetic database seed scripts.

Other Academic ERP use cases, including creating placement offers and submitting student applications, are outside the selected project scope.

## 3. Implemented Features

### Authentication and Authorization

- Google OAuth 2.0 and OpenID Connect authentication.
- Administrator and Normal User roles.
- JWT-based application authentication.
- HttpOnly authentication cookies.
- CSRF protection for modifying requests.
- Employee registration and department validation.
- Google identity association.
- Authentication-token expiration and revocation.
- Secure logout.
- Backend-enforced role-based access control.

### Placement Dashboard

- View all available organisation placement offers.
- View placement intake, selected count and remaining positions.
- View eligible student and applicant counts.
- Search by organisation or placement profile.
- Filter offers by availability.
- Sort placement offers.
- View detailed placement eligibility criteria.

### Student Filtering and Selection

- View all relevant students, eligible students and applicants.
- Search students by name or roll number.
- Filter by minimum and maximum CGPA.
- Filter by academic domain and specialisation.
- Filter by graduation year.
- Filter by academic eligibility, application status and placement status.
- View student details and eligibility assessment.
- Retrieve and display PDF CVs through authenticated endpoints.
- Confirm student selection.
- Prevent selection of ineligible, non-applied or already-placed students.
- Prevent selection when placement intake is full.
- Automatically update competing pending applications.
- Refresh placement and student information after successful selection.

### Administrator Employee Management

- View registered employee records.
- View employee access and Google identity-linking status.
- Search employees by name, email or department.
- Filter employees by role and access status.
- Enable and disable authorized employee access.
- Prevent administrator self-disable.
- Prevent unauthorized department access.
- Revoke existing authentication tokens when employee access changes.

### Usability and Validation

- Responsive desktop and mobile layouts.
- Keyboard navigation and accessible modal dialogs.
- Loading, empty and error states.
- Input validation and structured exception handling.
- Explicit confirmation for modifying operations.
- Protection against repeated frontend submissions.
- Retry functionality for failed read operations.

## 4. Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React, JavaScript, Vite, CSS |
| Navigation | React Router |
| State Management | React Context and React Hooks |
| Backend | Spring Boot 4.2.0, Java 17 |
| REST APIs | Spring MVC |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Google OAuth 2.0, OpenID Connect, JWT |
| Authorization | Spring Security |
| Backend Testing | JUnit, Mockito, Spring Boot Test, MockMvc |
| Frontend Testing | Vitest, React Testing Library |
| Static Analysis | ESLint |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |

Exact Java dependency versions are managed by backend/pom.xml.

Exact frontend dependency versions are recorded in frontend/package-lock.json.

## 5. Application Architecture

The application follows a layered architecture with separation of presentation, HTTP communication, business logic, security and database access.

```text
React Frontend
      |
      | HTTP / JSON / PDF
      |
Vite Development Proxy
      |
Spring Boot Security Filter Chains
      |
REST Controllers
      |
Service Layer
      |
Repository Layer
      |
PostgreSQL Database
```

Google acts as the external identity provider during authentication.

Spring Boot validates employee identity, issues application JWTs and independently enforces authentication, authorization and business rules.

The frontend communicates with the backend through a centralized API client.

## 6. Project Structure

```text
academic-erp-placement/
├── backend/
│   ├── src/main/
│   ├── src/test/
│   ├── demo-cvs/
│   ├── pom.xml
│   └── mvnw
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── context/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── routes/
│   │   ├── styles/
│   │   ├── utils/
│   │   └── test/
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
├── database/
├── docs/
├── scripts/
├── .env.example
├── .gitignore
└── README.md
```

## 7. Application Roles

| Functionality | Administrator | Normal User |
|---|---|---|
| Google authentication | Allowed | Allowed |
| View placement offers | Allowed | Allowed |
| View eligible students and applicants | Allowed | Allowed |
| Apply student filters | Allowed | Allowed |
| View student details and CVs | Allowed | Allowed |
| Select students | Allowed | Allowed |
| View employee records | Allowed | Denied |
| Enable or disable employee access | Allowed | Denied |

Normal Users must belong to the authorized Outreach Department.

Frontend route restrictions improve usability, while Spring Security provides actual authorization enforcement.

## 8. Prerequisites

Install the following before configuring the application:

- Git.
- Java Development Kit 17.
- PostgreSQL and the psql command-line client.
- Node.js and npm compatible with the committed frontend dependencies.
- OpenSSL.
- A Google Cloud project with configured OAuth credentials.
- A Bash-compatible terminal.

The Maven Wrapper is included in the repository, so a separate Maven installation is not required.

If using IntelliJ IDEA, enable Lombok annotation processing where necessary.

## 9. Installation and Configuration

### 9.1 Clone the Repository

```bash
git clone https://github.com/jeevana-srinivasan/academic-erp-placement.git

cd academic-erp-placement
```

All commands in the following setup sections assume the repository root as the initial working directory unless otherwise specified.

### 9.2 Create the PostgreSQL Databases

Connect to PostgreSQL using an administrative database account.

For a typical local Linux PostgreSQL installation:

```bash
sudo -u postgres psql
```

Create the application role and databases:

```sql
CREATE ROLE placement_user
WITH LOGIN PASSWORD 'your_local_password';

CREATE DATABASE academic_erp_placement
OWNER placement_user;

CREATE DATABASE academic_erp_placement_test
OWNER placement_user;
```

Exit PostgreSQL:

```sql
\q
```

The databases have separate responsibilities:

| Database | Purpose |
|---|---|
| academic_erp_placement | Application development and demonstration |
| academic_erp_placement_test | Automated backend integration testing |

These creation commands are intended for a fresh installation. Do not recreate existing databases or roles unnecessarily.

### 9.3 Initialize the Databases

Execute the following commands from the repository root to initialize both newly created, empty databases:

```bash
for db in academic_erp_placement academic_erp_placement_test; do
    for script in create_tables.sql alter_tables.sql insert_data.sql attach_demo_cv.sql; do
        psql -X \
            -h localhost \
            -U placement_user \
            -d "$db" \
            -W \
            -v ON_ERROR_STOP=1 \
            --single-transaction \
            -f "database/$script" || exit 1
    done
done
```

The scripts must execute in the following order:

| Script | Purpose |
|---|---|
| create_tables.sql | Creates tables, primary keys and basic constraints |
| alter_tables.sql | Creates foreign keys, relationship constraints and indexes |
| insert_data.sql | Inserts synthetic seed records |
| attach_demo_cv.sql | Associates synthetic PDF CVs with student applications |

Do not execute the initialization scripts against an already populated database.

The schema is explicitly managed through SQL scripts. Hibernate uses ddl-auto=validate and does not automatically create or modify the database schema.

### 9.4 Verify Database Initialization

Run the schema and seed verification scripts:

```bash
for db in academic_erp_placement academic_erp_placement_test; do
    for script in verify_schema.sql verify_seed_data.sql; do
        psql -X \
            -h localhost \
            -U placement_user \
            -d "$db" \
            -W \
            -v ON_ERROR_STOP=1 \
            -f "database/$script" || exit 1
    done
done
```

Perform seed verification before replacing the synthetic demonstration employee email addresses with actual Google account email addresses.

The automated test database must retain its original synthetic fixtures.

### 9.5 Configure Google OAuth

1. Create a Google Cloud project.
2. Configure the Google Auth Platform.
3. Configure the OAuth audience and authorized test users as required.
4. Configure the openid, email and profile scopes.
5. Create an OAuth client of type Web application.
6. Register the following authorized redirect URI:

```text
http://localhost:8080/login/oauth2/code/google
```

7. Obtain the Google OAuth client ID and client secret.
8. Store these values in the local .env file.

Use two distinct Google accounts for demonstrating the Administrator and Normal User roles.

If the OAuth application uses an external testing audience, ensure both accounts are registered as authorized test users.

### 9.6 Register Demonstration Employee Accounts

The seed scripts contain synthetic employee email addresses.

Before the first actual Google login, replace the email addresses for employee 1 and employee 2 in the demonstration database.

Connect to the demonstration database:

```bash
psql -h localhost \
    -U placement_user \
    -d academic_erp_placement \
    -W
```

Execute:

```sql
UPDATE employees
SET email = 'your-admin@gmail.com'
WHERE employee_id = 1;

UPDATE employees
SET email = 'your-outreach@gmail.com'
WHERE employee_id = 2;
```

Replace the example email addresses with the actual, distinct Google accounts used for demonstration.

Employee 1 is the Administrator.

Employee 2 is the authorized Outreach Normal User.

Use normalized lowercase email addresses.

These instructions apply to freshly initialized employee records before their Google identities have been linked.

Do not overwrite the identity information of previously linked employee accounts without an appropriate administrative identity-verification process.

Do not modify the synthetic employee email addresses in academic_erp_placement_test.

Do not commit actual demonstration account details to the repository.

### 9.7 Configure Environment Variables

From the repository root:

```bash
cp .env.example .env

chmod 600 .env
```

Generate a secure random JWT signing secret:

```bash
openssl rand -base64 32
```

Edit the local .env file and configure the following variables:

| Variable | Purpose |
|---|---|
| DB_HOST | PostgreSQL hostname |
| DB_PORT | PostgreSQL port |
| DB_NAME | Demonstration database name |
| DB_USER | PostgreSQL username |
| DB_PASS | PostgreSQL password |
| GOOGLE_CLIENT_ID | Google OAuth client ID |
| GOOGLE_CLIENT_SECRET | Google OAuth client secret |
| JWT_SECRET | Base64-encoded JWT signing secret |
| JWT_EXPIRATION_MS | Application token lifetime |
| JWT_ISSUER | Application JWT issuer |
| JWT_AUDIENCE | Application JWT audience |
| JWT_COOKIE_SECURE | Secure-cookie configuration |
| FRONTEND_URL | Frontend application URL |
| SHOW_SQL | Hibernate SQL logging |
| CV_DIRECTORY | Local synthetic CV storage directory |

The default JWT lifetime is 30 minutes.

The default local frontend URL is http://localhost:5173.

The default CV directory is demo-cvs, relative to the backend working directory.

JWT_COOKIE_SECURE is disabled for the local HTTP demonstration and must be enabled in an appropriately configured HTTPS deployment.

Never commit actual passwords, OAuth credentials, JWT signing secrets or the local .env file.

### 9.8 Start the Backend

From the repository root:

```bash
set -a
source .env
set +a

cd backend

./mvnw spring-boot:run
```

The Spring Boot backend runs at:

```text
http://localhost:8080
```

Verify the health endpoint:

```bash
curl -i http://localhost:8080/api/health
```

Expected HTTP status: 200.

The Google authentication initiation endpoint is:

```text
http://localhost:8080/oauth2/authorization/google
```

### 9.9 Start the Frontend

Open a separate terminal.

From the repository root:

```bash
cd frontend

npm ci

npm run dev
```

Open the application in a browser:

```text
http://localhost:5173
```

The Vite development server proxies /api requests to the Spring Boot backend at localhost:8080.

The optional VITE_GOOGLE_LOGIN_URL frontend environment variable can override the public Google authentication initiation endpoint.

No private credentials should be placed in frontend environment variables.

### 9.10 Access the Application

Sign in using one of the configured Google accounts.

Use separate browser profiles or a normal browser window and a private browser window to demonstrate both roles simultaneously.

The Administrator can access placement selection and employee access management.

The Normal User can access placement selection but cannot access administrator operations.

## 10. Database Design

The database contains nine relevant relations:

| Relation | Responsibility |
|---|---|
| departments | Employee department information |
| employees | Employee identity and application access |
| domains | Academic programme and batch |
| specialisation | Academic specialisation |
| organisations | Recruiting organisations |
| placement | Placement offers and intake |
| students | Student information and final placement |
| placement_filter | Domain and specialisation restrictions |
| placement_student | Applications, CV references and selection status |

The database design contains nine primary keys and ten foreign keys.

Integrity mechanisms include:

- Primary-key and foreign-key constraints.
- NOT NULL and UNIQUE constraints.
- CHECK constraints.
- Composite uniqueness constraints.
- Partial unique index preventing multiple selected applications for one student.
- Explicit restrictive foreign-key deletion policies.
- Identity-generated identifiers.
- Transactional enforcement of cross-table business rules.

The conceptual class diagram, logical schema and object-relational mapping are documented in the docs directory and the separate database-design submission PDF.

## 11. Business Rules

A student is academically eligible when all applicable placement eligibility requirements are satisfied.

Multiple allowed values within a domain or specialisation criterion are combined using OR.

Different eligibility criteria are combined using AND.

A student may be selected only when:

- The student is academically eligible.
- The student has applied for the placement offer.
- The application has APPLIED status.
- The student does not already have a final placement.
- The placement has remaining intake.

Successful selection executes within a single transaction:

1. Lock the relevant placement and student records.
2. Revalidate eligibility, application status and available intake.
3. Mark the selected application as SELECTED.
4. Update the student's final placement.
5. Mark other pending applications as NOT_SELECTED.
6. Commit the transaction.

Pessimistic locking and database constraints protect against concurrent conflicting selections.

## 12. REST API Overview

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/health | Public |
| GET | /api/auth/me | Authenticated |
| GET | /api/auth/csrf | Authenticated |
| POST | /api/auth/logout | Authenticated |
| GET | /api/placements | ADMIN, USER |
| GET | /api/placements/{placementId} | ADMIN, USER |
| GET | /api/placements/{placementId}/students | ADMIN, USER |
| GET | /api/placements/{placementId}/students/{studentId} | ADMIN, USER |
| GET | /api/placements/{placementId}/students/{studentId}/cv | ADMIN, USER |
| POST | /api/placements/{placementId}/select | ADMIN, USER |
| GET | /api/domains | ADMIN, USER |
| GET | /api/specialisations | ADMIN, USER |
| GET | /api/admin/employees | ADMIN |
| PATCH | /api/admin/employees/{employeeId}/access | ADMIN |

Modifying endpoints require valid authentication and CSRF protection.

See [API Reference](docs/ApiReference.md) for complete request and response contracts.

## 13. Synthetic Demonstration Data

The initial database contains:

| Record | Count |
|---|---:|
| Departments | 3 |
| Employees | 5 |
| Academic domains | 4 |
| Specialisations | 3 |
| Organisations | 5 |
| Placement offers | 7 |
| Students | 15 |
| Initially placed students | 2 |
| Total placement intake | 22 |
| Remaining placement intake | 20 |

Synthetic PDF CVs are available in backend/demo-cvs/.

The database/attach_demo_cv.sql script associates these files with the corresponding applications.

The CVs can optionally be regenerated using scripts/generate_demo_cvs.py with Python and ReportLab installed.

Only synthetic demonstration CVs are committed. Real student CVs and personal employee information must not be committed.

## 14. Automated Testing

### 14.1 Backend Tests

The backend tests use the dedicated academic_erp_placement_test database.

Ensure the test database is initialized with the required synthetic seed records and CV associations.

From the repository root:

```bash
set -a
source .env
set +a

cd backend

./mvnw clean verify
```

The backend tests cover:

- Entity and repository behaviour.
- Academic eligibility evaluation.
- Placement and student APIs.
- Input validation and exception handling.
- Student-selection business rules.
- Transaction commit and rollback.
- Concurrent student selection.
- Google identity verification.
- JWT validation.
- CSRF protection.
- Role-based authorization.
- Employee access management.
- Token revocation.

The test profile uses synthetic authentication configuration rather than requiring actual Google login during automated testing.

Do not enable parallel execution of independent integration test classes sharing the same fixture database.

### 14.2 Frontend Tests

From the repository root:

```bash
cd frontend

npm ci

npm test

npm run lint

npm run build
```

Frontend tests use mocked API responses and synthetic fixtures. They do not require a running Spring Boot backend.

The tests cover:

- Centralized API communication.
- Authentication context and protected routes.
- Asynchronous data loading and obsolete-response handling.
- Placement dashboard and offer details.
- Student filtering and selection.
- Student details and PDF CV retrieval.
- PDF object-URL cleanup.
- Employee access management.
- Repeated-submission protection.
- Error handling and retry behaviour.

### 14.3 Verified Test Results

The following results were recorded during the completed frontend and backend regression verification:

| Verification | Result |
|---|---|
| Backend automated tests | 288 passed |
| Frontend automated tests | 91 passed |
| Total automated tests | 379 passed |
| ESLint | Passed |
| Production frontend build | Passed |
| Database schema verification | Passed |
| Database seed verification | Passed |
| Google login for both roles | Verified |
| Student selection and database persistence | Verified |
| Employee access changes and token revocation | Verified |

Actual Google authentication and database persistence were additionally verified through controlled manual browser integration testing.

## 15. Demonstration Workflows

### Normal Workflow

1. Authenticate using the authorized Outreach employee Google account.
2. View the placement dashboard.
3. Open a placement offer.
4. View eligible students and applicants.
5. Apply academic filters.
6. Inspect student details and CVs.
7. Select an eligible applicant.
8. Verify the updated placement intake and application status.

### Administrator Workflow

1. Authenticate using the Administrator Google account.
2. Open Employee Access Management.
3. View and filter employee records.
4. Disable an authorized Outreach employee.
5. Verify that the employee's existing authentication is rejected on a subsequent protected request.
6. Re-enable the employee.
7. Verify that previously revoked JWTs remain invalid.
8. Authenticate again to obtain a new valid JWT.

### Exception Workflow

The application supports controlled handling of scenarios including:

- Unauthenticated access.
- Unauthorized administrator access.
- Disabled employee login.
- Missing or invalid CSRF tokens.
- Invalid student filters.
- Missing placement or student records.
- Selection of an ineligible student.
- Selection of a student who has not applied.
- Selection of an already-placed student.
- Selection when placement intake is full.
- Administrator self-disable.
- Unauthorized department access updates.

Expected client and business-rule failures are handled using structured HTTP responses and appropriate frontend feedback.

## 16. Application Security

The backend implements Google OpenID Connect, signed application JWTs, HttpOnly cookies, CSRF protection and role-based authorization.

Employee access, role, department and token version are independently validated.

Disabling an employee or logging out invalidates previously issued application JWTs through token-version changes.

The frontend does not store JWTs in localStorage or sessionStorage.

Credentials are supplied through environment variables and are excluded from version control.

The application uses a local academic demonstration configuration. Public production deployment requires additional security and operational controls.

## 17. Project Documentation

### Design Documentation

- [Requirements](docs/Requirements.md)
- [Business Rules](docs/BusinessRules.md)
- [Conceptual Design](docs/ConceptualDesign.md)
- [Logical Database Design](docs/LogicalDesign.md)
- [Application Design](docs/ApplicationDesign.md)
- [Exception Handling](docs/ExceptionHandling.md)
- [Security Design](docs/SecurityDesign.md)
- [Frontend Design](docs/FrontendDesign.md)
- [REST API Reference](docs/ApiReference.md)
- [Frontend Setup](frontend/README.md)
- [Database Design Report (PDF)](docs/Database_Design_Report.pdf)

### Database Scripts

- [Table Creation](database/create_tables.sql)
- [Foreign Keys, Constraints and Indexes](database/alter_tables.sql)
- [Synthetic Seed Data](database/insert_data.sql)
- [Schema Verification](database/verify_schema.sql)
- [Seed Data Verification](database/verify_seed_data.sql)
- [Synthetic CV Association](database/attach_demo_cv.sql)

## 18. Deliverables

### Deliverable 1 — Software Implementation

Complete React frontend, Spring Boot backend, PostgreSQL database, Google OAuth authentication, role-based authorization, validation and exception handling.

### Deliverable 2 — Database Design

A separate single PDF containing:

- Conceptual design using the relevant UML classes.
- Logical design using object-relational mapping.
- Implementation design using database creation, alteration and insertion scripts.

### Deliverable 3 — Individual Demonstration

Demonstration of normal workflows, exception workflows, authentication, authorization, database persistence and knowledge of application implementation and modification.

## 19. Known Limitations

- The application is intended for a local academic demonstration.
- Unrelated Academic ERP use cases are outside the project scope.
- Organisation offers and student applications are populated through synthetic seed data.
- Application-level reversal of finalized student selection is not implemented.
- Authentication revocation takes effect on subsequent protected requests rather than through instant browser notifications.
- First-time Google identity linking is intended for the controlled Gmail demonstration accounts. Additional email-ownership authority validation is required before supporting broader externally hosted identities.
- Production HTTPS deployment, distributed rate limiting, signing-key rotation and persistent security auditing require additional configuration and development.
- Real-world PDF malware scanning and formal accessibility certification are outside the current implementation.

## 20. Implementation Status

The selected placement student-selection use case and supporting administrator functionality have been implemented and verified.

The repository contains the application source code, database scripts, automated tests and technical design documentation.

The project is prepared for local academic demonstration and evaluation.


