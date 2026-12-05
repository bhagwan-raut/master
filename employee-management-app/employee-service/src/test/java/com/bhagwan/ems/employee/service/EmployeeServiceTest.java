package com.bhagwan.ems.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import com.bhagwan.ems.employee.dto.EmployeeFilter;
import com.bhagwan.ems.employee.dto.EmployeeRequest;
import com.bhagwan.ems.employee.dto.EmployeeResponse;
import com.bhagwan.ems.employee.entity.Department;
import com.bhagwan.ems.employee.entity.Employee;
import com.bhagwan.ems.employee.entity.EmployeeStatus;
import com.bhagwan.ems.employee.entity.Gender;
import com.bhagwan.ems.employee.event.EmployeeEvents;
import com.bhagwan.ems.employee.exception.BusinessRuleException;
import com.bhagwan.ems.employee.exception.DuplicateResourceException;
import com.bhagwan.ems.employee.exception.ResourceNotFoundException;
import com.bhagwan.ems.employee.mapper.EmployeeMapper;
import com.bhagwan.ems.employee.repository.DepartmentRepository;
import com.bhagwan.ems.employee.repository.EmployeeRepository;

/**
 * Unit tests: only EmployeeService is real. Repositories and events are
 * Mockito mocks, so no database or Spring context is needed and tests run fast.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeEvents employeeEvents;
    @Spy
    private EmployeeMapper employeeMapper = new EmployeeMapper();

    @InjectMocks
    private EmployeeService employeeService;

    private Department it;

    @BeforeEach
    void setUp() {
        it = new Department();
        it.setId(1L);
        it.setName("IT");
    }

    @Test
    void create_savesEmployee_generatesCode_andPublishesEvent() {
        EmployeeRequest request = request("new.person@ems.local", null);
        when(employeeRepository.existsByEmailIgnoreCase("new.person@ems.local")).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(it));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(11L); // what the database would do
            return e;
        });

        EmployeeResponse response = employeeService.create(request);

        assertThat(response.id()).isEqualTo(11L);
        assertThat(response.employeeCode()).isEqualTo("EMP0011");
        assertThat(response.status()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(response.departmentName()).isEqualTo("IT");
        verify(employeeEvents).employeeCreated(any(Employee.class));
    }

    @Test
    void create_rejectsDuplicateEmail() {
        when(employeeRepository.existsByEmailIgnoreCase("taken@ems.local")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(request("taken@ems.local", null)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("taken@ems.local");
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void create_rejectsUnknownDepartment() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(request("a@ems.local", null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Department 1 does not exist");
    }

    @Test
    void update_rejectsEmployeeAsOwnManager() {
        when(employeeRepository.findByIdAndDeletedFalse(5L)).thenReturn(Optional.of(employee(5L, null)));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(it));

        assertThatThrownBy(() -> employeeService.update(5L, request("a@ems.local", 5L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("own manager");
    }

    @Test
    void update_rejectsCircularReporting() {
        // 1 manages 4. Making 4 the manager of 1 would create a loop.
        Employee one = employee(1L, null);
        Employee four = employee(4L, one);
        when(employeeRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(one));
        when(employeeRepository.findByIdAndDeletedFalse(4L)).thenReturn(Optional.of(four));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(it));

        assertThatThrownBy(() -> employeeService.update(1L, request("a@ems.local", 4L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("circular");
    }

    @Test
    void update_publishesStatusChangedEvent_whenStatusChanges() {
        Employee existing = employee(5L, null);
        when(employeeRepository.findByIdAndDeletedFalse(5L)).thenReturn(Optional.of(existing));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(it));
        EmployeeRequest onLeave = new EmployeeRequest("Sneha", "Kulkarni", "a@ems.local", null, null, Gender.FEMALE,
                LocalDate.of(2022, 7, 18), new BigDecimal("80000"), "Engineer", EmployeeStatus.ON_LEAVE, null, 1L, null);

        employeeService.update(5L, onLeave);

        verify(employeeEvents).employeeStatusChanged(existing, EmployeeStatus.ACTIVE, EmployeeStatus.ON_LEAVE);
    }

    @Test
    void delete_isSoft_marksTerminated_andPublishesEvent() {
        Employee existing = employee(5L, null);
        when(employeeRepository.findByIdAndDeletedFalse(5L)).thenReturn(Optional.of(existing));

        employeeService.delete(5L);

        assertThat(existing.isDeleted()).isTrue();
        assertThat(existing.getStatus()).isEqualTo(EmployeeStatus.TERMINATED);
        verify(employeeRepository, never()).delete(any(Employee.class));
        verify(employeeEvents).employeeDeleted(existing);
        verify(employeeEvents).employeeStatusChanged(eq(existing), eq(EmployeeStatus.ACTIVE), eq(EmployeeStatus.TERMINATED));
    }

    @Test
    void getById_throwsNotFound_forMissingOrDeletedEmployee() {
        when(employeeRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with id 99");
    }

    @Test
    void search_rejectsInvalidDateRange() {
        EmployeeFilter filter = new EmployeeFilter(null, null, null, null,
                LocalDate.of(2024, 1, 1), LocalDate.of(2023, 1, 1));

        assertThatThrownBy(() -> employeeService.search(filter, Pageable.unpaged()))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void employeeCode_isPaddedToFourDigits() {
        assertThat(EmployeeService.formatEmployeeCode(7L)).isEqualTo("EMP0007");
        assertThat(EmployeeService.formatEmployeeCode(12345L)).isEqualTo("EMP12345");
    }

    // ---------------------------------------------------------------- helpers

    private EmployeeRequest request(String email, Long managerId) {
        return new EmployeeRequest("New", "Person", email, "9800000099", LocalDate.of(1995, 1, 1), Gender.MALE,
                LocalDate.of(2024, 1, 1), new BigDecimal("50000"), "Engineer", null, "Pune", 1L, managerId);
    }

    private Employee employee(Long id, Employee manager) {
        Employee e = new Employee();
        e.setId(id);
        e.setEmployeeCode(EmployeeService.formatEmployeeCode(id));
        e.setFirstName("First" + id);
        e.setLastName("Last" + id);
        e.setEmail("e" + id + "@ems.local");
        e.setGender(Gender.MALE);
        e.setDateOfJoining(LocalDate.of(2020, 1, 1));
        e.setSalary(new BigDecimal("50000"));
        e.setDesignation("Engineer");
        e.setStatus(EmployeeStatus.ACTIVE);
        e.setDepartment(it);
        e.setManager(manager);
        return e;
    }
}
