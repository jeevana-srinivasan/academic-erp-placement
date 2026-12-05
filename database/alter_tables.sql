
-- ============================================================
-- Academic ERP - Placement Student Selection
-- Use Case 8.6
-- File: alter_tables.sql
-- Purpose: Add foreign keys, relationship constraints,
--          and database indexes
-- ============================================================


-- ============================================================
-- 1. FOREIGN KEY CONSTRAINTS
-- ============================================================


-- Employee belongs to a Department

ALTER TABLE employees
ADD CONSTRAINT fk_employees_department
FOREIGN KEY (department)
REFERENCES departments(department_id)
ON DELETE RESTRICT;


-- Placement belongs to an Organisation

ALTER TABLE placement
ADD CONSTRAINT fk_placement_organisation
FOREIGN KEY (organisation)
REFERENCES organisations(id)
ON DELETE RESTRICT;


-- Student belongs to a Domain

ALTER TABLE students
ADD CONSTRAINT fk_students_domain
FOREIGN KEY (domain)
REFERENCES domains(domain_id)
ON DELETE RESTRICT;


-- Student may have a Specialisation

ALTER TABLE students
ADD CONSTRAINT fk_students_specialisation
FOREIGN KEY (specialisation)
REFERENCES specialisation(specialisation_id)
ON DELETE RESTRICT;


-- Student may have one final Placement

ALTER TABLE students
ADD CONSTRAINT fk_students_placement
FOREIGN KEY (placement_id)
REFERENCES placement(id)
ON DELETE RESTRICT;


-- Placement filter belongs to a Placement

ALTER TABLE placement_filter
ADD CONSTRAINT fk_placement_filter_placement
FOREIGN KEY (placement_id)
REFERENCES placement(id)
ON DELETE RESTRICT;


-- Placement filter may reference a Domain

ALTER TABLE placement_filter
ADD CONSTRAINT fk_placement_filter_domain
FOREIGN KEY (domain)
REFERENCES domains(domain_id)
ON DELETE RESTRICT;


-- Placement filter may reference a Specialisation

ALTER TABLE placement_filter
ADD CONSTRAINT fk_placement_filter_specialisation
FOREIGN KEY (specialisation)
REFERENCES specialisation(specialisation_id)
ON DELETE RESTRICT;


-- Application belongs to a Placement

ALTER TABLE placement_student
ADD CONSTRAINT fk_placement_student_placement
FOREIGN KEY (placement_id)
REFERENCES placement(id)
ON DELETE RESTRICT;


-- Application belongs to a Student

ALTER TABLE placement_student
ADD CONSTRAINT fk_placement_student_student
FOREIGN KEY (student_id)
REFERENCES students(student_id)
ON DELETE RESTRICT;



-- ============================================================
-- 2. PLACEMENT FILTER CONSTRAINTS
-- ============================================================


-- Exactly one criterion must be specified:
-- either Domain or Specialisation, but not both.

ALTER TABLE placement_filter
ADD CONSTRAINT chk_placement_filter_xor
CHECK (
    (domain IS NOT NULL AND specialisation IS NULL)
    OR
    (domain IS NULL AND specialisation IS NOT NULL)
);


-- Prevent duplicate domain filters for the same placement.

ALTER TABLE placement_filter
ADD CONSTRAINT uq_placement_filter_domain
UNIQUE (placement_id, domain);


-- Prevent duplicate specialisation filters.

ALTER TABLE placement_filter
ADD CONSTRAINT uq_placement_filter_specialisation
UNIQUE (placement_id, specialisation);



-- ============================================================
-- 3. PLACEMENT APPLICATION CONSTRAINTS
-- ============================================================


-- A student can apply to a particular placement only once.

ALTER TABLE placement_student
ADD CONSTRAINT uq_placement_student_application
UNIQUE (placement_id, student_id);


-- A student can have at most one SELECTED application.
-- Other APPLIED and NOT_SELECTED applications are allowed.

CREATE UNIQUE INDEX uq_student_selected
ON placement_student (student_id)
WHERE acceptance = 'SELECTED';



-- ============================================================
-- 4. PERFORMANCE INDEXES
-- ============================================================


-- Employee department lookup

CREATE INDEX idx_employees_department
ON employees (department);


-- Student academic filters

CREATE INDEX idx_students_domain
ON students (domain);

CREATE INDEX idx_students_specialisation
ON students (specialisation);

CREATE INDEX idx_students_cgpa
ON students (cgpa);

CREATE INDEX idx_students_graduation_year
ON students (graduation_year);


-- Retrieve students by final placement

CREATE INDEX idx_students_placement
ON students (placement_id);


-- Retrieve offers from an organisation

CREATE INDEX idx_placement_organisation
ON placement (organisation);


-- Retrieve all applications belonging to a student

CREATE INDEX idx_placement_student_student
ON placement_student (student_id);


-- Retrieve applicants by offer and application status.
-- Also supports counting SELECTED applications.

CREATE INDEX idx_placement_student_status
ON placement_student (placement_id, acceptance);


-- ============================================================
-- END OF ALTER TABLE SCRIPT
-- ============================================================
