# Exception Handling Design

## 1. Objective

The application must handle expected errors gracefully, prevent invalid placement selections, maintain database consistency and avoid returning HTTP 500 for expected business-rule violations.

## 2. HTTP Status Convention

| HTTP Status | Usage |
|---|---|
| 200 OK | Successful operation or valid empty result |
| 400 Bad Request | Invalid input, malformed request or invalid filters |
| 401 Unauthorized | Missing, expired, invalid or revoked JWT |
| 403 Forbidden | Insufficient role, department or account permissions |
| 404 Not Found | Requested resource does not exist |
| 405 Method Not Allowed | Unsupported HTTP method |
| 409 Conflict | Operation conflicts with existing application or placement state |
| 415 Unsupported Media Type | Unsupported request content type |
| 422 Unprocessable Content | Eligibility or semantic business-rule violation |
| 500 Internal Server Error | Unexpected application failure |
| 503 Service Unavailable | Temporary infrastructure failure |

## 3. Authentication and Authorization

- Missing application JWT: 401.
- Expired JWT: 401.
- Malformed JWT: 401.
- Invalid JWT signature, issuer or audience: 401.
- Revoked JWT or incorrect token version: 401.
- Unregistered employee: deny login and do not issue JWT.
- Disabled employee: deny login and subsequent protected requests with valid tokens.
- Unauthorized department: 403.
- Insufficient role: 403.
- Invalid CSRF token: 403.
- Google OAuth failures: controlled authentication failure response or redirect.

Employee permissions must be revalidated against current database information.

Token versioning will prevent previously revoked JWTs from becoming valid again.

JWT expiration or invalidation must cause the frontend to request authentication again.

## 4. Input Validation

Return 400 for:

- Missing required identifiers.
- Non-positive identifiers.
- Invalid parameter types.
- Invalid CGPA values outside the range 0–10.
- Minimum CGPA greater than maximum CGPA.
- Invalid domain or specialisation filter identifiers.
- Invalid application status filters.
- Malformed JSON.
- Invalid pagination or sorting parameters, where applicable.

## 5. Resource Validation

Return 404 when a requested placement, student, employee, application or CV resource does not exist.

## 6. Eligibility Validation

Return 422 when selection is attempted and:

- Minimum CGPA is not satisfied.
- Student domain is not accepted.
- Student specialisation is not accepted.
- Required academic information is unavailable.

Offers with unrestricted eligibility criteria must not incorrectly exclude students.

## 7. Selection Conflicts

Return 409 when:

- The student has not applied.
- The student is already selected for the same offer.
- The student is already selected for another offer.
- The placement intake is full.
- The application is in a state that does not permit selection.
- Concurrent selection requests violate placement constraints.

## 8. Admin Exceptions

- Self-disable operation: 409.
- Disabling the last active administrator: 409.
- Nonexistent employee: 404.
- Enabling an employee who does not satisfy department authorization rules: 422.
- Invalid access-management input: 400.

## 9. Normal Empty States

The following are not errors:

- No placement offers.
- No eligible students.
- No applicants.
- No matching filter results.
- Viewing an offer with full intake.
- Viewing an already selected student.
- Viewing an application without a CV attachment.

Return 200 with appropriate response data.

## 10. Transaction and Concurrency Handling

- Selection must execute within a single database transaction.
- Lock the relevant placement and student records.
- Revalidate application state, eligibility and intake inside the transaction.
- Update Placement_Student.acceptance and Students.placement_id atomically.
- Roll back the complete transaction on failure.
- Enforce relevant database constraints.
- Prevent concurrent over-selection and multiple final placements.

## 11. Error Response Structure

REST API errors will contain:

- timestamp
- status
- error
- errorCode
- message
- path
- fieldErrors, where applicable

## 12. Implementation Approach

- Bean Validation for request DTO validation.
- Custom exceptions for business-rule violations.
- @RestControllerAdvice for centralized API exception handling.
- Spring Security handlers for OAuth authentication failures, JWT validation failures and authorization failures.
- Transactional service methods for data consistency.
- React error messages, disabled actions, loading states and empty states.
- Server-side logging without exposing internal details to clients.

## 13. Design Assumptions

- Only eligible applicants may be selected.
- A student can have only one final placement.
- Admin and authorized Outreach employees can perform placement selection.
- Employee access management is restricted to Admin.
- The existing Academic ERP UML is the reference for placement and application state.
- HTTP status mappings are project-specific API design decisions aligned with HTTP semantics.