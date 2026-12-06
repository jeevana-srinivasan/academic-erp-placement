package com.academicerp.placement.security.jwt;

import com.academicerp.placement.security.config.SecurityProperties;

import com.academicerp.placement.security.model.EmployeeIdentity;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Service;

import java.time.Instant;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    private final SecurityProperties properties;


    public String generateToken(
            EmployeeIdentity identity
    ) {

        Instant now = Instant.now();

        Instant expiration = now.plusMillis(

                properties.getJwt().getExpirationMs()
        );


        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(
                        properties.getJwt().getIssuer()
                )

                .audience(
                        List.of(
                                properties.getJwt().getAudience()
                        )
                )

                .subject(
                        identity.employeeId().toString()
                )

                .issuedAt(now)

                .expiresAt(expiration)

                .id(UUID.randomUUID().toString())

                .claim(
                        "role",
                        identity.role().name()
                )

                .claim(
                        "ver",
                        identity.tokenVersion()
                )

                .build();


        JwsHeader header = JwsHeader

                .with(MacAlgorithm.HS256)

                .type("JWT")

                .build();


        return jwtEncoder

                .encode(
                        JwtEncoderParameters.from(
                                header,
                                claims
                        )
                )

                .getTokenValue();
    }

}
