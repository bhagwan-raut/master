package com.bhagwan.ems.auth.dto;

import com.bhagwan.ems.auth.entity.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Body for POST /auth/register (ADMIN only). */
public record RegisterRequest(

        @NotBlank @Size(min = 3, max = 50)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "may contain only letters, digits, dot, underscore and dash")
        String username,

        // BCrypt only uses the first 72 bytes of a password.
        @NotBlank @Size(min = 8, max = 72)
        String password,

        @NotNull
        Role role,

        /** Required for EMPLOYEE accounts: links the login to an employee record. */
        @Positive
        Long employeeId
) {

    @Override
    public String toString() {
        return "RegisterRequest[username=" + username + ", password=***, role=" + role + ", employeeId=" + employeeId + "]";
    }
}
