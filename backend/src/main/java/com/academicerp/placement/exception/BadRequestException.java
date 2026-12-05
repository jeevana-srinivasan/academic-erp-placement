
package com.academicerp.placement.exception;

import com.academicerp.placement.enums.ErrorCode;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiException {

    public BadRequestException(
            ErrorCode errorCode,
            String message
    ) {

        super(
                HttpStatus.BAD_REQUEST,
                errorCode,
                message
        );
    }

}
