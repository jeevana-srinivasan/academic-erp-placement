
package com.academicerp.placement.service;

import com.academicerp.placement.entity.PlacementStudent;

import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.exception.ApiException;
import com.academicerp.placement.exception.BadRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;

import com.academicerp.placement.repository.PlacementRepository;
import com.academicerp.placement.repository.StudentRepository;
import com.academicerp.placement.repository.PlacementStudentRepository;

import com.academicerp.placement.service.model.CvFile;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class CvService {

    private static final int MAX_FILE_SIZE =
            5 * 1024 * 1024;

    private final PlacementRepository placementRepository;

    private final StudentRepository studentRepository;

    private final PlacementStudentRepository
            placementStudentRepository;

    private final Path storageDirectory;


    // Explicit constructor because the storage directory
    // is supplied through Spring configuration.

    public CvService(

            PlacementRepository placementRepository,

            StudentRepository studentRepository,

            PlacementStudentRepository
                    placementStudentRepository,

            @Value("${app.cv.directory:demo-cvs}")
            String storageDirectory

    ) {

        this.placementRepository =
                placementRepository;

        this.studentRepository =
                studentRepository;

        this.placementStudentRepository =
                placementStudentRepository;

        this.storageDirectory =
                Path.of(storageDirectory)
                        .toAbsolutePath()
                        .normalize();
    }


    @Transactional(readOnly = true)
    public CvFile getCv(
            Long placementId,
            Long studentId
    ) {

        // 1. Validate IDs

        if (placementId == null || placementId <= 0

                || studentId == null || studentId <= 0) {

            throw new BadRequestException(

                    ErrorCode.INVALID_REQUEST,

                    "Placement and student IDs must be positive"
            );
        }


        // 2. Verify placement exists

        if (!placementRepository.existsById(placementId)) {

            throw new ResourceNotFoundException(

                    ErrorCode.PLACEMENT_NOT_FOUND,

                    "Placement was not found"
            );
        }


        // 3. Verify student exists

        if (!studentRepository.existsById(studentId)) {

            throw new ResourceNotFoundException(

                    ErrorCode.STUDENT_NOT_FOUND,

                    "Student was not found"
            );
        }


        // 4. Retrieve application for this offer

        PlacementStudent application =
                placementStudentRepository

                        .findByPlacement_IdAndStudent_StudentId(

                                placementId,

                                studentId
                        )

                        .orElseThrow(() ->

                                new ResourceNotFoundException(

                                        ErrorCode.APPLICATION_NOT_FOUND,

                                        "Student application was not found"
                                )
                        );


        // 5. Validate stored CV reference

        String filename = application.getCvApplication();

        if (filename == null || filename.isBlank()) {

            throw cvNotFound();
        }


        // Accept only simple, bounded PDF filenames.
        // Reject directory separators and path traversal.

        if (!filename.matches(

                "[A-Za-z0-9_-]{1,100}\\.pdf"

        )) {

            log.warn(
                    "Invalid CV reference for application {}",
                    application.getId()
            );

            throw cvNotFound();
        }


        // 6. Resolve and read file

        try {

            Path root = storageDirectory.toRealPath();

            Path file = root.resolve(filename).normalize();


            // Ensure file remains within the storage root.

            if (!file.startsWith(root)

                    || !Files.isRegularFile(
                    file,
                    LinkOption.NOFOLLOW_LINKS
            )) {

                throw cvNotFound();
            }


            if (Files.size(file) > MAX_FILE_SIZE) {

                throw cvNotFound();
            }


            byte[] content;

            try (InputStream input = Files.newInputStream(

                    file,

                    LinkOption.NOFOLLOW_LINKS

            )) {

                content = input.readNBytes(
                        MAX_FILE_SIZE + 1
                );
            }


            // Verify size again after reading.

            if (content.length > MAX_FILE_SIZE

                    || content.length < 5) {

                throw cvNotFound();
            }


            // Basic PDF signature verification.

            String signature = new String(

                    content,

                    0,

                    5,

                    StandardCharsets.US_ASCII
            );

            if (!"%PDF-".equals(signature)) {

                throw cvNotFound();
            }


            return new CvFile(
                    filename,
                    content
            );

        } catch (NoSuchFileException exception) {

            throw cvNotFound();

        } catch (IOException exception) {

            log.error(
                    "Could not read CV for application {}",
                    application.getId(),
                    exception
            );

            throw new ApiException(

                    HttpStatus.SERVICE_UNAVAILABLE,

                    ErrorCode.FILE_STORAGE_UNAVAILABLE,

                    "CV storage is temporarily unavailable"
            );
        }
    }


    private ResourceNotFoundException cvNotFound() {

        return new ResourceNotFoundException(

                ErrorCode.CV_NOT_FOUND,

                "CV document is unavailable"
        );
    }

}

