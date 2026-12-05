
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.PlacementFilter;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementFilterRepository
        extends JpaRepository<PlacementFilter, Long> {

    @EntityGraph(attributePaths = {
            "domain",
            "specialisation"
    })
    List<PlacementFilter> findByPlacement_Id(
            Long placementId
    );

}

