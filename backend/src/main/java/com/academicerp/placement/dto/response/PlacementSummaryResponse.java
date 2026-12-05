
package com.academicerp.placement.dto.response;

import java.math.BigDecimal;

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
public class PlacementSummaryResponse {

    private Long placementId;

    private Long organisationId;

    private String organisationName;

    private String profile;

    private BigDecimal minimumGrade;

    private Integer intake;

    private long selectedCount;

    private long remainingIntake;

    private long applicantCount;

    private long eligibleCount;

    private boolean intakeFull;

}
