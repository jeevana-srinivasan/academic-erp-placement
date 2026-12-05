
package com.academicerp.placement.controller;

import com.academicerp.placement.dto.request.SelectStudentRequest;
import com.academicerp.placement.dto.request.StudentFilterRequest;

import com.academicerp.placement.dto.response.*;

import com.academicerp.placement.service.PlacementService;
import com.academicerp.placement.service.PlacementStudentService;
import com.academicerp.placement.service.SelectionService;
import com.academicerp.placement.service.CvService;

import com.academicerp.placement.service.model.CvFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/placements")
@RequiredArgsConstructor
public class PlacementController {

    private final PlacementService placementService;

    private final PlacementStudentService placementStudentService;

    private final SelectionService selectionService;

    private final CvService cvService;


    // ========================================================
    // 1. Retrieve all placement offers
    // ========================================================

    @GetMapping
    public List<PlacementSummaryResponse> getAllPlacements() {

        return placementService.getAllPlacements();
    }


    // ========================================================
    // 2. Retrieve placement details
    // ========================================================

    @GetMapping("/{placementId}")
    public PlacementDetailResponse getPlacementDetails(

            @PathVariable("placementId")
            @Positive Long placementId

    ) {

        return placementService.getPlacementDetails(
                placementId
        );
    }


    // ========================================================
    // 3. Retrieve and filter relevant students
    // ========================================================

    @GetMapping("/{placementId}/students")
    public List<PlacementStudentResponse> getStudents(

            @PathVariable("placementId")
            @Positive Long placementId,

            @Valid
            @ModelAttribute StudentFilterRequest filters

    ) {

        return placementStudentService.getStudents(
                placementId,
                filters
        );
    }


    // ========================================================
    // 4. Retrieve individual student details
    // ========================================================

    @GetMapping("/{placementId}/students/{studentId}")
    public StudentDetailResponse getStudentDetails(

            @PathVariable("placementId")
            @Positive Long placementId,

            @PathVariable("studentId")
            @Positive Long studentId

    ) {

        return placementStudentService.getStudentDetails(
                placementId,
                studentId
        );
    }


    // ========================================================
    // 5. Retrieve student CV
    // ========================================================

    @GetMapping("/{placementId}/students/{studentId}/cv")
    public ResponseEntity<byte[]> getStudentCv(

            @PathVariable("placementId")
            @Positive Long placementId,

            @PathVariable("studentId")
            @Positive Long studentId

    ) {

        CvFile cvFile = cvService.getCv(
                placementId,
                studentId
        );

        byte[] content = cvFile.content();

        String disposition = ContentDisposition

                .inline()

                .filename(cvFile.filename())

                .build()

                .toString();

        return ResponseEntity.ok()

                .contentType(MediaType.APPLICATION_PDF)

                .contentLength(content.length)

                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition
                )

                .header(
                        "X-Content-Type-Options",
                        "nosniff"
                )

                .cacheControl(CacheControl.noStore())

                .body(content);
    }


    // ========================================================
    // 6. Select student for a placement
    // ========================================================

    @PostMapping(
            value = "/{placementId}/select",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<SelectionResponse> selectStudent(

            @PathVariable("placementId")
            @Positive Long placementId,

            @Valid
            @RequestBody SelectStudentRequest request

    ) {

        SelectionResponse response =
                selectionService.selectStudent(
                        placementId,
                        request
                );

        return ResponseEntity.ok(response);
    }

}
