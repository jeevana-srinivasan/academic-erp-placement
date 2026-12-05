
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.*;
import com.academicerp.placement.enums.ApplicationStatus;
import com.academicerp.placement.enums.Role;
import org.springframework.test.context.ActiveProfiles;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional(readOnly = true)
class RepositoryIntegrationTests {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DomainRepository domainRepository;

    @Autowired
    private SpecialisationRepository specialisationRepository;

    @Autowired
    private OrganisationRepository organisationRepository;

    @Autowired
    private PlacementRepository placementRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PlacementFilterRepository placementFilterRepository;

    @Autowired
    private PlacementStudentRepository placementStudentRepository;


    // --------------------------------------------------------
    // TEST 1: Verify all initial seed record counts
    // --------------------------------------------------------

    @Test
    void shouldRetrieveExpectedSeedRecordCounts() {

        assertEquals(3L, departmentRepository.count());
        assertEquals(5L, employeeRepository.count());
        assertEquals(4L, domainRepository.count());
        assertEquals(3L, specialisationRepository.count());
        assertEquals(5L, organisationRepository.count());
        assertEquals(7L, placementRepository.count());
        assertEquals(15L, studentRepository.count());
        assertEquals(15L, placementFilterRepository.count());
        assertEquals(21L, placementStudentRepository.count());
    }


    // --------------------------------------------------------
    // TEST 2: Department lookup
    // --------------------------------------------------------

    @Test
    void shouldFindOutreachDepartment() {

        Department department = departmentRepository
                .findByName("Outreach")
                .orElseThrow();

        assertEquals(2L, department.getDepartmentId());
        assertEquals("Outreach", department.getName());
    }


    // --------------------------------------------------------
    // TEST 3: Employee email lookup and department mapping
    // --------------------------------------------------------

    @Test
    void shouldFindEmployeeUsingCaseInsensitiveEmail() {

        Employee employee = employeeRepository
                .findByEmailIgnoreCase("OUTREACH@EXAMPLE.COM")
                .orElseThrow();

        assertEquals(2L, employee.getEmployeeId());

        assertEquals(
                Role.USER,
                employee.getRole()
        );

        assertTrue(employee.getAccessEnabled());

        assertEquals(
                "Outreach",
                employee.getDepartment().getName()
        );
    }


    // --------------------------------------------------------
    // TEST 4: Enabled Admin account count
    // --------------------------------------------------------

    @Test
    void shouldCountEnabledAdminAccounts() {

        long adminCount =
                employeeRepository
                        .countByRoleAndAccessEnabledTrue(
                                Role.ADMIN
                        );

        assertEquals(1L, adminCount);
    }


    // --------------------------------------------------------
    // TEST 5: Retrieve placement offers
    // --------------------------------------------------------

    @Test
    void shouldRetrieveAllPlacementOffers() {

        List<Placement> placements =
                placementRepository
                        .findAllByOrderByIdAsc();

        assertEquals(7, placements.size());

        Placement firstPlacement = placements.get(0);

        assertEquals(101L, firstPlacement.getId());

        assertEquals(
                "Network Engineer",
                firstPlacement.getProfile()
        );

        assertEquals(
                "Cisco",
                firstPlacement.getOrganisation().getName()
        );
    }


    // --------------------------------------------------------
    // TEST 6: Placement details and decimal mapping
    // --------------------------------------------------------

    @Test
    void shouldRetrievePlacementDetails() {

        Placement placement = placementRepository
                .findByIdWithOrganisation(101L)
                .orElseThrow();

        assertEquals(
                "Network Engineer",
                placement.getProfile()
        );

        assertEquals(3, placement.getIntake());

        assertEquals(
                0,
                new BigDecimal("8.00")
                        .compareTo(placement.getMinimumGrade())
        );

        assertEquals(
                "Cisco",
                placement.getOrganisation().getName()
        );
    }


    // --------------------------------------------------------
    // TEST 7: Student details and academic relationships
    // --------------------------------------------------------

    @Test
    void shouldRetrieveStudentWithAcademicDetails() {

        Student student = studentRepository
                .findByIdWithDetails(1L)
                .orElseThrow();

        assertEquals("DEMO001", student.getRollNumber());

        assertEquals("Ananya", student.getFirstName());

        assertEquals(
                0,
                new BigDecimal("9.20")
                        .compareTo(student.getCgpa())
        );

        assertEquals(
                2L,
                student.getDomain().getDomainId()
        );

        assertEquals(
                "Theory & Systems",
                student.getSpecialisation().getName()
        );

        assertNull(student.getPlacement());
    }


    // --------------------------------------------------------
    // TEST 8: Nullable academic attributes
    // --------------------------------------------------------

    @Test
    void shouldHandleMissingAcademicInformation() {

        Student missingCgpaStudent = studentRepository
                .findByIdWithDetails(11L)
                .orElseThrow();

        Student missingSpecialisationStudent =
                studentRepository
                        .findByIdWithDetails(12L)
                        .orElseThrow();

        assertNull(missingCgpaStudent.getCgpa());

        assertNull(
                missingSpecialisationStudent.getSpecialisation()
        );
    }


