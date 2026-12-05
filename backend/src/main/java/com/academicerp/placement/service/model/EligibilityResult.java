
package com.academicerp.placement.service.model;

import java.util.List;

public record EligibilityResult(

        boolean eligible,

        List<String> reasons

) {

    public EligibilityResult {

        reasons = List.copyOf(reasons);
    }

}

