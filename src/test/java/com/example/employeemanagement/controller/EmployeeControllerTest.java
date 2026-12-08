package com.example.employeemanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.time.LocalDateTime;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.employeemanagement.dto.CreateEmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.dto.PatchEmployeeRequest;
import com.example.employeemanagement.dto.UpdateEmployeeRequest;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.service.EmployeeService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.util.List;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void createEmployee_shouldReturnCreatedEmployee_whenRequestIsValid() throws Exception {

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john@example.com");
        response.setDepartment("Engineering");
        response.setSalary(75000.0);
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());

        when(employeeService.createEmployee(any(CreateEmployeeRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "John",
                            "lastName": "Doe",
                            "email": "john@example.com",
                            "department": "Engineering",
                            "salary": 75000
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.department").value("Engineering"))
                .andExpect(jsonPath("$.salary").value(75000.0));
    }

    @Test
    void createEmployee_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "",
                            "lastName": "",
                            "email": "invalid-email",
                            "department": "",
                            "salary": -100
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any(CreateEmployeeRequest.class));
    }

    @Test
    void getEmployees_shouldReturnAllEmployees() throws Exception {

        EmployeeResponse employee1 = new EmployeeResponse();
        employee1.setId(1L);
        employee1.setFirstName("John");
        employee1.setLastName("Doe");
        employee1.setEmail("john@example.com");
        employee1.setDepartment("Engineering");
        employee1.setSalary(75000.0);

        EmployeeResponse employee2 = new EmployeeResponse();
        employee2.setId(2L);
        employee2.setFirstName("Jane");
        employee2.setLastName("Smith");
        employee2.setEmail("jane@example.com");
        employee2.setDepartment("HR");
        employee2.setSalary(65000.0);

        when(employeeService.getAllEmployees())
                .thenReturn(List.of(employee1, employee2));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[1].firstName").value("Jane"))
                .andExpect(jsonPath("$[1].department").value("HR"));
    }

    @Test
    void getEmployeeById_shouldReturnEmployee_whenEmployeeExists() throws Exception {

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john@example.com");
        response.setDepartment("Engineering");
        response.setSalary(75000.0);

        when(employeeService.getEmployeeById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void getEmployeeById_shouldReturnNotFound_whenEmployeeDoesNotExist() throws Exception {

        when(employeeService.getEmployeeById(999L))
                .thenThrow(new ResourceNotFoundException("Employee not found with ID : 999"));

        mockMvc.perform(get("/api/employees/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployee_shouldReturnNoContent_whenEmployeeExists() throws Exception {

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .delete("/api/employees/1"))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteByEmployeeId(1L);
    }

    @Test
    void updateEmployee_shouldReturnUpdatedEmployee() throws Exception {

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john@example.com");
        response.setDepartment("Engineering");
        response.setSalary(90000.0);

        when(employeeService.updateEmployee(
                any(UpdateEmployeeRequest.class), org.mockito.ArgumentMatchers.eq(1L)))
                .thenReturn(response);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "firstName": "John",
                            "lastName": "Doe",
                            "email": "john@example.com",
                            "department": "Engineering",
                            "salary": 90000
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.salary").value(90000.0))
                .andExpect(jsonPath("$.department").value("Engineering"));
    }

    @Test
    void patchEmployee_shouldReturnUpdatedEmployee() throws Exception {

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john@example.com");
        response.setDepartment("Engineering");
        response.setSalary(85000.0);

        when(employeeService.patchEmployee(
                org.mockito.ArgumentMatchers.eq(1L),
                any(PatchEmployeeRequest.class)))
                .thenReturn(response);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .patch("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "salary": 85000
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.salary").value(85000.0))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getEmployeesWithPagination_shouldReturnPagedEmployees() throws Exception {

        EmployeeResponse employee = new EmployeeResponse();
        employee.setId(1L);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment("Engineering");
        employee.setSalary(75000.0);

        Page<EmployeeResponse> employeePage = new PageImpl<>(
                List.of(employee),
                PageRequest.of(0, 5, Sort.by("salary").ascending()),
                1);

        when(employeeService.getEmployeesWithPagination(0, 5, "salary", "asc"))
                .thenReturn(employeePage);

        mockMvc.perform(get("/api/employees/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "salary")
                .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("John"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));

        verify(employeeService, times(1))
                .getEmployeesWithPagination(0, 5, "salary", "asc");
    }

    @Test
    void getEmployeesByDepartment_shouldReturnMatchingEmployees() throws Exception {

        EmployeeResponse employee = new EmployeeResponse();
        employee.setId(1L);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment("Engineering");
        employee.setSalary(75000.0);

        Page<EmployeeResponse> employeePage = new PageImpl<>(
                List.of(employee),
                PageRequest.of(0, 5),
                1);

        when(employeeService.getEmployeesByDepartment("Engineering", 0, 5))
                .thenReturn(employeePage);

        mockMvc.perform(get("/api/employees/search/department")
                .param("department", "Engineering")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].department").value("Engineering"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(employeeService)
                .getEmployeesByDepartment("Engineering", 0, 5);
    }

    @Test
    void searchEmployees_shouldReturnFilteredEmployees() throws Exception {

        EmployeeResponse employee = new EmployeeResponse();
        employee.setId(1L);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment("Engineering");
        employee.setSalary(75000.0);

        Page<EmployeeResponse> employeePage = new PageImpl<>(
                List.of(employee),
                PageRequest.of(0, 5),
                1);

        when(employeeService.searchEmployees(
                "John", null, null, "Engineering",
                100000.0, 50000.0, 0, 5))
                .thenReturn(employeePage);

        mockMvc.perform(get("/api/employees/search")
                .param("firstName", "John")
                .param("department", "Engineering")
                .param("minSalary", "50000")
                .param("maxSalary", "100000")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("John"))
                .andExpect(jsonPath("$.content[0].department").value("Engineering"))
                .andExpect(jsonPath("$.content[0].salary").value(75000.0))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(employeeService).searchEmployees(
                "John", null, null, "Engineering",
                100000.0, 50000.0, 0, 5);
    }

}
