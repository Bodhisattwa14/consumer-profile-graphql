package com.example.consumerprofile.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "application.security")
public class SecurityProperties {

    @Valid
    private final Jwt jwt = new Jwt();

    @Valid
    private final User user = new User();

    public Jwt getJwt() {
        return jwt;
    }

    public User getUser() {
        return user;
    }

    public static class Jwt {
        @NotBlank
        private String secret;

        @Min(60000)
        private long expirationMillis = 3600000;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMillis() {
            return expirationMillis;
        }

        public void setExpirationMillis(long expirationMillis) {
            this.expirationMillis = expirationMillis;
        }
    }

    public static class User {
        @NotBlank
        private String username;

        @NotBlank
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
