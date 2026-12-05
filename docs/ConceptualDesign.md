# Conceptual Database Design

## 1. Objective

The conceptual database design supports Academic ERP Use Case 8.6 — Placement Student Selection.

Only entities relevant to placement selection, employee authorization and supporting academic information are included.

The supplied Academic ERP UML diagram is the reference for the conceptual model.

## 2. Relevant Entities

| Entity | Purpose |
|---|---|
| Department | Employee department information |
| Employee | Registered employees and authorization |
| Domain | Student academic program and batch |
| Specialisation | Student academic specialisation |
| Student | Student personal and academic information |
| Organisation | Organisations offering placements |
| Placement | Organisation placement offers |
| PlacementFilter | Domain and specialisation eligibility criteria |
| PlacementStudent | Student applications and selection status |

## 3. UML Extensions

The Employee entity includes four additional attributes:

- role: ADMIN or USER.
- accessEnabled: Employee portal access status.
- googleSubject: Stable Google account identifier.
- tokenVersion: Application JWT revocation version.

These attributes support Google OAuth authentication, JWT-based API authentication and role-based authorization.

No password attribute or separate authentication entity is required.

All other entity attributes are based on the supplied Academic ERP UML.

## 4. Enumerations

Role:

- ADMIN
- USER

ApplicationStatus:

- APPLIED
- SELECTED
- NOT_SELECTED

NOT_APPLIED is a derived display status and is not stored.

Academic eligibility is calculated independently of application status.

## 5. Associations and Cardinalities

| Entity A | Multiplicity A | Entity B | Multiplicity B | Association |
|---|---|---|---|---|
| Department | 1 | Employee | 0..* | Employs |
| Domain | 1 | Student | 0..* | Academic domain |
| Specialisation | 0..1 | Student | 0..* | Assigned specialisation |
| Organisation | 1 | Placement | 0..* | Offers |
| Placement | 1 | PlacementFilter | 0..* | Defines eligibility restrictions |
| Domain | 0..1 | PlacementFilter | 0..* | Domain criterion |
| Specialisation | 0..1 | PlacementFilter | 0..* | Specialisation criterion |
| Student | 1 | PlacementStudent | 0..* | Submits applications |
| Placement | 1 | PlacementStudent | 0..* | Receives applications |
| Placement | 0..1 | Student | 0..* | Final placement |

## 6. Application Association

Student and Placement have a many-to-many application relationship.

PlacementStudent acts as an association entity because applications contain additional attributes, including CV information, application description, acceptance status, comments and date.

A student can apply to multiple placements.

A placement can receive multiple student applications.

Each student-placement pair can have at most one application.

## 7. Final Placement Association

The final placement association is separate from the application relationship.

Each student may have zero or one final placement.

A placement may be associated with multiple selected students, subject to its maximum intake.

The final placement association must remain consistent with the SELECTED application record.

## 8. Eligibility Restrictions

PlacementFilter represents an allowed domain or an allowed specialisation for a placement.

Each filter must reference exactly one domain or specialisation.

Multiple values within the same criterion are interpreted using OR.

Different academic criteria are combined using AND.

An absent criterion represents no restriction.

Minimum grade is optional.

Maximum intake is mandatory and must be a positive integer.

## 9. Derived Attributes

The following values are derived and will not be independently persisted:

- Student full name.
- Academic eligibility.
- Eligibility failure reasons.
- Applicant count.
- Eligible student count.
- Selected student count.
- Remaining intake.
- Intake full status.
- Placed status.
- Selectable status.

## 10. Conceptual Constraints

- Every employee belongs to one department.
- Every student belongs to one domain.
- Student specialisation is optional.
- Every placement belongs to one organisation.
- Every placement has a finite positive intake.
- An application references exactly one student and one placement.
- Duplicate student-placement applications are prohibited.
- At most one selected application is allowed per student.
- Other pending applications become NOT_SELECTED after successful selection.
- Selection updates must be atomic.
- Placement filters must satisfy the domain-specialisation XOR constraint.

## 11. Design Assumptions

- Existing CGPA and specialisation values are supplied by other Academic ERP modules.
- Domain matching uses domain identifiers, including the associated academic batch.
- The original application date represents application submission date.
- CV information is represented by a file reference.
- Supporting records are populated through SQL scripts.
- Employee authorization extensions are necessary for the agreed OAuth and JWT design.
- Only Use Case 8.6 and essential supporting functionality are implemented.

## 12. UML Class Diagram

PlantUML source:

docs/diagrams/ConceptualClassDiagram.puml

The diagram contains nine entity classes, two enumerations and ten entity associations.

The final exported diagram will be included in the database design PDF.

## 13. References

- Supplied Academic ERP UML Diagram.
- Academic ERP Project Usecases — Sections 8.4, 8.5 and 8.6.
- CSE513B ESD Project Deliverables.
- Requirements.md.
- BusinessRules.md.
- ApplicationDesign.md.
- ExceptionHandling.md.