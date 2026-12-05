package com.bhagwan.ems.employee.exception;

/** Thrown when a unique value (email, department name) is already used. Becomes HTTP 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
