
package com.academicerp.placement.service;

import com.academicerp.placement.dto.response.DomainResponse;
import com.academicerp.placement.dto.response.SpecialisationResponse;

import com.academicerp.placement.entity.Domain;
import com.academicerp.placement.entity.Specialisation;

import com.academicerp.placement.repository.DomainRepository;
import com.academicerp.placement.repository.SpecialisationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceDataService {

    private final DomainRepository domainRepository;

    private final SpecialisationRepository
            specialisationRepository;


    public List<DomainResponse> getAllDomains() {

        return domainRepository
                .findAllByOrderByProgramAscBatchAsc()
                .stream()
                .map(ReferenceDataService::toDomainResponse)
                .toList();
    }


    public List<SpecialisationResponse>
    getAllSpecialisations() {

        return specialisationRepository
                .findAllByOrderByNameAsc()
                .stream()
                .map(
                        ReferenceDataService::toSpecialisationResponse
                )
                .toList();
    }


    public static DomainResponse toDomainResponse(
            Domain domain
    ) {

        if (domain == null) {
            return null;
        }

        return DomainResponse.builder()

                .domainId(domain.getDomainId())

                .program(domain.getProgram())

                .batch(domain.getBatch())

                .build();
    }


    public static SpecialisationResponse
    toSpecialisationResponse(
            Specialisation specialisation
    ) {

        if (specialisation == null) {
            return null;
        }

        return SpecialisationResponse.builder()

                .specialisationId(
                        specialisation.getSpecialisationId()
                )

                .code(specialisation.getCode())

                .name(specialisation.getName())

                .build();
    }

}

