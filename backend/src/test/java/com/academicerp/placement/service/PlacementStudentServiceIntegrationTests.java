
package com.academicerp.placement.service;

import com.academicerp.placement.dto.request.StudentFilterRequest;
import com.academicerp.placement.dto.response.*;

import com.academicerp.placement.enums.ApplicationStatusFilter;
import com.academicerp.placement.enums.StudentView;

import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class PlacementStudentServiceIntegrationTests {

    @Autowired
    private PlacementStudentService studentService;

    @Autowired
    private PlacementService placementService;


    private StudentFilterRequest defaultFilters() {

        return new StudentFilterRequest();
    }


    private List<Long> getStudentIds(
            List<PlacementStudentResponse> students
    ) {

        return students.stream()

                .map(
                        PlacementStudentResponse::getStudentId
                )

                .toList();
    }


    // TEST 1: All relevant students

    @Test
    void shouldRetrieveAllRelevantStudents() {

        List<PlacementStudentResponse> result =
                studentService.getStudents(
                        101L,
                        defaultFilters()
                );

        assertEquals(11, result.size());

        assertEquals(

                List.of(

                        1L, 2L, 3L, 4L, 5L,

                        6L, 7L, 8L, 11L, 12L, 14L
                ),

                getStudentIds(result)
        );
    }


    // TEST 2: Eligible student view

    @Test
    void shouldRetrieveOnlyEligibleStudents() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setView(StudentView.ELIGIBLE);

        List<PlacementStudentResponse> result =
                studentService.getStudents(
                        101L,
                        filters
                );

        assertEquals(6, result.size());

        assertTrue(
                result.stream().allMatch(
                        PlacementStudentResponse::isEligible
                )
        );
    }


    // TEST 3: Applicant view

    @Test
    void shouldRetrieveOnlyApplicants() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setView(StudentView.APPLICANTS);

        List<PlacementStudentResponse> result =
                studentService.getStudents(
                        101L,
                        filters
                );

        assertEquals(10, result.size());

        assertTrue(

                result.stream().noneMatch(

                        student ->

                                student.getApplicationStatus()

                                        == ApplicationStatusFilter.NOT_APPLIED
                )
        );
    }


    // TEST 4: Name search

    @Test
    void shouldSearchStudentNameIgnoringCase() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setSearch("ANANYA");

        assertEquals(

                List.of(1L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 5: Roll number search

    @Test
    void shouldSearchStudentRollNumber() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setSearch("demo003");

        assertEquals(

                List.of(3L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 6: Combined CGPA range

    @Test
    void shouldFilterStudentsByCgpaRange() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setMinCgpa(
                new BigDecimal("8.50")
        );

        filters.setMaxCgpa(
                new BigDecimal("9.00")
        );

        assertEquals(

                List.of(2L, 3L, 6L, 12L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 7: Academic domain filter

    @Test
    void shouldFilterByDomain() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setDomainId(1L);

        assertEquals(

                List.of(8L, 14L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 8: Specialisation filter

    @Test
    void shouldFilterBySpecialisation() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setSpecialisationId(2L);

        assertEquals(

                List.of(5L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 9: Student has not applied

    @Test
    void shouldFilterByNotAppliedStatus() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setApplicationStatus(
                ApplicationStatusFilter.NOT_APPLIED
        );

        List<PlacementStudentResponse> result =
                studentService.getStudents(
                        101L,
                        filters
                );

        assertEquals(
                List.of(3L),
                getStudentIds(result)
        );

        assertFalse(
                result.get(0).isSelectable()
        );
    }


    // TEST 10: Ineligible applicants

    @Test
    void shouldFilterIneligibleStudents() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setEligible(false);

        assertEquals(

                List.of(4L, 5L, 6L, 11L, 12L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 11: Already placed students

    @Test
    void shouldFilterPlacedStudents() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setPlaced(true);

        List<PlacementStudentResponse> result =
                studentService.getStudents(
                        101L,
                        filters
                );

        assertEquals(
                List.of(7L),
                getStudentIds(result)
        );

        assertFalse(
                result.get(0).isSelectable()
        );

        assertEquals(
                102L,
                result.get(0).getSelectedPlacementId()
        );
    }


    // TEST 12: Graduation year filter

    @Test
    void shouldFilterByGraduationYear() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setGraduationYear(2027);

        assertEquals(

                List.of(8L, 14L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 13: Combined filters

    @Test
    void shouldApplyMultipleFiltersTogether() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setView(StudentView.ELIGIBLE);

        filters.setMinCgpa(
                new BigDecimal("8.50")
        );

        filters.setPlaced(false);

        assertEquals(

                List.of(1L, 2L, 3L),

                getStudentIds(
                        studentService.getStudents(
                                101L,
                                filters
                        )
                )
        );
    }


    // TEST 14: Empty result

    @Test
    void shouldReturnEmptyListForUnmatchedSearch() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setSearch("NONEXISTENT_STUDENT");

        assertTrue(

                studentService.getStudents(
                        101L,
                        filters
                ).isEmpty()
        );
    }


    // TEST 15: Reversed CGPA range

    @Test
    void shouldRejectInvalidCgpaRange() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setMinCgpa(
                new BigDecimal("9.00")
        );

        filters.setMaxCgpa(
                new BigDecimal("7.00")
        );

        assertThrows(

                BadRequestException.class,

                () -> studentService.getStudents(
                        101L,
                        filters
                )
        );
    }


    // TEST 16: Unknown domain filter

    @Test
    void shouldRejectNonexistentDomainFilter() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setDomainId(9999L);

        assertThrows(

                BadRequestException.class,

                () -> studentService.getStudents(
                        101L,
                        filters
                )
        );
    }


    // TEST 17: Identify selectable students

    @Test
    void shouldIdentifyExactlyFourSelectableStudents() {

        List<Long> selectableStudents =

                studentService.getStudents(

                                101L,

                                defaultFilters()
                        )

                        .stream()

                        .filter(
                                PlacementStudentResponse::isSelectable
                        )

                        .map(
                                PlacementStudentResponse::getStudentId
                        )

                        .toList();

        assertEquals(

                List.of(1L, 2L, 8L, 14L),

                selectableStudents
        );
    }


    // TEST 18: Full intake prevents selection

    @Test
    void shouldPreventSelectionForFullPlacement() {

        StudentDetailResponse result =
                studentService.getStudentDetails(
                        104L,
                        2L
                );

        assertTrue(result.isEligible());

        assertFalse(result.isSelectable());

        assertTrue(

                result.getSelectionBlockingReasons()

                        .contains("Placement intake is full")
        );
    }


    // TEST 19: Retrieve eligible applicant details

    @Test
    void shouldRetrieveStudentApplicationDetails() {

        StudentDetailResponse result =
                studentService.getStudentDetails(
                        101L,
                        1L
                );

        assertEquals("Ananya Rao", result.getFullName());

        assertNotNull(result.getApplicationId());

        assertNotNull(result.getApplicationDate());

        assertNotNull(result.getAbout());

        assertEquals(

                ApplicationStatusFilter.APPLIED,

                result.getApplicationStatus()
        );

        assertTrue(result.isEligible());

        assertTrue(result.isSelectable());

        assertFalse(result.isCvAvailable());
    }


    // TEST 20: Eligible student without application

    @Test
    void shouldRetrieveEligibleNonApplicantDetails() {

        StudentDetailResponse result =
                studentService.getStudentDetails(
                        101L,
                        3L
                );

        assertTrue(result.isEligible());

        assertFalse(result.isSelectable());

        assertNull(result.getApplicationId());

        assertNull(result.getApplicationDate());

        assertEquals(

                ApplicationStatusFilter.NOT_APPLIED,

                result.getApplicationStatus()
        );
    }


    // TEST 21: Unrelated student details

    @Test
    void shouldRejectUnrelatedStudentDetails() {

        assertThrows(

                ResourceNotFoundException.class,

                () -> studentService.getStudentDetails(
                        101L,
                        15L
                )
        );
    }


    // TEST 22: Missing student

    @Test
    void shouldRejectNonexistentStudent() {

        assertThrows(

                ResourceNotFoundException.class,

                () -> studentService.getStudentDetails(
                        101L,
                        9999L
                )
        );
    }


    // TEST 23: Missing placement

    @Test
    void shouldRejectNonexistentPlacement() {

        assertThrows(

                ResourceNotFoundException.class,

                () -> studentService.getStudents(

                        9999L,

                        defaultFilters()
                )
        );
    }


    // TEST 24: Unrestricted offer eligibility

    @Test
    void shouldRetrieveAllStudentsForUnrestrictedOffer() {

        StudentFilterRequest filters =
                defaultFilters();

        filters.setView(StudentView.ELIGIBLE);

        List<PlacementStudentResponse> result =
                studentService.getStudents(
                        105L,
                        filters
                );

        assertEquals(15, result.size());

        assertTrue(

                result.stream().allMatch(
                        PlacementStudentResponse::isEligible
                )
        );
    }


    // TEST 25: Dashboard statistics from PostgreSQL

    @Test
    void shouldRetrieveCorrectPlacementStatistics() {

        PlacementDetailResponse result =
                placementService.getPlacementDetails(101L);

        assertEquals(10L, result.getApplicantCount());

        assertEquals(6L, result.getEligibleCount());

        assertEquals(0L, result.getSelectedCount());

        assertEquals(3L, result.getRemainingIntake());

        assertFalse(result.isIntakeFull());

        assertEquals(
                2,
                result.getAllowedDomains().size()
        );

        assertEquals(
                1,
                result.getAllowedSpecialisations().size()
        );
    }


    // TEST 26: All offers and aggregate capacity

    @Test
    void shouldRetrieveAllPlacementSummaries() {

        List<PlacementSummaryResponse> result =
                placementService.getAllPlacements();

        assertEquals(7, result.size());

        long totalSelected = result.stream()

                .mapToLong(
                        PlacementSummaryResponse::getSelectedCount
                )

                .sum();

        long totalRemaining = result.stream()

                .mapToLong(
                        PlacementSummaryResponse::getRemainingIntake
                )

                .sum();

        assertEquals(2L, totalSelected);

        assertEquals(20L, totalRemaining);
    }

}

