package com.academicerp.placement.security.config;

import com.academicerp.placement.enums.Role;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.time.Duration;
import java.time.Instant;

import java.util.Base64;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSigningKey(
            SecurityProperties properties
    ) {

        byte[] decodedKey;

        try {

            decodedKey = Base64.getDecoder().decode(
                    properties.getJwt().getSecret()
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "JWT signing secret must be valid Base64"
            );
        }

        if (decodedKey.length < 32) {

            throw new IllegalStateException(
                    "JWT signing secret must contain at least 32 bytes"
            );
        }

        return new SecretKeySpec(
                decodedKey,
                "HmacSHA256"
        );
    }


    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey jwtSigningKey
    ) {

        return NimbusJwtEncoder

                .withSecretKey(jwtSigningKey)

                .algorithm(MacAlgorithm.HS256)

                .build();
    }


    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSigningKey,
            SecurityProperties properties
    ) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder

                        .withSecretKey(jwtSigningKey)

                        .macAlgorithm(MacAlgorithm.HS256)

                        .build();


        OAuth2TokenValidator<Jwt> defaultValidator =

                JwtValidators.createDefaultWithIssuer(

                        properties.getJwt().getIssuer()
                );


        // Require strict expiration checking.

        JwtTimestampValidator timestampValidator =
                new JwtTimestampValidator(Duration.ZERO);


        OAuth2TokenValidator<Jwt> applicationValidator =
                jwt -> validateApplicationClaims(
                        jwt,
                        properties
                );


        decoder.setJwtValidator(

                new DelegatingOAuth2TokenValidator<>(

                        defaultValidator,

                        timestampValidator,

                        applicationValidator
                )
        );

        return decoder;
    }


    private OAuth2TokenValidatorResult
    validateApplicationClaims(
            Jwt jwt,
            SecurityProperties properties
    ) {

        try {

            // Audience must identify our placement API.

            if (jwt.getAudience() == null

                    || !jwt.getAudience().contains(

                    properties.getJwt().getAudience()

            )) {

                return invalidToken();
            }


            // Required timestamps.

            Instant issuedAt = jwt.getIssuedAt();

            Instant expiresAt = jwt.getExpiresAt();

            if (issuedAt == null

                    || expiresAt == null

                    || !expiresAt.isAfter(Instant.now())

                    || !expiresAt.isAfter(issuedAt)

                    || issuedAt.isAfter(
                    Instant.now().plusSeconds(5)
            )

                    || Duration.between(
                    issuedAt,
                    expiresAt
            ).compareTo(
                    Duration.ofMillis(
                            properties.getJwt()
                                    .getExpirationMs()
                    )
            ) > 0) {

                return invalidToken();
            }


            // Subject must be a positive employee ID.

            Long employeeId =
                    Long.valueOf(jwt.getSubject());

            if (employeeId <= 0) {

                return invalidToken();
            }


            // Role must be a recognized application role.

            Role.valueOf(
                    jwt.getClaimAsString("role")
            );


            // Token version must be a nonnegative integer.

            Object version = jwt.getClaim("ver");

            if (!(version instanceof Integer)

                    && !(version instanceof Long)) {

                return invalidToken();
            }

            long tokenVersion =
                    ((Number) version).longValue();

            if (tokenVersion < 0

                    || tokenVersion > Integer.MAX_VALUE) {

                return invalidToken();
            }


            return OAuth2TokenValidatorResult.success();

        } catch (RuntimeException exception) {

            return invalidToken();
        }
    }


    private OAuth2TokenValidatorResult invalidToken() {

        return OAuth2TokenValidatorResult.failure(

                new OAuth2Error(

                        "invalid_token",

                        "Application token contains invalid claims",

                        null
                )
        );
    }

}
