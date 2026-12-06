package com.academicerp.placement.security.jwt;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;

import org.springframework.stereotype.Component;

@Component
public class JwtCookieTokenResolver
        implements BearerTokenResolver {

    @Override
    public String resolve(
            HttpServletRequest request
    ) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {

            return null;
        }

        String token = null;

        boolean found = false;

        for (Cookie cookie : cookies) {

            if (!JwtCookieService.COOKIE_NAME.equals(
                    cookie.getName()
            )) {

                continue;
            }

            if (found) {

                throw new OAuth2AuthenticationException(

                        new OAuth2Error(

                                "invalid_token",

                                "Multiple authentication cookies received",

                                null
                        )
                );
            }

            found = true;

            token = cookie.getValue();
        }

        if (token == null || token.isBlank()) {

            return null;
        }

        return token;
    }

}