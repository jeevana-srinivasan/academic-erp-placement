
# Academic ERP - Placement Student Selection

## Overview

This project implements Use Case 8.6: Placement Student Selection
from the Academic ERP system.

The application allows employees of the Outreach Department
to view organisation placement offers, identify eligible
students, view applicants, filter students based on academic
criteria, and select students for placement offers.

## Project Objectives

- Implement a full-stack web application for placement selection.
- Follow a layered backend architecture.
- Use a relational database based on the Academic ERP UML.
- Implement Google OAuth authentication and role-based access control.
- Provide proper validation and exception handling.

## Core Functionality

- Google OAuth login.
- Admin and Normal User roles.
- JWT-based API authentication and role-based authorization.
- Token expiration and revocation.
- Outreach Department authorization.
- View organisation placement offers.
- View eligible students and applicants.
- Filter by CGPA, domain and specialisation.
- Search students by name or roll number.
- Select eligible applicants for placement offers.
- Validate placement intake and prevent duplicate selections.

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite, JavaScript, CSS |
| Backend | Spring Boot, Java 17 |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Google OAuth 2.0, JWT, Spring Security |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |
| Backend IDE | IntelliJ IDEA |
| Frontend IDE | Visual Studio Code |

## Project Structure

academic-erp-placement/
- backend/   - Spring Boot application
- frontend/  - React application
- database/  - PostgreSQL scripts
- docs/      - Design diagrams and documentation

## Project Scope

The project focuses on Use Case 8.6 of the Academic ERP.

Supporting organisation, placement, student and application
data will be populated through database scripts.

Other Academic ERP use cases are outside the project scope.

## Deliverables

1. Full-stack software implementation.
2. Database design documentation:
   - Conceptual design using a UML class diagram.
   - Logical design using object-relational mapping.
   - Implementation design using SQL scripts.
3. Individual demonstration covering:
   - Normal workflow.
   - Exception workflow.
   - Google OAuth and role-based access control.
   - Knowledge of application implementation.

## Backend Setup

The backend is a Maven-based Spring Boot application using Java 17, Spring MVC, Spring Data JPA, PostgreSQL and Spring Security.

### Prerequisites

- Java 17
- PostgreSQL
- Configured project database
- Bash-compatible local `.env` file
- Lombok annotation processing enabled in the IDE.

### Database Initialization

The database schema is managed explicitly using the SQL scripts in the `database/` directory.

Execute these scripts in order on a newly created, empty project database:

1. `database/create_tables.sql`
2. `database/alter_tables.sql`
3. `database/insert_data.sql`

The verification scripts are available for checking schema integrity and initial seed data.

Hibernate uses `ddl-auto=validate` and does not automatically create or modify the database schema.

### Environment Configuration

Create a local `.env` file using the database configuration documented in `.env.example`.

Actual credentials must not be committed to version control.



## Authentication and Security

The backend implements Google OpenID Connect authentication, application-specific JWT authentication, role-based access control, CSRF protection and employee token revocation.

Two application roles are supported:

- ADMIN: placement selection and employee access management.
- USER: authorized Outreach employee with placement selection access.

### Google OAuth Setup

1. Create a Google Cloud project.
2. Configure the Google Auth Platform.
3. Configure the OAuth audience and test users as required.
4. Request the openid, email and profile scopes.
5. Create a Web application OAuth client.
6. Register the authorized redirect URI:

   `http://localhost:8080/login/oauth2/code/google`

7. Configure GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET in the local .env file.
8. Generate a random JWT signing secret using OpenSSL.
9. Configure two distinct authorized Google email addresses for the demonstration Admin and Outreach employee records.

Do not replace the synthetic email addresses in the automated test database.

### Environment Configuration

Copy .env.example to .env and configure local credentials.

Required environment variables include:

- DB_USER
- DB_PASS
- GOOGLE_CLIENT_ID
- GOOGLE_CLIENT_SECRET
- JWT_SECRET

Generate the JWT signing secret using:

```bash
openssl rand -base64 32
```

Store the generated value securely in the local .env file.

Never commit actual credentials to the repository.

### Running the Backend

From the repository root:

