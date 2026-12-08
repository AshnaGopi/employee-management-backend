package com.example.employeemanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class PatchEmployeeRequest {
    @Pattern(regexp = ".*\\S.*", message = "First name cannot be blank")
    private String firstName;

    @Pattern(regexp = ".*\\S.*", message = "Last name cannot be blank")
    private String lastName;

    @Email(message = "Email should be valid")
    @Pattern(regexp = ".*\\S.*", message = "Email cannot be blank")
    private String email;

    @Pattern(regexp = ".*\\S.*", message = "Department cannot be blank")
    private String department;

    @Positive(message = "Salary must be greater than zero")
    private Double salary;

    public PatchEmployeeRequest() {

    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

}
