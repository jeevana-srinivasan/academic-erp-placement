
package com.academicerp.placement.service;

import com.academicerp.placement.dto.request.SelectStudentRequest;
import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.exception.ApiException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class SelectionConcurrencyTests {

    @Autowired
    private SelectionService selectionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private boolean safeDatabase;


    private record Outcome(
            boolean success,
            ErrorCode errorCode
    ) {
    }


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

        resetTestStudents();
    }


    @AfterEach
    void restoreTestData() {

        if (safeDatabase) {
            resetTestStudents();
        }
    }


    private void resetTestStudents() {

        transactionTemplate.executeWithoutResult(status -> {

            jdbcTemplate.update(
                    """
                    UPDATE placement_student
                    SET acceptance = 'APPLIED',
                        comments = NULL
                    WHERE student_id IN (1, 2)
                    """
            );

            jdbcTemplate.update(
                    """
                    UPDATE students
                    SET placement_id = NULL
                    WHERE student_id IN (1, 2)
                    """
            );
        });
    }


    private SelectStudentRequest request(Long studentId) {

        return new SelectStudentRequest(
                studentId,
                "Concurrency test selection"
        );
    }


    private long selectedCount(Long placementId) {

        return jdbcTemplate.queryForObject(

                """
                SELECT COUNT(*)
                FROM placement_student
                WHERE placement_id = ?
                  AND acceptance = 'SELECTED'
                """,

                Long.class,

                placementId
        );
    }


    private Outcome attempt(
            Long placementId,
            Long studentId
    ) {

        try {

            selectionService.selectStudent(
                    placementId,
                    request(studentId)
            );

            return new Outcome(true, null);

        } catch (ApiException exception) {

            return new Outcome(
                    false,
                    exception.getErrorCode()
            );
        }
    }


    private List<Outcome> runConcurrently(
            Long firstPlacement,
            Long firstStudent,
            Long secondPlacement,
            Long secondStudent
    ) throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch ready =
                new CountDownLatch(2);

        CountDownLatch start =
                new CountDownLatch(1);

        try {

            Future<Outcome> first = executor.submit(() -> {

                ready.countDown();

                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Start signal timed out"
                    );
                }

                return attempt(
                        firstPlacement,
                        firstStudent
                );
            });


            Future<Outcome> second = executor.submit(() -> {

                ready.countDown();

                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Start signal timed out"
                    );
                }

                return attempt(
                        secondPlacement,
                        secondStudent
                );
            });


            assertTrue(
                    ready.await(5, TimeUnit.SECONDS)
            );

            start.countDown();


            return List.of(

                    first.get(15, TimeUnit.SECONDS),

                    second.get(15, TimeUnit.SECONDS)
            );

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


    // TEST 1: Real transaction commit

    @Test
    void shouldCommitSuccessfulSelection() {

        selectionService.selectStudent(
                101L,
                request(1L)
        );

        Long finalPlacement = jdbcTemplate.queryForObject(

                """
                SELECT placement_id
                FROM students
                WHERE student_id = 1
                """,

                Long.class
        );

        assertEquals(101L, finalPlacement);

        assertEquals(1L, selectedCount(101L));

        Long pendingApplications =
                jdbcTemplate.queryForObject(

                        """
                        SELECT COUNT(*)
                        FROM placement_student
                        WHERE student_id = 1
                          AND acceptance = 'APPLIED'
                        """,

                        Long.class
                );

        assertEquals(0L, pendingApplications);
    }


    // TEST 2: Two students competing for one slot

    @Test
    void shouldPreventConcurrentOverSelection()
            throws Exception {

        List<Outcome> outcomes = runConcurrently(

                106L, 1L,

                106L, 2L
        );

        long successes = outcomes.stream()

                .filter(Outcome::success)

                .count();

        assertEquals(1L, successes);

        Outcome failure = outcomes.stream()

                .filter(outcome -> !outcome.success())

                .findFirst()

                .orElseThrow();

        assertEquals(

                ErrorCode.PLACEMENT_INTAKE_FULL,

                failure.errorCode()
        );

        assertEquals(1L, selectedCount(106L));
    }


    // TEST 3: Same student selected for different offers

    @Test
    void shouldPreventConcurrentMultipleFinalPlacements()
            throws Exception {

        List<Outcome> outcomes = runConcurrently(

                101L, 1L,

                102L, 1L
        );

        long successes = outcomes.stream()

                .filter(Outcome::success)

                .count();

        assertEquals(1L, successes);

        Outcome failure = outcomes.stream()

                .filter(outcome -> !outcome.success())

                .findFirst()

                .orElseThrow();

        assertEquals(

                ErrorCode.STUDENT_ALREADY_PLACED,

                failure.errorCode()
        );


        Long studentSelectedCount =
                jdbcTemplate.queryForObject(

                        """
                        SELECT COUNT(*)
                        FROM placement_student
                        WHERE student_id = 1
                          AND acceptance = 'SELECTED'
                        """,

                        Long.class
                );

        assertEquals(1L, studentSelectedCount);


        Long finalPlacement =
                jdbcTemplate.queryForObject(

                        """
                        SELECT placement_id
                        FROM students
                        WHERE student_id = 1
                        """,

                        Long.class
                );

        Long selectedApplicationPlacement =
                jdbcTemplate.queryForObject(

                        """
                        SELECT placement_id
                        FROM placement_student
                        WHERE student_id = 1
                          AND acceptance = 'SELECTED'
                        """,

                        Long.class
                );

        assertEquals(
                finalPlacement,
                selectedApplicationPlacement
        );
    }


    // TEST 4: Transaction rollback after flushed changes

    @Test
    void shouldRollbackSelectionWhenTransactionFails() {

        assertThrows(

                IllegalStateException.class,

                () -> transactionTemplate.executeWithoutResult(
                        status -> {

                            selectionService.selectStudent(
                                    101L,
                                    request(1L)
                            );

                            throw new IllegalStateException(
                                    "Simulated failure before commit"
                            );
                        })
        );

        Long finalPlacement = jdbcTemplate.queryForObject(

                """
                SELECT placement_id
                FROM students
                WHERE student_id = 1
                """,

                Long.class
        );

        assertNull(finalPlacement);

        assertEquals(0L, selectedCount(101L));

        Long pendingApplications =
                jdbcTemplate.queryForObject(

                        """
                        SELECT COUNT(*)
                        FROM placement_student
                        WHERE student_id = 1
                          AND acceptance = 'APPLIED'
                        """,

                        Long.class
                );

        assertEquals(3L, pendingApplications);
    }

}

