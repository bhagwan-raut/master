package com.bhagwan.ems.auth.exception;

import java.time.Instant;
import java.util.List;

/** Same error format as every other service: { timestamp, status, error, message, path, fieldErrors } */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fieldErrors
) {

    public record FieldError(String field, String message) {
    }
}
