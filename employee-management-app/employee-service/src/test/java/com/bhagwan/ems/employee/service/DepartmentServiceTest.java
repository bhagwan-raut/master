package com.bhagwan.ems.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.bhagwan.ems.employee.dto.DepartmentRequest;
import com.bhagwan.ems.employee.entity.Department;
import com.bhagwan.ems.employee.exception.BusinessRuleException;
import com.bhagwan.ems.employee.exception.DuplicateResourceException;
import com.bhagwan.ems.employee.mapper.DepartmentMapper;
import com.bhagwan.ems.employee.repository.DepartmentRepository;
import com.bhagwan.ems.employee.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Spy
    private DepartmentMapper departmentMapper = new DepartmentMapper();

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void create_rejectsDuplicateName() {
        when(departmentRepository.existsByNameIgnoreCase("IT")).thenReturn(true);

        assertThatThrownBy(() -> departmentService.create(new DepartmentRequest("IT", null, null, null)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(departmentRepository, never()).save(any());
    }

    @Test
    void create_rejectsUnknownHeadEmployee() {
        when(departmentRepository.existsByNameIgnoreCase("Sales")).thenReturn(false);
        when(employeeRepository.findByIdAndDeletedFalse(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.create(new DepartmentRequest("Sales", null, null, 42L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Head employee 42");
    }

    @Test
    void delete_isBlocked_whenDepartmentHasEmployees() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department(1L, "IT")));
        when(employeeRepository.countByDepartment_IdAndDeletedFalse(1L)).thenReturn(6L);

        assertThatThrownBy(() -> departmentService.delete(1L))
                .isInstanceOf(BusinessRuleException.class)
                .satisfies(ex -> assertThat(((BusinessRuleException) ex).getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(departmentRepository, never()).delete(any());
    }

    @Test
    void delete_removesEmptyDepartment() {
        Department empty = department(4L, "Sales");
        when(departmentRepository.findById(4L)).thenReturn(Optional.of(empty));
        when(employeeRepository.countByDepartment_IdAndDeletedFalse(4L)).thenReturn(0L);

        departmentService.delete(4L);

        verify(departmentRepository).delete(empty);
    }

    private Department department(Long id, String name) {
        Department d = new Department();
        d.setId(id);
        d.setName(name);
        return d;
    }
}
