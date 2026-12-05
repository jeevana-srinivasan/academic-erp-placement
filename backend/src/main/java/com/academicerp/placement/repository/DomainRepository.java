
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DomainRepository
        extends JpaRepository<Domain, Long> {

    List<Domain> findAllByOrderByProgramAscBatchAsc();

}