    // --------------------------------------------------------
    // TEST 9: Placement filter records
    // --------------------------------------------------------

    @Test
    void shouldRetrievePlacementEligibilityFilters() {

        List<PlacementFilter> filters =
                placementFilterRepository
                        .findByPlacement_Id(101L);

        assertEquals(3, filters.size());

        List<Long> domainIds = filters.stream()
                .filter(filter -> filter.getDomain() != null)
                .map(filter ->
                        filter.getDomain().getDomainId()
                )
                .sorted()
                .toList();

        List<Long> specialisationIds = filters.stream()
                .filter(filter ->
                        filter.getSpecialisation() != null
                )
                .map(filter ->
                        filter.getSpecialisation()
                                .getSpecialisationId()
                )
                .sorted()
                .toList();

        assertEquals(
                List.of(1L, 2L),
                domainIds
        );

        assertEquals(
                List.of(1L),
                specialisationIds
        );
    }


    // --------------------------------------------------------
    // TEST 10: Unrestricted placement
    // --------------------------------------------------------

    @Test
    void shouldRetrieveUnrestrictedPlacement() {

        Placement placement = placementRepository
                .findByIdWithOrganisation(105L)
                .orElseThrow();

        assertNull(placement.getMinimumGrade());

        assertTrue(
                placementFilterRepository
                        .findByPlacement_Id(105L)
                        .isEmpty()
        );
    }


    // --------------------------------------------------------
    // TEST 11: Existing applicant
    // --------------------------------------------------------

    @Test
    void shouldRetrieveExistingApplication() {

        PlacementStudent application =
                placementStudentRepository
                        .findByPlacement_IdAndStudent_StudentId(
                                101L,
                                1L
                        )
                        .orElseThrow();

        assertEquals(
                ApplicationStatus.APPLIED,
                application.getAcceptance()
        );

        assertEquals(
                1L,
                application.getStudent().getStudentId()
        );

        assertEquals(
                101L,
                application.getPlacement().getId()
        );
    }


    // --------------------------------------------------------
    // TEST 12: Student who has not applied
    // --------------------------------------------------------

    @Test
    void shouldReturnEmptyForNonexistentApplication() {

        Optional<PlacementStudent> application =
                placementStudentRepository
                        .findByPlacement_IdAndStudent_StudentId(
                                101L,
                                3L
                        );

        assertTrue(application.isEmpty());
    }


    // --------------------------------------------------------
    // TEST 13: Applicant count
    // --------------------------------------------------------

    @Test
    void shouldCountPlacementApplicants() {

        long applicantCount =
                placementStudentRepository
                        .countByPlacement_Id(101L);

        assertEquals(10L, applicantCount);
    }


    // --------------------------------------------------------
    // TEST 14: Fully occupied placement
    // --------------------------------------------------------

    @Test
    void shouldIdentifyFullPlacement() {

        Placement placement = placementRepository
                .findById(104L)
                .orElseThrow();

        long selectedCount =
                placementStudentRepository
                        .countByPlacement_IdAndAcceptance(
                                104L,
                                ApplicationStatus.SELECTED
                        );

        assertEquals(1L, selectedCount);

        assertEquals(
                placement.getIntake().longValue(),
                selectedCount
        );
    }


    // --------------------------------------------------------
    // TEST 15: Existing final placement
    // --------------------------------------------------------

    @Test
    void shouldRetrieveAlreadyPlacedStudent() {

        Student student = studentRepository
                .findByIdWithDetails(7L)
                .orElseThrow();

        assertNotNull(student.getPlacement());

        assertEquals(
                102L,
                student.getPlacement().getId()
        );

        PlacementStudent selectedApplication =
                placementStudentRepository
                        .findByPlacement_IdAndStudent_StudentId(
                                102L,
                                7L
                        )
                        .orElseThrow();

        assertEquals(
                ApplicationStatus.SELECTED,
                selectedApplication.getAcceptance()
        );
    }


    // --------------------------------------------------------
    // TEST 16: Multiple pending applications
    // --------------------------------------------------------

    @Test
    void shouldRetrieveStudentPendingApplications() {

        List<PlacementStudent> applications =
                placementStudentRepository
                        .findByStudent_StudentIdAndAcceptance(
                                1L,
                                ApplicationStatus.APPLIED
                        );

        assertEquals(3, applications.size());

        List<Long> placementIds = applications.stream()
                .map(application ->
                        application.getPlacement().getId()
                )
                .sorted()
                .toList();

        assertEquals(
                List.of(101L, 102L, 106L),
                placementIds
        );
    }


    // --------------------------------------------------------
    // TEST 17: Missing student
    // --------------------------------------------------------

    @Test
    void shouldReturnEmptyForNonexistentStudent() {

        assertTrue(
                studentRepository
                        .findByIdWithDetails(-1L)
                        .isEmpty()
        );
    }


    // --------------------------------------------------------
    // TEST 18: Missing placement
    // --------------------------------------------------------

    @Test
    void shouldReturnEmptyForNonexistentPlacement() {

        assertTrue(
                placementRepository
                        .findByIdWithOrganisation(-1L)
                        .isEmpty()
        );
    }

}
