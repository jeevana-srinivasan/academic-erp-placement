
package com.academicerp.placement.service;

import com.academicerp.placement.dto.response.StudentDetailResponse;

import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.exception.ApiException;

import com.academicerp.placement.service.model.CvFile;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class CvServiceIntegrationTests {

    @Autowired
    private CvService cvService;

    @Autowired
    private PlacementStudentService studentService;


    @Test
    void shouldRetrieveActualDemoCv() {

        CvFile file = cvService.getCv(
                101L,
                2L
        );

        assertEquals(
                "DEMO002.pdf",
                file.filename()
        );

        assertTrue(
                file.content().length > 100
        );

        String signature = new String(

                file.content(),

                0,

                5,

                StandardCharsets.US_ASCII
        );

        assertEquals(
                "%PDF-",
                signature
        );
    }


    @Test
    void shouldReportCvAvailableInStudentDetails() {

        StudentDetailResponse response =
                studentService.getStudentDetails(
                        101L,
                        2L
                );

        assertTrue(response.isCvAvailable());
    }


    @Test
    void shouldReturn404WhenCvIsUnavailable() {

        ApiException exception = assertThrows(

                ApiException.class,

                () -> cvService.getCv(
                        101L,
                        1L
                )
        );

        assertEquals(

                ErrorCode.CV_NOT_FOUND,

                exception.getErrorCode()
        );

        assertEquals(
                404,
                exception.getStatus().value()
        );
    }

}

