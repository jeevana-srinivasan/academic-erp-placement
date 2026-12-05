# Requirement Analysis

## 1. Project Identification

- Project: Academic ERP — Placement Student Selection
- Course: Enterprise Software Development
- Assigned Use Case: 8.6 Placement Student Selection
- Project Type: Individual Mini Project

## 2. Problem Statement

Allow authorized employees of the Outreach Department to view organisation placement offers, identify eligible students, view applicants, filter students based on academic criteria, and select students for placement offers.

## 3. Actors

### Admin

- Authenticate using Google OAuth.
- Access placement selection functionality.
- View registered employees.
- Manage employee access to the placement portal.

### Normal User — Outreach Employee

- Authenticate using Google OAuth.
- View placement offers and eligibility criteria.
- View eligible students and applicants.
- Filter students based on academic criteria.
- Select eligible applicants.

## 4. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | Google OAuth authentication and application JWT issuance |
| FR-02 | JWT-based API authentication and role-based and department-based authorization |
| FR-03 | View all organisation placement offers |
| FR-04 | View individual placement offer details |
| FR-05 | Identify eligible students |
| FR-06 | Retrieve student applications |
| FR-07 | Filter students by CGPA, domain and specialisation |
| FR-08 | Search students by name and roll number |
| FR-09 | View student and application details |
| FR-10 | Select eligible applicants for placement offers |
| FR-11 | Validate intake and prevent duplicate selections |
| FR-12 | Provide restricted employee access management |

## 5. Non-Functional Requirements

- Security: Google OAuth, JWT-based API authentication, role-based access control and CSRF protection.
- Integrity: Primary keys, foreign keys, database constraints and transactions.
- Usability: Clear navigation, filtering and meaningful feedback.
- Reliability: Proper validation and exception handling.
- Maintainability: Layered backend and modular frontend architecture.
- Reproducibility: SQL scripts and documented setup instructions.
- Privacy: Use synthetic student records and exclude credentials from version control.

## 6. Normal Workflow

1. Employee signs in using Google.
2. Backend verifies employee identity and authorization.
The backend issues an application-specific JWT after successful
Google authentication and employee authorization.
Subsequent protected API requests are authenticated using the JWT.
3. Application displays organisation placement offers.
4. Employee selects a placement offer.
5. Application displays offer details, eligible students and applicants.
6. Employee filters students based on academic criteria.
7. Employee selects an eligible applicant.
8. Backend validates eligibility, application status and remaining intake.
9. Selection is persisted in the database.
10. Application displays updated selection status and remaining intake.

## 7. Exception Workflows

- Unauthenticated or unauthorized access.
- Invalid placement or student identifier.
- Invalid academic filter values.
- Selection of an ineligible student.
- Selection of a student who has not applied.
- Duplicate selection.
- Maximum placement intake exceeded.
- Empty search results.
- Unexpected application failures.

Expected errors must be handled using appropriate HTTP responses and meaningful frontend messages.

## 8. Relevant Academic ERP Entities

The following entities are identified from the supplied Academic ERP UML diagram:

1. Departments
2. Employees
3. Students
4. Domains
5. Specialisation
6. Organisations
7. Placement
8. Placement_Filter
9. Placement_Student

Authentication and authorization extensions will be finalized during database design.

## 9. Scope

### Included

- Placement Student Selection (Use Case 8.6).
- Google OAuth and role-based access control.
- Necessary supporting database entities.
- Eligibility evaluation and student filtering.
- Student selection and validation.
- Minimal administrative access management.

### Excluded

- Organisation registration.
- Placement offer creation interface.
- Student application submission interface.
- Placement history module.
- Student registration and course management.
- Grade and specialisation computation modules.
- Other unrelated Academic ERP functionality.

Supporting data will be populated using SQL scripts.

## 10. Design Assumptions

- Existing student CGPA and specialisation values represent academic information provided by other Academic ERP modules.
- A student must be eligible and have submitted an application before selection.
- Maximum intake must not be exceeded.
- Employees must be registered and authorized before accessing placement functionality.
- Admin and Normal User permissions must be demonstrably different.
- The final eligibility and selection rules will be documented during detailed business rule analysis.
