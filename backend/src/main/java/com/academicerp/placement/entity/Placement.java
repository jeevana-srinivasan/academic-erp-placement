
package com.academicerp.placement.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "placement")
@Getter
@Setter
@NoArgsConstructor
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisation", nullable = false)
    private Organisation organisation;

    @Column(name = "profile", nullable = false,
            length = 150)
    private String profile;

    @Column(name = "description",
            columnDefinition = "TEXT")
    private String description;

    @Column(name = "intake", nullable = false)
    private Integer intake;

    @Column(name = "minimum_grade",
            precision = 4, scale = 2)
    private BigDecimal minimumGrade;

}

