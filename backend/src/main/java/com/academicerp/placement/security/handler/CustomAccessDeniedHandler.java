package com.academicerp.placement.security.handler;

import com.academicerp.placement.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.security.web.access.AccessDeniedHandler;

import org.springframework.security.web.csrf.CsrfException;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler
        implements AccessDeniedHandler {

    private final SecurityErrorWriter errorWriter;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception
    ) throws IOException {

        if (exception instanceof CsrfException) {

            errorWriter.write(
                    request,
                    response,
                    403,
                    ErrorCode.CSRF_INVALID,
                    "CSRF token is missing or invalid"
            );

            return;
        }

        errorWriter.write(
                request,
                response,
                403,
                ErrorCode.ACCESS_DENIED,
                "You do not have permission to perform this operation"
        );
    }
}