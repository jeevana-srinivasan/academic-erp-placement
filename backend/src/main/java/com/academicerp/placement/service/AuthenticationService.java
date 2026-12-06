
package com.academicerp.placement.service;

import com.academicerp.placement.dto.response.CurrentUserResponse;

import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.exception.ApiException;

import com.academicerp.placement.repository.EmployeeRepository;

import com.academicerp.placement.security.EmployeeAccessValidator;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final EmployeeRepository employeeRepository;

    private final EmployeeAccessValidator accessValidator;


    // ========================================================
    // 1. Retrieve currently authenticated employee
    // ========================================================

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(Jwt jwt) {

        Long employeeId = Long.valueOf(jwt.getSubject());

        Employee employee = employeeRepository

                .findById(employeeId)

                .orElseThrow(this::invalidEmployee);

        validateCurrentToken(employee, jwt);

        return CurrentUserResponse.builder()

                .employeeId(employee.getEmployeeId())

                .firstName(employee.getFirstName())

                .lastName(employee.getLastName())

                .fullName(getFullName(employee))

                .email(employee.getEmail())

                .role(employee.getRole())

                .departmentId(
                        employee.getDepartment()
                                .getDepartmentId()
                )

                .departmentName(
                        employee.getDepartment()
                                .getName()
                )

                .accessEnabled(
                        employee.getAccessEnabled()
                )

                .build();
    }


    // ========================================================
    // 2. Revoke employee tokens during logout
    // ========================================================

    @Transactional
    public void logout(Jwt jwt) {

        Long employeeId = Long.valueOf(jwt.getSubject());

        Employee employee = employeeRepository

                .findByIdForUpdate(employeeId)

                .orElseThrow(this::invalidEmployee);

        validateCurrentToken(employee, jwt);

        employee.setTokenVersion(

                Math.incrementExact(
                        employee.getTokenVersion()
                )
        );

        employeeRepository.flush();
    }


    // ========================================================
    // 3. Revalidate token against current employee
    // ========================================================

    private void validateCurrentToken(
            Employee employee,
            Jwt jwt
    ) {

        accessValidator.validateToken(

                employee,

                Role.valueOf(
                        jwt.getClaimAsString("role")
                ),

                Math.toIntExact(
                        ((Number) jwt.getClaim("ver"))
                                .longValue()
                )
        );
    }


    private ApiException invalidEmployee() {

        return new ApiException(

                HttpStatus.UNAUTHORIZED,

                ErrorCode.INVALID_TOKEN,

                "Employee account is unavailable"
        );
    }


    private String getFullName(Employee employee) {

        if (employee.getLastName() == null
                || employee.getLastName().isBlank()) {

            return employee.getFirstName();
        }

        return employee.getFirstName()
                + " "
                + employee.getLastName();
    }
}

