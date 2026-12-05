package com.bhagwan.ems.employee.mapper;

import org.springframework.stereotype.Component;

import com.bhagwan.ems.employee.dto.EmployeeRequest;
import com.bhagwan.ems.employee.dto.EmployeeResponse;
import com.bhagwan.ems.employee.dto.EmployeeSummary;
import com.bhagwan.ems.employee.entity.Department;
import com.bhagwan.ems.employee.entity.Employee;
import com.bhagwan.ems.employee.entity.EmployeeStatus;

/**
 * Converts between entities (database) and DTOs (API).
 * Written by hand so every field is visible; a library like MapStruct
 * can generate this code in bigger projects.
 */
@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest request, Department department, Employee manager) {
        Employee employee = new Employee();
        apply(employee, request, department, manager);
        employee.setStatus(request.status() != null ? request.status() : EmployeeStatus.ACTIVE);
        return employee;
    }

    /** Copies the request onto an existing employee (PUT). Status is only changed when sent. */
    public void updateEntity(Employee employee, EmployeeRequest request, Department department, Employee manager) {
        apply(employee, request, department, manager);
        if (request.status() != null) {
            employee.setStatus(request.status());
        }
    }

    public EmployeeResponse toResponse(Employee e) {
        Employee manager = e.getManager();
        return new EmployeeResponse(
                e.getId(),
                e.getEmployeeCode(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPhone(),
                e.getDateOfBirth(),
                e.getGender(),
                e.getDateOfJoining(),
                e.getSalary(),
                e.getDesignation(),
                e.getStatus(),
                e.getAddress(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),
                manager != null ? manager.getId() : null,
                manager != null ? manager.getFullName() : null,
                e.getCreatedAt(),
                e.getUpdatedAt());
    }

    public EmployeeSummary toSummary(Employee e) {
        return new EmployeeSummary(
                e.getId(),
                e.getEmployeeCode(),
                e.getFullName(),
                e.getEmail(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),
                e.getDesignation(),
                e.getStatus(),
                e.getManager() != null ? e.getManager().getId() : null);
    }

    private void apply(Employee employee, EmployeeRequest request, Department department, Employee manager) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setPhone(request.phone());
        employee.setDateOfBirth(request.dateOfBirth());
        employee.setGender(request.gender());
        employee.setDateOfJoining(request.dateOfJoining());
        employee.setSalary(request.salary());
        employee.setDesignation(request.designation().trim());
        employee.setAddress(request.address());
        employee.setDepartment(department);
        employee.setManager(manager);
    }
}
