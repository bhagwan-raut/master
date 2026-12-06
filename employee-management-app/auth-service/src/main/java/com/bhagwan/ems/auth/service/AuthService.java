package com.bhagwan.ems.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bhagwan.ems.auth.config.JwtProperties;
import com.bhagwan.ems.auth.dto.LoginRequest;
import com.bhagwan.ems.auth.dto.RegisterRequest;
import com.bhagwan.ems.auth.dto.TokenResponse;
import com.bhagwan.ems.auth.dto.UserResponse;
import com.bhagwan.ems.auth.entity.RefreshToken;
import com.bhagwan.ems.auth.entity.Role;
import com.bhagwan.ems.auth.entity.User;
import com.bhagwan.ems.auth.exception.AuthenticationFailedException;
import com.bhagwan.ems.auth.exception.BusinessRuleException;
import com.bhagwan.ems.auth.exception.DuplicateResourceException;
import com.bhagwan.ems.auth.repository.RefreshTokenRepository;
import com.bhagwan.ems.auth.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Login, token refresh, logout and user registration.
 *
 * Two tokens:
 * - access token (JWT, 15 min): sent on every request, checked by the gateway.
 * - refresh token (random string, 7 days, stored hashed in auth_db): used only
 *   here to get a new pair. Short access tokens limit the damage if one leaks;
 *   refresh tokens can be revoked because they are stored.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid username or password";
    private static final String INVALID_REFRESH = "Invalid or expired refresh token";

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();
    /** Compared against when the username does not exist, so both cases take the same time. */
    private final String dummyHash;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, JwtProperties jwtProperties,
                       Clock clock) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameIgnoreCase(request.username().trim()).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash;
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);

        if (user == null || !passwordOk || !user.isEnabled()) {
            log.warn("Failed login for username '{}'", request.username());
            throw new AuthenticationFailedException(INVALID_CREDENTIALS);
        }
        log.info("User '{}' logged in", user.getUsername());
        return issueTokens(user);
    }

    /**
     * Refresh token ROTATION: each refresh token works once. Using it returns a
     * new pair and revokes the old one. If an already-revoked token is used again,
     * it was probably stolen, so every session of that user is revoked.
     */
    @Transactional(noRollbackFor = AuthenticationFailedException.class)
    public TokenResponse refresh(String rawRefreshToken) {
        RefreshToken stored = refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken))
                .orElseThrow(() -> new AuthenticationFailedException(INVALID_REFRESH));

        if (stored.isRevoked()) {
            int revoked = refreshTokenRepository.revokeAllForUser(stored.getUser().getId());
            log.warn("Reuse of a revoked refresh token for user '{}': revoked {} session(s)",
                    stored.getUser().getUsername(), revoked);
            throw new AuthenticationFailedException(INVALID_REFRESH);
        }
        if (stored.isExpired(now()) || !stored.getUser().isEnabled()) {
            throw new AuthenticationFailedException(INVALID_REFRESH);
        }
        stored.setRevoked(true);
        return issueTokens(stored.getUser());
    }

    /** Revokes the refresh token. The access token simply expires (max 15 min). */
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken))
                .ifPresent(token -> token.setRevoked(true));
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username " + username + " is already taken");
        }
        if (request.role() == Role.EMPLOYEE && request.employeeId() == null) {
            throw new BusinessRuleException("employeeId is required for EMPLOYEE accounts");
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setEmployeeId(request.employeeId());
        user.setEnabled(true);
        User saved = userRepository.save(user);
        log.info("Registered user '{}' with role {}", saved.getUsername(), saved.getRole());
        return UserResponse.from(saved);
    }

    // ---------------------------------------------------------------- helpers

    private TokenResponse issueTokens(User user) {
        String rawRefreshToken = newRandomToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(sha256(rawRefreshToken));
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(now().plus(jwtProperties.refreshTokenTtl()));
        refreshTokenRepository.save(refreshToken);

        return new TokenResponse(
                jwtService.createAccessToken(user),
                rawRefreshToken,
                "Bearer",
                jwtService.accessTokenTtlSeconds(),
                user.getUsername(),
                user.getRole(),
                user.getEmployeeId());
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    /** 256 random bits, URL-safe. Impossible to guess. */
    private String newRandomToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
