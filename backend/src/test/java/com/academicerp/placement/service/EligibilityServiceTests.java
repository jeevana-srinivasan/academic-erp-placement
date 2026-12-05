
package com.academicerp.placement.service;

import com.academicerp.placement.entity.Domain;
import com.academicerp.placement.entity.Specialisation;
import com.academicerp.placement.entity.Student;
import com.academicerp.placement.entity.Placement;
import com.academicerp.placement.entity.PlacementFilter;

import com.academicerp.placement.service.model.EligibilityCriteria;
import com.academicerp.placement.service.model.EligibilityResult;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityServiceTests {

    private final EligibilityService eligibilityService =
            new EligibilityService();


    // Common criteria for Cisco Network Engineer

    private final EligibilityCriteria ciscoCriteria =

            new EligibilityCriteria(

                    new BigDecimal("8.00"),

                    Set.of(1L, 2L),

                    Set.of(1L)
            );


    // --------------------------------------------------------
    // Helper methods
    // --------------------------------------------------------

    private Domain createDomain(Long id) {

        Domain domain = new Domain();

        domain.setDomainId(id);

        return domain;
    }


    private Specialisation createSpecialisation(Long id) {

        Specialisation specialisation =
                new Specialisation();

        specialisation.setSpecialisationId(id);

        return specialisation;
    }


    private Student createStudent(
            String cgpa,
            Long domainId,
            Long specialisationId
    ) {

        Student student = new Student();

        if (cgpa != null) {

            student.setCgpa(
                    new BigDecimal(cgpa)
            );
        }

        if (domainId != null) {

            student.setDomain(
                    createDomain(domainId)
            );
        }

        if (specialisationId != null) {

            student.setSpecialisation(
                    createSpecialisation(specialisationId)
            );
        }

        return student;
    }


    // --------------------------------------------------------
    // TEST 1: Student satisfies all criteria
    // --------------------------------------------------------

    @Test
    void shouldAcceptStudentSatisfyingAllCriteria() {

        Student student = createStudent(
                "9.20",
                2L,
                1L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertTrue(result.eligible());

        assertTrue(result.reasons().isEmpty());
    }


    // --------------------------------------------------------
    // TEST 2: CGPA equal to minimum grade
    // --------------------------------------------------------

    @Test
    void shouldAcceptCgpaEqualToMinimumGrade() {

        Student student = createStudent(
                "8.00",
                1L,
                1L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertTrue(result.eligible());
    }


    // --------------------------------------------------------
    // TEST 3: CGPA below minimum
    // --------------------------------------------------------

    @Test
    void shouldRejectStudentBelowMinimumGrade() {

        Student student = createStudent(
                "7.60",
                2L,
                1L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertEquals(1, result.reasons().size());

        assertEquals(

                "CGPA is below the minimum requirement of 8.00",

                result.reasons().get(0)
        );
    }


    // --------------------------------------------------------
    // TEST 4: Missing required CGPA
    // --------------------------------------------------------

    @Test
    void shouldRejectMissingCgpaWhenRequired() {

        Student student = createStudent(
                null,
                2L,
                1L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertTrue(
                result.reasons().contains(
                        "Student CGPA is unavailable"
                )
        );
    }


    // --------------------------------------------------------
    // TEST 5: Both accepted domains are valid
    // --------------------------------------------------------

    @Test
    void shouldAcceptAnyAllowedDomain() {

        Student firstStudent = createStudent(
                "9.00",
                1L,
                1L
        );

        Student secondStudent = createStudent(
                "9.00",
                2L,
                1L
        );

        assertTrue(
                eligibilityService.evaluate(
                        firstStudent,
                        ciscoCriteria
                ).eligible()
        );

        assertTrue(
                eligibilityService.evaluate(
                        secondStudent,
                        ciscoCriteria
                ).eligible()
        );
    }


    // --------------------------------------------------------
    // TEST 6: Incorrect domain
    // --------------------------------------------------------

    @Test
    void shouldRejectUnacceptedDomain() {

        Student student = createStudent(
                "8.90",
                3L,
                1L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertTrue(
                result.reasons().contains(
                        "Student domain is not accepted for this placement"
                )
        );
    }


    // --------------------------------------------------------
    // TEST 7: Missing domain
    // --------------------------------------------------------

    @Test
    void shouldRejectMissingRequiredDomain() {

        Student student = createStudent(
                "9.00",
                null,
                1L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertTrue(
                result.reasons().contains(
                        "Student domain is unavailable"
                )
        );
    }


    // --------------------------------------------------------
    // TEST 8: Incorrect specialisation
    // --------------------------------------------------------

    @Test
    void shouldRejectUnacceptedSpecialisation() {

        Student student = createStudent(
                "9.10",
                2L,
                2L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertTrue(
                result.reasons().contains(
                        "Student specialisation is not accepted for this placement"
                )
        );
    }


    // --------------------------------------------------------
    // TEST 9: Missing required specialisation
    // --------------------------------------------------------

    @Test
    void shouldRejectMissingRequiredSpecialisation() {

        Student student = createStudent(
                "8.60",
                2L,
                null
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertTrue(
                result.reasons().contains(
                        "Student specialisation is unavailable"
                )
        );
    }


    // --------------------------------------------------------
    // TEST 10: Multiple allowed specialisations
    // --------------------------------------------------------

    @Test
    void shouldAcceptAnyAllowedSpecialisation() {

        EligibilityCriteria criteria =
                new EligibilityCriteria(

                        new BigDecimal("7.50"),

                        Set.of(1L, 2L),

                        Set.of(1L, 2L)
                );

        Student firstStudent = createStudent(
                "9.00",
                2L,
                1L
        );

        Student secondStudent = createStudent(
                "9.00",
                2L,
                2L
        );

        assertTrue(

                eligibilityService.evaluate(
                        firstStudent,
                        criteria
                ).eligible()
        );

        assertTrue(

                eligibilityService.evaluate(
                        secondStudent,
                        criteria
                ).eligible()
        );
    }


    // --------------------------------------------------------
    // TEST 11: No minimum grade requirement
    // --------------------------------------------------------

    @Test
    void shouldAcceptMissingCgpaWhenGradeIsUnrestricted() {

        EligibilityCriteria criteria =
                new EligibilityCriteria(

                        null,

                        Set.of(1L, 2L),

                        Set.of(1L)
                );

        Student student = createStudent(
                null,
                2L,
                1L
        );

        assertTrue(

                eligibilityService.evaluate(
                        student,
                        criteria
                ).eligible()
        );
    }


    // --------------------------------------------------------
    // TEST 12: No domain restrictions
    // --------------------------------------------------------

    @Test
    void shouldAcceptAnyDomainWhenUnrestricted() {

        EligibilityCriteria criteria =
                new EligibilityCriteria(

                        new BigDecimal("8.00"),

                        Set.of(),

                        Set.of(1L)
                );

        Student student = createStudent(
                "9.00",
                4L,
                1L
        );

        assertTrue(

                eligibilityService.evaluate(
                        student,
                        criteria
                ).eligible()
        );
    }


    // --------------------------------------------------------
    // TEST 13: No specialisation restrictions
    // --------------------------------------------------------

    @Test
    void shouldAcceptMissingSpecialisationWhenUnrestricted() {

        EligibilityCriteria criteria =
                new EligibilityCriteria(

                        new BigDecimal("8.00"),

                        Set.of(1L, 2L),

                        Set.of()
                );

        Student student = createStudent(
                "9.00",
                2L,
                null
        );

        assertTrue(

                eligibilityService.evaluate(
                        student,
                        criteria
                ).eligible()
        );
    }


    // --------------------------------------------------------
    // TEST 14: Fully unrestricted placement
    // --------------------------------------------------------

    @Test
    void shouldAcceptStudentForUnrestrictedPlacement() {

        EligibilityCriteria criteria =
                new EligibilityCriteria(

                        null,

                        Set.of(),

                        Set.of()
                );

        Student student = createStudent(
                null,
                3L,
                null
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        criteria
                );

        assertTrue(result.eligible());

        assertTrue(result.reasons().isEmpty());
    }


    // --------------------------------------------------------
    // TEST 15: Report all failed criteria
    // --------------------------------------------------------

    @Test
    void shouldReportAllFailedCriteria() {

        Student student = createStudent(
                "7.00",
                3L,
                2L
        );

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertFalse(result.eligible());

        assertEquals(3, result.reasons().size());

        assertEquals(

                List.of(

                        "CGPA is below the minimum requirement of 8.00",

                        "Student domain is not accepted for this placement",

                        "Student specialisation is not accepted for this placement"

                ),

                result.reasons()
        );
    }


    // --------------------------------------------------------
    // TEST 16: Construct criteria from placement filters
    // --------------------------------------------------------

    @Test
    void shouldBuildCriteriaFromPlacementFilters() {

        Placement placement = new Placement();

        placement.setMinimumGrade(
                new BigDecimal("8.00")
        );

        PlacementFilter firstFilter =
                new PlacementFilter();

        firstFilter.setPlacement(placement);

        firstFilter.setDomain(
                createDomain(1L)
        );


        PlacementFilter secondFilter =
                new PlacementFilter();

        secondFilter.setPlacement(placement);

        secondFilter.setDomain(
                createDomain(2L)
        );


        PlacementFilter thirdFilter =
                new PlacementFilter();

        thirdFilter.setPlacement(placement);

        thirdFilter.setSpecialisation(
                createSpecialisation(1L)
        );


        EligibilityCriteria result =
                eligibilityService.buildCriteria(

                        placement,

                        List.of(
                                firstFilter,
                                secondFilter,
                                thirdFilter
                        )
                );

        assertEquals(

                new BigDecimal("8.00"),

                result.minimumGrade()
        );

        assertEquals(

                Set.of(1L, 2L),

                result.allowedDomainIds()
        );

        assertEquals(

                Set.of(1L),

                result.allowedSpecialisationIds()
        );
    }


    // --------------------------------------------------------
    // TEST 17: Build unrestricted criteria
    // --------------------------------------------------------

    @Test
    void shouldBuildUnrestrictedCriteria() {

        Placement placement = new Placement();

        placement.setMinimumGrade(null);

        EligibilityCriteria result =
                eligibilityService.buildCriteria(
                        placement,
                        List.of()
                );

        assertNull(result.minimumGrade());

        assertTrue(
                result.allowedDomainIds().isEmpty()
        );

        assertTrue(
                result.allowedSpecialisationIds().isEmpty()
        );
    }


    // --------------------------------------------------------
    // TEST 18: Academic eligibility independent of placement
    // --------------------------------------------------------

    @Test
    void shouldEvaluateAlreadyPlacedStudentAcademically() {

        Student student = createStudent(
                "9.40",
                2L,
                1L
        );

        Placement previousPlacement =
                new Placement();

        previousPlacement.setId(102L);

        student.setPlacement(previousPlacement);

        EligibilityResult result =
                eligibilityService.evaluate(
                        student,
                        ciscoCriteria
                );

        assertTrue(result.eligible());
    }

}

