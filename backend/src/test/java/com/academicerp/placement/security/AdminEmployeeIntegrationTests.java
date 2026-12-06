
package com.academicerp.placement.security;

import com.academicerp.placement.enums.Role;

import com.academicerp.placement.security.jwt.JwtService;
import com.academicerp.placement.security.model.EmployeeIdentity;

import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.http.MediaType;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AdminEmployeeIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @BeforeEach
    void verifyDatabase() {

        assertEquals(

                "academic_erp_placement_test",

                jdbcTemplate.queryForObject(
                        "SELECT current_database()",
                        String.class
                )
        );
    }


    // ========================================================
    // Helper methods
    // ========================================================

    private Cookie authCookie(
            Long employeeId,
            Role role,
            int version
    ) {

        return new Cookie(

                "ACCESS_TOKEN",

                jwtService.generateToken(

                        new EmployeeIdentity(
                                employeeId,
                                role,
                                version
                        )
                )
        );
    }


    private Cookie adminCookie() {

        return authCookie(1L, Role.ADMIN, 0);
    }


    private Cookie userCookie() {

        return authCookie(2L, Role.USER, 0);
    }


    private record CsrfCredentials(

            Cookie cookie,

            String headerName,

            String token

    ) {
    }


    private CsrfCredentials getCsrf(
            Cookie auth
    ) throws Exception {

        MvcResult result = mockMvc.perform(

                        get("/api/auth/csrf")

                                .cookie(auth)
                )

                .andExpect(status().isOk())

                .andReturn();

        String body = result.getResponse()
                .getContentAsString();

        Cookie csrfCookie = result.getResponse()
                .getCookie("XSRF-TOKEN");

        if (csrfCookie == null) {

            String header = result.getResponse()

                    .getHeaders("Set-Cookie")

                    .stream()

                    .filter(value ->
                            value.startsWith("XSRF-TOKEN=")
                    )

                    .findFirst()

                    .orElseThrow();

            csrfCookie = new Cookie(

                    "XSRF-TOKEN",

                    header.split(";", 2)[0]
                            .substring("XSRF-TOKEN=".length())
            );
        }

        return new CsrfCredentials(

                csrfCookie,

                JsonPath.read(body, "$.headerName"),

                JsonPath.read(body, "$.token")
        );
    }


    private MockHttpServletRequestBuilder accessRequest(

            Long employeeId,

            Cookie auth,

            String json

    ) throws Exception {

        CsrfCredentials csrf = getCsrf(auth);

        return patch(

                "/api/admin/employees/{id}/access",

                employeeId
        )

                .cookie(auth, csrf.cookie())

                .header(csrf.headerName(), csrf.token())

                .contentType(MediaType.APPLICATION_JSON)

                .content(json);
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


    // ========================================================
    // Employee list tests
    // ========================================================

    // TEST 1

    @Test
    void shouldAllowAdminToListEmployees()
            throws Exception {

        mockMvc.perform(

                        get("/api/admin/employees")

                                .cookie(adminCookie())
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(5)))

                .andExpect(jsonPath("$[0].employeeId").value(1))

                .andExpect(jsonPath("$[0].role").value("ADMIN"))

                .andExpect(jsonPath("$[0].googleLinked").value(false))

                .andExpect(jsonPath("$[0].googleSubject").doesNotExist())

                .andExpect(jsonPath("$[0].tokenVersion").doesNotExist());
    }


    // TEST 2

    @Test
    void shouldRejectUserFromEmployeeList()
            throws Exception {

        mockMvc.perform(

                        get("/api/admin/employees")

                                .cookie(userCookie())
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")
                        .value("ACCESS_DENIED"));
    }


    // TEST 3

    @Test
    void shouldRejectAnonymousEmployeeList()
            throws Exception {

        mockMvc.perform(

                        get("/api/admin/employees")
                )

                .andExpect(status().isUnauthorized());
    }


    // ========================================================
    // Access modification tests
    // ========================================================

    // TEST 4

    @Test
    void shouldEnableOutreachEmployee()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                3L,
                                adminCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.employeeId").value(3))

                .andExpect(jsonPath("$.accessEnabled").value(true));

        assertTrue(enabled(3L));

        assertEquals(1, version(3L));
    }


    // TEST 5

    @Test
    void shouldDisableOutreachEmployee()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                """
                                {"enabled": false}
                                """
                        )
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.accessEnabled").value(false));

        assertFalse(enabled(2L));

        assertEquals(1, version(2L));
    }


    // TEST 6

    @Test
    void shouldRejectSelfDisable()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                1L,
                                adminCookie(),
                                """
                                {"enabled": false}
                                """
                        )
                )

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.errorCode")
                        .value("CANNOT_DISABLE_SELF"));

        assertTrue(enabled(1L));

        assertEquals(0, version(1L));
    }


    // TEST 7

    @Test
    void shouldRejectEnablingNonOutreachEmployee()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                4L,
                                adminCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.errorCode")
                        .value("INVALID_EMPLOYEE_ACCESS"));

        assertFalse(enabled(4L));

        assertEquals(0, version(4L));
    }


    // TEST 8

    @Test
    void shouldRejectMissingEmployee()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                9999L,
                                adminCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isNotFound())

                .andExpect(jsonPath("$.errorCode")
                        .value("EMPLOYEE_NOT_FOUND"));
    }


    // TEST 9

    @Test
    void shouldRejectMissingEnabledField()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                "{}"
                        )
                )

                .andExpect(status().isBadRequest());

        assertTrue(enabled(2L));

        assertEquals(0, version(2L));
    }


    // TEST 10

    @Test
    void shouldRejectNullEnabledField()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                """
                                {"enabled": null}
                                """
                        )
                )

                .andExpect(status().isBadRequest());
    }


    // TEST 11

    @Test
    void shouldRejectInvalidEmployeeId()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                -1L,
                                adminCookie(),
                                """
                                {"enabled": false}
                                """
                        )
                )

                .andExpect(status().isBadRequest());
    }


    // TEST 12

    @Test
    void shouldNotIncrementVersionForRepeatedState()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.accessEnabled").value(true));

        assertEquals(0, version(2L));
    }


    // ========================================================
    // Security and CSRF tests
    // ========================================================

    // TEST 13

    @Test
    void shouldRejectNormalUserAccessModification()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                3L,
                                userCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")
                        .value("ACCESS_DENIED"));

        assertFalse(enabled(3L));
    }


    // TEST 14

    @Test
    void shouldRejectAdminPatchWithoutCsrf()
            throws Exception {

        mockMvc.perform(

                        patch("/api/admin/employees/3/access")

                                .cookie(adminCookie())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                    {"enabled": true}
                    """)
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")
                        .value("CSRF_INVALID"));

        assertFalse(enabled(3L));
    }


    // TEST 15

    @Test
    void shouldRejectAdminPatchWithInvalidCsrf()
            throws Exception {

        Cookie admin = adminCookie();

        CsrfCredentials csrf = getCsrf(admin);

        mockMvc.perform(

                        patch("/api/admin/employees/3/access")

                                .cookie(admin, csrf.cookie())

                                .header(csrf.headerName(), "invalid-token")

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                    {"enabled": true}
                    """)
                )

                .andExpect(status().isForbidden());

        assertFalse(enabled(3L));
    }


    // ========================================================
    // Token revocation tests
    // ========================================================

    // TEST 16

    @Test
    void shouldRejectOldJwtAfterEmployeeIsDisabled()
            throws Exception {

        Cookie oldUserToken = userCookie();

        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(oldUserToken)
                )

                .andExpect(status().isOk());


        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                """
                                {"enabled": false}
                                """
                        )
                )

                .andExpect(status().isOk());


        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(oldUserToken)
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")
                        .value("EMPLOYEE_DISABLED"));
    }


    // TEST 17

    @Test
    void shouldNotReactivateOldJwtWhenEmployeeIsEnabled()
            throws Exception {

        Cookie oldUserToken = userCookie();

        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                """
                                {"enabled": false}
                                """
                        )
                )

                .andExpect(status().isOk());


        mockMvc.perform(

                        accessRequest(
                                2L,
                                adminCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isOk());


        assertTrue(enabled(2L));

        assertEquals(2, version(2L));


        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(oldUserToken)
                )

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.errorCode")
                        .value("TOKEN_REVOKED"));
    }


    // TEST 18

    @Test
    void shouldAcceptNewJwtAfterEmployeeIsEnabled()
            throws Exception {

        mockMvc.perform(

                        accessRequest(
                                3L,
                                adminCookie(),
                                """
                                {"enabled": true}
                                """
                        )
                )

                .andExpect(status().isOk());


        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(
                                        authCookie(
                                                3L,
                                                Role.USER,
                                                1
                                        )
                                )
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.employeeId").value(3));
    }
}

