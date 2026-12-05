
package com.academicerp.placement.controller;

import org.springframework.boot.test.context.TestConfiguration;

import org.springframework.context.annotation.Bean;

import org.springframework.core.annotation.Order;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;

@TestConfiguration(proxyBeanMethods = false)
public class ControllerTestSecurityConfig {

    @Bean
    @Order(0)
    SecurityFilterChain controllerTestSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                .securityMatcher(

                        "/api/placements",
                        "/api/placements/**",
                        "/api/domains",
                        "/api/specialisations"
                )

                .authorizeHttpRequests(auth -> auth

                        .anyRequest()

                        .hasAnyRole("ADMIN", "USER")
                )

                .sessionManagement(session -> session

                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exceptions -> exceptions

                        .authenticationEntryPoint(
                                (request, response, exception) ->
                                        response.setStatus(401)
                        )

                        .accessDeniedHandler(
                                (request, response, exception) ->
                                        response.setStatus(403)
                        )
                );

        // CSRF protection remains enabled.

        return http.build();
    }

}

