package com.academicerp.placement.security;

import com.academicerp.placement.enums.ErrorCode;

import lombok.Getter;

import org.springframework.security.core.AuthenticationException;

@Getter
public class EmployeeSecurityException
        extends AuthenticationException {

    private final ErrorCode errorCode;

    private final int status;

    public EmployeeSecurityException(
            ErrorCode errorCode,
            int status,
            String message
    ) {

        super(message);

        this.errorCode = errorCode;
        this.status = status;
    }
}
