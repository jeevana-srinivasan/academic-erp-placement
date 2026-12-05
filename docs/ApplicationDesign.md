# Application Design — Placement Student Selection

## 1. Project Overview

Academic ERP Use Case 8.6: Placement Student Selection.

The application allows authorized Outreach employees and administrators to view organisation offers, evaluate student eligibility, filter applicants and select students subject to application status and placement constraints.

## 2. Technology Stack

- Frontend: React, Vite, JavaScript and CSS.
- Backend: Spring Boot and Java 17.
- Persistence: Spring Data JPA and Hibernate.
- Database: PostgreSQL.
- Initial Authentication: Google OAuth 2.0 / OpenID Connect.
- API Authentication: Application-issued JWT.
- Authorization: Spring Security and RBAC.
- Build tools: Maven and npm.
- Version control: Git and GitHub.

## 3. System Architecture

The application follows a three-tier architecture:

1. Presentation tier: React frontend.
2. Application tier: Spring Boot backend.
3. Data tier: PostgreSQL database.

The backend follows the Controller-Service-Repository layered architecture.

Controllers handle HTTP requests, DTO validation and responses.

Services implement business rules, eligibility evaluation, filtering and transactional selection.

Repositories handle database access.

Spring Security handles Google OAuth authentication, JWT validation, role-based authorization and CSRF protection.

Centralized exception handling provides consistent API error responses.

## 4. Frontend Pages

| Page | Route | Access |
|---|---|---|
| Login | /login | Public |
| Placement Dashboard | /placements | Admin and User |
| Placement Details | /placements/:id | Admin and User |
| Employee Access Management | /admin/employees | Admin |
| Unauthorized | /unauthorized | Public |
| Not Found | Unmatched routes | Public |

Student details and selection confirmation will use reusable dialogs or expandable panels.

## 5. Placement Dashboard

The dashboard displays all placement offers, including offers with full intake.

Each offer includes organisation information, profile, eligibility criteria, maximum intake, selected count and remaining intake.

The employee can search offers and distinguish offers with available slots from offers with full intake.

## 6. Placement Details and Student Selection

The placement details page contains:

- Organisation and offer information.
- Academic eligibility requirements.
- Maximum intake and remaining intake.
- Eligible student, applicant and selected student counts.
- Student search and filters.
- Student details and application information.
- Eligibility and selection-blocking reasons.
- Selection confirmation and feedback.

The student population consists of the union of eligible students and applicants.

The available views are ALL, ELIGIBLE and APPLICANTS.

The frontend must distinguish academic eligibility from application status and placement status.

Selection controls must be disabled when the student cannot be selected.

Backend validation remains mandatory.

## 7. Admin Functionality

Admin users can access placement functionality and manage employee portal access.

Administrative functionality is limited to:

- Viewing registered employees.
- Enabling authorized employee access.
- Disabling employee access.

Employee creation, deletion, role promotion, department management and other ERP administration modules are outside the project scope.

## 8. REST API Design

### Authentication

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /oauth2/authorization/google | Initiate Google login |
| GET | /login/oauth2/code/google | OAuth callback and JWT issuance |
| GET | /api/auth/me | Retrieve JWT-authenticated employee |
| GET | /api/auth/csrf | Obtain CSRF token |
| POST | /api/auth/logout | Revoke tokens and clear JWT cookie |
### Placement and Student APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/placements | List offers |
| GET | /api/placements/{placementId} | Offer details |
| GET | /api/placements/{placementId}/students | Student listing and filtering |
| GET | /api/placements/{placementId}/students/{studentId} | Student and application details |
| GET | /api/placements/{placementId}/students/{studentId}/cv | Retrieve available CV |
| POST | /api/placements/{placementId}/select | Select student |

### Reference Data

| Method | Endpoint |
|---|---|
| GET | /api/domains |
| GET | /api/specialisations |

### Admin APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/admin/employees | List employees |
| PATCH | /api/admin/employees/{employeeId}/access | Update portal access |

## 9. Student Filtering

Supported query parameters:

- view: ALL, ELIGIBLE or APPLICANTS.
- search: Student name or roll number.
- minCgpa and maxCgpa.
- domainId.
- specialisationId.
- applicationStatus.
- eligible.
- placed.
- graduationYear.

Filtering is performed through the backend.

User-selected filters must not override offer eligibility requirements.

## 10. DTO Design

Request DTOs:

- SelectStudentRequest.
- StudentFilterRequest.
- UpdateEmployeeAccessRequest.

Response DTOs:

- CurrentUserResponse.
- PlacementSummaryResponse.
- PlacementDetailResponse.
- PlacementStudentResponse.
- StudentDetailResponse.
- SelectionResponse.
- EmployeeResponse.
- DomainResponse.
- SpecialisationResponse.
- ErrorResponse.

JPA entities must not be directly exposed as API responses.

The student selection request contains the student ID and optional comments.

The backend independently retrieves current academic, application and placement information.

## 11. Backend Package Structure

- entity: JPA entity mappings.
- repository: Database access and queries.
- service: Business logic and transactions.
- controller: REST endpoints.
- dto: Request and response objects.
- enums: Role, application status and student view.
- security: OAuth, session and authorization configuration.
- exception: Centralized error handling.

Primary services:

- PlacementService.
- EligibilityService.
- PlacementStudentService.
- SelectionService.
- EmployeeService.
- ReferenceDataService.

## 12. Frontend Structure

- pages: Application routes and page-level components.
- components: Reusable UI components.
- services: API communication.
- hooks: Reusable data-fetching logic.
- context: Authenticated user state.
- styles: Application styling.

