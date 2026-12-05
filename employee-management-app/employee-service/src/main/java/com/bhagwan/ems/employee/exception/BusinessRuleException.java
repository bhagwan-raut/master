package com.bhagwan.ems.employee.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a request is valid JSON but breaks a business rule
 * (e.g. an employee cannot be their own manager).
 * Defaults to HTTP 400; use 409 CONFLICT when the current data blocks the action.
 */
public class BusinessRuleException extends RuntimeException {

    private final HttpStatus status;

    public BusinessRuleException(String message) {
        this(HttpStatus.BAD_REQUEST, message);
    }

    public BusinessRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
