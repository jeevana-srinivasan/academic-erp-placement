
package com.academicerp.placement.service;

import com.academicerp.placement.dto.request.StudentFilterRequest;
import com.academicerp.placement.dto.response.*;

import com.academicerp.placement.entity.*;

import com.academicerp.placement.enums.ApplicationStatus;
import com.academicerp.placement.enums.ApplicationStatusFilter;
import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.StudentView;

import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import com.academicerp.placement.repository.*;

import com.academicerp.placement.service.model.EligibilityCriteria;
import com.academicerp.placement.service.model.EligibilityResult;
import com.academicerp.placement.service.model.SelectionAvailability;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlacementStudentService {

    private final PlacementRepository placementRepository;

    private final StudentRepository studentRepository;

    private final PlacementFilterRepository
            placementFilterRepository;

    private final PlacementStudentRepository
            placementStudentRepository;

    private final DomainRepository domainRepository;

    private final SpecialisationRepository
            specialisationRepository;

    private final EligibilityService eligibilityService;

    private final SelectionPolicyService selectionPolicyService;


    // ========================================================
    // 1. Retrieve and filter students for a placement
    // ========================================================

    public List<PlacementStudentResponse> getStudents(
            Long placementId,
            StudentFilterRequest filters
    ) {

        Placement placement =
                findPlacement(placementId);

        if (filters == null) {

            filters = new StudentFilterRequest();
        }

        validateFilters(filters);


        // Construct eligibility restrictions once.

        EligibilityCriteria criteria =
                loadCriteria(placement);


        // Retrieve all application records for this offer.

        List<PlacementStudent> applications =
                placementStudentRepository
                        .findByPlacement_Id(placementId);


        // Map student ID to its application.

        Map<Long, PlacementStudent> applicationsByStudent =
                new HashMap<>();

        for (PlacementStudent application : applications) {

            applicationsByStudent.put(

                    application.getStudent().getStudentId(),

                    application
            );
        }


        // Determine current remaining intake.

        long selectedCount =
                applications.stream()

                        .filter(application ->
                                application.getAcceptance()
                                        == ApplicationStatus.SELECTED
                        )

                        .count();

        long remainingIntake =
                Math.max(
                        0L,
                        placement.getIntake() - selectedCount
                );


        // Retrieve all academic student records.

        List<Student> students =
                studentRepository
                        .findAllByOrderByStudentIdAsc();


        List<PlacementStudentResponse> result =
                new ArrayList<>();


        // Evaluate every student.

        for (Student student : students) {

            PlacementStudent application =
                    applicationsByStudent.get(
                            student.getStudentId()
                    );

            EligibilityResult eligibility =
                    eligibilityService.evaluate(
                            student,
                            criteria
                    );


            // Check whether student belongs to requested view.

            if (!matchesView(

                    filters.getView(),

                    eligibility.eligible(),

                    application != null

            )) {

                continue;
            }


            // Calculate selection availability.

            SelectionAvailability availability =
                    selectionPolicyService.evaluate(

                            student,

                            placement,

                            application,

                            eligibility,

                            remainingIntake
                    );


            // Convert to response DTO.

            PlacementStudentResponse response =
                    toStudentResponse(

                            student,

                            application,

                            eligibility,

                            availability
                    );


            // Apply all additional user-selected filters.

            if (matchesFilters(response, filters)) {

                result.add(response);
            }
        }

        return result;
    }


    // ========================================================
    // 2. Retrieve details of one relevant student
    // ========================================================

    public StudentDetailResponse getStudentDetails(
            Long placementId,
            Long studentId
    ) {

        Placement placement =
                findPlacement(placementId);

        Student student =
                findStudent(studentId);


        PlacementStudent application =
                placementStudentRepository

                        .findByPlacement_IdAndStudent_StudentId(

                                placementId,

                                studentId
                        )

                        .orElse(null);


        EligibilityCriteria criteria =
                loadCriteria(placement);

        EligibilityResult eligibility =
                eligibilityService.evaluate(
                        student,
                        criteria
                );


        // Do not expose details of unrelated students.

        if (!eligibility.eligible()
                && application == null) {

            throw new ResourceNotFoundException(

                    ErrorCode.STUDENT_NOT_FOUND,

                    "Student is not part of this placement's eligible or applicant population"
            );
        }


        long selectedCount =
                placementStudentRepository

                        .countByPlacement_IdAndAcceptance(

                                placementId,

                                ApplicationStatus.SELECTED
                        );

        long remainingIntake =
                Math.max(

                        0L,

                        placement.getIntake() - selectedCount
                );


        SelectionAvailability availability =
                selectionPolicyService.evaluate(

                        student,

                        placement,

                        application,

                        eligibility,

                        remainingIntake
                );


        return StudentDetailResponse.builder()

                .studentId(student.getStudentId())

                .rollNumber(student.getRollNumber())

                .firstName(student.getFirstName())

                .lastName(student.getLastName())

                .fullName(getFullName(student))

                .email(student.getEmail())

                .cgpa(student.getCgpa())

                .totalCredits(student.getTotalCredits())

                .graduationYear(student.getGraduationYear())

                .domain(
                        ReferenceDataService.toDomainResponse(
                                student.getDomain()
                        )
                )

                .specialisation(

                        ReferenceDataService
                                .toSpecialisationResponse(
                                        student.getSpecialisation()
                                )
                )

                .placementId(placementId)

                .applicationId(

                        application == null
                                ? null
                                : application.getId()
                )

                .applicationStatus(
                        getApplicationStatus(application)
                )

                .about(

                        application == null
                                ? null
                                : application.getAbout()
                )

                .comments(

                        application == null
                                ? null
                                : application.getComments()
                )

                .applicationDate(

                        application == null
                                ? null
                                : application.getDate()
                )

                .cvAvailable(
                        hasCvReference(application)
                )

                .eligible(eligibility.eligible())

                .eligibilityReasons(
                        eligibility.reasons()
                )

                .placed(
                        student.getPlacement() != null
                )

                .selectedPlacementId(
                        getSelectedPlacementId(student)
                )

                .selectable(availability.selectable())

                .selectionBlockingReasons(
                        availability.blockingReasons()
                )

                .build();
    }


    // ========================================================
    // 3. Load placement and student entities
    // ========================================================

    private Placement findPlacement(Long placementId) {

        if (placementId == null || placementId <= 0) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Placement ID must be positive"
            );
        }

        return placementRepository

                .findByIdWithOrganisation(placementId)

                .orElseThrow(() ->

                        new ResourceNotFoundException(

                                ErrorCode.PLACEMENT_NOT_FOUND,

                                "Placement " + placementId
                                        + " was not found"
                        )
                );
    }


    private Student findStudent(Long studentId) {

        if (studentId == null || studentId <= 0) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Student ID must be positive"
            );
        }

        return studentRepository

                .findByIdWithDetails(studentId)

                .orElseThrow(() ->

                        new ResourceNotFoundException(

                                ErrorCode.STUDENT_NOT_FOUND,

                                "Student " + studentId
                                        + " was not found"
                        )
                );
    }


    // ========================================================
    // 4. Load academic eligibility criteria
    // ========================================================

    private EligibilityCriteria loadCriteria(
            Placement placement
    ) {

        List<PlacementFilter> filters =
                placementFilterRepository

                        .findByPlacement_Id(
                                placement.getId()
                        );

        return eligibilityService.buildCriteria(

                placement,

                filters
        );
    }


    // ========================================================
    // 5. Validate user-selected filters
    // ========================================================

    private void validateFilters(
            StudentFilterRequest filters
    ) {

        validateCgpa(
                filters.getMinCgpa(),
                "Minimum CGPA"
        );

        validateCgpa(
                filters.getMaxCgpa(),
                "Maximum CGPA"
        );

        if (!filters.isCgpaRangeValid()) {

            throw new BadRequestException(

                    ErrorCode.INVALID_FILTER,

                    "Minimum CGPA cannot exceed maximum CGPA"
            );
        }


        if (filters.getDomainId() != null) {

            if (filters.getDomainId() <= 0

                    || !domainRepository.existsById(
                    filters.getDomainId()
            )) {

                throw new BadRequestException(

                        ErrorCode.INVALID_FILTER,

                        "Specified domain filter is invalid"
                );
            }
        }


        if (filters.getSpecialisationId() != null) {

            if (filters.getSpecialisationId() <= 0

                    || !specialisationRepository.existsById(
                    filters.getSpecialisationId()
            )) {

                throw new BadRequestException(

                        ErrorCode.INVALID_FILTER,

                        "Specified specialisation filter is invalid"
                );
            }
        }


        if (filters.getSearch() != null

                && filters.getSearch().length() > 100) {

            throw new BadRequestException(

                    ErrorCode.INVALID_FILTER,

                    "Search must not exceed 100 characters"
            );
        }


        if (filters.getGraduationYear() != null

                && (

                filters.getGraduationYear() < 1900

                        || filters.getGraduationYear() > 2100

        )) {

            throw new BadRequestException(

                    ErrorCode.INVALID_FILTER,

                    "Invalid graduation year"
            );
        }
    }


    private void validateCgpa(
            BigDecimal value,
            String fieldName
    ) {

        if (value == null) {
            return;
        }

        if (value.compareTo(BigDecimal.ZERO) < 0

                || value.compareTo(BigDecimal.TEN) > 0

                || value.scale() > 2) {

            throw new BadRequestException(

                    ErrorCode.INVALID_FILTER,

                    fieldName + " must be between 0 and 10"
                            + " with at most two decimal places"
            );
        }
    }


    // ========================================================
    // 6. Match requested student view
    // ========================================================

    private boolean matchesView(
            StudentView view,
            boolean eligible,
            boolean hasApplication
    ) {

        StudentView selectedView =
                view == null
                        ? StudentView.ALL
                        : view;

        return switch (selectedView) {

            case ALL ->
                    eligible || hasApplication;

            case ELIGIBLE ->
                    eligible;

            case APPLICANTS ->
                    hasApplication;
        };
    }


    // ========================================================
    // 7. Match all additional filters
    // ========================================================

    private boolean matchesFilters(
            PlacementStudentResponse student,
            StudentFilterRequest filters
    ) {

        // ----------------------------------------------------
        // Name or roll number search
        // ----------------------------------------------------

        if (filters.getSearch() != null

                && !filters.getSearch().isBlank()) {

            String search = filters.getSearch()

                    .trim()

                    .toLowerCase(Locale.ROOT);

            String fullName = student.getFullName()

                    .toLowerCase(Locale.ROOT);

            String rollNumber = student.getRollNumber()

                    .toLowerCase(Locale.ROOT);

            if (!fullName.contains(search)

                    && !rollNumber.contains(search)) {

                return false;
            }
        }


        // ----------------------------------------------------
        // Minimum CGPA
        // ----------------------------------------------------

        if (filters.getMinCgpa() != null) {

            if (student.getCgpa() == null

                    || student.getCgpa().compareTo(
                    filters.getMinCgpa()
            ) < 0) {

                return false;
            }
        }


        // ----------------------------------------------------
        // Maximum CGPA
        // ----------------------------------------------------

        if (filters.getMaxCgpa() != null) {

            if (student.getCgpa() == null

                    || student.getCgpa().compareTo(
                    filters.getMaxCgpa()
            ) > 0) {

                return false;
            }
        }


        // ----------------------------------------------------
        // Academic domain
        // ----------------------------------------------------

        if (filters.getDomainId() != null) {

            if (student.getDomain() == null

                    || !Objects.equals(

                    student.getDomain().getDomainId(),

                    filters.getDomainId()

            )) {

                return false;
            }
        }


        // ----------------------------------------------------
        // Specialisation
        // ----------------------------------------------------

        if (filters.getSpecialisationId() != null) {

            if (student.getSpecialisation() == null

                    || !Objects.equals(

                    student.getSpecialisation()
                            .getSpecialisationId(),

                    filters.getSpecialisationId()

            )) {

                return false;
            }
        }


        // ----------------------------------------------------
        // Application status
        // ----------------------------------------------------

        if (filters.getApplicationStatus() != null

                && student.getApplicationStatus()

                != filters.getApplicationStatus()) {

            return false;
        }


        // ----------------------------------------------------
        // Academic eligibility
        // ----------------------------------------------------

        if (filters.getEligible() != null

                && student.isEligible()

                != filters.getEligible()) {

            return false;
        }


        // ----------------------------------------------------
        // Final placement status
        // ----------------------------------------------------

        if (filters.getPlaced() != null

                && student.isPlaced()

                != filters.getPlaced()) {

            return false;
        }


        // ----------------------------------------------------
        // Graduation year
        // ----------------------------------------------------

        if (filters.getGraduationYear() != null

                && !Objects.equals(

                student.getGraduationYear(),

                filters.getGraduationYear()

        )) {

            return false;
        }


        return true;
    }


    // ========================================================
    // 8. Convert student information into response DTO
    // ========================================================

    private PlacementStudentResponse toStudentResponse(
            Student student,
            PlacementStudent application,
            EligibilityResult eligibility,
            SelectionAvailability availability
    ) {

        return PlacementStudentResponse.builder()

                .studentId(student.getStudentId())

                .rollNumber(student.getRollNumber())

                .fullName(getFullName(student))

                .email(student.getEmail())

                .cgpa(student.getCgpa())

                .totalCredits(student.getTotalCredits())

                .graduationYear(student.getGraduationYear())

                .domain(
                        ReferenceDataService.toDomainResponse(
                                student.getDomain()
                        )
                )

                .specialisation(

                        ReferenceDataService
                                .toSpecialisationResponse(
                                        student.getSpecialisation()
                                )
                )

                .eligible(eligibility.eligible())

                .eligibilityReasons(
                        eligibility.reasons()
                )

                .applicationId(

                        application == null
                                ? null
                                : application.getId()
                )

                .applicationStatus(
                        getApplicationStatus(application)
                )

                .cvAvailable(
                        hasCvReference(application)
                )

                .placed(
                        student.getPlacement() != null
                )

                .selectedPlacementId(
                        getSelectedPlacementId(student)
                )

                .selectable(
                        availability.selectable()
                )

                .selectionBlockingReasons(
                        availability.blockingReasons()
                )

                .build();
    }


    // ========================================================
    // 9. Helper methods
    // ========================================================

    private ApplicationStatusFilter getApplicationStatus(
            PlacementStudent application
    ) {

        if (application == null) {

            return ApplicationStatusFilter.NOT_APPLIED;
        }

        return ApplicationStatusFilter.valueOf(

                application.getAcceptance().name()
        );
    }


    private boolean hasCvReference(
            PlacementStudent application
    ) {

        return application != null

                && application.getCvApplication() != null

                && !application.getCvApplication().isBlank();
    }


    private Long getSelectedPlacementId(
            Student student
    ) {

        return student.getPlacement() == null

                ? null

                : student.getPlacement().getId();
    }


    private String getFullName(
            Student student
    ) {

        if (student.getLastName() == null

                || student.getLastName().isBlank()) {

            return student.getFirstName();
        }

        return student.getFirstName()

                + " "

                + student.getLastName();
    }

}

