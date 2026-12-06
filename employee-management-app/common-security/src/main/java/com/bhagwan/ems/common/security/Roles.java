package com.bhagwan.ems.common.security;

/**
 * Ready-made rules for @PreAuthorize, so every service uses the same wording.
 * Example: @PreAuthorize(Roles.ADMIN_OR_HR)
 */
public final class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String HR = "HR";
    public static final String EMPLOYEE = "EMPLOYEE";

    public static final String ADMIN_ONLY = "hasRole('ADMIN')";
    public static final String ADMIN_OR_HR = "hasAnyRole('ADMIN','HR')";
    /** ADMIN/HR, or the employee whose id is in the method parameter "id". */
    public static final String ADMIN_HR_OR_SELF = "hasAnyRole('ADMIN','HR') or @access.isSelf(#id)";

    private Roles() {
    }
}
