package com.academicerp.placement.security.jwt;

import com.academicerp.placement.security.config.SecurityProperties;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseCookie;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class JwtCookieService {

    public static final String COOKIE_NAME =
            "ACCESS_TOKEN";

    private final SecurityProperties properties;


    public ResponseCookie createCookie(
            String token
    ) {

        return ResponseCookie

                .from(COOKIE_NAME, token)

                .httpOnly(true)

                .secure(
                        properties.getCookie().isSecure()
                )

                .sameSite("Lax")

                .path("/")

                .maxAge(
                        Duration.ofMillis(
                                properties.getJwt()
                                        .getExpirationMs()
                        )
                )

                .build();
    }


    public ResponseCookie clearCookie() {

        return ResponseCookie

                .from(COOKIE_NAME, "")

                .httpOnly(true)

                .secure(
                        properties.getCookie().isSecure()
                )

                .sameSite("Lax")

                .path("/")

                .maxAge(Duration.ZERO)

                .build();
    }

}
