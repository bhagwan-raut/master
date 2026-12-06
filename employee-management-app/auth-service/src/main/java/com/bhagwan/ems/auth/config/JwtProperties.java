package com.bhagwan.ems.auth.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * ems.jwt.* settings. The secret comes from the JWT_SECRET environment variable
 * and is shared with the api-gateway, which uses it to verify tokens.
 */
@ConfigurationProperties("ems.jwt")
public record JwtProperties(String secret, String issuer, Duration accessTokenTtl, Duration refreshTokenTtl) {

    public JwtProperties {
        // Fail at startup with a clear message instead of at the first login.
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "ems.jwt.secret (env JWT_SECRET) must be set and at least 32 characters long for HS256");
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "ems-auth-service";
        }
        if (accessTokenTtl == null) {
            accessTokenTtl = Duration.ofMinutes(15);
        }
        if (refreshTokenTtl == null) {
            refreshTokenTtl = Duration.ofDays(7);
        }
    }
}
