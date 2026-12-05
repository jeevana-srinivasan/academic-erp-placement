
package com.academicerp.placement.exception;

import com.academicerp.placement.enums.ErrorCode;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends ApiException {

    public ForbiddenException(
            ErrorCode errorCode,
            String message
    ) {

        super(
                HttpStatus.FORBIDDEN,
                errorCode,
                message
        );
    }

}
