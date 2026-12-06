package com.bhagwan.ems.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Helper used inside @PreAuthorize expressions as "@access".
 * Example: @PreAuthorize("@access.isSelf(#id)") -> true when the logged-in
 * user's employeeId equals the id in the URL.
 */
public class AccessChecks {

    public boolean isSelf(Long employeeId) {
        AuthenticatedUser user = currentUser();
        return user != null && user.employeeId() != null && user.employeeId().equals(employeeId);
    }

    public static AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        return null;
    }
}
