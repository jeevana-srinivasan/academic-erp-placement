
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.PlacementStudent;
import com.academicerp.placement.enums.ApplicationStatus;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlacementStudentRepository
        extends JpaRepository<PlacementStudent, Long> {

    @EntityGraph(attributePaths = "student")
    List<PlacementStudent> findByPlacement_Id(
            Long placementId
    );

    Optional<PlacementStudent>
    findByPlacement_IdAndStudent_StudentId(
            Long placementId,
            Long studentId
    );

    long countByPlacement_Id(Long placementId);

    long countByPlacement_IdAndAcceptance(
            Long placementId,
            ApplicationStatus acceptance
    );

    @EntityGraph(attributePaths = "placement")
    List<PlacementStudent> findByStudent_StudentId(
            Long studentId
    );

    List<PlacementStudent>
    findByStudent_StudentIdAndAcceptance(
            Long studentId,
            ApplicationStatus acceptance
    );

}
