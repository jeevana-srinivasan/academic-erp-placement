
package com.academicerp.placement.service;

import com.academicerp.placement.entity.*;
import com.academicerp.placement.enums.ApplicationStatus;

import com.academicerp.placement.service.model.EligibilityResult;
import com.academicerp.placement.service.model.SelectionAvailability;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SelectionPolicyServiceTests {

    private final SelectionPolicyService service =
            new SelectionPolicyService();

    private Student student;

    private Placement placement;

    private PlacementStudent application;

    private EligibilityResult eligible;


    @BeforeEach
    void setUp() {

        student = new Student();
        student.setStudentId(1L);

        placement = new Placement();
        placement.setId(101L);

        application = new PlacementStudent();

        application.setStudent(student);

        application.setPlacement(placement);

        application.setAcceptance(
                ApplicationStatus.APPLIED
        );

        eligible =
                new EligibilityResult(
                        true,
                        List.of()
                );
    }


    // TEST 1: All conditions satisfied

    @Test
    void shouldAllowEligiblePendingApplicant() {

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        application,

                        eligible,

                        3
                );

        assertTrue(result.selectable());

        assertTrue(result.blockingReasons().isEmpty());
    }


    // TEST 2: Student has not applied

    @Test
    void shouldRejectStudentWithoutApplication() {

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        null,

                        eligible,

                        3
                );

        assertFalse(result.selectable());

        assertTrue(
                result.blockingReasons().contains(
                        "Student has not applied for this placement"
                )
        );
    }


    // TEST 3: Academically ineligible applicant

    @Test
    void shouldRejectIneligibleApplicant() {

        EligibilityResult ineligible =
                new EligibilityResult(

                        false,

                        List.of("CGPA below minimum")
                );

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        application,

                        ineligible,

                        3
                );

        assertFalse(result.selectable());

        assertTrue(
                result.blockingReasons().contains(
                        "Student does not satisfy academic eligibility"
                )
        );
    }


    // TEST 4: Already selected for same offer

    @Test
    void shouldRejectDuplicateSelection() {

        student.setPlacement(placement);

        application.setAcceptance(
                ApplicationStatus.SELECTED
        );

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        application,

                        eligible,

                        2
                );

        assertFalse(result.selectable());

        assertTrue(
                result.blockingReasons().contains(
                        "Student is already selected for this placement"
                )
        );
    }


    // TEST 5: Student placed elsewhere

    @Test
    void shouldRejectAlreadyPlacedStudent() {

        Placement otherPlacement =
                new Placement();

        otherPlacement.setId(102L);

        student.setPlacement(otherPlacement);

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        application,

                        eligible,

                        3
                );

        assertFalse(result.selectable());

        assertTrue(
                result.blockingReasons().contains(
                        "Student is already placed with another offer"
                )
        );
    }


    // TEST 6: Application is not pending

    @Test
    void shouldRejectNonPendingApplication() {

        application.setAcceptance(
                ApplicationStatus.NOT_SELECTED
        );

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        application,

                        eligible,

                        3
                );

        assertFalse(result.selectable());

        assertTrue(
                result.blockingReasons().contains(
                        "Application is not in APPLIED status"
                )
        );
    }


    // TEST 7: No intake remaining

    @Test
    void shouldRejectSelectionWhenIntakeIsFull() {

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        application,

                        eligible,

                        0
                );

        assertFalse(result.selectable());

        assertTrue(
                result.blockingReasons().contains(
                        "Placement intake is full"
                )
        );
    }


    // TEST 8: Multiple selection blocking reasons

    @Test
    void shouldReportMultipleBlockingReasons() {

        EligibilityResult ineligible =
                new EligibilityResult(

                        false,

                        List.of("CGPA below minimum")
                );

        SelectionAvailability result =
                service.evaluate(

                        student,

                        placement,

                        null,

                        ineligible,

                        0
                );

        assertFalse(result.selectable());

        assertEquals(
                3,
                result.blockingReasons().size()
        );
    }

}
