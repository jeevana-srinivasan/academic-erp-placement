# Placement Selection — REST API Reference

## 1. Overview

This document describes the REST APIs implemented for Academic ERP Use Case 8.6 — Placement Student Selection.

The backend follows a Controller–Service–Repository architecture using Spring Boot, Spring Data JPA, PostgreSQL and Lombok.

Base URL for local development: `http://localhost:8080`

## 2. Placement APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/placements` | Retrieve all placement offers and statistics |
| GET | `/api/placements/{placementId}` | Retrieve placement details and academic restrictions |
| GET | `/api/placements/{placementId}/students` | Retrieve and filter relevant students |
| GET | `/api/placements/{placementId}/students/{studentId}` | Retrieve student and application details |
| GET | `/api/placements/{placementId}/students/{studentId}/cv` | Retrieve associated PDF CV |
| POST | `/api/placements/{placementId}/select` | Select a student for an offer |

## 3. Reference Data APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/domains` | Retrieve academic domains |
| GET | `/api/specialisations` | Retrieve academic specialisations |

## 4. Student Filters

The student list endpoint accepts the following optional query parameters.

| Parameter | Type | Description |
|---|---|---|
| view | Enum | ALL, ELIGIBLE or APPLICANTS |
| search | String | Case-insensitive name or roll number search |
| minCgpa | Decimal | Minimum student CGPA |
| maxCgpa | Decimal | Maximum student CGPA |
| domainId | Long | Academic domain identifier |
| specialisationId | Long | Specialisation identifier |
| applicationStatus | Enum | NOT_APPLIED, APPLIED, SELECTED or NOT_SELECTED |
| eligible | Boolean | Academic eligibility |
| placed | Boolean | Existing final placement status |
| graduationYear | Integer | Graduation year |

ALL represents the union of academically eligible students and applicants.

All additional filters are combined using AND.

Filters do not override academic eligibility requirements.

Example:

`GET /api/placements/101/students?view=ELIGIBLE&minCgpa=8.50&placed=false`

## 5. Student Selection

Endpoint: `POST /api/placements/{placementId}/select`

Content-Type: `application/json`

Example request:

```json
{
    "studentId": 1,
    "comments": "Selected after application review"
}
```

The student must satisfy academic eligibility, have an APPLIED application, have no existing final placement and belong to an offer with available intake.

Selection is executed within a transaction using pessimistic placement and student row locks.

A successful selection:

- Updates the chosen application to SELECTED.
- Updates the student's final placement.
- Updates other pending applications to NOT_SELECTED.
- Returns updated placement capacity information.

## 6. CV Retrieval

CV file references are stored in PostgreSQL. PDF documents are stored in a configured filesystem directory.

The retrieval endpoint validates application existence, filename, file type, storage containment and file size.

The maximum permitted file size is 5 MiB.

Successful responses use the application/pdf content type and inline content disposition.

CV uploading is outside the scope of Use Case 8.6.

## 7. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 400 | Invalid request or filter |
| 401 | Authentication required |
| 403 | Access forbidden |
| 404 | Requested resource or CV unavailable |
| 405 | Unsupported HTTP method |
| 409 | Selection or database state conflict |
| 415 | Unsupported media type |
| 422 | Academic eligibility violation |
| 500 | Unexpected application failure |
| 503 | Temporary database or file storage failure |

## 8. Error Response

Application-level errors use a standardized ErrorResponse DTO.

```json
{
    "timestamp": "2026-12-05T13:30:00Z",
    "status": 409,
    "error": "Conflict",
    "errorCode": "PLACEMENT_INTAKE_FULL",
    "message": "Placement intake is full",
    "path": "/api/placements/104/select",
    "fieldErrors": null
}
```

## Authentication and Authorization

The application uses Google OpenID Connect authentication followed by application-specific JWT authentication.

The JWT is stored in an HttpOnly ACCESS_TOKEN cookie.

### Google Login

| Method | Endpoint | Description |
|---|---|---|
| GET | `/oauth2/authorization/google` | Initiate Google authentication |
| GET | `/login/oauth2/code/google` | Process Google authorization callback |

Successful authentication redirects the browser to the frontend placement page.

Failed authentication redirects the browser to the login page with a controlled error identifier.

### Authentication APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/auth/me` | ADMIN or USER |
| GET | `/api/auth/csrf` | ADMIN or USER |
| POST | `/api/auth/logout` | ADMIN or USER |

The current-user endpoint returns authenticated employee information, including role and department.

The CSRF endpoint returns the expected header name, parameter name and masked CSRF token.

Logout revokes the employee's previously issued application JWTs and clears authentication and CSRF cookies.

### Admin APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/employees` | Retrieve all employee access records |
| PATCH | `/api/admin/employees/{employeeId}/access` | Enable or disable employee access |

Both endpoints require the ADMIN role.

Example employee access request:

```json
{
    "enabled": false
}
```

An actual access-state change increments the employee's token version, invalidating previously issued application JWTs.

### CSRF Requirements

Before making a modifying request, the frontend retrieves a CSRF token from:

`GET /api/auth/csrf`

The frontend submits the returned token through the specified HTTP header.

CSRF protection applies to:

- POST /api/placements/{placementId}/select
- POST /api/auth/logout
- PATCH /api/admin/employees/{employeeId}/access

### Security Error Codes

| Error code | HTTP status |
|---|---|
| AUTHENTICATION_REQUIRED | 401 |
| INVALID_TOKEN | 401 |
| TOKEN_REVOKED | 401 |
| EMPLOYEE_DISABLED | 403 |
| UNAUTHORIZED_DEPARTMENT | 403 |
| ACCESS_DENIED | 403 |
| CSRF_INVALID | 403 |
| EMPLOYEE_NOT_FOUND | 404 |
| CANNOT_DISABLE_SELF | 409 |
| LAST_ACTIVE_ADMIN | 409 |
| INVALID_EMPLOYEE_ACCESS | 409 |

Expired tokens currently use the INVALID_TOKEN response code.

See [Security Design](SecurityDesign.md) for the detailed authentication and authorization architecture.

## 10. Testing

The backend includes unit tests, repository integration tests, service integration tests, concurrent transaction tests, rollback tests, CV security tests and MockMvc HTTP integration tests.

Database-dependent automated tests use the isolated `academic_erp_placement_test` database.

The demonstration database is preserved for application demonstration.