# Demonstration and Test Scenarios

## 1. Objective

The synthetic seed dataset supports normal-flow, exception-flow, authorization and concurrency testing for Academic ERP Use Case 8.6 — Placement Student Selection.

## 2. Database Initialization

Execute the following scripts in order on an empty project database:

1. database/create_tables.sql
2. database/alter_tables.sql
3. database/insert_data.sql

Verification scripts:

- database/verify_schema.sql
- database/verify_seed_data.sql

The seed verification script validates the initial dataset before application operations modify it.

## 3. Employee Accounts

| Employee ID | Role | Department | Access | Test purpose |
|---|---|---|---|---|
| 1 | ADMIN | Administration | Enabled | Admin access |
| 2 | USER | Outreach | Enabled | Normal employee access |
| 3 | USER | Outreach | Disabled | Disabled account rejection |
| 4 | USER | Accounts | Disabled | Unauthorized department |
| 5 | USER | Outreach | Enabled | Additional authorized employee |

Placeholder email addresses are used in the committed seed data.

Actual Google identities will be associated through local configuration during authentication implementation.

## 4. Placement Offers

| Offer ID | Profile | Purpose |
|---|---|---|
| 101 | Network Engineer | Primary demonstration |
| 102 | Cloud Engineer | Multiple accepted specialisations |
| 103 | Software Engineer | Multiple accepted academic programs |
| 104 | Security Analyst | Intake already full |
| 105 | Systems Engineer | Unrestricted academic eligibility |
| 106 | Security Engineer | Concurrent selection |
| 107 | Data Scientist | Strict eligibility |

## 5. Selection Test Scenarios

| Scenario | Offer ID | Student ID | Expected result |
|---|---|---|---|
| Successful selection | 101 | 1 | 200 OK |
| Eligible but not applied | 101 | 3 | 409 Conflict |
| CGPA below requirement | 101 | 4 | 422 Unprocessable Content |
| Specialisation not accepted | 101 | 5 | 422 Unprocessable Content |
| Domain not accepted | 101 | 6 | 422 Unprocessable Content |
| Student already placed elsewhere | 101 | 7 | 409 Conflict |
| Missing CGPA | 101 | 11 | 422 Unprocessable Content |
| Missing specialisation | 101 | 12 | 422 Unprocessable Content |
| CGPA equal to minimum grade | 101 | 14 | 200 OK |
| Duplicate selection | 102 | 7 | 409 Conflict |
| Placement intake full | 104 | 2 | 409 Conflict |
| Unrestricted academic eligibility | 105 | 15 | 200 OK |
| Concurrent selection for one slot | 106 | 1 and 2 | One success, one conflict |
| Strict eligibility satisfied | 107 | 13 | 200 OK |
| Invalid student ID | 101 | Nonexistent | 404 Not Found |
| Invalid placement ID | Nonexistent | 1 | 404 Not Found |

Tests assume the initial dataset unless the test explicitly describes a preceding operation.

Successful selection modifies multiple records. Independent tests must use an isolated or restored test database.

## 6. Authentication and Authorization Tests

- Successful Google authentication for registered Admin.
- Successful Google authentication for authorized Outreach employee.
- Reject unregistered Google identity.
- Reject disabled employee.
- Reject unauthorized non-Outreach employee.
- Normal User cannot access administrative APIs.
- Admin can manage authorized employee access.
- Missing or invalid application JWT returns 401.
- Expired JWT returns 401.
- Revoked JWT returns 401.
- Disabled employee with an otherwise valid token is denied access.
- Invalid CSRF token prevents state-changing requests.

## 7. Filtering Tests

- Student name or roll number search.
- Minimum and maximum CGPA.
- Domain filter.
- Specialisation filter.
- Graduation year filter.
- Application status.
- Academic eligibility.
- Final placement status.
- Combined filters.
- Empty result handling.
- Invalid filter range rejection.

## 8. Cross-Table Integrity Tests

- Selected application matches the final student placement.
- No student has multiple selected applications.
- Selected count does not exceed placement intake.
- Already placed students have no pending applications.
- Selection updates are atomic.
- Concurrent requests cannot exceed maximum intake.

## 9. Dataset Limitations

All student and recruitment data are synthetic.

Ineligible applications simulate academic or offer criteria changes after application submission.

CV file references are initially NULL. Synthetic CV files will be added during application development.

Google authentication cannot be tested until OAuth client configuration and actual employee identity association are implemented.

Seed data verification validates the initial state and is not intended to assert unchanged counts after normal application operations.