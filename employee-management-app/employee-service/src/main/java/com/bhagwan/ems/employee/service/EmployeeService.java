package com.bhagwan.ems.employee.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bhagwan.ems.employee.dto.EmployeeFilter;
import com.bhagwan.ems.employee.dto.EmployeeRequest;
import com.bhagwan.ems.employee.dto.EmployeeResponse;
import com.bhagwan.ems.employee.dto.EmployeeSummary;
import com.bhagwan.ems.employee.dto.PageResponse;
import com.bhagwan.ems.employee.entity.Department;
import com.bhagwan.ems.employee.entity.Employee;
import com.bhagwan.ems.employee.entity.EmployeeStatus;
import com.bhagwan.ems.employee.event.EmployeeEvents;
import com.bhagwan.ems.employee.exception.BusinessRuleException;
import com.bhagwan.ems.employee.exception.DuplicateResourceException;
import com.bhagwan.ems.employee.exception.ResourceNotFoundException;
import com.bhagwan.ems.employee.mapper.EmployeeMapper;
import com.bhagwan.ems.employee.repository.DepartmentRepository;
import com.bhagwan.ems.employee.repository.EmployeeRepository;
import com.bhagwan.ems.employee.repository.EmployeeSpecifications;

import lombok.RequiredArgsConstructor;

/**
 * Business logic for employees. Controllers call this; this calls repositories.
 *
 * readOnly = true by default (faster reads); methods that change data
 * override it with a normal @Transactional.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final EmployeeEvents employeeEvents;

    public PageResponse<EmployeeResponse> search(EmployeeFilter filter, Pageable pageable) {
        if (filter.joinedFrom() != null && filter.joinedTo() != null && filter.joinedFrom().isAfter(filter.joinedTo())) {
            throw new BusinessRuleException("joinedFrom must be on or before joinedTo");
        }
        return PageResponse.from(
                employeeRepository.findAll(EmployeeSpecifications.matching(filter), pageable),
                employeeMapper::toResponse);
    }

    public EmployeeResponse getById(Long id) {
        return employeeMapper.toResponse(findActiveEmployee(id));
    }

    /** Used by other services (e.g. leave-service) to check an employee. */
    public EmployeeSummary getSummary(Long id) {
        return employeeMapper.toSummary(findActiveEmployee(id));
    }

    public List<EmployeeResponse> getSubordinates(Long managerId) {
        findActiveEmployee(managerId);
        return employeeRepository.findByManager_IdAndDeletedFalseOrderById(managerId).stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    public PageResponse<EmployeeResponse> getByDepartment(Long departmentId, Pageable pageable) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department", departmentId);
        }
        return search(new EmployeeFilter(null, departmentId, null, null, null, null), pageable);
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new DuplicateResourceException("Email " + request.email() + " is already used by another employee");
        }
        Department department = findDepartmentForRequest(request.departmentId());
        Employee manager = findManagerForRequest(request.managerId(), null);

        Employee employee = employeeRepository.save(employeeMapper.toEntity(request, department, manager));
        // The id exists only after the insert, so the code is set right after it
        // (saved to the DB automatically when the transaction commits).
        employee.setEmployeeCode(formatEmployeeCode(employee.getId()));

        employeeEvents.employeeCreated(employee);
        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findActiveEmployee(id);
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new DuplicateResourceException("Email " + request.email() + " is already used by another employee");
        }
        Department department = findDepartmentForRequest(request.departmentId());
        Employee manager = findManagerForRequest(request.managerId(), id);

        EmployeeStatus oldStatus = employee.getStatus();
        employeeMapper.updateEntity(employee, request, department, manager);
        // No save() needed: the entity is "managed", so JPA writes the changes on commit.

        employeeEvents.employeeUpdated(employee);
        if (oldStatus != employee.getStatus()) {
            employeeEvents.employeeStatusChanged(employee, oldStatus, employee.getStatus());
        }
        return employeeMapper.toResponse(employee);
    }

    /** Soft delete: keep the row for history, hide it from the API, mark as TERMINATED. */
    @Transactional
    public void delete(Long id) {
        Employee employee = findActiveEmployee(id);
        EmployeeStatus oldStatus = employee.getStatus();
        employee.setDeleted(true);
        employee.setStatus(EmployeeStatus.TERMINATED);

        employeeEvents.employeeDeleted(employee);
        if (oldStatus != EmployeeStatus.TERMINATED) {
            employeeEvents.employeeStatusChanged(employee, oldStatus, EmployeeStatus.TERMINATED);
        }
    }

    // ---------------------------------------------------------------- helpers

    private Employee findActiveEmployee(Long id) {
        return employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private Department findDepartmentForRequest(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new BusinessRuleException("Department " + departmentId + " does not exist"));
    }

    /**
     * Checks the requested manager: must exist, must not be the employee itself,
     * and must not create a loop (A manages B, B manages A).
     */
    private Employee findManagerForRequest(Long managerId, Long employeeId) {
        if (managerId == null) {
            return null;
        }
        if (managerId.equals(employeeId)) {
            throw new BusinessRuleException("An employee cannot be their own manager");
        }
        Employee manager = employeeRepository.findByIdAndDeletedFalse(managerId)
                .orElseThrow(() -> new BusinessRuleException("Manager " + managerId + " does not exist"));
        if (manager.getStatus() == EmployeeStatus.TERMINATED) {
            throw new BusinessRuleException("Manager " + managerId + " is terminated");
        }
        if (employeeId != null) {
            // Walk up the chain from the new manager; if we reach this employee, it is a loop.
            Employee current = manager.getManager();
            for (int depth = 0; current != null && depth < 50; depth++) {
                if (employeeId.equals(current.getId())) {
                    throw new BusinessRuleException("Manager " + managerId + " reports to this employee (circular reporting)");
                }
                current = current.getManager();
            }
        }
        return manager;
    }

    static String formatEmployeeCode(Long id) {
        return String.format("EMP%04d", id);
    }
}
