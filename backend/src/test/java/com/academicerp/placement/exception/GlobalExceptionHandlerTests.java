
package com.academicerp.placement.exception;

import com.academicerp.placement.dto.response.ErrorResponse;
import com.academicerp.placement.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTests {

    private GlobalExceptionHandler handler;

    private HttpServletRequest request;


    @BeforeEach
    void setUp() {

        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);

        when(request.getRequestURI())
                .thenReturn("/api/placements/101/select");
    }


    @Test
    void shouldReturn404ForMissingResource() {

        ResourceNotFoundException exception =

                new ResourceNotFoundException(

                        ErrorCode.STUDENT_NOT_FOUND,

                        "Student was not found"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleApiException(
                        exception,
                        request
                );

        assertEquals(
                404,
                response.getStatusCode().value()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "STUDENT_NOT_FOUND",
                response.getBody().getErrorCode()
        );
    }


    @Test
    void shouldReturn400ForInvalidRequest() {

        BadRequestException exception =

                new BadRequestException(

                        ErrorCode.INVALID_FILTER,

                        "Invalid student filter"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleApiException(
                        exception,
                        request
                );

        assertEquals(
                400,
                response.getStatusCode().value()
        );
    }


    @Test
    void shouldReturn409ForFullPlacement() {

        ConflictException exception =

                new ConflictException(

                        ErrorCode.PLACEMENT_INTAKE_FULL,

                        "No remaining slots are available"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleApiException(
                        exception,
                        request
                );

        assertEquals(
                409,
                response.getStatusCode().value()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "PLACEMENT_INTAKE_FULL",
                response.getBody().getErrorCode()
        );
    }


    @Test
    void shouldReturn422ForIneligibleStudent() {

        EligibilityException exception =
                new EligibilityException(
                        "Student is academically ineligible"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleApiException(
                        exception,
                        request
                );

        assertEquals(
                422,
                response.getStatusCode().value()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "STUDENT_INELIGIBLE",
                response.getBody().getErrorCode()
        );

        assertEquals(
                "/api/placements/101/select",
                response.getBody().getPath()
        );

        assertNotNull(
                response.getBody().getTimestamp()
        );
    }


    @Test
    void shouldReturn403ForForbiddenOperation() {

        ForbiddenException exception =

                new ForbiddenException(

                        ErrorCode.ACCESS_DENIED,

                        "Operation is forbidden"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleApiException(
                        exception,
                        request
                );

        assertEquals(
                403,
                response.getStatusCode().value()
        );
    }


    @Test
    void shouldNotExposeUnexpectedExceptionDetails() {

        RuntimeException exception =
                new RuntimeException(
                        "Sensitive internal database details"
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleUnexpectedException(
                        exception,
                        request
                );

        assertEquals(
                500,
                response.getStatusCode().value()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "An unexpected error occurred",
                response.getBody().getMessage()
        );

        assertEquals(
                "INTERNAL_SERVER_ERROR",
                response.getBody().getErrorCode()
        );

        assertFalse(
                response.getBody()
                        .getMessage()
                        .contains("Sensitive")
        );
    }

}
