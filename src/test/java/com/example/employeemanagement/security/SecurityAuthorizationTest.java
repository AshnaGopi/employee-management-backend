package com.example.employeemanagement.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.employeemanagement.dto.CreateEmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.service.EmployeeService;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAuthorizationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JwtService jwtService;

        @MockitoBean
        private EmployeeService employeeService;

        @Test
        void getEmployees_withoutToken_shouldReturn401() throws Exception {
                mockMvc.perform(get("/api/employees"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void getEmployees_withEmployeeToken_shouldReturn200() throws Exception {

                String token = jwtService.generateToken(
                                "employee@test.com",
                                "EMPLOYEE");

                when(employeeService.getAllEmployees()).thenReturn(List.of());

                mockMvc.perform(get("/api/employees")
                                .header("Authorization", "Bearer " + token))
                                .andExpect(status().isOk());
        }

        @Test
        void createEmployee_withEmployeeToken_shouldReturn403() throws Exception {

                String token = jwtService.generateToken(
                                "employee@test.com",
                                "EMPLOYEE");

                mockMvc.perform(post("/api/employees")
                                .header("Authorization", "Bearer " + token)
                                .contentType("application/json")
                                .content("""
                                                {
                                                    "firstName": "Test",
                                                    "lastName": "User",
                                                    "email": "test.user@example.com",
                                                    "department": "Engineering",
                                                    "salary": 50000
                                                }
                                                """))
                                .andExpect(status().isForbidden());
        }

        @Test
        void createEmployee_withAdminToken_shouldReturn201() throws Exception {

                String token = jwtService.generateToken(
                                "admin@example.com",
                                "ADMIN");

                EmployeeResponse response = new EmployeeResponse();
                response.setId(1L);
                response.setFirstName("Test");
                response.setLastName("Admin");
                response.setEmail("test.admin@example.com");
                response.setDepartment("Engineering");
                response.setSalary(50000.0);

                when(employeeService.createEmployee(any(CreateEmployeeRequest.class)))
                                .thenReturn(response);

                mockMvc.perform(post("/api/employees")
                                .header("Authorization", "Bearer " + token)
                                .contentType("application/json")
                                .content("""
                                                {
                                                    "firstName": "Test",
                                                    "lastName": "Admin",
                                                    "email": "test.admin@example.com",
                                                    "department": "Engineering",
                                                    "salary": 50000
                                                }
                                                """))
                                .andExpect(status().isCreated());
        }

        @Test
        void deleteEmployee_withAdminToken_shouldReturn204() throws Exception {

                String token = jwtService.generateToken(
                                "admin@example.com",
                                "ADMIN");

                mockMvc.perform(delete("/api/employees/1")
                                .header("Authorization", "Bearer " + token))
                                .andExpect(status().isNoContent());

                verify(employeeService).deleteByEmployeeId(1L);
        }

        @Test
        void getEmployees_withInvalidToken_shouldReturn401() throws Exception {

                mockMvc.perform(get("/api/employees")
                                .header("Authorization", "Bearer invalid-token"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void corsPreflightRequest_shouldAllowReactFrontend() throws Exception {
                mockMvc.perform(options("/api/employees")
                                .header("Origin", "http://localhost:5173")
                                .header("Access-Control-Request-Method", "GET")
                                .header("Access-Control-Request-Headers", "authorization,content-type"))
                                .andExpect(status().isOk())
                                .andExpect(header().string(
                                                "Access-Control-Allow-Origin",
                                                "http://localhost:5173"))
                                .andExpect(header().exists("Access-Control-Allow-Methods"));
        }

}