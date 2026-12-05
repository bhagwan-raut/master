package com.bhagwan.ems.employee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * employee-service: owns employees and departments (database: employee_db).
 * Swagger UI: http://localhost:8085/swagger-ui.html
 */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Employee Service API", version = "v1",
        description = "Employees and departments of the Employee Management System"))
public class EmployeeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
