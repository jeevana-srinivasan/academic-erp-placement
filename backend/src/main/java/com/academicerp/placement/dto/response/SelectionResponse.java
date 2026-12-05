
package com.academicerp.placement.dto.response;

import com.academicerp.placement.enums.ApplicationStatus;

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
public class SelectionResponse {

    private Long placementId;

    private Long studentId;

    private Long applicationId;

    private String studentName;

    private String organisationName;

    private String profile;

    private ApplicationStatus applicationStatus;

    private long selectedCount;

    private long remainingIntake;

    private int otherApplicationsUpdated;

    private String message;

}
