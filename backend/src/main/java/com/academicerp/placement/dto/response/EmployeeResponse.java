
package com.academicerp.placement.dto.response;

import com.academicerp.placement.enums.Role;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {

    private Long employeeId;

    private String firstName;

    private String lastName;

    private String fullName;

    private String email;

    private String title;

    private Long departmentId;

    private String departmentName;

    private Role role;

    private boolean accessEnabled;

    private boolean googleLinked;

}

