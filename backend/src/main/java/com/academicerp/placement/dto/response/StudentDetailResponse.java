
package com.academicerp.placement.dto.response;

import com.academicerp.placement.enums.ApplicationStatusFilter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDetailResponse {

    private Long studentId;

    private String rollNumber;

    private String firstName;

    private String lastName;

    private String fullName;

    private String email;

    private BigDecimal cgpa;

    private Integer totalCredits;

    private Integer graduationYear;

    private DomainResponse domain;

    private SpecialisationResponse specialisation;

    private Long placementId;

    private Long applicationId;

    private ApplicationStatusFilter applicationStatus;

    private String about;

    private String comments;

    private LocalDate applicationDate;

    private boolean cvAvailable;

    private boolean eligible;

    @Builder.Default
    private List<String> eligibilityReasons =
            List.of();

    private boolean placed;

    private Long selectedPlacementId;

    private boolean selectable;

    @Builder.Default
    private List<String> selectionBlockingReasons =
            List.of();

}

