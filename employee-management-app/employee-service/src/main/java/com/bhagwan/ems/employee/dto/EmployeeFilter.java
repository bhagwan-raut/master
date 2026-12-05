package com.bhagwan.ems.employee.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.bhagwan.ems.employee.entity.EmployeeStatus;

/**
 * Optional filters for GET /api/v1/employees, read from query parameters, e.g.
 * ?name=raut&departmentId=1&status=ACTIVE&designation=engineer&joinedFrom=2020-01-01&joinedTo=2023-12-31
 * Every filter is optional; empty ones are ignored.
 */
public record EmployeeFilter(
        String name,
        Long departmentId,
        EmployeeStatus status,
        String designation,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate joinedFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate joinedTo
) {
}
