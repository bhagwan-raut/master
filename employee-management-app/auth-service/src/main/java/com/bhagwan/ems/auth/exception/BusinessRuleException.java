package com.bhagwan.ems.auth.exception;

/** Valid request that breaks a business rule. Becomes HTTP 400. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
