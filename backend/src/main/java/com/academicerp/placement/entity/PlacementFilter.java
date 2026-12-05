
package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "placement_filter",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_placement_filter_domain",
                        columnNames = {"placement_id", "domain"}
                ),
                @UniqueConstraint(
                        name = "uq_placement_filter_specialisation",
                        columnNames = {"placement_id", "specialisation"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class PlacementFilter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specialisation")
    private Specialisation specialisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "domain")
    private Domain domain;

}

