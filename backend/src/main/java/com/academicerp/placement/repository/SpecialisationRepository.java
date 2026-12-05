
package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpecialisationRepository
        extends JpaRepository<Specialisation, Long> {

    List<Specialisation> findAllByOrderByNameAsc();

    Optional<Specialisation> findByCode(String code);

}

