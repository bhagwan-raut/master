package com.bhagwan.ems.employee.controller;

import java.net.URI;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bhagwan.ems.employee.dto.EmployeeFilter;
import com.bhagwan.ems.employee.dto.EmployeeRequest;
import com.bhagwan.ems.employee.dto.EmployeeResponse;
import com.bhagwan.ems.employee.dto.EmployeeSummary;
import com.bhagwan.ems.employee.dto.PageResponse;
import com.bhagwan.ems.employee.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * HTTP layer only: reads the request, calls the service, returns the response.
 * No business rules here. Clients reach it through the gateway:
 * http://localhost:8080/api/v1/employees (9090 locally while Jenkins uses 8080)
 */
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "Search employees with filters, paging and sorting",
            description = "Example: ?name=raut&departmentId=1&status=ACTIVE&page=0&size=10&sort=lastName,asc")
    public PageResponse<EmployeeResponse> search(@ParameterObject EmployeeFilter filter,
                                                 @ParameterObject @PageableDefault(sort = "id") Pageable pageable) {
        return employeeService.search(filter, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one employee")
    public EmployeeResponse getById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @GetMapping("/{id}/subordinates")
    @Operation(summary = "Employees who report directly to this employee")
    public List<EmployeeResponse> getSubordinates(@PathVariable Long id) {
        return employeeService.getSubordinates(id);
    }

    @GetMapping("/{id}/summary")
    @Operation(summary = "Short employee info for other services (internal)")
    public EmployeeSummary getSummary(@PathVariable Long id) {
        return employeeService.getSummary(id);
    }

    @PostMapping
    @Operation(summary = "Create an employee (employeeCode is generated)")
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse created = employeeService.create(request);
        // 201 Created + Location header pointing to the new resource (REST convention).
        return ResponseEntity.created(URI.create("/api/v1/employees/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete an employee (status becomes TERMINATED)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
