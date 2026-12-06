package com.bhagwan.ems.auth.entity;

public enum Role {
    /** Full access, can create users. */
    ADMIN,
    /** Manages employees, departments and leaves. */
    HR,
    /** Sees only their own profile and leaves. */
    EMPLOYEE
}
