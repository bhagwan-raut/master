package com.bhagwan.ems.employee.controller;

import java.net.URI;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bhagwan.ems.common.security.Roles;
import com.bhagwan.ems.employee.dto.DepartmentRequest;
import com.bhagwan.ems.employee.dto.DepartmentResponse;
import com.bhagwan.ems.employee.dto.EmployeeResponse;
import com.bhagwan.ems.employee.dto.PageResponse;
import com.bhagwan.ems.employee.service.DepartmentService;
import com.bhagwan.ems.employee.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Access rules: any logged-in user may read departments;
 * only ADMIN and HR may change them or list their employees.
 */
@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "List all departments (any role)")
    public List<DepartmentResponse> getAll() {
        return departmentService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one department (any role)")
    public DepartmentResponse getById(@PathVariable Long id) {
        return departmentService.getById(id);
    }

    @GetMapping("/{id}/employees")
    @PreAuthorize(Roles.ADMIN_OR_HR)
    @Operation(summary = "Employees in a department, paged (ADMIN, HR)")
    public PageResponse<EmployeeResponse> getEmployees(@PathVariable Long id,
                                                       @ParameterObject @PageableDefault(sort = "id") Pageable pageable) {
        return employeeService.getByDepartment(id, pageable);
    }

    @PostMapping
    @PreAuthorize(Roles.ADMIN_OR_HR)
    @Operation(summary = "Create a department (ADMIN, HR)")
    public ResponseEntity<DepartmentResponse> create(@Valid @RequestBody DepartmentRequest request) {
        DepartmentResponse created = departmentService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/departments/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.ADMIN_OR_HR)
    @Operation(summary = "Update a department (ADMIN, HR)")
    public DepartmentResponse update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {
        return departmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Roles.ADMIN_OR_HR)
    @Operation(summary = "Delete a department, only if it has no employees (ADMIN, HR)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
