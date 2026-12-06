package com.bhagwan.ems.auth.service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.bhagwan.ems.auth.config.JwtProperties;
import com.bhagwan.ems.auth.entity.User;

import lombok.RequiredArgsConstructor;

/**
 * Creates the short-lived ACCESS token (a signed JWT).
 *
 * A JWT is three base64 parts: header.payload.signature. Anyone can READ the
 * payload, but only someone with the secret can create a valid signature, so
 * the gateway can trust the claims without calling this service.
 * Never put sensitive data (passwords, salary) in a JWT.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    public static final String CLAIM_USER_ID = "uid";
    public static final String CLAIM_ROLE = "role";
    public static final String CLAIM_EMPLOYEE_ID = "employeeId";

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;
    private final Clock clock;

    public String createAccessToken(User user) {
        Instant now = clock.instant();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(properties.issuer())
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(properties.accessTokenTtl()))
                .claim(CLAIM_USER_ID, user.getId())
                .claim(CLAIM_ROLE, user.getRole().name());
        if (user.getEmployeeId() != null) {
            claims.claim(CLAIM_EMPLOYEE_ID, user.getEmployeeId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    public long accessTokenTtlSeconds() {
        return properties.accessTokenTtl().toSeconds();
    }
}
