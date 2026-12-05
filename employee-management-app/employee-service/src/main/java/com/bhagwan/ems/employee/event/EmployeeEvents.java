package com.bhagwan.ems.employee.event;

import org.springframework.stereotype.Component;

import com.bhagwan.ems.employee.entity.Employee;
import com.bhagwan.ems.employee.entity.EmployeeStatus;

import lombok.extern.slf4j.Slf4j;

/**
 * The ONE place where "something happened to an employee" is announced.
 *
 * Today it only logs. When Kafka is added later, only the bodies of these
 * methods change (publish a message instead of logging); the services that
 * call them stay exactly the same.
 */
@Slf4j
@Component
public class EmployeeEvents {

    public void employeeCreated(Employee employee) {
        log.info("EVENT employee.created id={} code={} department={}",
                employee.getId(), employee.getEmployeeCode(), employee.getDepartment().getId());
    }

    public void employeeUpdated(Employee employee) {
        log.info("EVENT employee.updated id={} code={}", employee.getId(), employee.getEmployeeCode());
    }

    public void employeeStatusChanged(Employee employee, EmployeeStatus oldStatus, EmployeeStatus newStatus) {
        log.info("EVENT employee.status-changed id={} {} -> {}", employee.getId(), oldStatus, newStatus);
    }

    public void employeeDeleted(Employee employee) {
        log.info("EVENT employee.deleted id={} code={}", employee.getId(), employee.getEmployeeCode());
    }
}
