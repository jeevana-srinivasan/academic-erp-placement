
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

## Project Status

Currently under development.

Detailed installation, configuration and execution
instructions will be added as implementation progresses.

