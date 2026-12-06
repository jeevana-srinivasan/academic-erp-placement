
package com.academicerp.placement.security;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.security.model.EmployeeIdentity;
import com.academicerp.placement.security.oauth.GoogleIdentityService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class GoogleIdentityIntegrationTests {

    @Autowired
    private GoogleIdentityService identityService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private boolean safeDatabase;


    @BeforeEach
    void verifyDatabase() {

        safeDatabase = "academic_erp_placement_test".equals(

                jdbcTemplate.queryForObject(

                        "SELECT current_database()",

                        String.class
                )
        );

        assertTrue(

                safeDatabase,

                "Refusing to modify a non-test database"
        );

        restoreSubjects();
    }


    @AfterEach
    void cleanUp() {

        if (safeDatabase) {

            restoreSubjects();
        }
    }


    private void restoreSubjects() {

        jdbcTemplate.update(

                """
                UPDATE employees
                SET google_subject = NULL
                WHERE employee_id IN (1, 2, 3, 5)
                """
        );
    }


    private String getSubject(Long employeeId) {

        return jdbcTemplate.queryForObject(

                """
                SELECT google_subject
                FROM employees
                WHERE employee_id = ?
                """,

                String.class,

                employeeId
        );
    }


    // TEST 1: First login commits Google subject.

    @Test
    void shouldPersistGoogleSubjectOnFirstLogin() {

        EmployeeIdentity identity =
                identityService.authenticateGoogleIdentity(

                        "outreach@example.com",

                        true,

                        "integration-subject-2"
                );

        assertEquals(2L, identity.employeeId());

        assertEquals(Role.USER, identity.role());

        assertEquals(

                "integration-subject-2",

                getSubject(2L)
        );
    }


    // TEST 2: Subsequent login with same subject succeeds.

    @Test
    void shouldAllowPreviouslyLinkedIdentity() {

        identityService.authenticateGoogleIdentity(

                "outreach@example.com",

                true,

                "integration-subject-2"
        );

        EmployeeIdentity identity =
                identityService.authenticateGoogleIdentity(

                        "outreach@example.com",

                        true,

                        "integration-subject-2"
                );

        assertEquals(2L, identity.employeeId());

        assertEquals(

                "integration-subject-2",

                getSubject(2L)
        );
    }


    // TEST 3: Subject mismatch preserves existing association.

    @Test
    void shouldRejectAndPreserveOriginalGoogleSubject() {

        identityService.authenticateGoogleIdentity(

                "outreach@example.com",

                true,

                "original-subject"
        );

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> identityService
                                .authenticateGoogleIdentity(

                                        "outreach@example.com",

                                        true,

                                        "different-subject"
                                )
                );

        assertEquals(

                ErrorCode.GOOGLE_IDENTITY_MISMATCH,

                exception.getErrorCode()
        );

        assertEquals(

                "original-subject",

                getSubject(2L)
        );
    }


    // TEST 4: Disabled employee must not be linked.

    @Test
    void shouldNotLinkDisabledEmployee() {

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> identityService
                                .authenticateGoogleIdentity(

                                        "meera@example.com",

                                        true,

                                        "disabled-subject"
                                )
                );

        assertEquals(

                ErrorCode.EMPLOYEE_DISABLED,

                exception.getErrorCode()
        );

        assertNull(getSubject(3L));
    }


    // TEST 5: Google identity cannot belong to two employees.

    @Test
    void shouldRejectDuplicateGoogleSubject() {

        identityService.authenticateGoogleIdentity(

                "admin@example.com",

                true,

                "shared-google-subject"
        );

        EmployeeSecurityException exception =
                assertThrows(

                        EmployeeSecurityException.class,

                        () -> identityService
                                .authenticateGoogleIdentity(

                                        "outreach@example.com",

                                        true,

                                        "shared-google-subject"
                                )
                );

        assertEquals(

                ErrorCode.GOOGLE_IDENTITY_MISMATCH,

                exception.getErrorCode()
        );

        assertEquals(

                "shared-google-subject",

                getSubject(1L)
        );

        assertNull(getSubject(2L));
    }


    // TEST 6: Admin can authenticate independently of department.

    @Test
    void shouldLinkEnabledAdmin() {

        EmployeeIdentity identity =
                identityService.authenticateGoogleIdentity(

                        "admin@example.com",

                        true,

                        "integration-admin-subject"
                );

        assertEquals(1L, identity.employeeId());

        assertEquals(Role.ADMIN, identity.role());

        assertEquals(

                "integration-admin-subject",

                getSubject(1L)
        );
    }
}

