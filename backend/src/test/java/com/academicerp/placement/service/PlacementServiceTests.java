
package com.academicerp.placement.service;

import com.academicerp.placement.dto.response.*;
import com.academicerp.placement.entity.*;
import com.academicerp.placement.enums.ApplicationStatus;

import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import com.academicerp.placement.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlacementServiceTests {

    private PlacementRepository placementRepository;

    private StudentRepository studentRepository;

    private PlacementFilterRepository filterRepository;

    private PlacementStudentRepository applicationRepository;

    private PlacementService service;

    private Placement placement;


    @BeforeEach
    void setUp() {

        placementRepository =
                mock(PlacementRepository.class);

        studentRepository =
                mock(StudentRepository.class);

        filterRepository =
                mock(PlacementFilterRepository.class);

        applicationRepository =
                mock(PlacementStudentRepository.class);

        service = new PlacementService(

                placementRepository,

                studentRepository,

                filterRepository,

                applicationRepository,

                new EligibilityService()
        );

        Organisation organisation =
                new Organisation();

        organisation.setId(1L);
        organisation.setName("Cisco");
        organisation.setAddress("Bengaluru");

        placement = new Placement();

        placement.setId(101L);
        placement.setOrganisation(organisation);
        placement.setProfile("Network Engineer");
        placement.setIntake(3);

        placement.setMinimumGrade(
                new BigDecimal("8.00")
        );
    }


    private Student createStudent(
            Long id,
            String cgpa
    ) {

        Student student = new Student();

        student.setStudentId(id);

        student.setCgpa(
                new BigDecimal(cgpa)
        );

        return student;
    }


    private PlacementStudent createApplication(
            Student student,
            ApplicationStatus status
    ) {

        PlacementStudent application =
                new PlacementStudent();

        application.setPlacement(placement);
        application.setStudent(student);
        application.setAcceptance(status);

        return application;
    }


    // TEST 1: Dashboard statistics

    @Test
    void shouldCalculatePlacementSummaryStatistics() {

        Student first =
                createStudent(1L, "9.00");

        Student second =
                createStudent(2L, "7.00");

        Student third =
                createStudent(3L, "8.50");

        when(
                placementRepository.findAllByOrderByIdAsc()
        ).thenReturn(List.of(placement));

        when(
                studentRepository.findAllByOrderByStudentIdAsc()
        ).thenReturn(
                List.of(first, second, third)
        );

        when(
                filterRepository.findByPlacement_Id(101L)
        ).thenReturn(List.of());

        when(
                applicationRepository.findByPlacement_Id(101L)
        ).thenReturn(

                List.of(

                        createApplication(
                                first,
                                ApplicationStatus.SELECTED
                        ),

                        createApplication(
                                second,
                                ApplicationStatus.APPLIED
                        )
                )
        );

        List<PlacementSummaryResponse> result =
                service.getAllPlacements();

        assertEquals(1, result.size());

        PlacementSummaryResponse summary =
                result.get(0);

        assertEquals(101L, summary.getPlacementId());

        assertEquals("Cisco", summary.getOrganisationName());

        assertEquals(2L, summary.getApplicantCount());

        assertEquals(2L, summary.getEligibleCount());

        assertEquals(1L, summary.getSelectedCount());

        assertEquals(2L, summary.getRemainingIntake());

        assertFalse(summary.isIntakeFull());
    }


    // TEST 2: Empty placement list

    @Test
    void shouldReturnEmptyPlacementList() {

        when(
                placementRepository.findAllByOrderByIdAsc()
        ).thenReturn(List.of());

        when(
                studentRepository.findAllByOrderByStudentIdAsc()
        ).thenReturn(List.of());

        assertTrue(
                service.getAllPlacements().isEmpty()
        );
    }


    // TEST 3: Full intake

    @Test
    void shouldIdentifyFullPlacement() {

        placement.setIntake(1);

        Student student =
                createStudent(1L, "9.00");

        when(
                placementRepository.findByIdWithOrganisation(101L)
        ).thenReturn(Optional.of(placement));

        when(
                studentRepository.findAllByOrderByStudentIdAsc()
        ).thenReturn(List.of(student));

        when(
                filterRepository.findByPlacement_Id(101L)
        ).thenReturn(List.of());

        when(
                applicationRepository.findByPlacement_Id(101L)
        ).thenReturn(

                List.of(
                        createApplication(
                                student,
                                ApplicationStatus.SELECTED
                        )
                )
        );

        PlacementDetailResponse result =
                service.getPlacementDetails(101L);

        assertTrue(result.isIntakeFull());

        assertEquals(0L, result.getRemainingIntake());

        assertEquals(1L, result.getSelectedCount());
    }


    // TEST 4: Map domain and specialisation restrictions

    @Test
    void shouldMapPlacementRestrictions() {

        Domain domain = new Domain();

        domain.setDomainId(2L);
        domain.setProgram("M.Tech CSE");
        domain.setBatch(2026);

        Specialisation specialisation =
                new Specialisation();

        specialisation.setSpecialisationId(1L);
        specialisation.setCode("TS");
        specialisation.setName("Theory & Systems");

        PlacementFilter domainFilter =
                new PlacementFilter();

        domainFilter.setDomain(domain);

        PlacementFilter specialisationFilter =
                new PlacementFilter();

        specialisationFilter.setSpecialisation(
                specialisation
        );

        when(
                placementRepository.findByIdWithOrganisation(101L)
        ).thenReturn(Optional.of(placement));

        when(
                filterRepository.findByPlacement_Id(101L)
        ).thenReturn(
                List.of(domainFilter, specialisationFilter)
        );

        when(
                studentRepository.findAllByOrderByStudentIdAsc()
        ).thenReturn(List.of());

        when(
                applicationRepository.findByPlacement_Id(101L)
        ).thenReturn(List.of());

        PlacementDetailResponse result =
                service.getPlacementDetails(101L);

        assertEquals(
                1,
                result.getAllowedDomains().size()
        );

        assertEquals(
                2L,
                result.getAllowedDomains()
                        .get(0)
                        .getDomainId()
        );

        assertEquals(
                1,
                result.getAllowedSpecialisations().size()
        );

        assertEquals(
                "Theory & Systems",
                result.getAllowedSpecialisations()
                        .get(0)
                        .getName()
        );
    }


    // TEST 5: Missing placement

    @Test
    void shouldRejectNonexistentPlacement() {

        when(
                placementRepository.findByIdWithOrganisation(999L)
        ).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(

                        ResourceNotFoundException.class,

                        () -> service.getPlacementDetails(999L)
                );

        assertEquals(
                404,
                exception.getStatus().value()
        );
    }


    // TEST 6: Invalid placement ID

    @Test
    void shouldRejectInvalidPlacementId() {

        assertThrows(

                BadRequestException.class,

                () -> service.getPlacementDetails(-1L)
        );

        verifyNoInteractions(placementRepository);
    }

}

