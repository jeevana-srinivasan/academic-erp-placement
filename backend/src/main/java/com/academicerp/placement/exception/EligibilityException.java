
package com.academicerp.placement.exception;

import com.academicerp.placement.enums.ErrorCode;

import org.springframework.http.HttpStatusCode;

public class EligibilityException extends ApiException {

    public EligibilityException(String message) {

        super(
                HttpStatusCode.valueOf(422),
                ErrorCode.STUDENT_INELIGIBLE,
                message
        );
    }

}

