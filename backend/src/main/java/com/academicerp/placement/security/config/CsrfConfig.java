package com.academicerp.placement.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class CsrfConfig {

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository(
            SecurityProperties properties
    ) {

        CookieCsrfTokenRepository repository =
                new CookieCsrfTokenRepository();

        repository.setCookieCustomizer(cookie -> cookie

                .httpOnly(true)

                .secure(
                        properties.getCookie().isSecure()
                )

                .sameSite("Lax")

                .path("/")
        );

        return repository;
    }
}