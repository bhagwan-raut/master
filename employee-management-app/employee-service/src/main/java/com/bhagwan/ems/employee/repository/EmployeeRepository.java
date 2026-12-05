package com.bhagwan.ems.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.bhagwan.ems.employee.entity.Employee;

/**
 * Spring Data writes the SQL from the method names, e.g.
 * findByIdAndDeletedFalse -> WHERE id = ? AND deleted = false
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    Optional<Employee> findByIdAndDeletedFalse(Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @EntityGraph(attributePaths = {"department", "manager"})
    List<Employee> findByManager_IdAndDeletedFalseOrderById(Long managerId);

    long countByDepartment_IdAndDeletedFalse(Long departmentId);

    /**
     * Search with filters + paging. The EntityGraph loads department and manager
     * in the same query, avoiding one extra query per row (the "N+1 problem").
     */
    @Override
    @EntityGraph(attributePaths = {"department", "manager"})
    Page<Employee> findAll(Specification<Employee> spec, Pageable pageable);
}
