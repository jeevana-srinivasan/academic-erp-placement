
package com.academicerp.placement.security.config;

import jakarta.validation.Valid;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    @Valid
    @NotNull
    private Jwt jwt = new Jwt();

    @Valid
    @NotNull
    private Cookie cookie = new Cookie();

    @NotBlank
    private String frontendUrl;


    @Getter
    @Setter
    public static class Jwt {

        @NotBlank
        private String secret;

        @Positive
        private long expirationMs;

        @NotBlank
        private String issuer;

        @NotBlank
        private String audience;

    }


    @Getter
    @Setter
    public static class Cookie {

        private boolean secure;

    }

}
