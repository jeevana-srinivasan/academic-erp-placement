package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "domains",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_domains_program_batch",
                        columnNames = {"program", "batch"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Long domainId;

    @Column(name = "program", nullable = false,
            length = 100)
    private String program;

    @Column(name = "batch", nullable = false)
    private Integer batch;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification",
            columnDefinition = "TEXT")
    private String qualification;

}

