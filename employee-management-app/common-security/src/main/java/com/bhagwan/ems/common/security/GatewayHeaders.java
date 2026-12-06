package com.bhagwan.ems.common.security;

/**
 * Headers the api-gateway adds after validating the JWT.
 * The gateway always removes these headers from incoming client requests
 * first, so a client cannot fake them.
 */
public final class GatewayHeaders {

    public static final String USER_ID = "X-User-Id";
    public static final String USERNAME = "X-Username";
    public static final String ROLE = "X-User-Role";
    public static final String EMPLOYEE_ID = "X-Employee-Id";

    private GatewayHeaders() {
    }
}
