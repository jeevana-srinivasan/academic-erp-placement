package com.academicerp.placement.security.oauth;

import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.security.EmployeeSecurityException;
import com.academicerp.placement.security.config.SecurityProperties;

import com.academicerp.placement.security.jwt.JwtService;
import com.academicerp.placement.security.jwt.JwtCookieService;

import com.academicerp.placement.security.model.EmployeeIdentity;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;

import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler
        implements AuthenticationSuccessHandler {

    private final GoogleIdentityService googleIdentityService;

    private final JwtService jwtService;

    private final JwtCookieService jwtCookieService;

    private final SecurityProperties properties;

    private final OAuth2FailureHandler failureHandler;

    private final OAuth2AuthorizedClientService
            authorizedClientService;

    private final CookieCsrfTokenRepository csrfTokenRepository;


    @Override
    public void onAuthenticationSuccess(

            HttpServletRequest request,

            HttpServletResponse response,

            Authentication authentication

    ) throws IOException, ServletException {

        try {

            // 1. Verify authentication type

            if (!(authentication instanceof
                    OAuth2AuthenticationToken oauthToken)

                    || !"google".equals(
                    oauthToken
                            .getAuthorizedClientRegistrationId()
            )

                    || !(authentication.getPrincipal()
                    instanceof OidcUser googleUser)) {

                throw new EmployeeSecurityException(

                        ErrorCode.GOOGLE_AUTHENTICATION_FAILED,

                        401,

                        "Invalid Google authentication"
                );
            }


            // 2. Revalidate employee identity

            EmployeeIdentity identity =
                    googleIdentityService
                            .authenticateGoogleIdentity(

                                    googleUser.getIdToken().getEmail(),

                                    googleUser.getIdToken()
                                            .getEmailVerified(),

                                    googleUser.getIdToken()
                                            .getSubject()
                            );


            // 3. Generate application JWT

            String token =
                    jwtService.generateToken(identity);


            // 4. Remove stored Google authorized client

            authorizedClientService.removeAuthorizedClient(

                    oauthToken.getAuthorizedClientRegistrationId(),

                    authentication.getName()
            );


            // 5. Remove temporary authentication session

            HttpSession session =
                    request.getSession(false);

            if (session != null) {

                session.invalidate();
            }

            SecurityContextHolder.clearContext();


            // 6. Clear old CSRF state

            csrfTokenRepository.saveToken(

                    null,

                    request,

                    response
            );


            // 7. Return JWT cookie

            response.addHeader(

                    HttpHeaders.SET_COOKIE,

                    jwtCookieService.createCookie(token)
                            .toString()
            );


            response.setHeader(

                    HttpHeaders.CACHE_CONTROL,

                    "no-store"
            );


            // 8. Redirect to frontend

            response.sendRedirect(

                    properties.getFrontendUrl()
                            + "/placements"
            );

        } catch (EmployeeSecurityException exception) {

            removeAuthorizedClient(authentication);

            failureHandler.onAuthenticationFailure(

                    request,

                    response,

                    exception
            );

        } catch (RuntimeException exception) {

            log.error(

                    "Unable to complete application authentication",

                    exception
            );

            removeAuthorizedClient(authentication);

            failureHandler.onAuthenticationFailure(

                    request,

                    response,

                    new AuthenticationServiceException(

                            "Unable to complete login",

                            exception
                    )
            );
        }
    }


    // Helper method for cleanup after authentication failure

    private void removeAuthorizedClient(
            Authentication authentication
    ) {

        if (authentication instanceof
                OAuth2AuthenticationToken oauthToken) {

            try {

                authorizedClientService.removeAuthorizedClient(

                        oauthToken.getAuthorizedClientRegistrationId(),

                        authentication.getName()
                );

            } catch (RuntimeException exception) {

                log.error(

                        "Could not remove stored OAuth client",

                        exception
                );
            }
        }
    }

}