React Router will manage navigation.

React Context will maintain authenticated user information.

React components will implement loading, error and empty states.

## 13. Authentication Design

Google OAuth 2.0 / OpenID Connect will be used for initial employee authentication.

Spring Boot validates the Google identity and maps it to a registered employee using the stable Google subject identifier and verified email during initial account association.

The backend verifies employee access status, role and department before issuing an application-specific JWT.

### JWT Authentication

- The application uses JWT-based API authentication instead of persistent authenticated HTTP sessions.
- JWTs are issued and signed by the Spring Boot backend after successful Google authentication and employee authorization.
- JWT claims include employee ID, role, issuer, audience, issued-at time, expiration time and token version.
- JWTs will use HS256 signing with a securely generated secret stored in an environment variable.
- The JWT validity period is 30 minutes.
- Expired tokens require Google authentication again.
- Refresh tokens are outside the initial project scope.

### Token Storage

- JWTs will be stored in an HttpOnly cookie named ACCESS_TOKEN.
- Secure cookies will be used in HTTPS environments.
- SameSite=Lax will be configured.
- JWTs will not be stored in localStorage or exposed through redirect URLs.
- CSRF protection will remain enabled for state-changing requests.

### API Authentication

Spring Security validates the JWT signature, issuer, audience and expiration.

The backend retrieves the employee's current authorization information from PostgreSQL and verifies access status, department, role and token version.

The JWT establishes the employee identity. Current database permissions determine authorization.

Protected REST APIs do not depend on persistent server-side authentication sessions.

A temporary session may be used during the initial OAuth authorization flow and will be invalidated after JWT issuance.

### Token Revocation and Logout

The Employees entity will contain a token_version attribute.

The token version is included in the issued JWT and compared with the current database value.

Disabling employee access or changing security-related account permissions will increment the token version.

Logout will increment the token version and clear the JWT cookie.

All previously issued tokens for that employee will become invalid.

The frontend clears authenticated user state and redirects to the login page after logout.

### Security

- Google authentication is mandatory.
- Application-issued JWTs are used for subsequent API authentication.
- Spring Security implements role-based authorization.
- Employee authorization is revalidated on protected requests.
- Passwords, OAuth secrets and JWT signing secrets must not be committed to version control.
- Local development will use an appropriate frontend proxy configuration.
- Google tokens and application JWTs will not be exposed unnecessarily to frontend JavaScript.

## 14. Authorization Design

Two application roles will be supported:

- ADMIN.
- USER.

Admin users can access placement selection and employee access management.

Normal Users must belong to the Outreach Department and have portal access enabled.

Unregistered, disabled and unauthorized employees must be denied access.

Backend authorization is mandatory regardless of frontend visibility.

Existing employee authorization must be rechecked on subsequent protected requests to enforce access revocation.

## 15. Preliminary UML Extensions

The existing Academic ERP entities will be preserved wherever possible.

The Employees entity will include the following authentication and authorization extensions:

- role: Application role, either ADMIN or USER.
- access_enabled: Whether employee portal access is enabled.
- google_subject: Unique stable Google account identifier.
- token_version: Integer used for JWT revocation, initially zero.

Exact database types and constraints will be finalized during database design.

No employee password column is required because initial authentication is handled by Google.

No separate JWT storage or refresh-token table is required for the initial implementation.

Placement.intake must be a mandatory positive integer.

Unlimited intake is not supported.

## 16. Selection Workflow

1. Employee submits a selection request.
2. Backend authenticates and authorizes the request.
3. Request inputs are validated.
4. A transaction begins.
5. Placement and student records are retrieved and locked.
6. Existing placement status is checked.
7. Application existence and status are checked.
8. Current academic eligibility is evaluated.
9. Maximum intake is validated.
10. The application is marked SELECTED.
11. Students.placement_id is updated.
12. Other pending applications are marked NOT_SELECTED.
13. The transaction commits.
14. Updated selection information is returned.
15. React refreshes the relevant data.

All related database changes must be atomic.

## 17. Error Handling

Refer to ExceptionHandling.md.

Expected business-rule violations must not result in HTTP 500.

Academic eligibility violations return HTTP 422.

Application-state and placement-capacity conflicts return HTTP 409.

Spring Security handles authentication and authorization failures.

The frontend displays meaningful errors without exposing internal server details.

## 18. Testing Strategy

- Database constraint verification.
- Repository tests.
- Eligibility and selection unit tests.
- API validation and integration tests.
- Authentication and authorization tests.
- Concurrent student selection tests.
- React component tests.
- Manual normal-flow and exception-flow testing.

## 19. Design Assumptions

- The implementation is restricted to Use Case 8.6.
- Supporting offers and applications are populated through SQL scripts.
- Existing student CGPA and specialisation values are used.
- Only eligible applicants can be selected.
- One final placement is allowed per student.
- Every placement offer has finite positive maximum intake.
- Independent domain and specialisation eligibility sets are supported.
- Other pending applications become NOT_SELECTED after successful selection.
- Admin functionality is restricted to portal access management and placement selection.
- Google OAuth is used for initial authentication.
- Application-issued JWTs are used for subsequent API authentication.
- JWTs are stored in HttpOnly cookies with CSRF protection.
- Token versioning supports immediate revocation.
- Employee permissions are revalidated on protected requests.

## 20. References

- Academic ERP Project Usecases — Section 8.6.
- Academic ERP UML Diagram.
- CSE513B ESD Project Deliverables.
- Requirements.md.
- BusinessRules.md.
- ExceptionHandling.md.