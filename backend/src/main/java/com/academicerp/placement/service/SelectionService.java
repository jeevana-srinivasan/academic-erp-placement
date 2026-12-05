
package com.academicerp.placement.service;

import com.academicerp.placement.dto.request.SelectStudentRequest;
import com.academicerp.placement.dto.response.SelectionResponse;

import com.academicerp.placement.entity.Placement;
import com.academicerp.placement.entity.PlacementStudent;
import com.academicerp.placement.entity.Student;

import com.academicerp.placement.enums.ApplicationStatus;
import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import com.academicerp.placement.repository.PlacementRepository;
import com.academicerp.placement.repository.StudentRepository;
import com.academicerp.placement.repository.PlacementFilterRepository;
import com.academicerp.placement.repository.PlacementStudentRepository;

import com.academicerp.placement.service.model.EligibilityCriteria;
import com.academicerp.placement.service.model.EligibilityResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class SelectionService {

    private final PlacementRepository placementRepository;

    private final StudentRepository studentRepository;

    private final PlacementFilterRepository
            placementFilterRepository;

    private final PlacementStudentRepository
            placementStudentRepository;

    private final EligibilityService eligibilityService;

    private final SelectionPolicyService selectionPolicyService;


    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SelectionResponse selectStudent(
            Long placementId,
            SelectStudentRequest request
    ) {

        // ----------------------------------------------------
        // 1. Validate basic request information
        // ----------------------------------------------------

        validateRequest(placementId, request);

        Long studentId = request.getStudentId();


        // ----------------------------------------------------
        // 2. Lock placement record
        // ----------------------------------------------------

        Placement placement = placementRepository

                .findByIdForUpdate(placementId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(

                                ErrorCode.PLACEMENT_NOT_FOUND,

                                "Placement " + placementId
                                        + " was not found"
                        )
                );


        // ----------------------------------------------------
        // 3. Lock student record
        // ----------------------------------------------------

        Student student = studentRepository

                .findByIdForUpdate(studentId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(

                                ErrorCode.STUDENT_NOT_FOUND,

                                "Student " + studentId
                                        + " was not found"
                        )
                );


        // ----------------------------------------------------
        // 4. Retrieve application
        // ----------------------------------------------------

        PlacementStudent application =
                placementStudentRepository

                        .findByPlacement_IdAndStudent_StudentId(
                                placementId,
                                studentId
                        )

                        .orElse(null);


        // ----------------------------------------------------
        // 5. Recalculate academic eligibility
        // ----------------------------------------------------

        EligibilityCriteria criteria =
                eligibilityService.buildCriteria(

                        placement,

                        placementFilterRepository
                                .findByPlacement_Id(placementId)
                );

        EligibilityResult eligibility =
                eligibilityService.evaluate(
                        student,
                        criteria
                );


        // ----------------------------------------------------
        // 6. Recalculate remaining intake
        // ----------------------------------------------------

        long selectedCount =
                placementStudentRepository

                        .countByPlacement_IdAndAcceptance(

                                placementId,

                                ApplicationStatus.SELECTED
                        );

        long remainingIntake =
                placement.getIntake() - selectedCount;


        // ----------------------------------------------------
        // 7. Enforce all selection rules
        // ----------------------------------------------------

        selectionPolicyService.requireSelectable(

                student,

                placement,

                application,

                eligibility,

                remainingIntake
        );


        // ----------------------------------------------------
        // 8. Retrieve the student's pending applications
        // ----------------------------------------------------

        List<PlacementStudent> pendingApplications =
                placementStudentRepository

                        .findByStudent_StudentIdAndAcceptance(

                                studentId,

                                ApplicationStatus.APPLIED
                        );


        // ----------------------------------------------------
        // 9. Mark current application as SELECTED
        // ----------------------------------------------------

        application.setAcceptance(
                ApplicationStatus.SELECTED
        );

        if (request.getComments() != null
                && !request.getComments().isBlank()) {

            application.setComments(
                    request.getComments().strip()
            );
        }


        // ----------------------------------------------------
        // 10. Update student's final placement
        // ----------------------------------------------------

        student.setPlacement(placement);


        // ----------------------------------------------------
        // 11. Update all other pending applications
        // ----------------------------------------------------

        int otherApplicationsUpdated = 0;

        for (PlacementStudent pending : pendingApplications) {

            if (Objects.equals(
                    pending.getId(),
                    application.getId()
            )) {

                continue;
            }

            pending.setAcceptance(
                    ApplicationStatus.NOT_SELECTED
            );

            pending.setComments(
                    "Student selected for another placement"
            );

            otherApplicationsUpdated++;
        }


        // ----------------------------------------------------
        // 12. Flush changes to the database
        // ----------------------------------------------------

        placementStudentRepository.flush();


        // ----------------------------------------------------
        // 13. Build successful selection response
        // ----------------------------------------------------

        long updatedSelectedCount = selectedCount + 1;

        long updatedRemainingIntake =
                placement.getIntake()
                        - updatedSelectedCount;

        log.debug(
                "Selection prepared: student={}, placement={}",
                studentId,
                placementId
        );

        return SelectionResponse.builder()

                .placementId(placementId)

                .studentId(studentId)

                .applicationId(application.getId())

                .studentName(getFullName(student))

                .organisationName(
                        placement.getOrganisation().getName()
                )

                .profile(placement.getProfile())

                .applicationStatus(
                        ApplicationStatus.SELECTED
                )

                .selectedCount(updatedSelectedCount)

                .remainingIntake(updatedRemainingIntake)

                .otherApplicationsUpdated(
                        otherApplicationsUpdated
                )

                .message("Student selected successfully")

                .build();
    }


    private void validateRequest(
            Long placementId,
            SelectStudentRequest request
    ) {

        if (placementId == null || placementId <= 0) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Placement ID must be positive"
            );
        }

        if (request == null
                || request.getStudentId() == null
                || request.getStudentId() <= 0) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Student ID must be positive"
            );
        }

        if (request.getComments() != null
                && request.getComments().length() > 1000) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Comments must not exceed 1000 characters"
            );
        }
    }


    private String getFullName(Student student) {

        if (student.getLastName() == null
                || student.getLastName().isBlank()) {

            return student.getFirstName();
        }

        return student.getFirstName()
                + " "
                + student.getLastName();
    }

}
