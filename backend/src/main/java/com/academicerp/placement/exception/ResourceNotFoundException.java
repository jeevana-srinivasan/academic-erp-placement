
package com.academicerp.placement.exception;

import com.academicerp.placement.enums.ErrorCode;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException
        extends ApiException {

    public ResourceNotFoundException(
            ErrorCode errorCode,
            String message
    ) {

        super(
                HttpStatus.NOT_FOUND,
                errorCode,
                message
        );
    }

}

