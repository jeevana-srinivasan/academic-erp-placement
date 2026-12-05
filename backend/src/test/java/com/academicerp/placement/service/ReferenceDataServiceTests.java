
package com.academicerp.placement.service;

import com.academicerp.placement.dto.response.DomainResponse;
import com.academicerp.placement.dto.response.SpecialisationResponse;

import com.academicerp.placement.entity.Domain;
import com.academicerp.placement.entity.Specialisation;

import com.academicerp.placement.repository.DomainRepository;
import com.academicerp.placement.repository.SpecialisationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReferenceDataServiceTests {

    private DomainRepository domainRepository;

    private SpecialisationRepository
            specialisationRepository;

    private ReferenceDataService service;


    @BeforeEach
    void setUp() {

        domainRepository =
                mock(DomainRepository.class);

        specialisationRepository =
                mock(SpecialisationRepository.class);

        service = new ReferenceDataService(

                domainRepository,

                specialisationRepository
        );
    }


    // --------------------------------------------------------
    // TEST 1: Domain retrieval and mapping
    // --------------------------------------------------------

    @Test
    void shouldRetrieveAndMapDomains() {

        Domain domain = new Domain();

        domain.setDomainId(2L);
        domain.setProgram("M.Tech CSE");
        domain.setBatch(2026);
        domain.setCapacity(150);

        when(
                domainRepository
                        .findAllByOrderByProgramAscBatchAsc()
        ).thenReturn(
                List.of(domain)
        );

        List<DomainResponse> result =
                service.getAllDomains();

        assertEquals(1, result.size());

        assertEquals(
                2L,
                result.get(0).getDomainId()
        );

        assertEquals(
                "M.Tech CSE",
                result.get(0).getProgram()
        );

        assertEquals(
                2026,
                result.get(0).getBatch()
        );

        verify(domainRepository)
                .findAllByOrderByProgramAscBatchAsc();
    }


    // --------------------------------------------------------
    // TEST 2: Specialisation retrieval and mapping
    // --------------------------------------------------------

    @Test
    void shouldRetrieveAndMapSpecialisations() {

        Specialisation specialisation =
                new Specialisation();

        specialisation.setSpecialisationId(1L);
        specialisation.setCode("TS");
        specialisation.setName("Theory & Systems");

        when(
                specialisationRepository
                        .findAllByOrderByNameAsc()
        ).thenReturn(
                List.of(specialisation)
        );

        List<SpecialisationResponse> result =
                service.getAllSpecialisations();

        assertEquals(1, result.size());

        assertEquals(
                1L,
                result.get(0).getSpecialisationId()
        );

        assertEquals(
                "TS",
                result.get(0).getCode()
        );

        assertEquals(
                "Theory & Systems",
                result.get(0).getName()
        );

        verify(specialisationRepository)
                .findAllByOrderByNameAsc();
    }


    // --------------------------------------------------------
    // TEST 3: Empty domain records
    // --------------------------------------------------------

    @Test
    void shouldReturnEmptyDomainList() {

        when(
                domainRepository
                        .findAllByOrderByProgramAscBatchAsc()
        ).thenReturn(
                List.of()
        );

        assertTrue(
                service.getAllDomains().isEmpty()
        );
    }


    // --------------------------------------------------------
    // TEST 4: Empty specialisation records
    // --------------------------------------------------------

    @Test
    void shouldReturnEmptySpecialisationList() {

        when(
                specialisationRepository
                        .findAllByOrderByNameAsc()
        ).thenReturn(
                List.of()
        );

        assertTrue(
                service.getAllSpecialisations().isEmpty()
        );
    }


    // --------------------------------------------------------
    // TEST 5: Optional association mapping
    // --------------------------------------------------------

    @Test
    void shouldHandleNullReferenceData() {

        assertNull(
                ReferenceDataService.toDomainResponse(null)
        );

        assertNull(

                ReferenceDataService
                        .toSpecialisationResponse(null)
        );
    }

}

