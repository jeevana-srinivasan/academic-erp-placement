
package com.academicerp.placement.service.model;

import java.util.List;

public record SelectionAvailability(

        boolean selectable,

        List<String> blockingReasons

) {

    public SelectionAvailability {

        blockingReasons =
                List.copyOf(blockingReasons);
    }

}

