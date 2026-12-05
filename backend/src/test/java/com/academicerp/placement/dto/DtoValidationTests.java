
package com.academicerp.placement.dto;

import com.academicerp.placement.dto.request.*;
import com.academicerp.placement.enums.StudentView;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTests {

    private static ValidatorFactory validatorFactory;

    private static Validator validator;

    @BeforeAll
    static void setUp() {

        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {

        validatorFactory.close();
    }


    // TEST 1
    @Test
    void shouldAcceptValidSelectionRequest() {

        SelectStudentRequest request =
                new SelectStudentRequest(
                        1L,
                        "Selected after review"
                );

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 2
    @Test
    void shouldRejectMissingStudentId() {

        SelectStudentRequest request =
                new SelectStudentRequest(null, null);

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 3
    @Test
    void shouldRejectNonPositiveStudentId() {

        SelectStudentRequest request =
                new SelectStudentRequest(0L, null);

        assertFalse(
                validator.validate(request).isEmpty()
        );

        request.setStudentId(-1L);

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 4
    @Test
    void shouldRejectExcessivelyLongComments() {

        SelectStudentRequest request =
                new SelectStudentRequest(
                        1L,
                        "a".repeat(1001)
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 5
    @Test
    void shouldAcceptDefaultStudentFilters() {

        StudentFilterRequest request =
                new StudentFilterRequest();

        assertEquals(
                StudentView.ALL,
                request.getView()
        );

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 6
    @Test
    void shouldAcceptValidCgpaRange() {

        StudentFilterRequest request =
                new StudentFilterRequest();

        request.setMinCgpa(
                new BigDecimal("8.00")
        );

        request.setMaxCgpa(
                new BigDecimal("10.00")
        );

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 7
    @Test
    void shouldRejectReversedCgpaRange() {

        StudentFilterRequest request =
                new StudentFilterRequest();

        request.setMinCgpa(
                new BigDecimal("9.00")
        );

        request.setMaxCgpa(
                new BigDecimal("7.00")
        );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 8
    @Test
    void shouldRejectCgpaOutsideAllowedRange() {

        StudentFilterRequest request =
                new StudentFilterRequest();

        request.setMaxCgpa(
                new BigDecimal("11.00")
        );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 9
    @Test
    void shouldRejectExcessiveDecimalPrecision() {

        StudentFilterRequest request =
                new StudentFilterRequest();

        request.setMinCgpa(
                new BigDecimal("8.123")
        );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 10
    @Test
    void shouldRejectInvalidDomainId() {

        StudentFilterRequest request =
                new StudentFilterRequest();

        request.setDomainId(-1L);

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 11
    @Test
    void shouldRejectMissingEmployeeAccessStatus() {

        UpdateEmployeeAccessRequest request =
                new UpdateEmployeeAccessRequest();

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }


    // TEST 12
    @Test
    void shouldAcceptExplicitFalseAccessStatus() {

        UpdateEmployeeAccessRequest request =
                new UpdateEmployeeAccessRequest(false);

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }

}

