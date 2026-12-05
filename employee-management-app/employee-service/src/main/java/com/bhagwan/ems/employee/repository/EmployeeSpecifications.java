package com.bhagwan.ems.employee.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.bhagwan.ems.employee.dto.EmployeeFilter;
import com.bhagwan.ems.employee.entity.Employee;

import jakarta.persistence.criteria.Predicate;

/**
 * Builds the WHERE clause for employee search from the optional filters.
 * Only filters that were actually sent are added, so one method handles
 * every combination (instead of dozens of findByXAndY methods).
 */
public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> matching(EmployeeFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Soft-deleted employees are never returned.
            predicates.add(cb.isFalse(root.<Boolean>get("deleted")));

            if (hasText(filter.name())) {
                String pattern = "%" + filter.name().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("firstName")), pattern),
                        cb.like(cb.lower(root.<String>get("lastName")), pattern),
                        cb.like(cb.lower(cb.concat(cb.concat(root.<String>get("firstName"), " "), root.<String>get("lastName"))), pattern)));
            }
            if (filter.departmentId() != null) {
                predicates.add(cb.equal(root.get("department").get("id"), filter.departmentId()));
            }
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (hasText(filter.designation())) {
                predicates.add(cb.like(cb.lower(root.<String>get("designation")),
                        "%" + filter.designation().trim().toLowerCase() + "%"));
            }
            if (filter.joinedFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("dateOfJoining"), filter.joinedFrom()));
            }
            if (filter.joinedTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<LocalDate>get("dateOfJoining"), filter.joinedTo()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
