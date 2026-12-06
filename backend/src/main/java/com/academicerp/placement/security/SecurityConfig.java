
package com.academicerp.placement.security;

import com.academicerp.placement.security.handler.CustomAccessDeniedHandler;
import com.academicerp.placement.security.handler.CustomAuthenticationEntryPoint;

import com.academicerp.placement.security.jwt.EmployeeJwtAuthenticationConverter;
import com.academicerp.placement.security.jwt.JwtCookieTokenResolver;

import com.academicerp.placement.security.oauth.CustomOidcUserService;
import com.academicerp.placement.security.oauth.OAuth2FailureHandler;
import com.academicerp.placement.security.oauth.OAuth2SuccessHandler;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.core.annotation.Order;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;

import org.springframework.security.oauth2.client.web.AuthenticatedPrincipalOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;

import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.context.NullSecurityContextRepository;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOidcUserService oidcUserService;

    private final OAuth2SuccessHandler oauth2SuccessHandler;

    private final OAuth2FailureHandler oauth2FailureHandler;

    private final JwtCookieTokenResolver jwtCookieTokenResolver;

    private final EmployeeJwtAuthenticationConverter
            jwtAuthenticationConverter;

    private final JwtDecoder jwtDecoder;

    private final CustomAuthenticationEntryPoint
            authenticationEntryPoint;

    private final CustomAccessDeniedHandler
            accessDeniedHandler;


    // ========================================================
    // 1. OAuth login filter chain
    // ========================================================

    @Bean
    @Order(1)
    public SecurityFilterChain oauthSecurityFilterChain(

            HttpSecurity http,

            OAuth2AuthorizedClientService authorizedClientService

    ) throws Exception {

        OAuth2AuthorizedClientRepository clientRepository =

                new AuthenticatedPrincipalOAuth2AuthorizedClientRepository(
                        authorizedClientService
                );

        http

                .securityMatcher(
                        "/oauth2/**",
                        "/login/oauth2/**"
                )

                .authorizeHttpRequests(auth -> auth

                        .anyRequest().permitAll()
                )

                .sessionManagement(session -> session

                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                .requestCache(cache -> cache.disable())

                .logout(logout -> logout.disable())

                .oauth2Login(oauth -> oauth

                        .authorizedClientRepository(
                                clientRepository
                        )

                        .userInfoEndpoint(userInfo -> userInfo

                                .oidcUserService(
                                        oidcUserService
                                )
                        )

                        .successHandler(
                                oauth2SuccessHandler
                        )

                        .failureHandler(
                                oauth2FailureHandler
                        )
                );

        return http.build();
    }



    // ========================================================
    // 3. JWT REST API filter chain
    // ========================================================

    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(

            HttpSecurity http,

            CookieCsrfTokenRepository csrfTokenRepository

    ) throws Exception {

        // 1. Configure JWT authentication provider

        JwtAuthenticationProvider jwtProvider =
                new JwtAuthenticationProvider(jwtDecoder);

        jwtProvider.setJwtAuthenticationConverter(
                jwtAuthenticationConverter
        );


        // 2. Configure JWT authentication manager

        ProviderManager authenticationManager =
                new ProviderManager(jwtProvider);


        // 3. Configure JWT authentication filter explicitly

        BearerTokenAuthenticationFilter jwtFilter =
                new BearerTokenAuthenticationFilter(
                        authenticationManager
                );

        jwtFilter.setBearerTokenResolver(
                jwtCookieTokenResolver
        );

        jwtFilter.setAuthenticationEntryPoint(
                authenticationEntryPoint
        );

        jwtFilter.setAuthenticationFailureHandler(
                (request, response, exception) ->
                        authenticationEntryPoint.commence(
                                request,
                                response,
                                exception
                        )
        );

        jwtFilter.setSecurityContextRepository(
                new NullSecurityContextRepository()
        );


        // 4. Configure API security

        http

                .securityMatcher("/api/**")

                .sessionManagement(session -> session

                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .securityContext(context -> context

                        .securityContextRepository(
                                new NullSecurityContextRepository()
                        )
                )

                .requestCache(cache -> cache.disable())

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .logout(logout -> logout.disable())

                .csrf(csrf -> csrf

                        .csrfTokenRepository(
                                csrfTokenRepository
                        )

                        .csrfTokenRequestHandler(
                                new XorCsrfTokenRequestAttributeHandler()
                        )
                )

                .exceptionHandling(exceptions -> exceptions

                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/health"
                        ).permitAll()

                        .requestMatchers(
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/api/auth/**",
                                "/api/placements",
                                "/api/placements/**",
                                "/api/domains",
                                "/api/specialisations"
                        ).hasAnyRole("ADMIN", "USER")

                        .anyRequest().denyAll()
                );


        // 5. Register JWT filter after CSRF validation

        http.addFilterAfter(
                jwtFilter,
                CsrfFilter.class
        );

        return http.build();
    }

    // ========================================================
    // 4. Fallback filter chain
    // ========================================================

    @Bean
    @Order(3)
    public SecurityFilterChain fallbackSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                .authorizeHttpRequests(auth -> auth

                        .anyRequest().denyAll()
                )

                .sessionManagement(session -> session

                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .requestCache(cache -> cache.disable())

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .logout(logout -> logout.disable())

                .exceptionHandling(exceptions -> exceptions

                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                );

        return http.build();
    }
}

