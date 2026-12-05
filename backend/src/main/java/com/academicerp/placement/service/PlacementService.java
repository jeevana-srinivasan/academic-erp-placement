
package com.academicerp.placement.service;

import com.academicerp.placement.dto.response.*;
import com.academicerp.placement.entity.*;
import com.academicerp.placement.enums.ApplicationStatus;
import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import com.academicerp.placement.repository.*;

import com.academicerp.placement.service.model.EligibilityCriteria;
import com.academicerp.placement.service.model.PlacementStatistics;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlacementService {

    private final PlacementRepository placementRepository;

    private final StudentRepository studentRepository;

    private final PlacementFilterRepository
            placementFilterRepository;

    private final PlacementStudentRepository
            placementStudentRepository;

    private final EligibilityService eligibilityService;


    // --------------------------------------------------------
    // 1. Retrieve all placement offers
    // --------------------------------------------------------

    public List<PlacementSummaryResponse> getAllPlacements() {

        List<Placement> placements =
                placementRepository
                        .findAllByOrderByIdAsc();

        List<Student> students =
                studentRepository
                        .findAllByOrderByStudentIdAsc();

        return placements.stream()

                .map(placement -> {

                    List<PlacementFilter> filters =
                            placementFilterRepository
                                    .findByPlacement_Id(
                                            placement.getId()
                                    );

                    EligibilityCriteria criteria =
                            eligibilityService.buildCriteria(
                                    placement,
                                    filters
                            );

                    PlacementStatistics statistics =
                            calculateStatistics(
                                    placement,
                                    students,
                                    criteria
                            );

                    return toSummaryResponse(
                            placement,
                            statistics
                    );
                })

                .toList();
    }


    // --------------------------------------------------------
    // 2. Retrieve details of one placement offer
    // --------------------------------------------------------

    public PlacementDetailResponse getPlacementDetails(
            Long placementId
    ) {

        Placement placement =
                findPlacement(placementId);

        List<PlacementFilter> filters =
                placementFilterRepository
                        .findByPlacement_Id(placementId);

        List<Student> students =
                studentRepository
                        .findAllByOrderByStudentIdAsc();

        EligibilityCriteria criteria =
                eligibilityService.buildCriteria(
                        placement,
                        filters
                );

        PlacementStatistics statistics =
                calculateStatistics(
                        placement,
                        students,
                        criteria
                );

        List<DomainResponse> allowedDomains =
                filters.stream()

                        .filter(filter ->
                                filter.getDomain() != null
                        )

                        .map(PlacementFilter::getDomain)

                        .sorted(
                                Comparator.comparing(
                                        Domain::getDomainId
                                )
                        )

                        .map(
                                ReferenceDataService
                                        ::toDomainResponse
                        )

                        .toList();

        List<SpecialisationResponse>
                allowedSpecialisations =

                filters.stream()

                        .filter(filter ->
                                filter.getSpecialisation() != null
                        )

                        .map(
                                PlacementFilter::getSpecialisation
                        )

                        .sorted(
                                Comparator.comparing(
                                        Specialisation
                                                ::getSpecialisationId
                                )
                        )

                        .map(
                                ReferenceDataService
                                        ::toSpecialisationResponse
                        )

                        .toList();


        return PlacementDetailResponse.builder()

                .placementId(placement.getId())

                .organisationId(
                        placement.getOrganisation().getId()
                )

                .organisationName(
                        placement.getOrganisation().getName()
                )

                .organisationAddress(
                        placement.getOrganisation().getAddress()
                )

                .profile(placement.getProfile())

                .description(placement.getDescription())

                .minimumGrade(placement.getMinimumGrade())

                .intake(placement.getIntake())

                .selectedCount(statistics.selectedCount())

                .remainingIntake(statistics.remainingIntake())

                .applicantCount(statistics.applicantCount())

                .eligibleCount(statistics.eligibleCount())

                .intakeFull(statistics.intakeFull())

                .allowedDomains(allowedDomains)

                .allowedSpecialisations(
                        allowedSpecialisations
                )

                .build();
    }


    // --------------------------------------------------------
    // 3. Find placement or throw an appropriate exception
    // --------------------------------------------------------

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


    // --------------------------------------------------------
    // 4. Calculate placement statistics
    // --------------------------------------------------------

    private PlacementStatistics calculateStatistics(
            Placement placement,
            List<Student> students,
            EligibilityCriteria criteria
    ) {

        List<PlacementStudent> applications =
                placementStudentRepository
                        .findByPlacement_Id(
                                placement.getId()
                        );

        long applicantCount =
                applications.size();

        long selectedCount =
                applications.stream()

                        .filter(application ->
                                application.getAcceptance()
                                        == ApplicationStatus.SELECTED
                        )

                        .count();

        long eligibleCount =
                students.stream()

                        .filter(student ->
                                eligibilityService.evaluate(
                                        student,
                                        criteria
                                ).eligible()
                        )

                        .count();

        long remainingIntake =
                Math.max(
                        0L,
                        placement.getIntake() - selectedCount
                );

        boolean intakeFull =
                remainingIntake == 0;

        return new PlacementStatistics(

                applicantCount,

                eligibleCount,

                selectedCount,

                remainingIntake,

                intakeFull
        );
    }


    // --------------------------------------------------------
    // 5. Convert entity and statistics into summary DTO
    // --------------------------------------------------------

    private PlacementSummaryResponse toSummaryResponse(
            Placement placement,
            PlacementStatistics statistics
    ) {

        return PlacementSummaryResponse.builder()

                .placementId(placement.getId())

                .organisationId(
                        placement.getOrganisation().getId()
                )

                .organisationName(
                        placement.getOrganisation().getName()
                )

                .profile(placement.getProfile())

                .minimumGrade(placement.getMinimumGrade())

                .intake(placement.getIntake())

                .selectedCount(statistics.selectedCount())

                .remainingIntake(statistics.remainingIntake())

                .applicantCount(statistics.applicantCount())

                .eligibleCount(statistics.eligibleCount())

                .intakeFull(statistics.intakeFull())

                .build();
    }

}

