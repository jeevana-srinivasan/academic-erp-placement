package com.academicerp.placement.security;

import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.security.model.EmployeeIdentity;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class EmployeeAccessValidator {

    public void validateAccess(Employee employee) {

        if (employee == null) {

            throw new EmployeeSecurityException(
                    ErrorCode.EMPLOYEE_NOT_REGISTERED,
                    401,
                    "Employee account is not registered"
            );
        }

        if (!Boolean.TRUE.equals(
                employee.getAccessEnabled()
        )) {

            throw new EmployeeSecurityException(
                    ErrorCode.EMPLOYEE_DISABLED,
                    403,
                    "Employee access is disabled"
            );
        }

        if (employee.getRole() == Role.ADMIN) {

            return;
        }

        if (employee.getRole() != Role.USER) {

            throw new EmployeeSecurityException(
                    ErrorCode.ACCESS_DENIED,
                    403,
                    "Employee role is not authorized"
            );
        }

        if (employee.getDepartment() == null

                || !"Outreach".equalsIgnoreCase(
                employee.getDepartment().getName()
        )) {

            throw new EmployeeSecurityException(
                    ErrorCode.UNAUTHORIZED_DEPARTMENT,
                    403,
                    "Employee does not belong to Outreach"
            );
        }
    }


    public void validateToken(
            Employee employee,
            Role tokenRole,
            int tokenVersion
    ) {

        validateAccess(employee);

        if (!Objects.equals(
                employee.getTokenVersion(),
                tokenVersion
        )) {

            throw new EmployeeSecurityException(
                    ErrorCode.TOKEN_REVOKED,
                    401,
                    "Authentication token has been revoked"
            );
        }

        if (employee.getRole() != tokenRole) {

            throw new EmployeeSecurityException(
                    ErrorCode.TOKEN_REVOKED,
                    401,
                    "Employee permissions have changed"
            );
        }
    }


    public EmployeeIdentity toIdentity(
            Employee employee
    ) {

        return new EmployeeIdentity(

                employee.getEmployeeId(),

                employee.getRole(),

                employee.getTokenVersion()
        );
    }

}
