
package com.academicerp.placement.service;

import com.academicerp.placement.dto.request.SelectStudentRequest;
import com.academicerp.placement.dto.response.SelectionResponse;

import com.academicerp.placement.enums.ApplicationStatus;
import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.exception.ApiException;

import com.academicerp.placement.repository.StudentRepository;
import com.academicerp.placement.repository.PlacementStudentRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SelectionServiceIntegrationTests {

    @Autowired
    private SelectionService selectionService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PlacementStudentRepository applicationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;


    // Safety check before any modifying test

    @BeforeEach
    void verifyTestDatabase() {

        String database = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        assertEquals(
                "academic_erp_placement_test",
                database,
                "Refusing to modify a non-test database"
        );
    }


    private SelectStudentRequest request(Long studentId) {

        return new SelectStudentRequest(
                studentId,
                "Selected during integration test"
        );
    }


    private void assertSelectionError(
            Long placementId,
            Long studentId,
            int expectedStatus,
            ErrorCode expectedCode
    ) {

        ApiException exception = assertThrows(

                ApiException.class,

                () -> selectionService.selectStudent(
                        placementId,
                        request(studentId)
                )
        );

        assertEquals(
                expectedStatus,
                exception.getStatus().value()
        );

        assertEquals(
                expectedCode,
                exception.getErrorCode()
        );
    }


    // TEST 1: Successful selection and all database updates

    @Test
    void shouldSelectStudentAndUpdateAllRelatedRecords() {

        SelectionResponse response =
                selectionService.selectStudent(
                        101L,
                        request(1L)
                );

        assertEquals(101L, response.getPlacementId());

        assertEquals(1L, response.getStudentId());

        assertEquals(
                ApplicationStatus.SELECTED,
                response.getApplicationStatus()
        );

        assertEquals(1L, response.getSelectedCount());

        assertEquals(2L, response.getRemainingIntake());

        assertEquals(2, response.getOtherApplicationsUpdated());


        // Clear cached entities and reread the database.

        entityManager.flush();
        entityManager.clear();


        Long finalPlacement = jdbcTemplate.queryForObject(

                """
                SELECT placement_id
                FROM students
                WHERE student_id = 1
                """,

                Long.class
        );

        assertEquals(101L, finalPlacement);


        String selectedStatus = jdbcTemplate.queryForObject(

                """
                SELECT acceptance
                FROM placement_student
                WHERE placement_id = 101
                  AND student_id = 1
                """,

                String.class
        );

        assertEquals("SELECTED", selectedStatus);


        List<String> otherStatuses =
                jdbcTemplate.queryForList(

                        """
                        SELECT acceptance
                        FROM placement_student
                        WHERE student_id = 1
                          AND placement_id IN (102, 106)
                        ORDER BY placement_id
                        """,

                        String.class
                );

        assertEquals(
                List.of("NOT_SELECTED", "NOT_SELECTED"),
                otherStatuses
        );


        String comments = jdbcTemplate.queryForObject(

                """
                SELECT comments
                FROM placement_student
                WHERE placement_id = 101
                  AND student_id = 1
                """,

                String.class
        );

        assertEquals(
                "Selected during integration test",
                comments
        );
    }


    // TEST 2: Eligible but has not applied

    @Test
    void shouldRejectStudentWhoHasNotApplied() {

        assertSelectionError(
                101L, 3L, 409,
                ErrorCode.STUDENT_NOT_APPLIED
        );
    }


    // TEST 3: Low CGPA

    @Test
    void shouldRejectStudentBelowMinimumCgpa() {

        assertSelectionError(
                101L, 4L, 422,
                ErrorCode.STUDENT_INELIGIBLE
        );
    }


    // TEST 4: Incorrect specialisation

    @Test
    void shouldRejectIncorrectSpecialisation() {

        assertSelectionError(
                101L, 5L, 422,
                ErrorCode.STUDENT_INELIGIBLE
        );
    }


    // TEST 5: Incorrect academic domain

    @Test
    void shouldRejectIncorrectDomain() {

        assertSelectionError(
                101L, 6L, 422,
                ErrorCode.STUDENT_INELIGIBLE
        );
    }


    // TEST 6: Already placed elsewhere

    @Test
    void shouldRejectStudentAlreadyPlacedElsewhere() {

        assertSelectionError(
                101L, 7L, 409,
                ErrorCode.STUDENT_ALREADY_PLACED
        );
    }


    // TEST 7: Duplicate selection

    @Test
    void shouldRejectDuplicateSelection() {

        assertSelectionError(
                102L, 7L, 409,
                ErrorCode.STUDENT_ALREADY_SELECTED
        );
    }


    // TEST 8: Missing CGPA

    @Test
    void shouldRejectMissingRequiredCgpa() {

        assertSelectionError(
                101L, 11L, 422,
                ErrorCode.STUDENT_INELIGIBLE
        );
    }


    // TEST 9: Missing specialisation

    @Test
    void shouldRejectMissingRequiredSpecialisation() {

        assertSelectionError(
                101L, 12L, 422,
                ErrorCode.STUDENT_INELIGIBLE
        );
    }


    // TEST 10: Placement intake full

    @Test
    void shouldRejectSelectionForFullPlacement() {

        assertSelectionError(
                104L, 2L, 409,
                ErrorCode.PLACEMENT_INTAKE_FULL
        );
    }


    // TEST 11: CGPA exactly equal to requirement

    @Test
    void shouldSelectStudentAtCgpaBoundary() {

        SelectionResponse response =
                selectionService.selectStudent(
                        101L,
                        request(14L)
                );

        assertEquals(
                ApplicationStatus.SELECTED,
                response.getApplicationStatus()
        );
    }


    // TEST 12: Unrestricted placement

    @Test
    void shouldSelectStudentForUnrestrictedOffer() {

        SelectionResponse response =
                selectionService.selectStudent(
                        105L,
                        request(15L)
                );

        assertEquals(
                ApplicationStatus.SELECTED,
                response.getApplicationStatus()
        );

        assertEquals(5L, response.getRemainingIntake());
    }


    // TEST 13: Missing student

    @Test
    void shouldRejectNonexistentStudent() {

        assertSelectionError(
                101L, 9999L, 404,
                ErrorCode.STUDENT_NOT_FOUND
        );
    }


    // TEST 14: Missing placement

    @Test
    void shouldRejectNonexistentPlacement() {

        assertSelectionError(
                9999L, 1L, 404,
                ErrorCode.PLACEMENT_NOT_FOUND
        );
    }


    // TEST 15: Invalid student ID

    @Test
    void shouldRejectInvalidStudentId() {

        assertSelectionError(
                101L, -1L, 400,
                ErrorCode.INVALID_REQUEST
        );
    }


    // TEST 16: Strict eligibility satisfied

    @Test
    void shouldSelectStudentForStrictEligibilityOffer() {

        SelectionResponse response =
                selectionService.selectStudent(
                        107L,
                        request(13L)
                );

        assertEquals(
                ApplicationStatus.SELECTED,
                response.getApplicationStatus()
        );

        assertEquals(1L, response.getRemainingIntake());
    }


    // TEST 17: Fill an offer to its maximum capacity

    @Test
    void shouldAllowSelectionUntilIntakeIsReached() {

        selectionService.selectStudent(
                101L,
                request(1L)
        );

        selectionService.selectStudent(
                101L,
                request(2L)
        );

        SelectionResponse response =
                selectionService.selectStudent(
                        101L,
                        request(8L)
                );

        assertEquals(3L, response.getSelectedCount());

        assertEquals(0L, response.getRemainingIntake());

        assertEquals(

                3L,

                applicationRepository
                        .countByPlacement_IdAndAcceptance(

                                101L,

                                ApplicationStatus.SELECTED
                        )
        );


        assertSelectionError(
                101L, 14L, 409,
                ErrorCode.PLACEMENT_INTAKE_FULL
        );
    }


    // TEST 18: Failed selection does not change records

    @Test
    void shouldPreserveRecordsWhenSelectionIsRejected() {

        assertSelectionError(
                101L, 4L, 422,
                ErrorCode.STUDENT_INELIGIBLE
        );

        assertNull(
                studentRepository
                        .findById(4L)
                        .orElseThrow()
                        .getPlacement()
        );

        assertEquals(

                ApplicationStatus.APPLIED,

                applicationRepository
                        .findByPlacement_IdAndStudent_StudentId(
                                101L,
                                4L
                        )
                        .orElseThrow()
                        .getAcceptance()
        );
    }

}
