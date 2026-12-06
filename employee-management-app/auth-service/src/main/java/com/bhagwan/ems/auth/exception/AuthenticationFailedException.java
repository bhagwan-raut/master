package com.bhagwan.ems.auth.exception;

/**
 * Wrong username/password, disabled account, or a bad refresh token. Becomes HTTP 401.
 * The message is deliberately vague: "invalid username or password" does not
 * reveal whether the username exists.
 */
public class AuthenticationFailedException extends RuntimeException {

    public AuthenticationFailedException(String message) {
        super(message);
    }
}
