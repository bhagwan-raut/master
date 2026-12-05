package com.bhagwan.ems.employee.dto;

import com.bhagwan.ems.employee.entity.EmployeeStatus;

/**
 * Small view of an employee for OTHER services (e.g. leave-service checks that
 * an employee exists and is active). No salary or personal details.
 */
public record EmployeeSummary(
        Long id,
        String employeeCode,
        String fullName,
        String email,
        Long departmentId,
        String departmentName,
        String designation,
        EmployeeStatus status,
        Long managerId
) {
}
