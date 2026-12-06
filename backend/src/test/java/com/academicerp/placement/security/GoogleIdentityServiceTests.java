package com.academicerp.placement.security;

import com.academicerp.placement.entity.Department;
import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.repository.EmployeeRepository;

import com.academicerp.placement.security.model.EmployeeIdentity;

import com.academicerp.placement.security.oauth.GoogleIdentityService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoogleIdentityServiceTests {

    private EmployeeRepository repository;

    private GoogleIdentityService service;

    private Employee employee;


    @BeforeEach
    void setUp() {

        repository = mock(EmployeeRepository.class);

        service = new GoogleIdentityService(

                repository,

                new EmployeeAccessValidator()
        );

        Department department = new Department();

        department.setName("Outreach");

        employee = new Employee();

        employee.setEmployeeId(2L);
        employee.setEmail("outreach@example.com");
        employee.setRole(Role.USER);
        employee.setAccessEnabled(true);
        employee.setTokenVersion(0);
        employee.setDepartment(department);

        when(
                repository.findByEmailForUpdate(
                        "outreach@example.com"
                )
        ).thenReturn(Optional.of(employee));
    }


    // TEST 1

    @Test
    void shouldAssociateGoogleSubjectOnFirstLogin() {

        EmployeeIdentity identity =
                service.authenticateGoogleIdentity(

                        "outreach@example.com",
                        true,
                        "google-subject-2"
                );

        assertEquals(
                "google-subject-2",
                employee.getGoogleSubject()
        );

        assertEquals(2L, identity.employeeId());

        assertEquals(Role.USER, identity.role());

        verify(repository).flush();
    }


    // TEST 2

    @Test
    void shouldAllowPreviouslyLinkedGoogleAccount() {

        employee.setGoogleSubject(
                "google-subject-2"
        );

        EmployeeIdentity identity =
                service.authenticateGoogleIdentity(

                        "outreach@example.com",
                        true,
                        "google-subject-2"
                );

        assertEquals(2L, identity.employeeId());

        verify(repository, never()).flush();
    }


    // TEST 3

    @Test
    void shouldRejectGoogleSubjectMismatch() {

        employee.setGoogleSubject("original-subject");

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> service.authenticateGoogleIdentity(

                                "outreach@example.com",
                                true,
                                "different-subject"
                        )
                );

        assertEquals(
                ErrorCode.GOOGLE_IDENTITY_MISMATCH,
                exception.getErrorCode()
        );

        assertEquals(
                "original-subject",
                employee.getGoogleSubject()
        );
    }


    // TEST 4

    @Test
    void shouldRejectUnverifiedEmail() {

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> service.authenticateGoogleIdentity(

                                "outreach@example.com",
                                false,
                                "subject"
                        )
                );

        assertEquals(
                ErrorCode.GOOGLE_EMAIL_NOT_VERIFIED,
                exception.getErrorCode()
        );

        verifyNoInteractions(repository);
    }


    // TEST 5

    @Test
    void shouldRejectUnregisteredEmployee() {

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> service.authenticateGoogleIdentity(

                                "unknown@example.com",
                                true,
                                "subject"
                        )
                );

        assertEquals(
                ErrorCode.EMPLOYEE_NOT_REGISTERED,
                exception.getErrorCode()
        );
    }


    // TEST 6

    @Test
    void shouldNormalizeVerifiedEmail() {

        EmployeeIdentity identity =
                service.authenticateGoogleIdentity(

                        " OUTREACH@EXAMPLE.COM ",
                        true,
                        "google-subject-2"
                );

        assertEquals(2L, identity.employeeId());

        verify(repository).findByEmailForUpdate(
                "outreach@example.com"
        );
    }


    // TEST 7

    @Test
    void shouldNotLinkDisabledEmployee() {

        employee.setAccessEnabled(false);

        assertThrows(

                EmployeeSecurityException.class,

                () -> service.authenticateGoogleIdentity(

                        "outreach@example.com",
                        true,
                        "google-subject-2"
                )
        );

        assertNull(employee.getGoogleSubject());

        verify(repository, never()).flush();
    }

}