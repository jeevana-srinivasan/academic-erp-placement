package com.academicerp.placement.security.oauth;

import com.academicerp.placement.security.EmployeeSecurityException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;

import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.dao.DataAccessException;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService implements
        OAuth2UserService<OidcUserRequest, OidcUser> {

    private final GoogleIdentityService googleIdentityService;

    private final OidcUserService delegate =
            new OidcUserService();


    @Override
    public OidcUser loadUser(
            OidcUserRequest userRequest
    ) throws OAuth2AuthenticationException {

        OidcUser googleUser =
                delegate.loadUser(userRequest);

        try {

            googleIdentityService.authenticateGoogleIdentity(

                    googleUser.getIdToken().getEmail(),

                    googleUser.getIdToken().getEmailVerified(),

                    googleUser.getIdToken().getSubject()
            );

        } catch (EmployeeSecurityException exception) {

            throw new OAuth2AuthenticationException(

                    new OAuth2Error(
                            exception.getErrorCode().name()
                    ),

                    "Employee authentication was rejected",

                    exception
            );
        } catch (DataAccessException exception) {

            throw new OAuth2AuthenticationException(

                    new OAuth2Error(
                            "GOOGLE_AUTHENTICATION_FAILED"
                    ),

                    "Employee authentication is temporarily unavailable",

                    exception
            );
        }

        return googleUser;
    }

}