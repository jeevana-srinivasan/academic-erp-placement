package com.academicerp.placement.security;

import com.academicerp.placement.enums.ErrorCode;
import com.academicerp.placement.enums.Role;

import com.academicerp.placement.security.config.SecurityProperties;

import com.academicerp.placement.security.jwt.JwtService;
import com.academicerp.placement.security.jwt.JwtCookieService;

import com.academicerp.placement.security.model.EmployeeIdentity;

import com.academicerp.placement.security.oauth.GoogleIdentityService;
import com.academicerp.placement.security.oauth.OAuth2SuccessHandler;
import com.academicerp.placement.security.oauth.OAuth2FailureHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;

import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OAuth2HandlerTests {

    private SecurityProperties properties;

    private GoogleIdentityService identityService;

    private JwtService jwtService;

    private JwtCookieService cookieService;

    private OAuth2AuthorizedClientService
            authorizedClientService;

    private OAuth2FailureHandler failureHandler;

    private OAuth2SuccessHandler successHandler;


    @BeforeEach
    void setUp() {

        properties = new SecurityProperties();

        properties.setFrontendUrl(
                "http://localhost:5173"
        );

        properties.getJwt().setExpirationMs(
                1800000L
        );

        identityService =
                mock(GoogleIdentityService.class);

        jwtService = mock(JwtService.class);

        authorizedClientService =
                mock(OAuth2AuthorizedClientService.class);

        cookieService =
                new JwtCookieService(properties);

        failureHandler =
                new OAuth2FailureHandler(

                        properties,

                        cookieService
                );

        successHandler = new OAuth2SuccessHandler(

                identityService,

                jwtService,

                cookieService,

                properties,

                failureHandler,

                authorizedClientService,

                mock(CookieCsrfTokenRepository.class)
        );
    }


    // TEST 1

    @Test
    void shouldIssueJwtCookieAfterSuccessfulLogin()
            throws Exception {

        OidcUser googleUser = mock(OidcUser.class);

        OidcIdToken idToken = mock(OidcIdToken.class);

        when(googleUser.getIdToken())
                .thenReturn(idToken);

        when(googleUser.getName())
                .thenReturn("google-subject-2");

        when(idToken.getEmail())
                .thenReturn("outreach@example.com");

        when(idToken.getEmailVerified())
                .thenReturn(true);

        when(idToken.getSubject())
                .thenReturn("google-subject-2");

        EmployeeIdentity identity =
                new EmployeeIdentity(
                        2L,
                        Role.USER,
                        0
                );

        when(

                identityService.authenticateGoogleIdentity(

                        "outreach@example.com",
                        true,
                        "google-subject-2"
                )

        ).thenReturn(identity);

        when(jwtService.generateToken(identity))
                .thenReturn("sample-jwt");

        OAuth2AuthenticationToken authentication =
                new OAuth2AuthenticationToken(

                        googleUser,

                        List.of(),

                        "google"
                );

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockHttpSession session =
                new MockHttpSession();

        request.setSession(session);

        successHandler.onAuthenticationSuccess(

                request,

                response,

                authentication
        );

        assertEquals(

                "http://localhost:5173/placements",

                response.getRedirectedUrl()
        );

        String cookie =
                response.getHeader("Set-Cookie");

        assertNotNull(cookie);

        assertTrue(
                cookie.contains("ACCESS_TOKEN=sample-jwt")
        );

        assertTrue(cookie.contains("HttpOnly"));

        assertTrue(session.isInvalid());

        verify(authorizedClientService)
                .removeAuthorizedClient(
                        "google",
                        "google-subject-2"
                );
    }


    // TEST 2

    @Test
    void shouldRedirectDisabledEmployeeToLogin()
            throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        failureHandler.onAuthenticationFailure(

                request,

                response,

                new EmployeeSecurityException(

                        ErrorCode.EMPLOYEE_DISABLED,

                        403,

                        "Employee disabled"
                )
        );

        assertEquals(

                "http://localhost:5173/login"
                        + "?error=EMPLOYEE_DISABLED",

                response.getRedirectedUrl()
        );
    }


    // TEST 3

    @Test
    void shouldClearCookieAfterFailedLogin()
            throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockHttpSession session =
                new MockHttpSession();

        request.setSession(session);

        failureHandler.onAuthenticationFailure(

                request,

                response,

                new BadCredentialsException(
                        "Internal authentication failure"
                )
        );

        String cookie =
                response.getHeader("Set-Cookie");

        assertNotNull(cookie);

        assertTrue(cookie.contains("Max-Age=0"));

        assertTrue(session.isInvalid());
    }


    // TEST 4

    @Test
    void shouldNotExposeRawProviderError()
            throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        failureHandler.onAuthenticationFailure(

                request,

                response,

                new BadCredentialsException(
                        "Sensitive internal OAuth details"
                )
        );

        assertEquals(

                "http://localhost:5173/login"
                        + "?error=GOOGLE_AUTHENTICATION_FAILED",

                response.getRedirectedUrl()
        );

        assertFalse(

                response.getRedirectedUrl()
                        .contains("Sensitive")
        );
    }

}
