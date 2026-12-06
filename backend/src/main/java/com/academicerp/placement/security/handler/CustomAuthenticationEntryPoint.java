package com.academicerp.placement.security.handler;

import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.security.EmployeeSecurityException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import org.springframework.security.web.AuthenticationEntryPoint;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    private final SecurityErrorWriter errorWriter;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        if (exception instanceof
                EmployeeSecurityException employeeException) {

            errorWriter.write(
                    request,
                    response,
                    employeeException.getStatus(),
                    employeeException.getErrorCode(),
                    employeeException.getMessage()
            );

            return;
        }

        if (exception instanceof AuthenticationServiceException) {

            log.error("Authentication service failed", exception);

            errorWriter.write(
                    request,
                    response,
                    503,
                    ErrorCode.DATABASE_UNAVAILABLE,
                    "Authentication service is temporarily unavailable"
            );

            return;
        }

        if (exception instanceof OAuth2AuthenticationException) {

            errorWriter.write(
                    request,
                    response,
                    401,
                    ErrorCode.INVALID_TOKEN,
                    "Authentication token is invalid or expired"
            );

            return;
        }

        errorWriter.write(
                request,
                response,
                401,
                ErrorCode.AUTHENTICATION_REQUIRED,
                "Authentication is required"
        );
    }
}
