
package com.academicerp.placement.controller;

import com.academicerp.placement.dto.response.DomainResponse;
import com.academicerp.placement.dto.response.SpecialisationResponse;

import com.academicerp.placement.service.ReferenceDataService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferenceDataController {

    private final ReferenceDataService referenceDataService;


    @GetMapping("/domains")
    public List<DomainResponse> getDomains() {

        return referenceDataService.getAllDomains();
    }


    @GetMapping("/specialisations")
    public List<SpecialisationResponse> getSpecialisations() {

        return referenceDataService.getAllSpecialisations();
    }

}
