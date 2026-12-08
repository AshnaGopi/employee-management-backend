package com.example.employeemanagement.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.example.employeemanagement.dto.CreateEmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.dto.PatchEmployeeRequest;
import com.example.employeemanagement.dto.UpdateEmployeeRequest;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.DuplicateResourceException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

        @Mock
        private EmployeeRepository employeeRepository;
        @InjectMocks
        private EmployeeService employeeService;

        @Test
        void createEmployee_shouldReturnEmployeeResponse_whenEmployeeIsValid() {

                CreateEmployeeRequest request = new CreateEmployeeRequest();
                request.setFirstName("John");
                request.setLastName("Doe");
                request.setEmail("john@example.com");
                request.setDepartment("Engineering");
                request.setSalary(75000.0);

                Employee savedEmployee = new Employee();
                savedEmployee.setId(1L);
                savedEmployee.setFirstName("John");
                savedEmployee.setLastName("Doe");
                savedEmployee.setEmail("john@example.com");
                savedEmployee.setDepartment("Engineering");
                savedEmployee.setSalary(75000.0);

                Mockito.when(employeeRepository.existsByEmail("john@example.com")).thenReturn(false);
                Mockito.when(employeeRepository.save(Mockito.any(Employee.class))).thenReturn(savedEmployee);

                EmployeeResponse response = employeeService.createEmployee(request);
                Assertions.assertNotNull(response);
                Assertions.assertEquals("John", response.getFirstName());
                Assertions.assertEquals("john@example.com", response.getEmail());
                Assertions.assertEquals(75000.0, response.getSalary());

        }

        @Test
        void createEmployee_shouldThrowException_whenEmailAlreadyExists() {
                CreateEmployeeRequest request = new CreateEmployeeRequest();
                request.setFirstName("John");
                request.setLastName("Doe");
                request.setEmail("john@example.com");
                request.setDepartment("Engineering");
                request.setSalary(75000.0);

                Mockito.when(employeeRepository.existsByEmail("john@example.com"))
                                .thenReturn(true);

                Assertions.assertThrows(DuplicateResourceException.class,
                                () -> employeeService.createEmployee(request));
                Mockito.verify(employeeRepository, Mockito.never()).save(Mockito.any(Employee.class));
        }

        @Test
        void getEmployeeById_shouldReturnEmployee_whenEmployeeExists() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setLastName("Doe");
                employee.setEmail("john@example.com");
                employee.setDepartment("Engineering");
                employee.setSalary(75000.0);

                Mockito.when(employeeRepository.findById(1L))
                                .thenReturn(Optional.of(employee));

                // Act
                EmployeeResponse response = employeeService.getEmployeeById(1L);

                // Assert
                Assertions.assertNotNull(response);
                Assertions.assertEquals(1L, response.getId());
                Assertions.assertEquals("John", response.getFirstName());
                Assertions.assertEquals("Doe", response.getLastName());

                Mockito.verify(employeeRepository).findById(1L);
        }

        @Test
        void getEmployeeById_shouldThrowException_whenEmployeeDoesNotExist() {

                // Arrange
                Mockito.when(employeeRepository.findById(99L))
                                .thenReturn(Optional.empty());

                // Act & Assert
                Assertions.assertThrows(
                                ResourceNotFoundException.class,
                                () -> employeeService.getEmployeeById(99L));

                Mockito.verify(employeeRepository).findById(99L);
        }

        @Test
        void updateEmployee_shouldReturnUpdatedEmployee_whenEmployeeExists() {

                // Arrange
                Employee existingEmployee = new Employee();
                existingEmployee.setId(1L);
                existingEmployee.setFirstName("John");
                existingEmployee.setLastName("Doe");
                existingEmployee.setEmail("john@example.com");
                existingEmployee.setDepartment("Engineering");
                existingEmployee.setSalary(75000.0);

                UpdateEmployeeRequest request = new UpdateEmployeeRequest();
                request.setFirstName("John");
                request.setLastName("Doe");
                request.setEmail("john@example.com");
                request.setDepartment("Engineering");
                request.setSalary(90000.0);

                Mockito.when(employeeRepository.findById(1L))
                                .thenReturn(Optional.of(existingEmployee));

                Mockito.when(employeeRepository.save(Mockito.any(Employee.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                // Act
                EmployeeResponse response = employeeService.updateEmployee(request, 1L);

                // Assert
                Assertions.assertNotNull(response);
                Assertions.assertEquals(1L, response.getId());
                Assertions.assertEquals(90000.0, response.getSalary());

                Mockito.verify(employeeRepository).findById(1L);
                Mockito.verify(employeeRepository).save(existingEmployee);
        }

        @Test
        void updateEmployee_shouldThrowException_whenEmployeeDoesNotExist() {

                // Arrange
                UpdateEmployeeRequest request = new UpdateEmployeeRequest();
                request.setFirstName("John");
                request.setLastName("Doe");
                request.setEmail("john@example.com");
                request.setDepartment("Engineering");
                request.setSalary(90000.0);

                Mockito.when(employeeRepository.findById(99L))
                                .thenReturn(Optional.empty());

                // Act & Assert
                Assertions.assertThrows(
                                ResourceNotFoundException.class,
                                () -> employeeService.updateEmployee(request, 99L));

                Mockito.verify(employeeRepository, Mockito.never())
                                .save(Mockito.any(Employee.class));
        }

        @Test
        void deleteEmployee_shouldDeleteByEmployeeId_whenEmployeeExists() {

                // Arrange
                Mockito.when(employeeRepository.existsById(1L))
                                .thenReturn(true);

                // Act
                employeeService.deleteByEmployeeId(1L);

                // Assert
                Mockito.verify(employeeRepository).existsById(1L);
                Mockito.verify(employeeRepository).deleteById(1L);
        }

        @Test
        void deleteEmployee_shouldThrowException_whenEmployeeDoesNotExist() {

                // Arrange
                Mockito.when(employeeRepository.existsById(99L))
                                .thenReturn(false);

                // Act & Assert
                Assertions.assertThrows(
                                ResourceNotFoundException.class,
                                () -> employeeService.deleteByEmployeeId(99L));

                Mockito.verify(employeeRepository).existsById(99L);

                Mockito.verify(employeeRepository, Mockito.never())
                                .deleteById(99L);
        }

        @Test
        void patchEmployee_shouldUpdateOnlyProvidedFields() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setLastName("Doe");
                employee.setEmail("john@example.com");
                employee.setDepartment("Engineering");
                employee.setSalary(75000.0);

                PatchEmployeeRequest request = new PatchEmployeeRequest();
                request.setDepartment("Finance");

                Mockito.when(employeeRepository.findById(1L))
                                .thenReturn(Optional.of(employee));

                Mockito.when(employeeRepository.save(Mockito.any(Employee.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                // Act
                EmployeeResponse response = employeeService.patchEmployee(1L, request);

                // Assert
                Assertions.assertEquals("Finance", response.getDepartment());
                Assertions.assertEquals("John", response.getFirstName());
                Assertions.assertEquals("john@example.com", response.getEmail());
                Assertions.assertEquals(75000.0, response.getSalary());

                Mockito.verify(employeeRepository).save(employee);
        }

        @Test
        void patchEmployee_shouldThrowException_whenEmployeeDoesNotExist() {

                // Arrange
                PatchEmployeeRequest request = new PatchEmployeeRequest();
                request.setDepartment("Finance");

                Mockito.when(employeeRepository.findById(99L))
                                .thenReturn(Optional.empty());

                // Act & Assert
                Assertions.assertThrows(
                                ResourceNotFoundException.class,
                                () -> employeeService.patchEmployee(99L, request));

                Mockito.verify(employeeRepository).findById(99L);

                Mockito.verify(employeeRepository, Mockito.never())
                                .save(Mockito.any(Employee.class));
        }

        @Test
        void patchEmployee_shouldThrowException_whenEmailAlreadyExists() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setEmail("john@example.com");

                PatchEmployeeRequest request = new PatchEmployeeRequest();
                request.setEmail("jane@example.com");

                Mockito.when(employeeRepository.findById(1L))
                                .thenReturn(Optional.of(employee));

                Mockito.when(employeeRepository.existsByEmail("jane@example.com"))
                                .thenReturn(true);

                // Act & Assert
                Assertions.assertThrows(
                                DuplicateResourceException.class,
                                () -> employeeService.patchEmployee(1L, request));

                Mockito.verify(employeeRepository, Mockito.never())
                                .save(Mockito.any(Employee.class));
        }

        @Test
        void getAllEmployees_shouldReturnAllEmployees() {

                // Arrange
                Employee employee1 = new Employee();
                employee1.setId(1L);
                employee1.setFirstName("John");
                employee1.setEmail("john@example.com");

                Employee employee2 = new Employee();
                employee2.setId(2L);
                employee2.setFirstName("Jane");
                employee2.setEmail("jane@example.com");

                Mockito.when(employeeRepository.findAll())
                                .thenReturn(List.of(employee1, employee2));

                // Act
                List<EmployeeResponse> response = employeeService.getAllEmployees();

                // Assert
                Assertions.assertEquals(2, response.size());
                Assertions.assertEquals("John", response.get(0).getFirstName());
                Assertions.assertEquals("Jane", response.get(1).getFirstName());

                Mockito.verify(employeeRepository).findAll();
        }

        @Test
        void getEmployeesWithPagination_shouldReturnPagedEmployees() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setEmail("john@example.com");

                Page<Employee> employeePage = new PageImpl<>(
                                List.of(employee),
                                PageRequest.of(0, 5),
                                1);

                Mockito.when(employeeRepository.findAll(Mockito.any(Pageable.class)))
                                .thenReturn(employeePage);

                // Act
                Page<EmployeeResponse> response = employeeService.getEmployeesWithPagination(
                                0, 5, "salary", "asc");

                // Assert
                Assertions.assertEquals(1, response.getTotalElements());
                Assertions.assertEquals(5, response.getSize());
                Assertions.assertEquals("John",
                                response.getContent().get(0).getFirstName());

                Mockito.verify(employeeRepository)
                                .findAll(Mockito.any(Pageable.class));
        }

        @Test
        void getEmployeesWithPagination_shouldThrowException_whenPageIsNegative() {

                Assertions.assertThrows(
                                IllegalArgumentException.class,
                                () -> employeeService.getEmployeesWithPagination(
                                                -1, 5, "salary", "asc"));

                Mockito.verify(employeeRepository, Mockito.never())
                                .findAll(Mockito.any(Pageable.class));
        }

        @Test
        void getEmployeesWithPagination_shouldThrowException_whenPageSizeIsZero() {

                Assertions.assertThrows(
                                IllegalArgumentException.class,
                                () -> employeeService.getEmployeesWithPagination(
                                                0, 0, "salary", "asc"));

                Mockito.verify(employeeRepository, Mockito.never())
                                .findAll(Mockito.any(Pageable.class));
        }

        @Test
        void getEmployeesWithPagination_shouldThrowException_whenSortFieldIsInvalid() {

                Assertions.assertThrows(
                                IllegalArgumentException.class,
                                () -> employeeService.getEmployeesWithPagination(
                                                0, 5, "password", "asc"));

                Mockito.verify(employeeRepository, Mockito.never())
                                .findAll(Mockito.any(Pageable.class));
        }

        @Test
        void getEmployeesWithPagination_shouldThrowException_whenSortDirectionIsInvalid() {

                Assertions.assertThrows(
                                IllegalArgumentException.class,
                                () -> employeeService.getEmployeesWithPagination(
                                                0, 5, "salary", "random"));

                Mockito.verify(employeeRepository, Mockito.never())
                                .findAll(Mockito.any(Pageable.class));
        }

        @Test
        void searchEmployees_shouldReturnEmployeesByDepartment() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setDepartment("Engineering");

                Page<Employee> employeePage = new PageImpl<>(
                                List.of(employee),
                                PageRequest.of(0, 10),
                                1);

                Mockito.when(employeeRepository.findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class))).thenReturn(employeePage);

                // Act
                Page<EmployeeResponse> response = employeeService.searchEmployees(
                                null, null, null, "Engineering",
                                null, null, 0, 10);

                // Assert
                Assertions.assertEquals(1, response.getTotalElements());
                Assertions.assertEquals(
                                "Engineering",
                                response.getContent().get(0).getDepartment());

                Mockito.verify(employeeRepository).findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class));
        }

        @Test
        void searchEmployees_shouldReturnEmployeesByFirstName() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setDepartment("Engineering");

                Page<Employee> employeePage = new PageImpl<>(
                                List.of(employee),
                                PageRequest.of(0, 10),
                                1);

                Mockito.when(employeeRepository.findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class))).thenReturn(employeePage);

                // Act
                Page<EmployeeResponse> response = employeeService.searchEmployees(
                                "John", null, null, null,
                                null, null, 0, 10);

                // Assert
                Assertions.assertEquals(1, response.getTotalElements());
                Assertions.assertEquals(
                                "John",
                                response.getContent().get(0).getFirstName());

                Mockito.verify(employeeRepository).findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class));
        }

        @Test
        void searchEmployees_shouldReturnEmployeesWithinSalaryRange() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setSalary(75000.0);

                Page<Employee> employeePage = new PageImpl<>(
                                List.of(employee),
                                PageRequest.of(0, 10),
                                1);

                Mockito.when(employeeRepository.findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class))).thenReturn(employeePage);

                // Act
                Page<EmployeeResponse> response = employeeService.searchEmployees(
                                null, null, null, null,
                                100000.0, 50000.0, 0, 10);

                // Assert
                Assertions.assertEquals(1, response.getTotalElements());
                Assertions.assertEquals(
                                75000.0,
                                response.getContent().get(0).getSalary());

                Mockito.verify(employeeRepository).findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class));
        }

        @Test
        void searchEmployees_shouldThrowException_whenMinSalaryExceedsMaxSalary() {

                Assertions.assertThrows(
                                IllegalArgumentException.class,
                                () -> employeeService.searchEmployees(
                                                null, null, null, null,
                                                50000.0, 100000.0, 0, 10));

                Mockito.verify(employeeRepository, Mockito.never()).findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class));
        }

        @Test
        void getEmployeesByDepartment_shouldReturnPagedEmployees() {

                // Arrange
                Employee employee = new Employee();
                employee.setId(1L);
                employee.setFirstName("John");
                employee.setDepartment("Engineering");

                Page<Employee> employeePage = new PageImpl<>(
                                List.of(employee),
                                PageRequest.of(0, 5),
                                1);

                Mockito.when(employeeRepository.findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class))).thenReturn(employeePage);

                // Act
                Page<EmployeeResponse> response = employeeService.getEmployeesByDepartment("Engineering", 0, 5);

                // Assert
                Assertions.assertEquals(1, response.getTotalElements());
                Assertions.assertEquals(5, response.getSize());
                Assertions.assertEquals(
                                "Engineering",
                                response.getContent().get(0).getDepartment());

                Mockito.verify(employeeRepository).findAll(
                                Mockito.any(Specification.class),
                                Mockito.any(Pageable.class));
        }

}
