
package com.academicerp.placement.dto.request;

import com.academicerp.placement.enums.StudentView;
import com.academicerp.placement.enums.ApplicationStatusFilter;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class StudentFilterRequest {

    private StudentView view = StudentView.ALL;

    @Size(
            max = 100,
            message = "Search must not exceed 100 characters"
    )
    private String search;

    @DecimalMin(
            value = "0.00",
            message = "Minimum CGPA cannot be below 0"
    )
    @DecimalMax(
            value = "10.00",
            message = "Minimum CGPA cannot exceed 10"
    )
    @Digits(
            integer = 2,
            fraction = 2,
            message = "Minimum CGPA must have at most two decimal places"
    )
    private BigDecimal minCgpa;

    @DecimalMin(
            value = "0.00",
            message = "Maximum CGPA cannot be below 0"
    )
    @DecimalMax(
            value = "10.00",
            message = "Maximum CGPA cannot exceed 10"
    )
    @Digits(
            integer = 2,
            fraction = 2,
            message = "Maximum CGPA must have at most two decimal places"
    )
    private BigDecimal maxCgpa;

    @Positive(message = "Domain ID must be positive")
    private Long domainId;

    @Positive(message = "Specialisation ID must be positive")
    private Long specialisationId;

    private ApplicationStatusFilter applicationStatus;

    private Boolean eligible;

    private Boolean placed;

    @Min(
            value = 1900,
            message = "Invalid graduation year"
    )
    @Max(
            value = 2100,
            message = "Invalid graduation year"
    )
    private Integer graduationYear;

    @AssertTrue(
            message = "Minimum CGPA cannot exceed maximum CGPA"
    )
    public boolean isCgpaRangeValid() {

        if (minCgpa == null || maxCgpa == null) {
            return true;
        }

        return minCgpa.compareTo(maxCgpa) <= 0;
    }

}

