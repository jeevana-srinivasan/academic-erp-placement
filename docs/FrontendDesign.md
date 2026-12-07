# Frontend Design — Academic ERP Placement Selection

## 1. Overview

The frontend implements the employee-facing interface for Academic ERP Use Case 8.6 — Placement Student Selection.

It enables authorized Outreach employees and administrators to view organization placement offers, inspect eligible students and applicants, apply academic filters, view student details and CVs, and select students for particular placement offers.

Administrators additionally have access to employee access management.

## 2. Technology Stack

- React with JavaScript and JSX
- Vite development server and build system
- React Router for client-side navigation
- React Context for shared authentication state
- Fetch API for HTTP communication
- Lucide React for interface icons
- Custom CSS for layout and responsive design
- Vitest and React Testing Library for automated testing
- ESLint for static analysis

The exact dependency versions are recorded in frontend/package.json and frontend/package-lock.json.

## 3. Frontend Architecture

The frontend follows a component-based architecture with separation between presentation, authentication state, API communication and reusable application logic.

| Directory | Responsibility |
|---|---|
| src/api | Centralized HTTP client and feature-specific API functions |
| src/components/common | Reusable interface components |
| src/components/layout | Shared application header, sidebar and layout |
| src/components/placement | Placement offers, eligibility criteria, student filters and selection |
| src/components/admin | Employee access-management components |
| src/context | Authentication context and provider |
| src/hooks | Reusable authentication and asynchronous data-loading hooks |
| src/pages | Application page components |
| src/routes | Authentication and role-based route guards |
| src/styles | Shared and feature-specific stylesheets |
| src/utils | Formatting, validation and data transformation |
| src/test | Test setup and synthetic fixtures |

## 4. Application Routes

| Route | Access | Purpose |
|---|---|---|
| / | Entry point | Redirect to placement dashboard |
| /login | Public | Google authentication |
| /placements | ADMIN, USER | Placement dashboard |
| /placements/:placementId | ADMIN, USER | Offer details and student selection |
| /admin/employees | ADMIN | Employee access management |
| /unauthorized | Public | Access-denied information |
| Unmatched routes | Public | Page-not-found information |

ProtectedRoute verifies the shared authentication state before rendering protected pages.

RoleRoute checks the authenticated employee role before rendering administrator-only functionality.

Frontend route guards improve navigation and usability. Server-side authorization remains the actual security boundary.

## 5. Authentication and Security

Google authentication is initiated by redirecting the browser to the Spring Boot OAuth endpoint.

The backend performs Google identity validation, employee authorization and application JWT issuance.

The frontend does not store JWTs in localStorage or sessionStorage.

Authentication is maintained using the backend-issued HttpOnly cookie.

AuthProvider retrieves the current employee through GET /api/auth/me and maintains one of four authentication states:

- loading
- authenticated
- unauthenticated
- error

Authentication-related API failures are passed to the shared authentication context.

Ordinary authorization errors are distinguished from authentication loss.

The centralized API client retrieves a CSRF token before unsafe HTTP operations and sends the required CSRF header.

Logout is performed through the backend. The frontend clears authenticated state after confirmed logout or recognized authentication loss.

Disabling an employee or changing their token version invalidates previously issued application tokens on subsequent protected requests.

## 6. API Communication

All frontend API operations use the centralized API client.

Feature-specific API modules provide functions for authentication, placement operations and employee management.

The Vite development server proxies /api requests to the Spring Boot backend at localhost:8080.

The frontend runs at localhost:5173.

The centralized client handles JSON responses, PDF responses, structured API errors, CSRF tokens and request cancellation.

No automatic retries are performed for modifying HTTP requests.

## 7. State Management

React Context is used for shared authentication information.

Feature-specific state is maintained locally within page and component hierarchies.

The useAsyncData custom hook provides loading, success and error states, explicit refresh, cancellation and obsolete-response protection.

Derived values such as statistics and filtered collections are calculated from existing state rather than maintained as redundant state variables.

