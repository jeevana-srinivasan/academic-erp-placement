# Logical Database Design

## 1. Objective

Convert the conceptual class model for Academic ERP Use Case 8.6 — Placement Student Selection into a relational database schema.

The logical design preserves the relevant entities, attributes and relationships from the supplied Academic ERP UML while introducing authentication extensions and necessary integrity constraints.

## 2. Mapping Conventions

- Each entity class maps to a relational table.
- Class identifiers map to primary keys.
- Many-to-one associations map to foreign keys.
- Optional associations use nullable foreign keys.
- Mandatory associations use NOT NULL foreign keys.
- Enumerations map to VARCHAR columns with CHECK constraints.
- Association entities retain their own primary keys and attributes.
- PostgreSQL identifiers use lowercase snake_case.
- Java entities use PascalCase class names and camelCase attributes.

All primary keys use BIGINT identity columns.

## 3. Relational Tables

### 3.1 departments

| Column | Type | Constraints |
|---|---|---|
| department_id | BIGINT | PK, Identity |
| name | VARCHAR(100) | NOT NULL, UNIQUE |
| capacity | INTEGER | NOT NULL, CHECK > 0 |

### 3.2 employees

| Column | Type | Constraints |
|---|---|---|
| employee_id | BIGINT | PK, Identity |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | Nullable |
| email | VARCHAR(254) | NOT NULL, UNIQUE |
| title | VARCHAR(100) | Nullable |
| photograph_path | TEXT | Nullable |
| department | BIGINT | FK, NOT NULL |
| role | VARCHAR(20) | NOT NULL, DEFAULT USER |
| access_enabled | BOOLEAN | NOT NULL, DEFAULT FALSE |
| google_subject | VARCHAR(255) | UNIQUE, Nullable |
| token_version | INTEGER | NOT NULL, DEFAULT 0, CHECK >= 0 |

Foreign key: department references departments.department_id.

Role must be ADMIN or USER.

Employee email addresses must be normalized consistently and case-insensitively unique.

The role, access_enabled, google_subject and token_version attributes are extensions to the original Academic ERP UML.

### 3.3 domains

| Column | Type | Constraints |
|---|---|---|
| domain_id | BIGINT | PK, Identity |
| program | VARCHAR(100) | NOT NULL |
| batch | INTEGER | NOT NULL |
| capacity | INTEGER | NOT NULL, CHECK > 0 |
| qualification | TEXT | Nullable |

Composite UNIQUE constraint: (program, batch).

### 3.4 specialisation

| Column | Type | Constraints |
|---|---|---|
| specialisation_id | BIGINT | PK, Identity |
| code | VARCHAR(30) | NOT NULL, UNIQUE |
| name | VARCHAR(100) | NOT NULL |
| description | TEXT | Nullable |
| year | INTEGER | NOT NULL |
| credits_required | INTEGER | NOT NULL, CHECK > 0 |

### 3.5 organisations

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, Identity |
| name | VARCHAR(150) | NOT NULL |
| address | TEXT | Nullable |

### 3.6 placement

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, Identity |
| organisation | BIGINT | FK, NOT NULL |
| profile | VARCHAR(150) | NOT NULL |
| description | TEXT | Nullable |
| intake | INTEGER | NOT NULL, CHECK > 0 |
| minimum_grade | NUMERIC(4,2) | Nullable, CHECK between 0 and 10 |

Foreign key: organisation references organisations.id.

Maximum intake is mandatory and finite.

NULL minimum_grade represents no minimum grade restriction.

### 3.7 students

| Column | Type | Constraints |
|---|---|---|
| student_id | BIGINT | PK, Identity |
| roll_number | VARCHAR(30) | NOT NULL, UNIQUE |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | Nullable |
| email | VARCHAR(254) | NOT NULL, UNIQUE |
| photograph_path | TEXT | Nullable |
| cgpa | NUMERIC(4,2) | Nullable, CHECK between 0 and 10 |
| total_credits | INTEGER | NOT NULL, DEFAULT 0, CHECK >= 0 |
| graduation_year | INTEGER | NOT NULL |
| domain | BIGINT | FK, NOT NULL |
| specialisation | BIGINT | FK, Nullable |
| placement_id | BIGINT | FK, Nullable |

Foreign keys:

- domain references domains.domain_id.
- specialisation references specialisation.specialisation_id.
- placement_id references placement.id.

A NULL placement_id represents an unplaced student.

Student CGPA and specialisation may be unavailable.

Student email addresses must be normalized consistently and case-insensitively unique.

### 3.8 placement_filter

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, Identity |
| placement_id | BIGINT | FK, NOT NULL |
| specialisation | BIGINT | FK, Nullable |
| domain | BIGINT | FK, Nullable |

Foreign keys:

- placement_id references placement.id.
- specialisation references specialisation.specialisation_id.
- domain references domains.domain_id.

Additional constraints:

- Exactly one of domain and specialisation must be non-NULL.
- UNIQUE (placement_id, domain).
- UNIQUE (placement_id, specialisation).

The XOR constraint ensures every filter represents exactly one eligibility criterion.

No filter records for a criterion indicate unrestricted eligibility for that criterion.

### 3.9 placement_student

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, Identity |
| placement_id | BIGINT | FK, NOT NULL |
| student_id | BIGINT | FK, NOT NULL |
| cv_application | TEXT | Nullable |
| about | TEXT | Nullable |
| acceptance | VARCHAR(20) | NOT NULL, DEFAULT APPLIED |
| comments | TEXT | Nullable |
| date | DATE | NOT NULL, DEFAULT CURRENT_DATE |

