
package com.academicerp.placement.security;

import com.academicerp.placement.security.config.SecurityProperties;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.context.ActiveProfiles;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class SecurityPropertiesTests {

    @Autowired
    private SecurityProperties properties;


    @Test
    void shouldBindJwtIssuer() {

        assertEquals(
                "academic-erp-placement",
                properties.getJwt().getIssuer()
        );
    }


    @Test
    void shouldBindJwtAudience() {

        assertEquals(
                "placement-api",
                properties.getJwt().getAudience()
        );
    }


    @Test
    void shouldBindJwtExpiration() {

        assertEquals(
                1800000L,
                properties.getJwt().getExpirationMs()
        );
    }


    @Test
    void shouldProvideValidLengthSigningKey() {

        byte[] key = Base64.getDecoder().decode(
                properties.getJwt().getSecret()
        );

        assertEquals(32, key.length);
    }


    @Test
    void shouldBindCookieConfiguration() {

        assertFalse(
                properties.getCookie().isSecure()
        );
    }


    @Test
    void shouldBindFrontendUrl() {

        assertEquals(
                "http://localhost:5173",
                properties.getFrontendUrl()
        );
    }

}

