
package com.academicerp.placement.exception;

import com.academicerp.placement.dto.response.ErrorResponse;
import com.academicerp.placement.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;

import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import org.springframework.web.bind.MissingServletRequestParameterException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import org.springframework.web.servlet.resource.NoResourceFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import com.academicerp.placement.security.EmployeeSecurityException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // --------------------------------------------------------
    // 1. Custom application exceptions
    // --------------------------------------------------------

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(
            ApiException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                exception.getStatus(),
                exception.getErrorCode(),
                exception.getMessage(),
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 2. DTO and request binding validation
    // --------------------------------------------------------

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            BindException exception,
            HttpServletRequest request
    ) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        for (FieldError fieldError :
                exception.getBindingResult().getFieldErrors()) {

            String message = fieldError.isBindingFailure()
                    ? "Invalid value"
                    : fieldError.getDefaultMessage();

            fieldErrors.putIfAbsent(
                    fieldError.getField(),
                    message == null
                            ? "Invalid value"
                            : message
            );
        }

        exception.getBindingResult()
                .getGlobalErrors()
                .forEach(error -> fieldErrors.putIfAbsent(
                        error.getObjectName(),
                        error.getDefaultMessage() == null
                                ? "Invalid request"
                                : error.getDefaultMessage()
                ));

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED,
                "Request validation failed",
                request,
                fieldErrors
        );
    }


    // --------------------------------------------------------
    // 3. Constraint violations
    // --------------------------------------------------------

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse>
    handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        exception.getConstraintViolations()
                .forEach(violation ->

                        fieldErrors.putIfAbsent(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED,
                "Request validation failed",
                request,
                fieldErrors
        );
    }


    // --------------------------------------------------------
    // 4. Controller method parameter validation
    // --------------------------------------------------------

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse>
    handleMethodValidation(
            HandlerMethodValidationException exception,
            HttpServletRequest request
    ) {

        if (exception.isForReturnValue()) {

            log.error(
                    "Controller return value validation failed",
                    exception
            );

            return buildResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ErrorCode.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred",
                    request,
                    null
            );
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED,
                "Request parameter validation failed",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 5. Malformed JSON request body
    // --------------------------------------------------------

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse>
    handleMalformedRequest(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.MALFORMED_REQUEST,
                "Request body is missing or contains invalid JSON values",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 6. Invalid path variable or query parameter
    // --------------------------------------------------------

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse>
    handleTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request
    ) {

        Map<String, String> fieldErrors = Map.of(
                exception.getName(),
                "Invalid parameter value"
        );

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.INVALID_REQUEST,
                "Invalid request parameter",
                request,
                fieldErrors
        );
    }


    // --------------------------------------------------------
    // 7. Missing required query parameter
    // --------------------------------------------------------

    @ExceptionHandler(
            MissingServletRequestParameterException.class
    )
    public ResponseEntity<ErrorResponse>
    handleMissingParameter(
            MissingServletRequestParameterException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.INVALID_REQUEST,
                "Required request parameter is missing",
                request,
                Map.of(
                        exception.getParameterName(),
                        "This parameter is required"
                )
        );
    }


    // --------------------------------------------------------
    // 8. Unsupported HTTP method
    // --------------------------------------------------------

    @ExceptionHandler(
            HttpRequestMethodNotSupportedException.class
    )
    public ResponseEntity<ErrorResponse>
    handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException exception,
            HttpServletRequest request
    ) {

        ErrorResponse response = createErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                ErrorCode.METHOD_NOT_ALLOWED,
                "HTTP method is not supported for this endpoint",
                request,
                null
        );

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(exception.getHeaders())
                .body(response);
    }


    // --------------------------------------------------------
    // 9. Unsupported request content type
    // --------------------------------------------------------

    @ExceptionHandler(
            HttpMediaTypeNotSupportedException.class
    )
    public ResponseEntity<ErrorResponse>
    handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                ErrorCode.UNSUPPORTED_MEDIA_TYPE,
                "Request content type is not supported",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 10. Missing endpoint or static resource
    // --------------------------------------------------------

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse>
    handleResourceNotFound(
            NoResourceFoundException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ErrorCode.RESOURCE_NOT_FOUND,
                "Requested resource was not found",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 11. Database integrity violation
    // --------------------------------------------------------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse>
    handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {

        log.warn(
                "Database integrity violation at {}",
                request.getRequestURI()
        );

        return buildResponse(
                HttpStatus.CONFLICT,
                ErrorCode.DATA_INTEGRITY_CONFLICT,
                "Operation conflicts with existing database records",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 12. Temporary database or locking failure
    // --------------------------------------------------------

    @ExceptionHandler({
            TransientDataAccessException.class,
            DataAccessResourceFailureException.class
    })
    public ResponseEntity<ErrorResponse>
    handleDatabaseUnavailable(
            Exception exception,
            HttpServletRequest request
    ) {

        log.error(
                "Database operation temporarily unavailable",
                exception
        );

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                ErrorCode.DATABASE_UNAVAILABLE,
                "Service temporarily unavailable. Please retry later",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 13. Security exceptions reaching Spring MVC
    // --------------------------------------------------------

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                ErrorCode.ACCESS_DENIED,
                "You do not have permission to perform this operation",
                request,
                null
        );
    }


    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse>
    handleAuthenticationException(
            AuthenticationException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.AUTHENTICATION_REQUIRED,
                "Authentication is required",
                request,
                null
        );
    }


    // --------------------------------------------------------
    // 14. Unexpected exceptions
    // --------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse>
    handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {

        log.error(
                "Unexpected application error at {}",
                request.getRequestURI(),
                exception
        );

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                request,
                null
        );
    }

    @ExceptionHandler(EmployeeSecurityException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeSecurityException(
            EmployeeSecurityException exception,
            HttpServletRequest request
    ) {

        return buildResponse(

                HttpStatusCode.valueOf(
                        exception.getStatus()
                ),

                exception.getErrorCode(),

                exception.getMessage(),

                request,

                null
        );
    }


    // --------------------------------------------------------
    // Helper methods
    // --------------------------------------------------------

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatusCode status,
            ErrorCode errorCode,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors
    ) {

        ErrorResponse response = createErrorResponse(
                status,
                errorCode,
                message,
                request,
                fieldErrors
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }


    private ErrorResponse createErrorResponse(
            HttpStatusCode status,
            ErrorCode errorCode,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors
    ) {

        HttpStatus resolvedStatus =
                HttpStatus.resolve(status.value());

        String reason;

        if (status.value() == 422) {

            reason = "Unprocessable Content";

        } else {

            reason = resolvedStatus != null
                    ? resolvedStatus.getReasonPhrase()
                    : "HTTP Error";
        }

        return ErrorResponse.builder()

                .timestamp(Instant.now())

                .status(status.value())

                .error(reason)

                .errorCode(errorCode.name())

                .message(message)

                .path(request.getRequestURI())

                .fieldErrors(fieldErrors)

                .build();
    }

}

