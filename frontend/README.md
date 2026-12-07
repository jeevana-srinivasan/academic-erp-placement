# Academic ERP — Placement Selection Frontend

React frontend for Academic ERP Use Case 8.6 — Placement Student Selection.

## Features

- Google authentication through the Spring Boot backend
- Cookie-based JWT authentication
- CSRF-protected modifying requests
- Administrator and Outreach employee route protection
- Placement offer dashboard
- Offer details and academic eligibility criteria
- Backend-driven student filtering
- Student information and PDF CV viewing
- Student selection confirmation
- Administrator employee access management
- Responsive layout and keyboard navigation
- Automated frontend tests

## Prerequisites

- Node.js and npm compatible with the versions specified by the project dependencies
- Running Spring Boot backend at http://localhost:8080
- Configured PostgreSQL demonstration database
- Configured Google OAuth credentials and registered employee accounts

See the root README for backend and database setup.

## Install Dependencies

```bash
cd frontend
npm ci
```

## Environment Configuration

The default Google login URL is:

```text
http://localhost:8080/oauth2/authorization/google
```

The optional VITE_GOOGLE_LOGIN_URL variable can override this public endpoint.

See .env.example for the supported configuration.

Never store private credentials in frontend environment variables. Vite-exposed environment variables may become visible in the browser bundle.

## Run the Development Server

```bash
npm run dev
```

Open:

http://localhost:5173

The development server proxies /api requests to the Spring Boot backend at localhost:8080.

## Available Commands

| Command | Purpose |
|---|---|
| npm ci | Install dependencies using the committed lockfile |
| npm run dev | Start Vite development server |
| npm test | Execute the frontend test suite |
| npm run test:watch | Execute tests in watch mode |
| npm run lint | Run ESLint |
| npm run build | Generate production frontend assets |
| npm run preview | Preview the built static frontend |

The default preview server is not necessarily configured for the project's OAuth callback and API proxy requirements. Use the development server for the documented local demonstration workflow.

## Application Access

Sign in using a registered and enabled Google employee account.

Administrator accounts can access placement selection and employee access management.

Normal User accounts belonging to the authorized Outreach department can access placement functionality but cannot access administrator operations.

All authorization rules are independently enforced by the backend.

## Testing

Frontend tests mock API calls and use synthetic data fixtures.

The test suite covers the centralized API client, authentication context, routing, asynchronous data loading, placement dashboard, offer details, student filters, selection confirmation, CV retrieval and cleanup, and employee access management.

Actual Google authentication and PostgreSQL-backed integration are verified separately through browser and backend testing.

## Architecture

See ../docs/FrontendDesign.md for the frontend architecture, state management, API communication, security behaviour and implementation limitations.

## Production Build

Run npm run build to produce static assets in dist/.

A production deployment requires an appropriate hosting and API-routing configuration, HTTPS, secure authentication cookies and matching OAuth redirect settings.

The dist/ and node_modules/ directories are generated locally and must not be committed.