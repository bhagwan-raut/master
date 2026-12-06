package com.bhagwan.ems.auth.dto;

import com.bhagwan.ems.auth.entity.Role;

/**
 * Returned by login and refresh.
 * The client sends accessToken as "Authorization: Bearer <accessToken>" on every call,
 * and uses refreshToken only to get a new pair when the access token expires.
 */
public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        String username,
        Role role,
        Long employeeId
) {
}
