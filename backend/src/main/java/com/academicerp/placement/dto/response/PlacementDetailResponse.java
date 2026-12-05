
package com.academicerp.placement.dto.response;

import java.math.BigDecimal;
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
public class PlacementDetailResponse {

    private Long placementId;

    private Long organisationId;

    private String organisationName;

    private String organisationAddress;

    private String profile;

    private String description;

    private BigDecimal minimumGrade;

    private Integer intake;

    private long selectedCount;

    private long remainingIntake;

    private long applicantCount;

    private long eligibleCount;

    private boolean intakeFull;

    @Builder.Default
    private List<DomainResponse> allowedDomains =
            List.of();

    @Builder.Default
    private List<SpecialisationResponse>
            allowedSpecialisations = List.of();

}
