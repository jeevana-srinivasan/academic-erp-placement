
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Student;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = {
            "domain",
            "specialisation",
            "placement"
    })
    List<Student> findAllByOrderByStudentIdAsc();

    @EntityGraph(attributePaths = {
            "domain",
            "specialisation",
            "placement"
    })
    Optional<Student> findByRollNumberIgnoreCase(
            String rollNumber
    );

    @EntityGraph(attributePaths = {
            "domain",
            "specialisation",
            "placement"
    })
    @Query("""
            SELECT s
            FROM Student s
            WHERE s.studentId = :studentId
            """)
    Optional<Student> findByIdWithDetails(
            @Param("studentId") Long studentId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM Student s
            WHERE s.studentId = :studentId
            """)
    Optional<Student> findByIdForUpdate(
            @Param("studentId") Long studentId
    );

}

