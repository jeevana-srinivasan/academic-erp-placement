
package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "specialisation")
@Getter
@Setter
@NoArgsConstructor
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Long specialisationId;

    @Column(name = "code", nullable = false,
            unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false,
            length = 100)
    private String name;

    @Column(name = "description",
            columnDefinition = "TEXT")
    private String description;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "credits_required", nullable = false)
    private Integer creditsRequired;

}

