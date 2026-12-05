package com.bhagwan.ems.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body for creating (POST) or updating (PUT) a department. */
public record DepartmentRequest(

        @NotBlank @Size(max = 100)
        String name,

        @Size(max = 500)
        String description,

        @Size(max = 100)
        String location,

        /** Optional: id of the employee who heads this department. */
        Long headEmployeeId
) {
}
