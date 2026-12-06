package com.academicerp.placement.security;

import com.academicerp.placement.enums.Role;

import com.academicerp.placement.security.config.JwtConfig;
import com.academicerp.placement.security.config.SecurityProperties;

import com.academicerp.placement.security.jwt.JwtService;

import com.academicerp.placement.security.model.EmployeeIdentity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;

import java.time.Instant;

import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTests {

    private SecurityProperties properties;

    private JwtConfig config;

    private JwtEncoder encoder;

    private JwtDecoder decoder;

    private JwtService service;


    @BeforeEach
    void setUp() {

        properties = new SecurityProperties();

        properties.getJwt().setSecret(

                Base64.getEncoder()
                        .encodeToString(new byte[32])
        );

        properties.getJwt().setIssuer(
                "academic-erp-placement"
        );

        properties.getJwt().setAudience(
                "placement-api"
        );

        properties.getJwt().setExpirationMs(
                1800000L
        );

        config = new JwtConfig();

        SecretKey key =
                config.jwtSigningKey(properties);

        encoder = config.jwtEncoder(key);

        decoder = config.jwtDecoder(
                key,
                properties
        );

        service = new JwtService(
                encoder,
                properties
        );
    }


    private String createToken(

            String issuer,

            String audience,

            Instant issuedAt,

            Instant expiresAt,

            String subject,

            String role,

            int version

    ) {

        JwtClaimsSet claims =
                JwtClaimsSet.builder()

                        .issuer(issuer)

                        .audience(List.of(audience))

                        .issuedAt(issuedAt)

                        .expiresAt(expiresAt)

                        .subject(subject)

                        .claim("role", role)

                        .claim("ver", version)

                        .build();

        return encoder.encode(

                JwtEncoderParameters.from(

                        JwsHeader.with(MacAlgorithm.HS256)
                                .type("JWT")
                                .build(),

                        claims
                )

        ).getTokenValue();
    }


    // TEST 1

    @Test
    void shouldGenerateAndDecodeValidJwt() {

        String token = service.generateToken(

                new EmployeeIdentity(
                        2L,
                        Role.USER,
                        0
                )
        );

        Jwt jwt = decoder.decode(token);

        assertEquals("2", jwt.getSubject());

        assertEquals(
                "USER",
                jwt.getClaimAsString("role")
        );

        assertEquals(
                0,
                ((Number) jwt.getClaim("ver")).intValue()
        );

        assertEquals(
                "HS256",
                jwt.getHeaders().get("alg")
        );

        assertTrue(
                jwt.getAudience().contains("placement-api")
        );
    }


    // TEST 2

    @Test
    void shouldPreserveAdminRoleAndTokenVersion() {

        Jwt jwt = decoder.decode(

                service.generateToken(

                        new EmployeeIdentity(
                                1L,
                                Role.ADMIN,
                                5
                        )
                )
        );

        assertEquals("ADMIN", jwt.getClaimAsString("role"));

        assertEquals(
                5,
                ((Number) jwt.getClaim("ver")).intValue()
        );
    }


    // TEST 3

    @Test
    void shouldRejectExpiredToken() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",
                "placement-api",
                now.minusSeconds(120),
                now.minusSeconds(60),
                "2",
                "USER",
                0
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    // TEST 4

    @Test
    void shouldRejectWrongIssuer() {

        Instant now = Instant.now();

        String token = createToken(

                "another-issuer",
                "placement-api",
                now,
                now.plusSeconds(600),
                "2",
                "USER",
                0
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    // TEST 5

    @Test
    void shouldRejectWrongAudience() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",
                "another-api",
                now,
                now.plusSeconds(600),
                "2",
                "USER",
                0
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    // TEST 6

    @Test
    void shouldRejectTamperedSignature() {

        String token = service.generateToken(

                new EmployeeIdentity(
                        2L,
                        Role.USER,
                        0
                )
        );

        String[] parts = token.split("\\.");

        String signature = parts[2];

        char replacement =
                signature.charAt(0) == 'A'
                        ? 'B'
                        : 'A';

        String tamperedToken =

                parts[0] + "."

                        + parts[1] + "."

                        + replacement

                        + signature.substring(1);

        assertThrows(

                JwtException.class,

                () -> decoder.decode(tamperedToken)
        );
    }


    // TEST 7

    @Test
    void shouldRejectUnknownRole() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",
                "placement-api",
                now,
                now.plusSeconds(600),
                "2",
                "SUPERUSER",
                0
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    // TEST 8

    @Test
    void shouldRejectInvalidEmployeeId() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",
                "placement-api",
                now,
                now.plusSeconds(600),
                "-1",
                "USER",
                0
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    // TEST 9

    @Test
    void shouldRejectNegativeTokenVersion() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",
                "placement-api",
                now,
                now.plusSeconds(600),
                "2",
                "USER",
                -1
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    // TEST 10

    @Test
    void shouldRejectInsufficientSigningKeyLength() {

        properties.getJwt().setSecret(

                Base64.getEncoder()
                        .encodeToString(new byte[8])
        );

        assertThrows(

                IllegalStateException.class,

                () -> config.jwtSigningKey(properties)
        );
    }


// TEST 11: Missing expiration claim

    @Test
    void shouldRejectTokenWithoutExpiration() {

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer("academic-erp-placement")

                .audience(List.of("placement-api"))

                .subject("2")

                .issuedAt(Instant.now())

                .claim("role", "USER")

                .claim("ver", 0)

                .build();

        String token = encoder.encode(

                JwtEncoderParameters.from(

                        JwsHeader.with(MacAlgorithm.HS256)
                                .type("JWT")
                                .build(),

                        claims
                )

        ).getTokenValue();

        assertThrows(

                JwtException.class,

                () -> decoder.decode(token)
        );
    }


// TEST 12: Missing role claim

    @Test
    void shouldRejectTokenWithoutRole() {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer("academic-erp-placement")

                .audience(List.of("placement-api"))

                .subject("2")

                .issuedAt(now)

                .expiresAt(now.plusSeconds(600))

                .claim("ver", 0)

                .build();

        String token = encoder.encode(

                JwtEncoderParameters.from(

                        JwsHeader.with(MacAlgorithm.HS256)
                                .type("JWT")
                                .build(),

                        claims
                )

        ).getTokenValue();

        assertThrows(

                JwtException.class,

                () -> decoder.decode(token)
        );
    }


// TEST 13: Missing token version

    @Test
    void shouldRejectTokenWithoutVersion() {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer("academic-erp-placement")

                .audience(List.of("placement-api"))

                .subject("2")

                .issuedAt(now)

                .expiresAt(now.plusSeconds(600))

                .claim("role", "USER")

                .build();

        String token = encoder.encode(

                JwtEncoderParameters.from(

                        JwsHeader.with(MacAlgorithm.HS256)
                                .type("JWT")
                                .build(),

                        claims
                )

        ).getTokenValue();

        assertThrows(

                JwtException.class,

                () -> decoder.decode(token)
        );
    }


// TEST 14: JWT signed with a different key

    @Test
    void shouldRejectTokenSignedWithDifferentKey() {

        byte[] anotherKey = new byte[32];

        java.util.Arrays.fill(
                anotherKey,
                (byte) 7
        );

        SecretKey wrongKey =
                new javax.crypto.spec.SecretKeySpec(

                        anotherKey,

                        "HmacSHA256"
                );

        JwtEncoder anotherEncoder =
                config.jwtEncoder(wrongKey);

        JwtService anotherService =
                new JwtService(

                        anotherEncoder,

                        properties
                );

        String token = anotherService.generateToken(

                new EmployeeIdentity(

                        2L,

                        Role.USER,

                        0
                )
        );

        assertThrows(

                JwtException.class,

                () -> decoder.decode(token)
        );
    }


// TEST 15: Token lifetime exceeds configured maximum

    @Test
    void shouldRejectExcessiveTokenLifetime() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",

                "placement-api",

                now,

                now.plusSeconds(7200),

                "2",

                "USER",

                0
        );

        assertThrows(

                JwtException.class,

                () -> decoder.decode(token)
        );
    }


// TEST 16: Token issued too far in the future

    @Test
    void shouldRejectFutureIssuedAt() {

        Instant now = Instant.now();

        String token = createToken(

                "academic-erp-placement",

                "placement-api",

                now.plusSeconds(120),

                now.plusSeconds(600),

                "2",

                "USER",

                0
        );

        assertThrows(

                JwtException.class,

                () -> decoder.decode(token)
        );
    }


}
