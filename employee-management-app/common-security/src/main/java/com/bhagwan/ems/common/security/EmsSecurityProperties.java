package com.bhagwan.ems.common.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * ems.security.public-paths: URL patterns that need no login,
 * e.g. /actuator/health/**, /swagger-ui/**, /api/v1/auth/login
 */
@ConfigurationProperties("ems.security")
public record EmsSecurityProperties(List<String> publicPaths) {

    public EmsSecurityProperties {
        publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
    }
}
