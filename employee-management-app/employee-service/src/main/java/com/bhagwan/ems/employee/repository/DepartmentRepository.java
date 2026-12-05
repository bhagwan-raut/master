package com.bhagwan.ems.employee.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bhagwan.ems.employee.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
