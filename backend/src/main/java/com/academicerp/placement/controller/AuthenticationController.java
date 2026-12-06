
package com.academicerp.placement.controller;

import com.academicerp.placement.dto.response.CurrentUserResponse;

import com.academicerp.placement.security.jwt.JwtCookieService;

import com.academicerp.placement.service.AuthenticationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    private final JwtCookieService jwtCookieService;

    private final CookieCsrfTokenRepository csrfTokenRepository;


    // ========================================================
    // 1. Retrieve authenticated employee
    // ========================================================

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        authenticationService.getCurrentUser(jwt)
                );
    }


    // ========================================================
    // 2. Retrieve CSRF token for the frontend
    // ========================================================

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> getCsrfToken(

            CsrfToken csrfToken

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        Map.of(

                                "headerName", csrfToken.getHeaderName(),

                                "parameterName", csrfToken.getParameterName(),

                                "token", csrfToken.getToken()
                        )
                );
    }


    // ========================================================
    // 3. Logout and revoke employee JWTs
    // ========================================================

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(

            @AuthenticationPrincipal Jwt jwt,

            HttpServletRequest request,

            HttpServletResponse response

    ) {

        authenticationService.logout(jwt);

        csrfTokenRepository.saveToken(
                null,
                request,
                response
        );

        response.addHeader(

                HttpHeaders.SET_COOKIE,

                jwtCookieService.clearCookie()
                        .toString()
        );

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        Map.of(
                                "message",
                                "Logged out successfully"
                        )
                );
    }
}
