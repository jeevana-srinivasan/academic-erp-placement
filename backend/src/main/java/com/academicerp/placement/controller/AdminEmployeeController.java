
package com.academicerp.placement.controller;

import com.academicerp.placement.dto.request.UpdateEmployeeAccessRequest;
import com.academicerp.placement.dto.response.EmployeeResponse;

import com.academicerp.placement.service.EmployeeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/employees")
@RequiredArgsConstructor
public class AdminEmployeeController {

    private final EmployeeService employeeService;


    // ========================================================
    // 1. List employees
    // ========================================================

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>>
    getAllEmployees() {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        employeeService.getAllEmployees()
                );
    }


    // ========================================================
    // 2. Enable or disable employee access
    // ========================================================

    @PatchMapping(

            value = "/{employeeId}/access",

            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<EmployeeResponse>
    updateEmployeeAccess(

            @PathVariable("employeeId")
            @Positive Long employeeId,

            @Valid
            @RequestBody UpdateEmployeeAccessRequest request,

            @AuthenticationPrincipal Jwt actorJwt

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(

                        employeeService.updateEmployeeAccess(

                                employeeId,

                                request,

                                actorJwt
                        )
                );
    }
}
