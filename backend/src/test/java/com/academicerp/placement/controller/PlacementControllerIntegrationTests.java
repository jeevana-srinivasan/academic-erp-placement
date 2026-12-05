
package com.academicerp.placement.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.context.annotation.Import;

import org.springframework.http.MediaType;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.web.servlet.MockMvc;

import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.hamcrest.Matchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(ControllerTestSecurityConfig.class)
@Transactional
@WithMockUser(
        username = "outreach-test",
        roles = {"USER"}
)
class PlacementControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @BeforeEach
    void verifyTestDatabase() {

        assertEquals(

                "academic_erp_placement_test",

                jdbcTemplate.queryForObject(
                        "SELECT current_database()",
                        String.class
                ),

                "Refusing to execute tests against a non-test database"
        );
    }


    // ========================================================
    // GET PLACEMENT ENDPOINTS
    // ========================================================

    // TEST 1

    @Test
    void shouldRetrieveAllPlacements() throws Exception {

        mockMvc.perform(
                        get("/api/placements")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(7)))

                .andExpect(jsonPath("$[0].placementId").value(101))

                .andExpect(jsonPath("$[0].organisationName")
                        .value("Cisco"));
    }


    // TEST 2

    @Test
    void shouldRetrievePlacementDetails() throws Exception {

        mockMvc.perform(
                        get("/api/placements/101")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.placementId").value(101))

                .andExpect(jsonPath("$.profile")
                        .value("Network Engineer"))

                .andExpect(jsonPath("$.intake").value(3))

                .andExpect(jsonPath("$.eligibleCount").value(6))

                .andExpect(jsonPath("$.applicantCount").value(10))

                .andExpect(jsonPath("$.remainingIntake").value(3))

                .andExpect(jsonPath("$.allowedDomains", hasSize(2)))

                .andExpect(jsonPath(
                        "$.allowedSpecialisations", hasSize(1)
                ));
    }


    // TEST 3

    @Test
    void shouldReturn404ForMissingPlacement()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/9999")
                )

                .andExpect(status().isNotFound())

                .andExpect(jsonPath("$.errorCode")
                        .value("PLACEMENT_NOT_FOUND"))

                .andExpect(jsonPath("$.status").value(404));
    }


    // TEST 4

    @Test
    void shouldReturn400ForNonNumericPlacementId()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/abc")
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errorCode")
                        .value("INVALID_REQUEST"));
    }


    // TEST 5

    @Test
    void shouldRejectNegativePlacementId()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/-1")
                )

                .andExpect(status().isBadRequest());
    }


    // ========================================================
    // STUDENT LIST AND FILTERS
    // ========================================================

    // TEST 6

    @Test
    void shouldRetrieveAllRelevantStudents()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/101/students")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(11)));
    }


    // TEST 7

    @Test
    void shouldRetrieveEligibleStudents()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("view", "ELIGIBLE")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(6)));
    }


    // TEST 8

    @Test
    void shouldRetrieveApplicants()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("view", "APPLICANTS")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(10)));
    }


    // TEST 9

    @Test
    void shouldApplyCombinedFilters()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("view", "ELIGIBLE")

                                .param("minCgpa", "8.50")

                                .param("placed", "false")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(3)))

                .andExpect(jsonPath("$[*].studentId",
                        contains(1, 2, 3)));
    }


    // TEST 10

    @Test
    void shouldSearchUsingRollNumber()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("search", "demo003")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(1)))

                .andExpect(jsonPath("$[0].studentId").value(3))

                .andExpect(jsonPath("$[0].applicationStatus")
                        .value("NOT_APPLIED"));
    }


    // TEST 11

    @Test
    void shouldReturnEmptyListForUnmatchedSearch()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("search", "NONEXISTENT")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(0)));
    }


    // TEST 12

    @Test
    void shouldRejectInvalidCgpaRange()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("minCgpa", "9.00")

                                .param("maxCgpa", "7.00")
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.status").value(400));
    }


    // TEST 13

    @Test
    void shouldRejectInvalidViewEnum()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("view", "UNKNOWN")
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.status").value(400));
    }


    // TEST 14

    @Test
    void shouldRejectNonNumericCgpa()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("minCgpa", "abc")
                )

                .andExpect(status().isBadRequest());
    }


    // TEST 15

    @Test
    void shouldRejectUnknownDomainFilter()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students")

                                .param("domainId", "9999")
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errorCode")
                        .value("INVALID_FILTER"));
    }


    // ========================================================
    // STUDENT DETAILS
    // ========================================================

    // TEST 16

    @Test
    void shouldRetrieveStudentDetails()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/101/students/1")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.fullName")
                        .value("Ananya Rao"))

                .andExpect(jsonPath("$.eligible").value(true))

                .andExpect(jsonPath("$.selectable").value(true))

                .andExpect(jsonPath("$.applicationStatus")
                        .value("APPLIED"));
    }


    // TEST 17

    @Test
    void shouldRejectMissingStudent()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/101/students/9999")
                )

                .andExpect(status().isNotFound())

                .andExpect(jsonPath("$.errorCode")
                        .value("STUDENT_NOT_FOUND"));
    }


    // TEST 18

    @Test
    void shouldRejectUnrelatedStudent()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/101/students/15")
                )

                .andExpect(status().isNotFound());
    }


    // ========================================================
    // CV ENDPOINT
    // ========================================================

    // TEST 19

    @Test
    void shouldReturnPdfCv()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/101/students/2/cv")
                )

                .andExpect(status().isOk())

                .andExpect(content().contentType(
                        MediaType.APPLICATION_PDF
                ))

                .andExpect(header().string(
                        "Content-Disposition",
                        containsString("DEMO002.pdf")
                ))

                .andExpect(header().string(
                        "Cache-Control",
                        containsString("no-store")
                ))

                .andExpect(result -> {

                    byte[] bytes = result
                            .getResponse()
                            .getContentAsByteArray();

                    assertTrue(bytes.length > 100);

                    assertEquals(
                            '%',
                            (char) bytes[0]
                    );
                });
    }


    // TEST 20

    @Test
    void shouldReturn404ForUnavailableCv()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements/101/students/1/cv")
                )

                .andExpect(status().isNotFound())

                .andExpect(jsonPath("$.errorCode")
                        .value("CV_NOT_FOUND"));
    }


    // ========================================================
    // SELECTION ENDPOINT
    // ========================================================

    // TEST 21

    @Test
    void shouldSuccessfullySelectStudent()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 1,
                            "comments": "Selected after review"
                        }
                        """)
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.studentId").value(1))

                .andExpect(jsonPath("$.placementId").value(101))

                .andExpect(jsonPath("$.applicationStatus")
                        .value("SELECTED"))

                .andExpect(jsonPath("$.selectedCount").value(1))

                .andExpect(jsonPath("$.remainingIntake").value(2))

                .andExpect(jsonPath("$.otherApplicationsUpdated")
                        .value(2));


        Long finalPlacement = jdbcTemplate.queryForObject(

                """
                SELECT placement_id
                FROM students
                WHERE student_id = 1
                """,

                Long.class
        );

        assertEquals(101L, finalPlacement);
    }


    // TEST 22

    @Test
    void shouldRejectMissingStudentId()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("{}")
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.status").value(400));
    }


    // TEST 23

    @Test
    void shouldRejectNegativeStudentId()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": -1
                        }
                        """)
                )

                .andExpect(status().isBadRequest());
    }


    // TEST 24

    @Test
    void shouldRejectMalformedJson()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("{invalid-json")
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errorCode")
                        .value("MALFORMED_REQUEST"));
    }


    // TEST 25

    @Test
    void shouldRejectUnsupportedContentType()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.TEXT_PLAIN)

                                .content("studentId=1")
                )

                .andExpect(status().isUnsupportedMediaType());
    }


    // TEST 26

    @Test
    void shouldRejectStudentWithoutApplication()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 3
                        }
                        """)
                )

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.errorCode")
                        .value("STUDENT_NOT_APPLIED"));
    }


    // TEST 27

    @Test
    void shouldRejectAcademicallyIneligibleStudent()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 4
                        }
                        """)
                )

                .andExpect(status().is(422))

                .andExpect(jsonPath("$.errorCode")
                        .value("STUDENT_INELIGIBLE"));
    }


    // TEST 28

    @Test
    void shouldRejectAlreadyPlacedStudent()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 7
                        }
                        """)
                )

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.errorCode")
                        .value("STUDENT_ALREADY_PLACED"));
    }


    // TEST 29

    @Test
    void shouldRejectDuplicateSelection()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/102/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 7
                        }
                        """)
                )

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.errorCode")
                        .value("STUDENT_ALREADY_SELECTED"));
    }


    // TEST 30

    @Test
    void shouldRejectSelectionWhenIntakeIsFull()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/104/select")

                                .with(csrf())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 2
                        }
                        """)
                )

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.errorCode")
                        .value("PLACEMENT_INTAKE_FULL"));
    }


    // TEST 31

    @Test
    void shouldRejectUnsupportedHttpMethod()
            throws Exception {

        mockMvc.perform(

                        delete("/api/placements/101")

                                .with(csrf())
                )

                .andExpect(status().isMethodNotAllowed());
    }


    // ========================================================
    // PRELIMINARY SECURITY TESTS
    // ========================================================

    // TEST 32

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void shouldAllowAdminToRetrievePlacements()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements")
                )

                .andExpect(status().isOk());
    }


    // TEST 33

    @Test
    @WithMockUser(roles = {"OTHER"})
    void shouldRejectUnauthorizedRole()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements")
                )

                .andExpect(status().isForbidden());
    }


    // TEST 34

    @Test
    @org.springframework.security.test.context.support.WithAnonymousUser
    void shouldRejectUnauthenticatedRequest()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements")
                )

                .andExpect(status().isUnauthorized());
    }


    // TEST 35

    @Test
    void shouldRejectSelectionWithoutCsrfToken()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                        {
                            "studentId": 1
                        }
                        """)
                )

                .andExpect(status().isForbidden());
    }

}

