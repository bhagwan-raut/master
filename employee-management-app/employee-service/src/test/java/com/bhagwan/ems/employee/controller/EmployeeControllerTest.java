package com.bhagwan.ems.employee.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bhagwan.ems.employee.dto.EmployeeRequest;
import com.bhagwan.ems.employee.dto.EmployeeResponse;
import com.bhagwan.ems.employee.entity.EmployeeStatus;
import com.bhagwan.ems.employee.entity.Gender;
import com.bhagwan.ems.employee.exception.ResourceNotFoundException;
import com.bhagwan.ems.employee.service.EmployeeService;

/**
 * Web-layer test: starts only the MVC part of Spring (controller, validation,
 * exception handler, JSON), with the service mocked. Checks the HTTP contract:
 * status codes, error JSON shape, Location header.
 */
@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void create_returns400WithFieldErrors_whenBodyIsInvalid() throws Exception {
        String invalid = """
                { "firstName": "", "lastName": "Doe", "email": "not-an-email",
                  "gender": "MALE", "dateOfJoining": "2024-01-01", "salary": -5,
                  "designation": "Engineer", "departmentId": 1 }
                """;

        mockMvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/employees"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("firstName")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("email")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("salary")));

        verifyNoInteractions(employeeService);
    }

    @Test
    void create_returns201WithLocationHeader() throws Exception {
        when(employeeService.create(any(EmployeeRequest.class))).thenReturn(response(11L, "EMP0011"));
        String valid = """
                { "firstName": "John", "lastName": "Doe", "email": "john.doe@ems.local",
                  "gender": "MALE", "dateOfJoining": "2024-01-01", "salary": 70000,
                  "designation": "Engineer", "departmentId": 1 }
                """;

        mockMvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/employees/11"))
                .andExpect(jsonPath("$.employeeCode").value("EMP0011"));
    }

    @Test
    void getById_returns404InStandardErrorFormat() throws Exception {
        when(employeeService.getById(99L)).thenThrow(new ResourceNotFoundException("Employee", 99L));

        mockMvc.perform(get("/api/v1/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee not found with id 99"))
                .andExpect(jsonPath("$.fieldErrors").isEmpty());
    }

    @Test
    void getById_returns400_forNonNumericId() throws Exception {
        mockMvc.perform(get("/api/v1/employees/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for parameter 'id'"));
    }

    @Test
    void search_returns400_forUnknownStatusFilter() throws Exception {
        mockMvc.perform(get("/api/v1/employees").param("status", "SLEEPING"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("status"));
    }

    private EmployeeResponse response(Long id, String code) {
        return new EmployeeResponse(id, code, "John", "Doe", "john.doe@ems.local", null, null, Gender.MALE,
                LocalDate.of(2024, 1, 1), new BigDecimal("70000"), "Engineer", EmployeeStatus.ACTIVE, null,
                1L, "IT", null, null, null, null);
    }
}
