package com.academicerp.placement.security;

import com.academicerp.placement.security.config.SecurityProperties;

import com.academicerp.placement.security.jwt.JwtCookieService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.ResponseCookie;

import static org.junit.jupiter.api.Assertions.*;

class JwtCookieServiceTests {

    private SecurityProperties properties;

    private JwtCookieService service;


    @BeforeEach
    void setUp() {

        properties = new SecurityProperties();

        properties.getJwt().setExpirationMs(
                1800000L
        );

        properties.getCookie().setSecure(false);

        service = new JwtCookieService(properties);
    }


    // TEST 1

    @Test
    void shouldCreateHttpOnlyAuthenticationCookie() {

        ResponseCookie cookie =
                service.createCookie("sample-token");

        assertEquals(
                "ACCESS_TOKEN",
                cookie.getName()
        );

        assertEquals(
                "sample-token",
                cookie.getValue()
        );

        assertTrue(cookie.isHttpOnly());

        assertEquals("/", cookie.getPath());

        assertEquals("Lax", cookie.getSameSite());
    }


    // TEST 2

    @Test
    void shouldConfigureThirtyMinuteCookieLifetime() {

        ResponseCookie cookie =
                service.createCookie("sample-token");

        assertEquals(
                1800L,
                cookie.getMaxAge().getSeconds()
        );
    }


    // TEST 3

    @Test
    void shouldEnableSecureAttributeWhenConfigured() {

        properties.getCookie().setSecure(true);

        assertTrue(
                service.createCookie(
                        "sample-token"
                ).isSecure()
        );
    }


    // TEST 4

    @Test
    void shouldClearAuthenticationCookie() {

        ResponseCookie cookie =
                service.clearCookie();

        assertEquals(
                "ACCESS_TOKEN",
                cookie.getName()
        );

        assertEquals("", cookie.getValue());

        assertEquals(
                0L,
                cookie.getMaxAge().getSeconds()
        );

        assertEquals("/", cookie.getPath());

        assertTrue(cookie.isHttpOnly());
    }

}