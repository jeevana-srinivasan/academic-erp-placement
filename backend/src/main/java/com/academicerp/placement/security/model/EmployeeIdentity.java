package com.academicerp.placement.security.model;

import com.academicerp.placement.enums.Role;

public record EmployeeIdentity(

        Long employeeId,

        Role role,

        int tokenVersion

) {
}
