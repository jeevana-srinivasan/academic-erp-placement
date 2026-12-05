
-- ============================================================
-- Academic ERP - Placement Student Selection
-- File: verify_schema.sql
-- Purpose: Test database integrity constraints
-- All temporary test records are rolled back.
-- ============================================================

BEGIN;

DO $$
DECLARE
    v_org_id BIGINT;
    v_domain_id BIGINT;
    v_spec_id BIGINT;
    v_placement_id BIGINT;
    v_other_placement_id BIGINT;
    v_student_id BIGINT;
BEGIN

    -- --------------------------------------------------------
    -- Create temporary valid test records
    -- --------------------------------------------------------

    INSERT INTO organisations (name, address)
    VALUES ('Schema Test Organisation', 'Test address')
    RETURNING id INTO v_org_id;

    INSERT INTO domains (
        program,
        batch,
        capacity
    )
    VALUES ('Schema Test Domain', 2026, 10)
    RETURNING domain_id INTO v_domain_id;

    INSERT INTO specialisation (
        code,
        name,
        year,
        credits_required
    )
    VALUES (
        'SCHEMA_TEST',
        'Schema Test Specialisation',
        2026,
        20
    )
    RETURNING specialisation_id INTO v_spec_id;

    INSERT INTO placement (
        organisation,
        profile,
        intake,
        minimum_grade
    )
    VALUES (
        v_org_id,
        'Test Offer One',
        2,
        8.00
    )
    RETURNING id INTO v_placement_id;

    INSERT INTO placement (
        organisation,
        profile,
        intake,
        minimum_grade
    )
    VALUES (
        v_org_id,
        'Test Offer Two',
        1,
        7.50
    )
    RETURNING id INTO v_other_placement_id;

    INSERT INTO students (
        roll_number,
        first_name,
        email,
        cgpa,
        graduation_year,
        domain,
        specialisation
    )
    VALUES (
        'SCHEMA_TEST_STUDENT',
        'Test Student',
        'schema.test@example.com',
        9.00,
        2028,
        v_domain_id,
        v_spec_id
    )
    RETURNING student_id INTO v_student_id;

    RAISE NOTICE 'PASS: Valid records accepted';


    -- --------------------------------------------------------
    -- Test 1: Zero intake must be rejected
    -- --------------------------------------------------------

    BEGIN
        UPDATE placement
        SET intake = 0
        WHERE id = v_placement_id;

        RAISE EXCEPTION
            'FAIL: Zero intake was accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Zero intake rejected';
    END;


    -- --------------------------------------------------------
    -- Test 2: NULL intake must be rejected
    -- --------------------------------------------------------

    BEGIN
        UPDATE placement
        SET intake = NULL
        WHERE id = v_placement_id;

        RAISE EXCEPTION
            'FAIL: NULL intake was accepted';

    EXCEPTION
        WHEN not_null_violation THEN
            RAISE NOTICE
                'PASS: NULL intake rejected';
    END;


    -- --------------------------------------------------------
    -- Test 3: Invalid CGPA must be rejected
    -- --------------------------------------------------------

    BEGIN
        UPDATE students
        SET cgpa = 11.00
        WHERE student_id = v_student_id;

        RAISE EXCEPTION
            'FAIL: Invalid CGPA was accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Invalid CGPA rejected';
    END;


    -- --------------------------------------------------------
    -- Test 4: Invalid foreign key must be rejected
    -- --------------------------------------------------------

    BEGIN
        UPDATE students
        SET domain = -1
        WHERE student_id = v_student_id;

        RAISE EXCEPTION
            'FAIL: Invalid foreign key was accepted';

    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE
                'PASS: Invalid foreign key rejected';
    END;


    -- --------------------------------------------------------
    -- Test 5: Valid placement filter records
    -- --------------------------------------------------------

    INSERT INTO placement_filter (
        placement_id,
        domain
    )
    VALUES (
        v_placement_id,
        v_domain_id
    );

    INSERT INTO placement_filter (
        placement_id,
        specialisation
    )
    VALUES (
        v_placement_id,
        v_spec_id
    );

    RAISE NOTICE
        'PASS: Valid domain and specialisation filters accepted';


    -- --------------------------------------------------------
    -- Test 6: Both filter attributes NULL
    -- --------------------------------------------------------

    BEGIN
        INSERT INTO placement_filter (
            placement_id,
            domain,
            specialisation
        )
        VALUES (
            v_placement_id,
            NULL,
            NULL
        );

        RAISE EXCEPTION
            'FAIL: Empty placement filter was accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Empty placement filter rejected';
    END;


    -- --------------------------------------------------------
    -- Test 7: Both filter attributes populated
    -- --------------------------------------------------------

    BEGIN
        INSERT INTO placement_filter (
            placement_id,
            domain,
            specialisation
        )
        VALUES (
            v_other_placement_id,
            v_domain_id,
            v_spec_id
        );

        RAISE EXCEPTION
            'FAIL: Combined placement filter was accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Combined placement filter rejected';
    END;


    -- --------------------------------------------------------
    -- Test 8: Duplicate placement filter
    -- --------------------------------------------------------

    BEGIN
        INSERT INTO placement_filter (
            placement_id,
            domain
        )
        VALUES (
            v_placement_id,
            v_domain_id
        );

        RAISE EXCEPTION
            'FAIL: Duplicate placement filter was accepted';

    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE
                'PASS: Duplicate placement filter rejected';
    END;


    -- --------------------------------------------------------
    -- Test 9: Valid applications for multiple offers
    -- --------------------------------------------------------

    INSERT INTO placement_student (
        placement_id,
        student_id
    )
    VALUES (
        v_placement_id,
        v_student_id
    );

    INSERT INTO placement_student (
        placement_id,
        student_id
    )
    VALUES (
        v_other_placement_id,
        v_student_id
    );

    RAISE NOTICE
        'PASS: Multiple applications allowed';


    -- --------------------------------------------------------
    -- Test 10: Duplicate application
    -- --------------------------------------------------------

    BEGIN
        INSERT INTO placement_student (
            placement_id,
            student_id
        )
        VALUES (
            v_placement_id,
            v_student_id
        );

        RAISE EXCEPTION
            'FAIL: Duplicate application was accepted';

    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE
                'PASS: Duplicate application rejected';
    END;


    -- --------------------------------------------------------
    -- Test 11: Invalid application status
    -- --------------------------------------------------------

    BEGIN
        UPDATE placement_student
        SET acceptance = 'INVALID_STATUS'
        WHERE student_id = v_student_id;

        RAISE EXCEPTION
            'FAIL: Invalid application status was accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Invalid application status rejected';
    END;


    -- --------------------------------------------------------
    -- Test 12: Multiple selected offers must be rejected
    -- --------------------------------------------------------

    UPDATE placement_student
    SET acceptance = 'SELECTED'
    WHERE placement_id = v_placement_id
      AND student_id = v_student_id;

    UPDATE students
    SET placement_id = v_placement_id
    WHERE student_id = v_student_id;

    BEGIN
        UPDATE placement_student
        SET acceptance = 'SELECTED'
        WHERE placement_id = v_other_placement_id
          AND student_id = v_student_id;

        RAISE EXCEPTION
            'FAIL: Multiple selected placements were accepted';

    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE
                'PASS: Multiple selected placements rejected';
    END;


    -- --------------------------------------------------------
    -- Test 13: Referenced placement cannot be deleted
    -- --------------------------------------------------------

    
    BEGIN
        DELETE FROM placement
        WHERE id = v_placement_id;

        RAISE EXCEPTION
            'FAIL: Referenced placement was deleted';

    EXCEPTION
        WHEN foreign_key_violation OR restrict_violation THEN
            RAISE NOTICE
                'PASS: Referenced placement deletion rejected';
    END;

END;
$$;

-- Discard all temporary records.
ROLLBACK;
