
package com.academicerp.placement.service;

import com.academicerp.placement.dto.request.UpdateEmployeeAccessRequest;
import com.academicerp.placement.dto.response.EmployeeResponse;

import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ConflictException;
import com.academicerp.placement.exception.ForbiddenException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import com.academicerp.placement.repository.EmployeeRepository;

import com.academicerp.placement.security.EmployeeAccessValidator;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    private final EmployeeAccessValidator accessValidator;


    // ========================================================
    // 1. Retrieve all employees
    // ========================================================

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository

                .findAllByOrderByEmployeeIdAsc()

                .stream()

                .map(this::toResponse)

                .toList();
    }


    // ========================================================
    // 2. Update employee access
    // ========================================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmployeeResponse updateEmployeeAccess(

            Long employeeId,

            UpdateEmployeeAccessRequest request,

            Jwt actorJwt

    ) {

        // Validate target employee ID.

        if (employeeId == null || employeeId <= 0) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Employee ID must be positive"
            );
        }


        // Validate request body.

        if (request == null
                || request.getEnabled() == null) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Access status is required"
            );
        }


        // Extract acting Admin identity from verified JWT.

        Long actorId = Long.valueOf(
                actorJwt.getSubject()
        );


        // Lock Admin records in a consistent order.

        List<Employee> admins =
                employeeRepository.findAllByRoleForUpdate(
                        Role.ADMIN
                );


        // Revalidate acting Admin after acquiring locks.

        Employee actor = admins.stream()

                .filter(admin -> Objects.equals(

                        admin.getEmployeeId(),

                        actorId
                ))

                .findFirst()

                .orElseThrow(() ->

                        new ForbiddenException(

                                ErrorCode.ACCESS_DENIED,

                                "Administrator access is required"
                        )
                );


        accessValidator.validateToken(

                actor,

                Role.valueOf(
                        actorJwt.getClaimAsString("role")
                ),

                Math.toIntExact(

                        ((Number) actorJwt.getClaim("ver"))
                                .longValue()
                )
        );


        // Retrieve and lock the target employee.

        Employee target = employeeRepository

                .findByIdForUpdate(employeeId)

                .orElseThrow(() ->

                        new ResourceNotFoundException(

                                ErrorCode.EMPLOYEE_NOT_FOUND,

                                "Employee was not found"
                        )
                );


        boolean requestedAccess = request.getEnabled();

        boolean currentAccess =
                Boolean.TRUE.equals(
                        target.getAccessEnabled()
                );


        // Prevent Admin from disabling their own account.

        if (!requestedAccess
                && Objects.equals(actorId, employeeId)) {

            throw new ConflictException(

                    ErrorCode.CANNOT_DISABLE_SELF,

                    "You cannot disable your own account"
            );
        }


        // Prevent enabling unauthorized Normal Users.

        if (requestedAccess

                && target.getRole() == Role.USER

                && (target.getDepartment() == null

                || !"Outreach".equalsIgnoreCase(

                target.getDepartment().getName()
        ))) {

            throw new ConflictException(

                    ErrorCode.INVALID_EMPLOYEE_ACCESS,

                    "Only Outreach Normal Users can be enabled"
            );
        }


        // Idempotent update: no actual state change.

        if (currentAccess == requestedAccess) {

            return toResponse(target);
        }


        // Protect the last active Admin.

        if (!requestedAccess

                && target.getRole() == Role.ADMIN

                && currentAccess) {

            long activeAdminCount = admins.stream()

                    .filter(admin -> Boolean.TRUE.equals(
                            admin.getAccessEnabled()
                    ))

                    .count();

            if (activeAdminCount <= 1) {

                throw new ConflictException(

                        ErrorCode.LAST_ACTIVE_ADMIN,

                        "The last active administrator cannot be disabled"
                );
            }
        }


        // Apply the requested change.

        target.setAccessEnabled(requestedAccess);


        // Revoke previously issued application JWTs.

        target.setTokenVersion(

                Math.incrementExact(
                        target.getTokenVersion()
                )
        );


        employeeRepository.flush();


        return toResponse(target);
    }


    // ========================================================
    // 3. Map Employee entity to response DTO
    // ========================================================

    private EmployeeResponse toResponse(
            Employee employee
    ) {

        return EmployeeResponse.builder()

                .employeeId(employee.getEmployeeId())

                .firstName(employee.getFirstName())

                .lastName(employee.getLastName())

                .fullName(getFullName(employee))

                .email(employee.getEmail())

                .title(employee.getTitle())

                .departmentId(

                        employee.getDepartment()
                                .getDepartmentId()
                )

                .departmentName(

                        employee.getDepartment()
                                .getName()
                )

                .role(employee.getRole())

                .accessEnabled(

                        Boolean.TRUE.equals(
                                employee.getAccessEnabled()
                        )
                )

                .googleLinked(
                        employee.getGoogleSubject() != null
                )

                .build();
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
