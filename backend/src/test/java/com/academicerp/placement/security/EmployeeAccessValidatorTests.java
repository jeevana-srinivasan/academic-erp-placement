package com.academicerp.placement.security;

import com.academicerp.placement.entity.Department;
import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeAccessValidatorTests {

    private final EmployeeAccessValidator validator =
            new EmployeeAccessValidator();


    private Employee employee(
            Role role,
            String departmentName,
            boolean enabled
    ) {

        Department department = new Department();

        department.setName(departmentName);

        Employee employee = new Employee();

        employee.setEmployeeId(2L);
        employee.setRole(role);
        employee.setDepartment(department);
        employee.setAccessEnabled(enabled);
        employee.setTokenVersion(0);

        return employee;
    }


    // TEST 1

    @Test
    void shouldAllowEnabledAdmin() {

        assertDoesNotThrow(() ->

                validator.validateAccess(

                        employee(
                                Role.ADMIN,
                                "Administration",
                                true
                        )
                )
        );
    }


    // TEST 2

    @Test
    void shouldAllowEnabledOutreachUser() {

        assertDoesNotThrow(() ->

                validator.validateAccess(

                        employee(
                                Role.USER,
                                "Outreach",
                                true
                        )
                )
        );
    }


    // TEST 3

    @Test
    void shouldRejectNonOutreachUser() {

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> validator.validateAccess(

                                employee(
                                        Role.USER,
                                        "Accounts",
                                        true
                                )
                        )
                );

        assertEquals(
                ErrorCode.UNAUTHORIZED_DEPARTMENT,
                exception.getErrorCode()
        );

        assertEquals(403, exception.getStatus());
    }


    // TEST 4

    @Test
    void shouldRejectDisabledEmployee() {

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> validator.validateAccess(

                                employee(
                                        Role.USER,
                                        "Outreach",
                                        false
                                )
                        )
                );

        assertEquals(
                ErrorCode.EMPLOYEE_DISABLED,
                exception.getErrorCode()
        );
    }


    // TEST 5

    @Test
    void shouldRejectDisabledAdmin() {

        assertThrows(

                EmployeeSecurityException.class,

                () -> validator.validateAccess(

                        employee(
                                Role.ADMIN,
                                "Administration",
                                false
                        )
                )
        );
    }


    // TEST 6

    @Test
    void shouldAcceptMatchingTokenVersionAndRole() {

        Employee employee =
                employee(Role.USER, "Outreach", true);

        assertDoesNotThrow(() ->

                validator.validateToken(
                        employee,
                        Role.USER,
                        0
                )
        );
    }


    // TEST 7

    @Test
    void shouldRejectRevokedToken() {

        Employee employee =
                employee(Role.USER, "Outreach", true);

        employee.setTokenVersion(1);

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> validator.validateToken(
                                employee,
                                Role.USER,
                                0
                        )
                );

        assertEquals(
                ErrorCode.TOKEN_REVOKED,
                exception.getErrorCode()
        );

        assertEquals(401, exception.getStatus());
    }


    // TEST 8

    @Test
    void shouldRejectTokenWithOutdatedRole() {

        Employee employee =
                employee(Role.USER, "Outreach", true);

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> validator.validateToken(
                                employee,
                                Role.ADMIN,
                                0
                        )
                );

        assertEquals(
                ErrorCode.TOKEN_REVOKED,
                exception.getErrorCode()
        );
    }

}
