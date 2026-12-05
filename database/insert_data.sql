
-- ============================================================
-- Academic ERP - Placement Student Selection
-- Use Case 8.6
-- File: insert_data.sql
-- Purpose: Insert synthetic demonstration data
-- ============================================================


-- ============================================================
-- 0. SAFETY CHECK
-- Seed data must only be inserted into an empty project schema.
-- ============================================================

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM departments)
    OR EXISTS (SELECT 1 FROM employees)
    OR EXISTS (SELECT 1 FROM domains)
    OR EXISTS (SELECT 1 FROM specialisation)
    OR EXISTS (SELECT 1 FROM organisations)
    OR EXISTS (SELECT 1 FROM placement)
    OR EXISTS (SELECT 1 FROM students)
    OR EXISTS (SELECT 1 FROM placement_filter)
    OR EXISTS (SELECT 1 FROM placement_student)
    THEN
        RAISE EXCEPTION
            'Seed data requires empty application tables';
    END IF;
END;
$$;


-- ============================================================
-- 1. DEPARTMENTS
-- ============================================================

INSERT INTO departments (
    department_id, name, capacity
)
VALUES
    (1, 'Administration', 10),
    (2, 'Outreach', 20),
    (3, 'Accounts', 15);


-- ============================================================
-- 2. EMPLOYEES
-- Placeholder emails will be configured locally for OAuth.
-- ============================================================

INSERT INTO employees (
    employee_id,
    first_name,
    last_name,
    email,
    title,
    department,
    role,
    access_enabled
)
VALUES
    (
        1, 'Portal', 'Admin',
        'admin@example.com',
        'Administrator',
        1, 'ADMIN', TRUE
    ),
    (
        2, 'Outreach', 'Employee',
        'outreach@example.com',
        'Placement Officer',
        2, 'USER', TRUE
    ),
    (
        3, 'Meera', 'Sharma',
        'meera@example.com',
        'Outreach Coordinator',
        2, 'USER', FALSE
    ),
    (
        4, 'Arjun', 'Rao',
        'arjun.accounts@example.com',
        'Accounts Officer',
        3, 'USER', FALSE
    ),
    (
        5, 'Kavya', 'Singh',
        'kavya@example.com',
        'Placement Coordinator',
        2, 'USER', TRUE
    );


-- ============================================================
-- 3. DOMAINS
-- ============================================================

INSERT INTO domains (
    domain_id,
    program,
    batch,
    capacity,
    qualification
)
VALUES
    (
        1, 'M.Tech CSE', 2025, 150,
        'Bachelor degree in a relevant discipline'
    ),
    (
        2, 'M.Tech CSE', 2026, 150,
        'Bachelor degree in a relevant discipline'
    ),
    (
        3, 'iMTech ECE', 2023, 120,
        'Higher secondary qualification'
    ),
    (
        4, 'iMTech CSE', 2023, 120,
        'Higher secondary qualification'
    );


-- ============================================================
-- 4. SPECIALISATIONS
-- ============================================================

INSERT INTO specialisation (
    specialisation_id,
    code,
    name,
    description,
    year,
    credits_required
)
VALUES
    (
        1, 'TS', 'Theory & Systems',
        'Algorithms, networks, operating systems and systems',
        2026, 20
    ),
    (
        2, 'DS', 'Data Science',
        'Data analysis, statistics and machine learning',
        2026, 20
    ),
    (
        3, 'AI', 'Artificial Intelligence',
        'Artificial intelligence and intelligent systems',
        2026, 20
    );


-- ============================================================
-- 5. ORGANISATIONS
-- Synthetic recruitment examples.
-- ============================================================

INSERT INTO organisations (
    id, name, address
)
VALUES
    (1, 'Cisco', 'Bengaluru, Karnataka'),
    (2, 'Microsoft', 'Hyderabad, Telangana'),
    (3, 'Google', 'Bengaluru, Karnataka'),
    (4, 'IBM', 'Bengaluru, Karnataka'),
    (5, 'Infosys', 'Bengaluru, Karnataka');


-- ============================================================
-- 6. PLACEMENT OFFERS
-- ============================================================

