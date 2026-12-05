
package com.academicerp.placement.service;

import com.academicerp.placement.entity.Placement;
import com.academicerp.placement.entity.PlacementStudent;
import com.academicerp.placement.entity.Student;

import com.academicerp.placement.enums.ApplicationStatus;
import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.exception.ConflictException;
import com.academicerp.placement.exception.EligibilityException;

import com.academicerp.placement.service.model.EligibilityResult;
import com.academicerp.placement.service.model.SelectionAvailability;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class SelectionPolicyService {

    private record Violation(
            ErrorCode code,
            String message
    ) {
    }


    // Used for displaying selection availability.

    public SelectionAvailability evaluate(
            Student student,
            Placement placement,
            PlacementStudent application,
            EligibilityResult eligibility,
            long remainingIntake
    ) {

        List<Violation> violations = findViolations(
                student,
                placement,
                application,
                eligibility,
                remainingIntake
        );

        return new SelectionAvailability(
                violations.isEmpty(),

                violations.stream()
                        .map(Violation::message)
                        .toList()
        );
    }


    // Used during actual transactional selection.

    public void requireSelectable(
            Student student,
            Placement placement,
            PlacementStudent application,
            EligibilityResult eligibility,
            long remainingIntake
    ) {

        List<Violation> violations = findViolations(
                student,
                placement,
                application,
                eligibility,
                remainingIntake
        );

        if (violations.isEmpty()) {
            return;
        }

        Violation first = violations.get(0);

        if (first.code() == ErrorCode.STUDENT_INELIGIBLE) {

            throw new EligibilityException(
                    String.join("; ", eligibility.reasons())
            );
        }

        throw new ConflictException(
                first.code(),
                first.message()
        );
    }


    // Common selection rules.

    private List<Violation> findViolations(
            Student student,
            Placement placement,
            PlacementStudent application,
            EligibilityResult eligibility,
            long remainingIntake
    ) {

        List<Violation> reasons = new ArrayList<>();


        // 1. Existing final placement

        if (student.getPlacement() != null) {

            if (Objects.equals(
                    student.getPlacement().getId(),
                    placement.getId()
            )) {

                reasons.add(new Violation(
                        ErrorCode.STUDENT_ALREADY_SELECTED,
                        "Student is already selected for this placement"
                ));

            } else {

                reasons.add(new Violation(
                        ErrorCode.STUDENT_ALREADY_PLACED,
                        "Student is already placed with another offer"
                ));
            }
        }


        // 2. Application existence and status

        if (application == null) {

            reasons.add(new Violation(
                    ErrorCode.STUDENT_NOT_APPLIED,
                    "Student has not applied for this placement"
            ));

        } else if (
                application.getAcceptance()
                        == ApplicationStatus.SELECTED
        ) {

            if (student.getPlacement() == null
                    || !Objects.equals(
                    student.getPlacement().getId(),
                    placement.getId()
            )) {

                reasons.add(new Violation(
                        ErrorCode.STUDENT_ALREADY_SELECTED,
                        "Application is already selected"
                ));
            }

        } else if (
                application.getAcceptance()
                        != ApplicationStatus.APPLIED
        ) {

            reasons.add(new Violation(
                    ErrorCode.INVALID_APPLICATION_STATUS,
                    "Application is not in APPLIED status"
            ));
        }


        // 3. Academic eligibility

        if (!eligibility.eligible()) {

            reasons.add(new Violation(
                    ErrorCode.STUDENT_INELIGIBLE,
                    "Student does not satisfy academic eligibility"
            ));
        }


        // 4. Placement capacity

        if (remainingIntake <= 0) {

            reasons.add(new Violation(
                    ErrorCode.PLACEMENT_INTAKE_FULL,
                    "Placement intake is full"
            ));
        }

        return reasons;
    }

}

