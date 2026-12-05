
package com.academicerp.placement.service;

import com.academicerp.placement.entity.PlacementStudent;
import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.exception.ApiException;

import com.academicerp.placement.repository.PlacementRepository;
import com.academicerp.placement.repository.StudentRepository;
import com.academicerp.placement.repository.PlacementStudentRepository;

import com.academicerp.placement.service.model.CvFile;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import java.nio.charset.StandardCharsets;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CvServiceTests {

    @TempDir
    Path temporaryDirectory;

    private PlacementRepository placementRepository;

    private StudentRepository studentRepository;

    private PlacementStudentRepository applicationRepository;

    private CvService service;


    @BeforeEach
    void setUp() {

        placementRepository =
                mock(PlacementRepository.class);

        studentRepository =
                mock(StudentRepository.class);

        applicationRepository =
                mock(PlacementStudentRepository.class);

        service = new CvService(

                placementRepository,

                studentRepository,

                applicationRepository,

                temporaryDirectory.toString()
        );
    }


    private void prepareApplication(String filename) {

        PlacementStudent application =
                new PlacementStudent();

        application.setId(1L);

        application.setCvApplication(filename);

        when(
                placementRepository.existsById(101L)
        ).thenReturn(true);

        when(
                studentRepository.existsById(2L)
        ).thenReturn(true);

        when(
                applicationRepository
                        .findByPlacement_IdAndStudent_StudentId(
                                101L, 2L
                        )
        ).thenReturn(
                Optional.of(application)
        );
    }


    private void assertError(
            ErrorCode expectedCode,
            int expectedStatus
    ) {

        ApiException exception = assertThrows(

                ApiException.class,

                () -> service.getCv(101L, 2L)
        );

        assertEquals(
                expectedCode,
                exception.getErrorCode()
        );

        assertEquals(
                expectedStatus,
                exception.getStatus().value()
        );
    }


    // TEST 1: Retrieve PDF content

    @Test
    void shouldRetrieveExistingPdf() throws Exception {

        prepareApplication("DEMO002.pdf");

        byte[] content = "%PDF-1.4\nTest fixture\n"

                .getBytes(StandardCharsets.US_ASCII);

        Files.write(

                temporaryDirectory.resolve("DEMO002.pdf"),

                content
        );

        CvFile result = service.getCv(101L, 2L);

        assertEquals("DEMO002.pdf", result.filename());

        assertArrayEquals(content, result.content());
    }


    // TEST 2: Missing CV reference

    @Test
    void shouldRejectMissingCvReference() {

        prepareApplication(null);

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 3: File does not exist

    @Test
    void shouldRejectMissingPhysicalFile() {

        prepareApplication("missing.pdf");

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 4: Path traversal

    @Test
    void shouldRejectPathTraversal() {

        prepareApplication("../private.pdf");

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 5: Absolute path

    @Test
    void shouldRejectAbsoluteFilePath() {

        prepareApplication("/tmp/private.pdf");

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 6: Unsupported file extension

    @Test
    void shouldRejectNonPdfFilename() {

        prepareApplication("document.txt");

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 7: Non-PDF content

    @Test
    void shouldRejectInvalidPdfSignature()
            throws Exception {

        prepareApplication("invalid.pdf");

        Files.writeString(

                temporaryDirectory.resolve("invalid.pdf"),

                "This is not a PDF document"
        );

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 8: Student has no application

    @Test
    void shouldRejectMissingApplication() {

        when(
                placementRepository.existsById(101L)
        ).thenReturn(true);

        when(
                studentRepository.existsById(2L)
        ).thenReturn(true);

        when(
                applicationRepository
                        .findByPlacement_IdAndStudent_StudentId(
                                101L, 2L
                        )
        ).thenReturn(
                Optional.empty()
        );

        assertError(
                ErrorCode.APPLICATION_NOT_FOUND,
                404
        );
    }


    // TEST 9: File exceeds permitted size

    @Test
    void shouldRejectOversizedFile()
            throws Exception {

        prepareApplication("large.pdf");

        Files.write(

                temporaryDirectory.resolve("large.pdf"),

                new byte[5 * 1024 * 1024 + 1]
        );

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 10: Symbolic link

    @Test
    void shouldRejectSymbolicLink()
            throws Exception {

        prepareApplication("linked.pdf");

        Path target = temporaryDirectory.resolve(
                "actual.pdf"
        );

        Files.writeString(
                target,
                "%PDF-1.4\nTest fixture\n"
        );

        Files.createSymbolicLink(

                temporaryDirectory.resolve("linked.pdf"),

                target
        );

        assertError(
                ErrorCode.CV_NOT_FOUND,
                404
        );
    }


    // TEST 11: Missing placement

    @Test
    void shouldRejectNonexistentPlacement() {

        when(
                placementRepository.existsById(101L)
        ).thenReturn(false);

        assertError(
                ErrorCode.PLACEMENT_NOT_FOUND,
                404
        );
    }


    // TEST 12: Missing student

    @Test
    void shouldRejectNonexistentStudent() {

        when(
                placementRepository.existsById(101L)
        ).thenReturn(true);

        when(
                studentRepository.existsById(2L)
        ).thenReturn(false);

        assertError(
                ErrorCode.STUDENT_NOT_FOUND,
                404
        );
    }

}