INSERT INTO placement (
    id,
    organisation,
    profile,
    description,
    intake,
    minimum_grade
)
VALUES
    (
        101, 1, 'Network Engineer',
        'Network infrastructure and troubleshooting',
        3, 8.00
    ),
    (
        102, 2, 'Cloud Engineer',
        'Cloud platforms and infrastructure',
        4, 7.50
    ),
    (
        103, 3, 'Software Engineer',
        'Software design and development',
        5, 8.50
    ),
    (
        104, 4, 'Security Analyst',
        'Security monitoring and incident analysis',
        1, 7.00
    ),
    (
        105, 5, 'Systems Engineer',
        'General systems engineering role',
        6, NULL
    ),
    (
        106, 1, 'Security Engineer',
        'Network security and infrastructure protection',
        1, 8.00
    ),
    (
        107, 3, 'Data Scientist',
        'Statistical analysis and machine learning',
        2, 9.00
    );


-- ============================================================
-- 7. STUDENTS
-- ============================================================

INSERT INTO students (
    student_id,
    roll_number,
    first_name,
    last_name,
    email,
    cgpa,
    total_credits,
    graduation_year,
    domain,
    specialisation,
    placement_id
)
VALUES

    -- Eligible applicant
    (
        1, 'DEMO001', 'Ananya', 'Rao',
        'ananya@example.com',
        9.20, 32, 2028, 2, 1, NULL
    ),

    -- Eligible applicant
    (
        2, 'DEMO002', 'Rahul', 'Kumar',
        'rahul@example.com',
        8.70, 32, 2028, 2, 1, NULL
    ),

    -- Eligible but has not applied for offer 101
    (
        3, 'DEMO003', 'Priya', 'Shah',
        'priya@example.com',
        8.50, 32, 2028, 2, 1, NULL
    ),

    -- Below minimum CGPA
    (
        4, 'DEMO004', 'Arjun', 'Das',
        'arjun.das@example.com',
        7.60, 32, 2028, 2, 1, NULL
    ),

    -- Incorrect specialisation for offer 101
    (
        5, 'DEMO005', 'Sneha', 'Reddy',
        'sneha@example.com',
        9.10, 32, 2028, 2, 2, NULL
    ),

    -- Incorrect domain for offer 101
    (
        6, 'DEMO006', 'Kiran', 'Pai',
        'kiran@example.com',
        8.90, 120, 2028, 3, 1, NULL
    ),

    -- Already selected for another offer
    (
        7, 'DEMO007', 'Nisha', 'Gupta',
        'nisha@example.com',
        9.40, 32, 2028, 2, 1, 102
    ),

    -- Eligible applicant from another batch
    (
        8, 'DEMO008', 'Vikram', 'Jain',
        'vikram@example.com',
        8.20, 64, 2027, 1, 1, NULL
    ),

    -- Different academic program
    (
        9, 'DEMO009', 'Divya', 'Menon',
        'divya@example.com',
        8.80, 120, 2028, 4, 3, NULL
    ),

    -- Selected student occupying offer 104
    (
        10, 'DEMO010', 'Aditya', 'Joshi',
        'aditya@example.com',
        7.80, 64, 2027, 1, 2, 104
    ),

    -- CGPA unavailable
    (
        11, 'DEMO011', 'Riya', 'Patel',
        'riya@example.com',
        NULL, 0, 2028, 2, 1, NULL
    ),

    -- Specialisation unavailable
    (
        12, 'DEMO012', 'Harish', 'Bhat',
        'harish@example.com',
        8.60, 32, 2028, 2, NULL, NULL
    ),

    -- Eligible for Data Scientist offer
    (
        13, 'DEMO013', 'Neha', 'Verma',
        'neha@example.com',
        9.60, 32, 2028, 2, 2, NULL
    ),

    -- CGPA exactly equal to minimum threshold
    (
        14, 'DEMO014', 'Rohit', 'Shetty',
        'rohit@example.com',
        8.00, 64, 2027, 1, 1, NULL
    ),

    -- Eligible only for suitable unrestricted offers
    (
        15, 'DEMO015', 'Ishita', 'Roy',
        'ishita@example.com',
        6.50, 120, 2028, 3, NULL, NULL
    );


-- ============================================================
-- 8. PLACEMENT FILTERS
--
-- Each row contains exactly one criterion:
-- domain OR specialisation.
-- ============================================================

INSERT INTO placement_filter (
    placement_id,
    domain,
    specialisation
)
VALUES

    -- 101: Cisco Network Engineer
    (101, 1, NULL),
    (101, 2, NULL),
    (101, NULL, 1),

    -- 102: Microsoft Cloud Engineer
    (102, 1, NULL),
    (102, 2, NULL),
    (102, NULL, 1),
    (102, NULL, 2),

    -- 103: Google Software Engineer
    (103, 1, NULL),
    (103, 2, NULL),
    (103, 4, NULL),

    -- 104: No domain or specialisation restrictions

    -- 105: No academic restrictions

    -- 106: Cisco Security Engineer
    (106, 1, NULL),
    (106, 2, NULL),
    (106, NULL, 1),

    -- 107: Google Data Scientist
    (107, 2, NULL),
    (107, NULL, 2);