```bash
set -a
source .env
set +a

cd backend

./mvnw spring-boot:run
```

Health endpoint:

`http://localhost:8080/api/health`

Google login initiation endpoint:

`http://localhost:8080/oauth2/authorization/google`

The frontend URL defaults to http://localhost:5173.

### Security Documentation

See:

- [Security Design](docs/SecurityDesign.md)
- [API Reference](docs/ApiReference.md)

The current configuration supports local academic demonstration. Public deployment requires HTTPS and secure cookie configuration.

## Backend Functionality

The backend currently implements the Academic ERP Placement Student Selection use case, including:

- Placement offer summaries and detailed academic restrictions.
- Academic eligibility evaluation.
- Eligible student and applicant views.
- Student search and filtering.
- Transactional student selection.
- Pessimistic locking and concurrent selection protection.
- Automatic updates to other pending applications.
- PDF CV retrieval.
- Request validation and standardized exception handling.
- REST controllers and automated HTTP integration tests.

See [API Reference](docs/ApiReference.md) for the REST API contract.

## Synthetic CV Documents

The repository contains synthetic demonstration CVs in `backend/demo-cvs/`.

After creating and populating either database, execute:

```bash
psql -X \
    -h localhost \
    -U placement_user \
    -d academic_erp_placement \
    -W \
    -v ON_ERROR_STOP=1 \
    --single-transaction \
    -f database/attach_demo_cv.sql
```

The same script must also be executed against `academic_erp_placement_test` when initializing the test database.

The CV files can optionally be regenerated using `scripts/generate_demo_cvs.py` with Python and ReportLab installed.

Only synthetic demonstration CVs are committed to this repository. Real student CVs must not be committed.

## Automated Testing

Create a separate PostgreSQL database:

```sql
CREATE DATABASE academic_erp_placement_test
OWNER placement_user;
```

Initialize the test database using the following SQL scripts in order:

1. `database/create_tables.sql`
2. `database/alter_tables.sql`
3. `database/insert_data.sql`
4. `database/attach_demo_cv.sql`

Use `database/verify_seed_data.sql` to verify initialization.

Spring integration tests use the test profile and the isolated test database.

To run the complete test suite from the repository root:

```bash
set -a
source .env
set +a

cd backend

./mvnw clean test
```

To build the backend:

```bash
./mvnw clean package
```

The test database must retain the expected synthetic fixture records. Do not enable parallel execution of independent integration test classes using the shared fixture database.

## Current Security Status

The placement business APIs are implemented.

The normal application retains its preliminary security configuration. Full Google OAuth, JWT authentication and employee role-based authorization are the next implementation milestone.

MockMvc HTTP integration tests use a restricted test-only security configuration that is not included in the production artifact.

## Frontend Setup and Execution

The React frontend is located in the frontend/ directory.

### Start the Backend

From the repository root:

```bash
set -a
source .env
set +a

cd backend
./mvnw spring-boot:run
```

The backend runs at http://localhost:8080.

The root .env file contains local backend configuration and must not be committed.

### Start the Frontend

Open a separate terminal from the repository root:

```bash
cd frontend
npm ci
npm run dev
```

The frontend runs at http://localhost:5173.

The Vite development server forwards /api requests to the Spring Boot backend.

### Access the Application

Open http://localhost:5173 in a browser and sign in using a registered Google employee account.

The Administrator account can access:

- Placement dashboard
- Offer details
- Student filtering and selection
- Student details and CVs
- Employee access management

The authorized Outreach Normal User account can access placement functionality but cannot access employee administration.

Use separate browser profiles or a regular browser window and a private browser window when demonstrating both roles simultaneously.

### Frontend Verification

From the frontend directory:

```bash
npm ci
npm test
npm run lint
npm run build
```

The frontend tests use mocked APIs and do not require the running Spring Boot backend.

Actual integration testing requires the configured backend, PostgreSQL database and Google OAuth credentials.

### Frontend Documentation

See:

- frontend/README.md
- docs/FrontendDesign.md

The current local demonstration uses the Vite development server. The production build generates static assets and requires an appropriate production API-routing and authentication configuration.


