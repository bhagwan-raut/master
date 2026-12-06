package com.bhagwan.ems.gateway.security;

import java.nio.charset.StandardCharsets;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * ems.jwt.* : the same secret and issuer auth-service uses to sign tokens.
 * Only these two values are needed to verify a token, so the gateway never
 * has to call auth-service per request.
 */
@ConfigurationProperties("ems.jwt")
public record GatewaySecurityProperties(String secret, String issuer) {

    public GatewaySecurityProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "ems.jwt.secret (env JWT_SECRET) must be set and at least 32 characters long for HS256");
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "ems-auth-service";
        }
    }
}
