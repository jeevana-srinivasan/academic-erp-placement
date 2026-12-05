
-- ============================================================
-- Academic ERP - Placement Student Selection
-- File: verify_seed_data.sql
-- Purpose: Verify the initial synthetic demonstration dataset
-- Run immediately after initial seed insertion.
-- ============================================================

DO $$
BEGIN

    -- Check all expected record counts

    IF (SELECT COUNT(*) FROM departments) <> 3
    OR (SELECT COUNT(*) FROM employees) <> 5
    OR (SELECT COUNT(*) FROM domains) <> 4
    OR (SELECT COUNT(*) FROM specialisation) <> 3
    OR (SELECT COUNT(*) FROM organisations) <> 5
    OR (SELECT COUNT(*) FROM placement) <> 7
    OR (SELECT COUNT(*) FROM students) <> 15
    OR (SELECT COUNT(*) FROM placement_filter) <> 15
    OR (SELECT COUNT(*) FROM placement_student) <> 21
    THEN
        RAISE EXCEPTION
            'FAIL: Unexpected seed record counts';
    END IF;

    RAISE NOTICE
        'PASS: All seed record counts correct';


    -- Verify enabled Admin

    IF NOT EXISTS (
        SELECT 1
        FROM employees
        WHERE employee_id = 1
          AND role = 'ADMIN'
          AND access_enabled = TRUE
    ) THEN
        RAISE EXCEPTION
            'FAIL: Enabled Admin is missing';
    END IF;

    RAISE NOTICE
        'PASS: Admin account configured';


    -- Verify authorized Outreach employee

    IF NOT EXISTS (
        SELECT 1
        FROM employees e
        JOIN departments d
            ON d.department_id = e.department
        WHERE e.employee_id = 2
          AND e.role = 'USER'
          AND e.access_enabled = TRUE
          AND d.name = 'Outreach'
    ) THEN
        RAISE EXCEPTION
            'FAIL: Authorized Outreach employee missing';
    END IF;

    RAISE NOTICE
        'PASS: Authorized Outreach employee configured';


    -- Verify selected student count

    IF (
        SELECT COUNT(*)
        FROM placement_student
        WHERE acceptance = 'SELECTED'
    ) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Unexpected selected student count';
    END IF;

    RAISE NOTICE
        'PASS: Two existing selected applications';


    -- Verify final placement consistency

    IF EXISTS (
        SELECT 1
        FROM students s
        LEFT JOIN placement_student ps
            ON ps.student_id = s.student_id
           AND ps.acceptance = 'SELECTED'
        WHERE s.placement_id
              IS DISTINCT FROM ps.placement_id
    ) THEN
        RAISE EXCEPTION
            'FAIL: Inconsistent final placement records';
    END IF;

    RAISE NOTICE
        'PASS: Final placement records are consistent';


    -- Verify maximum intake

    IF EXISTS (
        SELECT p.id
        FROM placement p
        JOIN placement_student ps
            ON ps.placement_id = p.id
           AND ps.acceptance = 'SELECTED'
        GROUP BY p.id, p.intake
        HAVING COUNT(ps.id) > p.intake
    ) THEN
        RAISE EXCEPTION
            'FAIL: Placement intake exceeded';
    END IF;

    RAISE NOTICE
        'PASS: No placement exceeds maximum intake';


    -- Verify no pending applications for placed students

    IF EXISTS (
        SELECT 1
        FROM students s
        JOIN placement_student ps
            ON ps.student_id = s.student_id
        WHERE s.placement_id IS NOT NULL
          AND ps.acceptance = 'APPLIED'
    ) THEN
        RAISE EXCEPTION
            'FAIL: Placed student has pending application';
    END IF;

    RAISE NOTICE
        'PASS: Placed students have no pending applications';


    -- Verify full intake scenario

    IF NOT EXISTS (
        SELECT p.id
        FROM placement p
        JOIN placement_student ps
            ON ps.placement_id = p.id
           AND ps.acceptance = 'SELECTED'
        WHERE p.id = 104
        GROUP BY p.id, p.intake
        HAVING COUNT(ps.id) = p.intake
    ) THEN
        RAISE EXCEPTION
            'FAIL: Full intake scenario missing';
    END IF;

    RAISE NOTICE
        'PASS: Full intake scenario available';


    -- Verify unrestricted academic eligibility scenario

    IF NOT EXISTS (
        SELECT 1
        FROM placement p
        WHERE p.id = 105
          AND p.minimum_grade IS NULL
          AND NOT EXISTS (
              SELECT 1
              FROM placement_filter pf
              WHERE pf.placement_id = p.id
          )
    ) THEN
        RAISE EXCEPTION
            'FAIL: Unrestricted offer scenario missing';
    END IF;

    RAISE NOTICE
        'PASS: Unrestricted offer scenario available';


    -- Verify concurrent selection scenario

    IF NOT EXISTS (
        SELECT 1
        FROM placement p
        WHERE p.id = 106
          AND p.intake = 1
          AND NOT EXISTS (
              SELECT 1
              FROM placement_student ps
              WHERE ps.placement_id = p.id
                AND ps.acceptance = 'SELECTED'
          )
          AND (
              SELECT COUNT(*)
              FROM placement_student ps
              WHERE ps.placement_id = p.id
                AND ps.acceptance = 'APPLIED'
          ) = 2
    ) THEN
        RAISE EXCEPTION
            'FAIL: Concurrent selection scenario missing';
    END IF;

    RAISE NOTICE
        'PASS: Concurrent selection scenario available';


    RAISE NOTICE
        'ALL SEED DATA VERIFICATION TESTS PASSED';

END;
$$;
