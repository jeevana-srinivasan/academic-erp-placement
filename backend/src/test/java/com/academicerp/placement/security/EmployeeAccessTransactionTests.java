
package com.academicerp.placement.security;

import com.academicerp.placement.dto.request.UpdateEmployeeAccessRequest;

import com.academicerp.placement.enums.Role;

import com.academicerp.placement.service.EmployeeService;
import com.academicerp.placement.service.AuthenticationService;

import com.academicerp.placement.security.jwt.JwtService;
import com.academicerp.placement.security.model.EmployeeIdentity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.security.core.AuthenticationException;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.ActiveProfiles;

import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EmployeeAccessTransactionTests {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private boolean safeDatabase;


    @BeforeEach
    void prepareFixtures() {

        safeDatabase = "academic_erp_placement_test".equals(

                jdbcTemplate.queryForObject(

                        "SELECT current_database()",

                        String.class
                )
        );

        assertTrue(
                safeDatabase,
                "Refusing to modify non-test database"
        );

        restoreFixtures();
    }


    @AfterEach
    void cleanUp() {

        if (safeDatabase) {

            restoreFixtures();
        }
    }


    private void restoreFixtures() {

        transactionTemplate.executeWithoutResult(status -> {

            jdbcTemplate.update(
                    """
                    UPDATE employees
                    SET role = 'ADMIN',
                        access_enabled = TRUE,
                        token_version = 0
                    WHERE employee_id = 1
                    """
            );

            jdbcTemplate.update(
                    """
                    UPDATE employees
                    SET role = 'USER',
                        access_enabled = TRUE,
                        token_version = 0
                    WHERE employee_id IN (2, 5)
                    """
            );
        });
    }


    private Jwt token(
            Long employeeId,
            Role role,
            int version
    ) {

        return jwtDecoder.decode(

                jwtService.generateToken(

                        new EmployeeIdentity(

                                employeeId,

                                role,

                                version
                        )
                )
        );
    }


    private UpdateEmployeeAccessRequest request(
            boolean enabled
    ) {

        return new UpdateEmployeeAccessRequest(enabled);
    }


    private boolean enabled(Long employeeId) {

        return Boolean.TRUE.equals(

                jdbcTemplate.queryForObject(

                        """
                        SELECT access_enabled
                        FROM employees
                        WHERE employee_id = ?
                        """,

                        Boolean.class,

                        employeeId
                )
        );
    }


    private int version(Long employeeId) {

        return jdbcTemplate.queryForObject(

                """
                SELECT token_version
                FROM employees
                WHERE employee_id = ?
                """,

                Integer.class,

                employeeId
        );
    }


    // TEST 1: Employee access update actually commits.

    @Test
    void shouldCommitAccessModification() {

        employeeService.updateEmployeeAccess(

                2L,

                request(false),

                token(1L, Role.ADMIN, 0)
        );

        assertFalse(enabled(2L));

        assertEquals(1, version(2L));
    }


    // TEST 2: Logout version modification actually commits.

    @Test
    void shouldCommitLogoutRevocation() {

        Jwt oldToken = token(
                2L,
                Role.USER,
                0
        );

        authenticationService.logout(oldToken);

        assertEquals(1, version(2L));

        assertThrows(

                EmployeeSecurityException.class,

                () -> authenticationService
                        .getCurrentUser(oldToken)
        );
    }


    // TEST 3: Rollback restores access and version.

    @Test
    void shouldRollbackAccessChangeOnTransactionFailure() {

        Jwt admin = token(
                1L,
                Role.ADMIN,
                0
        );

        assertThrows(

                IllegalStateException.class,

                () -> transactionTemplate.executeWithoutResult(

                        status -> {

                            employeeService.updateEmployeeAccess(

                                    2L,

                                    request(false),

                                    admin
                            );

                            throw new IllegalStateException(
                                    "Simulated transaction failure"
                            );
                        }
                )
        );

        assertTrue(enabled(2L));

        assertEquals(0, version(2L));
    }


    // TEST 4: Two Admins cannot disable each other.

    @Test
    void shouldPreventConcurrentAdminLockout()
            throws Exception {

        // Temporarily make employee 5 a second Admin.
        // This modification is only in our test database.

        jdbcTemplate.update(
                """
                UPDATE employees
                SET role = 'ADMIN'
                WHERE employee_id = 5
                """
        );

        Jwt adminOne = token(
                1L,
                Role.ADMIN,
                0
        );

        Jwt adminFive = token(
                5L,
                Role.ADMIN,
                0
        );

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch ready =
                new CountDownLatch(2);

        CountDownLatch start =
                new CountDownLatch(1);

        try {

            Future<Boolean> first = executor.submit(() -> {

                ready.countDown();

                if (!start.await(5, TimeUnit.SECONDS)) {

                    throw new IllegalStateException(
                            "Start timeout"
                    );
                }

                return tryDisable(5L, adminOne);
            });


            Future<Boolean> second = executor.submit(() -> {

                ready.countDown();

                if (!start.await(5, TimeUnit.SECONDS)) {

                    throw new IllegalStateException(
                            "Start timeout"
                    );
                }

                return tryDisable(1L, adminFive);
            });

            assertTrue(
                    ready.await(5, TimeUnit.SECONDS)
            );

            start.countDown();

            boolean firstSuccess =
                    first.get(15, TimeUnit.SECONDS);

            boolean secondSuccess =
                    second.get(15, TimeUnit.SECONDS);


            // Exactly one competing operation succeeds.

            assertNotEquals(
                    firstSuccess,
                    secondSuccess
            );


            Long activeAdmins =
                    jdbcTemplate.queryForObject(

                            """
                            SELECT COUNT(*)
                            FROM employees
                            WHERE role = 'ADMIN'
                              AND access_enabled = TRUE
                            """,

                            Long.class
                    );

            assertEquals(1L, activeAdmins);

        } finally {

            start.countDown();

            executor.shutdownNow();

            assertTrue(

                    executor.awaitTermination(
                            15,
                            TimeUnit.SECONDS
                    ),

                    "Concurrent workers did not terminate"
            );
        }
    }


    private boolean tryDisable(
            Long targetId,
            Jwt admin
    ) {

        try {

            employeeService.updateEmployeeAccess(

                    targetId,

                    request(false),

                    admin
            );

            return true;

        } catch (AuthenticationException exception) {

            // The other Admin has already disabled
            // this acting employee.

            return false;
        }
    }
}
