package com.academicerp.placement.security;

import com.academicerp.placement.security.jwt.JwtCookieTokenResolver;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import static org.junit.jupiter.api.Assertions.*;

class JwtCookieTokenResolverTests {

    private final JwtCookieTokenResolver resolver =
            new JwtCookieTokenResolver();


    // TEST 1

    @Test
    void shouldExtractAuthenticationCookie() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setCookies(

                new Cookie(
                        "ACCESS_TOKEN",
                        "sample-token"
                )
        );

        assertEquals(
                "sample-token",
                resolver.resolve(request)
        );
    }


    // TEST 2

    @Test
    void shouldReturnNullWhenCookieIsMissing() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        assertNull(resolver.resolve(request));
    }


    // TEST 3

    @Test
    void shouldIgnoreUnrelatedCookies() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setCookies(

                new Cookie(
                        "XSRF-TOKEN",
                        "csrf-value"
                )
        );

        assertNull(resolver.resolve(request));
    }


    // TEST 4

    @Test
    void shouldRejectDuplicateAuthenticationCookies() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setCookies(

                new Cookie(
                        "ACCESS_TOKEN",
                        "token-one"
                ),

                new Cookie(
                        "ACCESS_TOKEN",
                        "token-two"
                )
        );

        assertThrows(

                OAuth2AuthenticationException.class,

                () -> resolver.resolve(request)
        );
    }


    // TEST 5

    @Test
    void shouldNotAcceptAuthorizationHeaderInsteadOfCookie() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(

                "Authorization",

                "Bearer sample-token"
        );

        assertNull(resolver.resolve(request));
    }

}
