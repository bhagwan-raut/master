package com.bhagwan.ems.employee.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.bhagwan.ems.employee.entity.EmployeeStatus;
import com.bhagwan.ems.employee.entity.Gender;

/** What the API returns for an employee. */
public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        LocalDate dateOfJoining,
        BigDecimal salary,
        String designation,
        EmployeeStatus status,
        String address,
        Long departmentId,
        String departmentName,
        Long managerId,
        String managerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
