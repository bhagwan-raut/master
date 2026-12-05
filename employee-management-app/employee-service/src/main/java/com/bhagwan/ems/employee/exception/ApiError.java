package com.bhagwan.ems.employee.exception;

import java.time.Instant;
import java.util.List;

/**
 * The ONE error format every endpoint returns, so clients can handle errors
 * the same way everywhere:
 * { timestamp, status, error, message, path, fieldErrors }
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fieldErrors
) {

    /** One invalid field, e.g. { "field": "email", "message": "must be a well-formed email address" }. */
    public record FieldError(String field, String message) {
    }
}
