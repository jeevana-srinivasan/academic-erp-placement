package com.academicerp.placement.security.oauth;

import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.security.EmployeeSecurityException;

import com.academicerp.placement.security.config.SecurityProperties;

import com.academicerp.placement.security.jwt.JwtCookieService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2FailureHandler
        implements AuthenticationFailureHandler {

    private final SecurityProperties properties;

    private final JwtCookieService jwtCookieService;


    @Override
    public void onAuthenticationFailure(

            HttpServletRequest request,

            HttpServletResponse response,

            AuthenticationException exception

    ) throws IOException {

        // 1. Determine safe application error code

        ErrorCode errorCode =
                resolveErrorCode(exception);


        // 2. Log only the application error identifier

        log.warn(
                "Google authentication failed: {}",
                errorCode.name()
        );


        // 3. Clear temporary login state

        HttpSession session =
                request.getSession(false);

        if (session != null) {

            session.invalidate();
        }

        SecurityContextHolder.clearContext();


        // 4. Clear any existing authentication cookie

        response.addHeader(

                HttpHeaders.SET_COOKIE,

                jwtCookieService.clearCookie()
                        .toString()
        );


        response.setHeader(

                HttpHeaders.CACHE_CONTROL,

                "no-store"
        );


        // 5. Redirect with a controlled error identifier

        response.sendRedirect(

                properties.getFrontendUrl()

                        + "/login?error="

                        + errorCode.name()
        );
    }


    private ErrorCode resolveErrorCode(
            AuthenticationException exception
    ) {

        if (exception instanceof
                EmployeeSecurityException employeeException) {

            return employeeException.getErrorCode();
        }

        if (exception instanceof
                OAuth2AuthenticationException oauthException) {

            try {

                return ErrorCode.valueOf(

                        oauthException.getError()
                                .getErrorCode()
                );

            } catch (IllegalArgumentException ignored) {

                // Unknown provider error.
                // Return a generic application error.
            }
        }

        return ErrorCode.GOOGLE_AUTHENTICATION_FAILED;
    }

}
