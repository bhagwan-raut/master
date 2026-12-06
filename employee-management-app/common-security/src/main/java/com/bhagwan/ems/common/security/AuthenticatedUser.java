package com.bhagwan.ems.common.security;

/**
 * The logged-in user, built from the gateway headers.
 * Get it in a controller with: @AuthenticationPrincipal AuthenticatedUser user
 *
 * @param employeeId the linked employee record in employee-service (may be null)
 */
public record AuthenticatedUser(Long userId, String username, String role, Long employeeId) {
}
