
package com.academicerp.placement.entity;

import com.academicerp.placement.enums.ApplicationStatus;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "placement_student",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_placement_student_application",
                        columnNames = {"placement_id", "student_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class PlacementStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "cv_application",
            columnDefinition = "TEXT")
    private String cvApplication;

    @Column(name = "about",
            columnDefinition = "TEXT")
    private String about;

    @Enumerated(EnumType.STRING)
    @Column(name = "acceptance", nullable = false,
            length = 20)
    private ApplicationStatus acceptance =
            ApplicationStatus.APPLIED;

    @Column(name = "comments",
            columnDefinition = "TEXT")
    private String comments;

    @Column(name = "date", nullable = false)
    private LocalDate date = LocalDate.now();

}

