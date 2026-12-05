package com.academicerp.placement.entity;

import com.academicerp.placement.enums.Role;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "first_name", nullable = false,
            length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "email", nullable = false,
            unique = true, length = 254)
    private String email;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "photograph_path",
            columnDefinition = "TEXT")
    private String photographPath;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department", nullable = false)
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role = Role.USER;

    @Column(name = "access_enabled", nullable = false)
    private Boolean accessEnabled = false;

    @Column(name = "google_subject",
            unique = true, length = 255)
    private String googleSubject;

    @Column(name = "token_version", nullable = false)
    private Integer tokenVersion = 0;

}

