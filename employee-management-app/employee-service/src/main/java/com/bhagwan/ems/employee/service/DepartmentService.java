package com.bhagwan.ems.employee.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bhagwan.ems.employee.dto.DepartmentRequest;
import com.bhagwan.ems.employee.dto.DepartmentResponse;
import com.bhagwan.ems.employee.entity.Department;
import com.bhagwan.ems.employee.exception.BusinessRuleException;
import com.bhagwan.ems.employee.exception.DuplicateResourceException;
import com.bhagwan.ems.employee.exception.ResourceNotFoundException;
import com.bhagwan.ems.employee.mapper.DepartmentMapper;
import com.bhagwan.ems.employee.repository.DepartmentRepository;
import com.bhagwan.ems.employee.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentMapper departmentMapper;

    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll(Sort.by("name")).stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    public DepartmentResponse getById(Long id) {
        return departmentMapper.toResponse(findDepartment(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new DuplicateResourceException("Department " + request.name() + " already exists");
        }
        checkHeadEmployee(request.headEmployeeId());
        Department saved = departmentRepository.save(departmentMapper.toEntity(request));
        return departmentMapper.toResponse(saved);
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = findDepartment(id);
        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw new DuplicateResourceException("Department " + request.name() + " already exists");
        }
        checkHeadEmployee(request.headEmployeeId());
        departmentMapper.updateEntity(department, request);
        return departmentMapper.toResponse(department);
    }

    /** Only empty departments can be deleted; otherwise employees would be left without one. */
    @Transactional
    public void delete(Long id) {
        Department department = findDepartment(id);
        long employees = employeeRepository.countByDepartment_IdAndDeletedFalse(id);
        if (employees > 0) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Department " + department.getName() + " still has " + employees + " employee(s). Move them first.");
        }
        departmentRepository.delete(department);
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }

    private void checkHeadEmployee(Long headEmployeeId) {
        if (headEmployeeId != null && employeeRepository.findByIdAndDeletedFalse(headEmployeeId).isEmpty()) {
            throw new BusinessRuleException("Head employee " + headEmployeeId + " does not exist");
        }
    }
}
