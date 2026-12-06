package com.academicerp.placement.security.jwt;

import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.repository.EmployeeRepository;

import com.academicerp.placement.security.EmployeeAccessValidator;
import com.academicerp.placement.security.EmployeeSecurityException;

import org.springframework.dao.DataAccessException;

import org.springframework.security.authentication.AuthenticationServiceException;

import lombok.RequiredArgsConstructor;

import org.springframework.core.convert.converter.Converter;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EmployeeJwtAuthenticationConverter implements

        Converter<Jwt, AbstractAuthenticationToken> {

    private final EmployeeRepository employeeRepository;

    private final EmployeeAccessValidator accessValidator;


    @Override
    @Transactional(readOnly = true)
    public AbstractAuthenticationToken convert(
            Jwt jwt
    ) {

        Long employeeId;

        Role tokenRole;

        int tokenVersion;


        try {

            employeeId =
                    Long.valueOf(jwt.getSubject());

            tokenRole =
                    Role.valueOf(
                            jwt.getClaimAsString("role")
                    );

            tokenVersion =
                    Math.toIntExact(
                            ((Number) jwt.getClaim("ver"))
                                    .longValue()
                    );

        } catch (RuntimeException exception) {

            throw new EmployeeSecurityException(

                    ErrorCode.INVALID_TOKEN,

                    401,

                    "Invalid authentication token"
            );
        }


        Employee employee;

        try {

            employee = employeeRepository

                    .findById(employeeId)

                    .orElseThrow(() ->

                            new EmployeeSecurityException(

                                    ErrorCode.INVALID_TOKEN,

                                    401,

                                    "Employee account is unavailable"
                            )
                    );

            accessValidator.validateToken(

                    employee,

                    tokenRole,

                    tokenVersion
            );

        } catch (DataAccessException exception) {

            throw new AuthenticationServiceException(

                    "Employee authentication service is unavailable",

                    exception
            );
        }



        SimpleGrantedAuthority authority =
                new SimpleGrantedAuthority(

                        "ROLE_" + employee.getRole().name()
                );


        return new JwtAuthenticationToken(

                jwt,

                List.of(authority),

                employeeId.toString()
        );
    }

}
