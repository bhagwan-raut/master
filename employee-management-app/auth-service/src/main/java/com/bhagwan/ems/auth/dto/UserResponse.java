package com.bhagwan.ems.auth.dto;

import java.time.LocalDateTime;

import com.bhagwan.ems.auth.entity.Role;
import com.bhagwan.ems.auth.entity.User;

/** A user account as returned by the API (never includes the password hash). */
public record UserResponse(
        Long id,
        String username,
        Role role,
        Long employeeId,
        boolean enabled,
        LocalDateTime createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole(), user.getEmployeeId(),
                user.isEnabled(), user.getCreatedAt());
    }
}
