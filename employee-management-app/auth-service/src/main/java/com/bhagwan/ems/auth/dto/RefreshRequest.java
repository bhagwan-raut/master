package com.bhagwan.ems.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** Body for /auth/refresh and /auth/logout. */
public record RefreshRequest(@NotBlank String refreshToken) {

    @Override
    public String toString() {
        return "RefreshRequest[refreshToken=***]";
    }
}