-- ============================================================
-- 9. STUDENT APPLICATIONS
--
-- CV references are initially NULL.
-- Sample CV files will be added during implementation.
-- ============================================================

INSERT INTO placement_student (
    placement_id,
    student_id,
    cv_application,
    about,
    acceptance,
    comments,
    date
)
VALUES

    -- Offer 101: Primary demonstration

    (101, 1, NULL,
     'Interested in computer networks',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 2, NULL,
     'Interested in network infrastructure',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 4, NULL,
     'Interested in network engineering',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 5, NULL,
     'Interested in networking technologies',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 6, NULL,
     'Interested in communication networks',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 7, NULL,
     'Interested in network engineering',
     'NOT_SELECTED',
     'Student already selected for another offer',
     CURRENT_DATE),

    (101, 8, NULL,
     'Interested in infrastructure management',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 11, NULL,
     'Interested in networking',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 12, NULL,
     'Interested in systems and networking',
     'APPLIED', NULL, CURRENT_DATE),

    (101, 14, NULL,
     'Interested in enterprise networking',
     'APPLIED', NULL, CURRENT_DATE),


    -- Offer 102: Cloud Engineer

    (102, 1, NULL,
     'Interested in cloud infrastructure',
     'APPLIED', NULL, CURRENT_DATE),

    (102, 5, NULL,
     'Interested in cloud analytics',
     'APPLIED', NULL, CURRENT_DATE),

    (102, 7, NULL,
     'Interested in cloud engineering',
     'SELECTED',
     'Selected after application review',
     CURRENT_DATE),


    -- Offer 103: Software Engineer

    (103, 3, NULL,
     'Interested in software engineering',
     'APPLIED', NULL, CURRENT_DATE),

    (103, 9, NULL,
     'Interested in software development',
     'APPLIED', NULL, CURRENT_DATE),


    -- Offer 104: Intake already full

    (104, 10, NULL,
     'Interested in cybersecurity',
     'SELECTED',
     'Selected after application review',
     CURRENT_DATE),

    (104, 2, NULL,
     'Interested in security monitoring',
     'APPLIED', NULL, CURRENT_DATE),


    -- Offer 105: No academic restrictions

    (105, 15, NULL,
     'Interested in general systems engineering',
     'APPLIED', NULL, CURRENT_DATE),


    -- Offer 106: One available slot, two eligible applicants

    (106, 1, NULL,
     'Interested in network security',
     'APPLIED', NULL, CURRENT_DATE),

    (106, 2, NULL,
     'Interested in cybersecurity',
     'APPLIED', NULL, CURRENT_DATE),


    -- Offer 107: Data Scientist

    (107, 13, NULL,
     'Interested in data science and machine learning',
     'APPLIED', NULL, CURRENT_DATE);


-- ============================================================
-- 10. SYNCHRONIZE IDENTITY SEQUENCES
--
-- Explicit IDs were used in the reference tables.
-- Ensure future generated IDs do not collide.
-- ============================================================

SELECT setval(
    pg_get_serial_sequence('departments', 'department_id'),
    (SELECT MAX(department_id) FROM departments)
);

SELECT setval(
    pg_get_serial_sequence('employees', 'employee_id'),
    (SELECT MAX(employee_id) FROM employees)
);

SELECT setval(
    pg_get_serial_sequence('domains', 'domain_id'),
    (SELECT MAX(domain_id) FROM domains)
);

SELECT setval(
    pg_get_serial_sequence(
        'specialisation', 'specialisation_id'
    ),
    (SELECT MAX(specialisation_id) FROM specialisation)
);

SELECT setval(
    pg_get_serial_sequence('organisations', 'id'),
    (SELECT MAX(id) FROM organisations)
);

SELECT setval(
    pg_get_serial_sequence('placement', 'id'),
    (SELECT MAX(id) FROM placement)
);

SELECT setval(
    pg_get_serial_sequence('students', 'student_id'),
    (SELECT MAX(student_id) FROM students)
);


-- ============================================================
-- END OF SEED DATA SCRIPT
-- ============================================================