## 8. Placement Dashboard

The placement dashboard retrieves all placement offers from the backend.

It displays overall statistics, organization details, minimum grade, applicant and eligible-student counts, selected students and remaining intake.

Search, availability filtering and sorting are performed locally using the retrieved collection.

Dashboard filters do not initiate additional backend requests.

## 9. Placement Details and Student Selection

The placement-details page retrieves information for a particular placement offer.

Academic eligibility criteria are displayed using the minimum grade, permitted domains and permitted specialisations returned by the backend.

The student section displays eligible students and applicants.

Student filters include search, minimum and maximum CGPA, academic domain, specialisation, application status, eligibility, placement status and graduation year.

Student filtering is performed by the backend.

The interface maintains draft filters separately from applied filters. Input validation is performed before applying filters.

Student details are retrieved on demand.

CVs are retrieved through authenticated PDF endpoints. Temporary object URLs are created for browser preview and revoked during component cleanup.

Student selection requires explicit confirmation.

The backend independently validates eligibility, application status, existing placement and available intake before committing a selection transaction.

After successful selection, the frontend retrieves updated placement and student information.

## 10. Employee Access Management

Administrators can view registered employees, search and filter records, and enable or disable application access.

Frontend controls prevent self-disable operations and enabling unauthorized non-Outreach Normal Users.

All restrictions are independently enforced by the backend.

Access changes require explicit confirmation.

After a successful update, the employee list is refreshed.

Previously issued JWTs are not restored when an employee is re-enabled.

## 11. Error Handling

The application distinguishes loading, successful, empty and failed data states.

Read operations provide retry functionality.

Modifying operations prevent repeated submissions while a request is pending.

If the result of a modifying operation cannot be confirmed due to a network or server failure, the user is directed to refresh authoritative backend data before attempting another operation.

Backend-provided structured errors are displayed using reusable error components.

## 12. Responsive Design and Accessibility

The interface uses responsive CSS grids, a desktop sidebar and mobile navigation.

Accessibility features include semantic form labels, table headers, accessible button names, live status announcements, visible keyboard focus, skip navigation, native modal dialogs and reduced-motion support.

Mobile navigation includes focus containment, Escape handling and restoration of keyboard focus.

Large student and employee tables support scrolling within their own containers.

These features have been manually verified in the development browser. They do not constitute formal accessibility certification.

## 13. Testing

Automated frontend tests use Vitest and React Testing Library.

API dependencies are mocked so that frontend unit and component tests do not require a running backend or database.

Tests cover API communication, authentication, routing, data loading, placement filtering, student filtering, selection confirmation, employee access management and error handling.

Additional regression tests cover student details, PDF object-URL cleanup, obsolete authentication responses and uncertain modifying-request outcomes.

Actual browser integration verification covers both Google-authenticated roles, student selection, database persistence, PDF retrieval, employee access changes and JWT revocation.

## 14. Development and Deployment

The application is configured for local coursework demonstration using a Vite frontend, Spring Boot backend and PostgreSQL database.

The frontend development proxy forwards API requests to Spring Boot.

The production frontend build creates static assets in frontend/dist.

A production deployment would require appropriate HTTPS configuration, secure cookies, a same-origin API reverse proxy or equivalent validated architecture, and correct OAuth redirect configuration.

## 15. Known Limitations

- Authentication revocation is enforced on subsequent protected requests rather than through instant browser notifications.
- Placement and employee collections use client-side filtering without pagination, appropriate for the demonstration dataset.
- Student filters reset after a complete placement refresh.
- Previously delivered CVs cannot be made inaccessible merely by revoking the browser's object URL.
- Application-level undo of finalized placement selection is outside the selected use-case scope.
- Real-world CV malware scanning and comprehensive production security hardening are outside the demonstration implementation.
- First-time Google identity-linking authority requires final security review before broader deployment.
- Formal accessibility certification and cross-browser certification have not been performed.