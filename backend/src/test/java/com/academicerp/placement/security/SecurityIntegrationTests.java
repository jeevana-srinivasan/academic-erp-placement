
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

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.*;

import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @BeforeEach
    void verifyDatabase() {

        assertEquals(

                "academic_erp_placement_test",

                jdbcTemplate.queryForObject(

                        "SELECT current_database()",

                        String.class
                ),

                "Refusing to modify a non-test database"
        );
    }


    // ========================================================
    // Helper methods
    // ========================================================

    private Cookie authenticationCookie(
            Long employeeId,
            Role role,
            int version
    ) {

        String token = jwtService.generateToken(

                new EmployeeIdentity(
                        employeeId,
                        role,
                        version
                )
        );

        return new Cookie(
                "ACCESS_TOKEN",
                token
        );
    }


    private Cookie userCookie() {

        return authenticationCookie(
                2L,
                Role.USER,
                0
        );
    }


    private Cookie adminCookie() {

        return authenticationCookie(
                1L,
                Role.ADMIN,
                0
        );
    }


    private record CsrfCredentials(

            Cookie cookie,

            String headerName,

            String token

    ) {
    }


    private CsrfCredentials getCsrf(
            Cookie authCookie
    ) throws Exception {

        MvcResult result = mockMvc.perform(

                        get("/api/auth/csrf")

                                .cookie(authCookie)
                )

                .andExpect(status().isOk())

                .andReturn();


        String body = result.getResponse()
                .getContentAsString();

        String headerName =
                JsonPath.read(body, "$.headerName");

        String token =
                JsonPath.read(body, "$.token");


        Cookie csrfCookie =
                result.getResponse()
                        .getCookie("XSRF-TOKEN");


        // Also support cookies written as Set-Cookie headers.

        if (csrfCookie == null) {

            String header = result.getResponse()

                    .getHeaders("Set-Cookie")

                    .stream()

                    .filter(value ->
                            value.startsWith("XSRF-TOKEN=")
                    )

                    .findFirst()

                    .orElseThrow(() ->

                            new AssertionError(
                                    "CSRF cookie was not generated"
                            )
                    );

            String cookieValue = header

                    .split(";", 2)[0]

                    .substring("XSRF-TOKEN=".length());

            csrfCookie = new Cookie(

                    "XSRF-TOKEN",

                    cookieValue
            );
        }

        assertFalse(token.isBlank());

        return new CsrfCredentials(

                csrfCookie,

                headerName,

                token
        );
    }


    // ========================================================
    // Public and authenticated endpoints
    // ========================================================

    // TEST 1

    @Test
    void shouldAllowPublicHealthEndpoint()
            throws Exception {

        mockMvc.perform(
                        get("/api/health")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.status").value("UP"));
    }


    // TEST 2

    @Test
    void shouldRejectUnauthenticatedPlacementRequest()
            throws Exception {

        mockMvc.perform(
                        get("/api/placements")
                )

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.errorCode")

                        .value("AUTHENTICATION_REQUIRED"));
    }


    // TEST 3

    @Test
    void shouldAllowValidOutreachJwt()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(userCookie())
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(7)));
    }


    // TEST 4

    @Test
    void shouldAllowValidAdminJwt()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(adminCookie())
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(7)));
    }


    // ========================================================
    // Cryptographic authentication failures
    // ========================================================

    // TEST 5

    @Test
    void shouldRejectMalformedJwt()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        new Cookie(
                                                "ACCESS_TOKEN",
                                                "invalid-jwt"
                                        )
                                )
                )

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.errorCode")

                        .value("INVALID_TOKEN"));
    }


    // TEST 6

    @Test
    void shouldRejectTamperedJwt()
            throws Exception {

        String token = userCookie().getValue();

        String[] parts = token.split("\\.");

        char replacement = parts[2].charAt(0) == 'A'
                ? 'B'
                : 'A';

        String tampered = parts[0]

                + "." + parts[1]

                + "." + replacement

                + parts[2].substring(1);

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        new Cookie(
                                                "ACCESS_TOKEN",
                                                tampered
                                        )
                                )
                )

                .andExpect(status().isUnauthorized());
    }


    // TEST 7

    @Test
    void shouldRejectExpiredJwt()
            throws Exception {

        Instant now = Instant.now();

        JwtClaimsSet claims =
                JwtClaimsSet.builder()

                        .issuer("academic-erp-placement")

                        .audience(List.of("placement-api"))

                        .subject("2")

                        .issuedAt(now.minusSeconds(120))

                        .expiresAt(now.minusSeconds(60))

                        .claim("role", "USER")

                        .claim("ver", 0)

                        .build();

        String token = jwtEncoder.encode(

                JwtEncoderParameters.from(

                        JwsHeader.with(MacAlgorithm.HS256)
                                .type("JWT")
                                .build(),

                        claims
                )

        ).getTokenValue();

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        new Cookie(
                                                "ACCESS_TOKEN",
                                                token
                                        )
                                )
                )

                .andExpect(status().isUnauthorized());
    }


    // TEST 8

    @Test
    void shouldRejectDuplicateAuthenticationCookies()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        userCookie(),
                                        adminCookie()
                                )
                )

                .andExpect(status().isUnauthorized());
    }


    // ========================================================
    // Live employee authorization
    // ========================================================

    // TEST 9

    @Test
    void shouldRejectDisabledEmployee()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        authenticationCookie(
                                                3L,
                                                Role.USER,
                                                0
                                        )
                                )
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")

                        .value("EMPLOYEE_DISABLED"));
    }


    // TEST 10

    @Test
    void shouldRejectEnabledNonOutreachEmployee()
            throws Exception {

        jdbcTemplate.update(
                """
                UPDATE employees
                SET access_enabled = TRUE
                WHERE employee_id = 4
                """
        );

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        authenticationCookie(
                                                4L,
                                                Role.USER,
                                                0
                                        )
                                )
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")

                        .value("UNAUTHORIZED_DEPARTMENT"));
    }


    // TEST 11

    @Test
    void shouldRejectRevokedJwt()
            throws Exception {

        Cookie oldToken = userCookie();

        jdbcTemplate.update(
                """
                UPDATE employees
                SET token_version = token_version + 1
                WHERE employee_id = 2
                """
        );

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(oldToken)
                )

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.errorCode")

                        .value("TOKEN_REVOKED"));
    }


    // TEST 12

    @Test
    void shouldRejectTokenWithOutdatedRole()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        authenticationCookie(
                                                2L,
                                                Role.ADMIN,
                                                0
                                        )
                                )
                )

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.errorCode")

                        .value("TOKEN_REVOKED"));
    }


    // TEST 13

    @Test
    void shouldRejectJwtForUnknownEmployee()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements")

                                .cookie(
                                        authenticationCookie(
                                                9999L,
                                                Role.USER,
                                                0
                                        )
                                )
                )

                .andExpect(status().isUnauthorized());
    }


    // TEST 14

    @Test
    void shouldRejectNormalUserFromAdminPath()
            throws Exception {

        mockMvc.perform(

                        get("/api/admin/employees")

                                .cookie(userCookie())
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")

                        .value("ACCESS_DENIED"));
    }


    // ========================================================
    // Authentication APIs
    // ========================================================

    // TEST 15

    @Test
    void shouldRetrieveAuthenticatedUser()
            throws Exception {

        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(userCookie())
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.employeeId").value(2))

                .andExpect(jsonPath("$.role").value("USER"))

                .andExpect(jsonPath("$.departmentName")

                        .value("Outreach"))

                .andExpect(jsonPath("$.accessEnabled")

                        .value(true))

                .andExpect(jsonPath("$.googleSubject")

                        .doesNotExist())

                .andExpect(jsonPath("$.tokenVersion")

                        .doesNotExist());
    }


    // TEST 16

    @Test
    void shouldRetrieveAuthenticatedAdmin()
            throws Exception {

        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(adminCookie())
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.employeeId").value(1))

                .andExpect(jsonPath("$.role").value("ADMIN"));
    }


    // TEST 17

    @Test
    void shouldNotCreatePersistentApiSession()
            throws Exception {

        MvcResult result = mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(userCookie())
                )

                .andExpect(status().isOk())

                .andReturn();

        assertNull(
                result.getRequest().getSession(false)
        );
    }


    // TEST 18

    @Test
    void shouldGenerateCsrfToken()
            throws Exception {

        CsrfCredentials csrf = getCsrf(userCookie());

        assertEquals(
                "X-XSRF-TOKEN",
                csrf.headerName()
        );

        assertNotNull(csrf.cookie());

        assertFalse(csrf.token().isBlank());
    }


    // ========================================================
    // CSRF protected selection
    // ========================================================

    // TEST 19

    @Test
    void shouldRejectSelectionWithoutCsrf()
            throws Exception {

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .cookie(userCookie())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                            {"studentId": 1}
                            """)
                )

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.errorCode")

                        .value("CSRF_INVALID"));
    }


    // TEST 20

    @Test
    void shouldRejectSelectionWithInvalidCsrf()
            throws Exception {

        Cookie auth = userCookie();

        CsrfCredentials csrf = getCsrf(auth);

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .cookie(auth, csrf.cookie())

                                .header(
                                        csrf.headerName(),
                                        "invalid-token"
                                )

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                            {"studentId": 1}
                            """)
                )

                .andExpect(status().isForbidden());
    }


    // TEST 21

    @Test
    void shouldAllowSelectionWithJwtAndValidCsrf()
            throws Exception {

        Cookie auth = userCookie();

        CsrfCredentials csrf = getCsrf(auth);

        mockMvc.perform(

                        post("/api/placements/101/select")

                                .cookie(auth, csrf.cookie())

                                .header(
                                        csrf.headerName(),
                                        csrf.token()
                                )

                                .contentType(MediaType.APPLICATION_JSON)

                                .content("""
                            {
                                "studentId": 1,
                                "comments": "Security integration test"
                            }
                            """)
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.applicationStatus")

                        .value("SELECTED"));

        assertEquals(

                101L,

                jdbcTemplate.queryForObject(

                        """
                        SELECT placement_id
                        FROM students
                        WHERE student_id = 1
                        """,

                        Long.class
                )
        );
    }


    // ========================================================
    // Logout and token revocation
    // ========================================================

    // TEST 22

    @Test
    void shouldRejectLogoutWithoutCsrf()
            throws Exception {

        mockMvc.perform(

                        post("/api/auth/logout")

                                .cookie(userCookie())
                )

                .andExpect(status().isForbidden());
    }


    // TEST 23

    @Test
    void shouldLogoutAndRevokePreviousJwt()
            throws Exception {

        Cookie auth = userCookie();

        CsrfCredentials csrf = getCsrf(auth);

        MvcResult result = mockMvc.perform(

                        post("/api/auth/logout")

                                .cookie(auth, csrf.cookie())

                                .header(
                                        csrf.headerName(),
                                        csrf.token()
                                )
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.message")

                        .value("Logged out successfully"))

                .andReturn();


        assertTrue(

                result.getResponse()

                        .getHeaders("Set-Cookie")

                        .stream()

                        .anyMatch(header ->

                                header.startsWith("ACCESS_TOKEN=")

                                        && header.contains("Max-Age=0")
                        )
        );


        assertEquals(

                1,

                jdbcTemplate.queryForObject(

                        """
                        SELECT token_version
                        FROM employees
                        WHERE employee_id = 2
                        """,

                        Integer.class
                )
        );


        // The old JWT must now be rejected.

        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(auth)
                )

                .andExpect(status().isUnauthorized())

                .andExpect(jsonPath("$.errorCode")

                        .value("TOKEN_REVOKED"));


        // A token issued with the new version is accepted.

        mockMvc.perform(

                        get("/api/auth/me")

                                .cookie(
                                        authenticationCookie(
                                                2L,
                                                Role.USER,
                                                1
                                        )
                                )
                )

                .andExpect(status().isOk());
    }


    // ========================================================
    // Additional protection
    // ========================================================

    // TEST 24

    @Test
    void shouldRejectUnauthenticatedCvRequest()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students/2/cv")
                )

                .andExpect(status().isUnauthorized());
    }


    // TEST 25

    @Test
    void shouldAllowAuthenticatedCvRequest()
            throws Exception {

        mockMvc.perform(

                        get("/api/placements/101/students/2/cv")

                                .cookie(userCookie())
                )

                .andExpect(status().isOk())

                .andExpect(content().contentType(
                        MediaType.APPLICATION_PDF
                ));
    }

}
