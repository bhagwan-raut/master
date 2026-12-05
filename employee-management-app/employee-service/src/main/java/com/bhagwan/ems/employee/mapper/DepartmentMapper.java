package com.bhagwan.ems.employee.mapper;

import org.springframework.stereotype.Component;

import com.bhagwan.ems.employee.dto.DepartmentRequest;
import com.bhagwan.ems.employee.dto.DepartmentResponse;
import com.bhagwan.ems.employee.entity.Department;

@Component
public class DepartmentMapper {

    public Department toEntity(DepartmentRequest request) {
        Department department = new Department();
        updateEntity(department, request);
        return department;
    }

    public void updateEntity(Department department, DepartmentRequest request) {
        department.setName(request.name().trim());
        department.setDescription(request.description());
        department.setLocation(request.location());
        department.setHeadEmployeeId(request.headEmployeeId());
    }

    public DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription(), d.getLocation(),
                d.getHeadEmployeeId(), d.getCreatedAt(), d.getUpdatedAt());
    }
}
