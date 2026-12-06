package com.bhagwan.ems.auth.exception;

/** Username already taken. Becomes HTTP 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
