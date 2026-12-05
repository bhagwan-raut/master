package com.bhagwan.ems.employee.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.bhagwan.ems.employee.entity.EmployeeStatus;
import com.bhagwan.ems.employee.entity.Gender;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Body for creating (POST) or updating (PUT) an employee.
 * id and employeeCode are NOT here: the server assigns them.
 */
public record EmployeeRequest(

        @NotBlank @Size(max = 50)
        String firstName,

        @NotBlank @Size(max = 50)
        String lastName,

        @NotBlank @Email @Size(max = 100)
        String email,

        @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "must be 7-20 digits (may contain +, - or spaces)")
        String phone,

        @Past
        LocalDate dateOfBirth,

        @NotNull
        Gender gender,

        @NotNull @PastOrPresent
        LocalDate dateOfJoining,

        @NotNull @Positive @DecimalMax("9999999999.99")
        BigDecimal salary,

        @NotBlank @Size(max = 100)
        String designation,

        /** Optional. New employees default to ACTIVE. */
        EmployeeStatus status,

        @Size(max = 255)
        String address,

        @NotNull
        Long departmentId,

        /** Optional: the employee's manager. */
        Long managerId
) {
}
