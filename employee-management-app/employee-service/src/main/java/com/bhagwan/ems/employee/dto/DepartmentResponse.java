package com.bhagwan.ems.employee.dto;

import java.time.LocalDateTime;

/** What the API returns for a department. */
public record DepartmentResponse(
        Long id,
        String name,
        String description,
        String location,
        Long headEmployeeId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