Foreign keys:

- placement_id references placement.id.
- student_id references students.student_id.

Additional constraints:

- UNIQUE (placement_id, student_id).
- Acceptance must be APPLIED, SELECTED or NOT_SELECTED.
- A partial unique index on student_id for SELECTED applications enforces at most one selected placement per student.

NOT_APPLIED and academic eligibility are derived values and are not stored as application statuses.

## 4. Primary Key Strategy

All tables use BIGINT GENERATED BY DEFAULT AS IDENTITY primary keys.

JPA entities use Long identifiers and GenerationType.IDENTITY.

Explicit seed identifiers are permitted when necessary. Identity sequences must be synchronized after explicit identifier insertion.

## 5. Foreign Key Policies

All ten foreign key relationships use ON DELETE RESTRICT.

The application does not implement deletion of students, organisations, placement offers or other unrelated ERP records.

Restrictive deletion policies protect application and selection history.

Automatic cascading removal is not required.

## 6. Integrity Constraints

Database-level integrity includes:

- Primary keys.
- Foreign keys.
- Mandatory attributes.
- Unique employee and student email addresses.
- Unique student roll numbers.
- Unique specialisation codes.
- Unique program and batch combinations.
- Positive maximum placement intake.
- Valid CGPA and minimum grade ranges.
- Non-negative credits and token versions.
- Valid roles and application statuses.
- Placement filter XOR constraint.
- Non-duplicate placement filters.
- One application per student-placement pair.
- At most one selected application per student.

## 7. Cross-Table Business Integrity

The final placement association in students.placement_id must match the student's SELECTED application.

The number of SELECTED applications must not exceed placement.intake.

Only eligible applicants with APPLIED status may be selected.

Successful selection must:

1. Mark the selected application SELECTED.
2. Update the student's final placement.
3. Mark other pending applications NOT_SELECTED.

All modifications must execute within a single transaction.

Placement and student records must be locked consistently to prevent concurrent over-selection and multiple successful placements.

Cross-table and aggregate business rules are enforced through the transactional selection service.

Direct manual SQL updates must not bypass these business rules.

## 8. Index Design

Primary key and UNIQUE constraints provide supporting indexes automatically.

Additional indexes will support:

- employees.department.
- students.domain.
- students.specialisation.
- students.cgpa.
- students.placement_id.
- students.graduation_year.
- placement.organisation.
- placement_student.student_id.
- placement_student(placement_id, acceptance).

A partial unique index on placement_student.student_id where acceptance = SELECTED prevents multiple final selections.

Redundant indexes will be avoided.

## 9. Object-Relational Mapping

| Entity | Association | JPA Mapping | Optional |
|---|---|---|---|
| Employee | Department | ManyToOne | No |
| Placement | Organisation | ManyToOne | No |
| Student | Domain | ManyToOne | No |
| Student | Specialisation | ManyToOne | Yes |
| Student | Placement | ManyToOne | Yes |
| PlacementFilter | Placement | ManyToOne | No |
| PlacementFilter | Domain | ManyToOne | Yes |
| PlacementFilter | Specialisation | ManyToOne | Yes |
| PlacementStudent | Student | ManyToOne | No |
| PlacementStudent | Placement | ManyToOne | No |

Relationships will primarily use unidirectional child-to-parent mappings.

Lazy fetching will be used where appropriate.

Explicit JoinColumn annotations preserve the database column names.

Role and ApplicationStatus enums use EnumType.STRING.

CGPA and minimum grade use Java BigDecimal and PostgreSQL NUMERIC(4,2).

Application dates use Java LocalDate and PostgreSQL DATE.

## 10. Normalization

The relational schema avoids repeating groups, partial dependencies and inappropriate transitive dependencies.

Eligibility restrictions are represented by individual placement_filter records instead of comma-separated values.

Application-specific information is represented through placement_student.

Department, domain, specialisation and organisation information are stored in separate relations.

The final placement reference in students is retained from the supplied Academic ERP UML. Although the final placement can also be derived from the SELECTED application, this controlled cross-table redundancy is maintained consistently through transactional updates.

## 11. Derived Attributes

The following values are calculated rather than stored:

- Student full name.
- Academic eligibility.
- Eligibility reasons.
- Applicant count.
- Selected count.
- Remaining intake.
- Eligible student count.
- Placement full status.
- Selectable status.

## 12. Schema Implementation Strategy

The project uses a schema-first database implementation.

The SQL scripts are the authoritative schema definition.

Hibernate validates entity-schema compatibility using ddl-auto=validate.

Spring Data JPA and Hibernate perform application database operations.

Database implementation scripts:

- database/create_tables.sql
- database/alter_tables.sql
- database/insert_data.sql

Table creation and data insertion follow dependency order.

## 13. Design Assumptions and Limitations

- Only Use Case 8.6 and essential supporting functionality are implemented.
- Existing student CGPA and specialisation data are used.
- Domain matching uses the domain identifier and associated batch.
- Maximum intake is mandatory and finite.
- Domain and specialisation eligibility sets are independent.
- Application status and final placement are distinct but related.
- Employee authentication attributes extend the original UML.
- Cross-table business constraints are maintained through the transactional service.
- Database triggers are not introduced in the initial implementation.
- SQL seed data will represent functionality supplied by other ERP modules.

## 14. References

- Academic ERP UML Diagram.
- Academic ERP Project Usecases — Sections 8.4, 8.5 and 8.6.
- CSE513B ESD Project Deliverables.
- ConceptualDesign.md.
- BusinessRules.md.
- ExceptionHandling.md.
- ApplicationDesign.md.