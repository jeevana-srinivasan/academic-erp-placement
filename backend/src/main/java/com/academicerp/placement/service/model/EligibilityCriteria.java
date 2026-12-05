
package com.academicerp.placement.service.model;

import java.math.BigDecimal;
import java.util.Set;

public record EligibilityCriteria(

        BigDecimal minimumGrade,

        Set<Long> allowedDomainIds,

        Set<Long> allowedSpecialisationIds

) {

    public EligibilityCriteria {

        allowedDomainIds =
                Set.copyOf(allowedDomainIds);

        allowedSpecialisationIds =
                Set.copyOf(allowedSpecialisationIds);
    }

}
