package com.academicerp.placement.security;

import com.academicerp.placement.entity.Department;
import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.repository.EmployeeRepository;

import com.academicerp.placement.security.jwt.EmployeeJwtAuthenticationConverter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeJwtAuthenticationConverterTests {

    private EmployeeRepository repository;

    private EmployeeJwtAuthenticationConverter converter;

    private Employee employee;


    @BeforeEach
    void setUp() {

        repository = mock(EmployeeRepository.class);

        converter =
                new EmployeeJwtAuthenticationConverter(

                        repository,

                        new EmployeeAccessValidator()
                );

        Department department = new Department();

        department.setName("Outreach");

        employee = new Employee();

        employee.setEmployeeId(2L);
        employee.setDepartment(department);
        employee.setRole(Role.USER);
        employee.setAccessEnabled(true);
        employee.setTokenVersion(0);

        when(repository.findById(2L))
                .thenReturn(Optional.of(employee));
    }


    private Jwt createJwt() {

        return Jwt.withTokenValue("test-token")

                .header("alg", "HS256")

                .subject("2")

                .claim("role", "USER")

                .claim("ver", 0)

                .build();
    }


    // TEST 1

    @Test
    void shouldCreateAuthenticatedUser() {

        AbstractAuthenticationToken authentication =
                converter.convert(createJwt());

        assertTrue(authentication.isAuthenticated());

        assertEquals(
                "2",
                authentication.getName()
        );

        assertTrue(

                authentication.getAuthorities()
                        .stream()
                        .anyMatch(authority ->

                                "ROLE_USER".equals(
                                        authority.getAuthority()
                                )
                        )
        );
    }


    // TEST 2

    @Test
    void shouldRejectDisabledEmployee() {

        employee.setAccessEnabled(false);

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> converter.convert(createJwt())
                );

        assertEquals(
                ErrorCode.EMPLOYEE_DISABLED,
                exception.getErrorCode()
        );
    }


    // TEST 3

    @Test
    void shouldRejectRevokedEmployeeToken() {

        employee.setTokenVersion(1);

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> converter.convert(createJwt())
                );

        assertEquals(
                ErrorCode.TOKEN_REVOKED,
                exception.getErrorCode()
        );
    }


    // TEST 4

    @Test
    void shouldRejectMissingEmployee() {

        when(repository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(

                EmployeeSecurityException.class,

                () -> converter.convert(createJwt())
        );
    }

}