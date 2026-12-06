package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Employee;
import com.academicerp.placement.enums.Role;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByGoogleSubject(String googleSubject);

    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByEmployeeId(Long employeeId);

    @EntityGraph(attributePaths = "department")
    List<Employee> findAllByOrderByEmployeeIdAsc();

    long countByRoleAndAccessEnabledTrue(Role role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM Employee e
            WHERE e.employeeId = :employeeId
            """)
    Optional<Employee> findByIdForUpdate(
            @Param("employeeId") Long employeeId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT e
       FROM Employee e
       WHERE e.email = :email
       """)
    Optional<Employee> findByEmailForUpdate(
            @Param("email") String email
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT e
       FROM Employee e
       WHERE e.role = :role
       ORDER BY e.employeeId ASC
       """)
    List<Employee> findAllByRoleForUpdate(
            @Param("role") Role role
    );

}
