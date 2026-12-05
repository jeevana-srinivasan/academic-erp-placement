
package com.academicerp.placement.exception;

import com.academicerp.placement.enums.ErrorCode;

import lombok.Getter;

import org.springframework.http.HttpStatusCode;

@Getter
public class ApiException extends RuntimeException {

    private final HttpStatusCode status;

    private final ErrorCode errorCode;

    public ApiException(
            HttpStatusCode status,
            ErrorCode errorCode,
            String message
    ) {

        super(message);

        this.status = status;
        this.errorCode = errorCode;
    }

}

