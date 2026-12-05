
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Placement;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface PlacementRepository
        extends JpaRepository<Placement, Long> {

    @EntityGraph(attributePaths = "organisation")
    List<Placement> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "organisation")
    @Query("""
            SELECT p
            FROM Placement p
            WHERE p.id = :placementId
            """)
    Optional<Placement> findByIdWithOrganisation(
            @Param("placementId") Long placementId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM Placement p
            WHERE p.id = :placementId
            """)
    Optional<Placement> findByIdForUpdate(
            @Param("placementId") Long placementId
    );

}

