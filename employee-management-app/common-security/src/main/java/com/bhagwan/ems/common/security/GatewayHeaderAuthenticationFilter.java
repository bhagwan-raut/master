package com.bhagwan.ems.common.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Reads the user headers set by the gateway and tells Spring Security who
 * is calling. After this, @PreAuthorize("hasRole('HR')") etc. just work.
 *
 * Requests without these headers stay anonymous, so protected endpoints
 * answer 401. The service never parses the JWT itself: the gateway already did.
 */
public class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String role = request.getHeader(GatewayHeaders.ROLE);
        String username = request.getHeader(GatewayHeaders.USERNAME);

        if (hasText(role) && hasText(username)) {
            AuthenticatedUser user = new AuthenticatedUser(
                    parseLong(request.getHeader(GatewayHeaders.USER_ID)),
                    username,
                    role,
                    parseLong(request.getHeader(GatewayHeaders.EMPLOYEE_ID)));

            // "ROLE_" prefix is what hasRole('HR') checks for.
            var authentication = new UsernamePasswordAuthenticationToken(
                    user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        chain.doFilter(request, response);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static Long parseLong(String value) {
        try {
            return hasText(value) ? Long.valueOf(value.trim()) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
