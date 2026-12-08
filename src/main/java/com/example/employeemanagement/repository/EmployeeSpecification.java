package com.example.employeemanagement.repository;

import org.springframework.data.jpa.domain.Specification;

import com.example.employeemanagement.entity.Employee;

public class EmployeeSpecification {
    public static Specification<Employee> hasDepartment(String department) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(criteriaBuilder.lower(root.get("department")),
                "%" + department.trim().toLowerCase() + "%");
    }

    public static Specification<Employee> hasFirstName(String firstName) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")),
                "%" + firstName.trim().toLowerCase() + "%");
    }

    public static Specification<Employee> hasLastName(String lastName) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")),
                "%" + lastName.trim().toLowerCase() + "%");

    }

    public static Specification<Employee> hasEmail(String email) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(criteriaBuilder.lower(root.get("email")),
                "%" + email.trim().toLowerCase() + "%");

    }

    public static Specification<Employee> salaryGreaterThanOrEqualTo(Double minSalary) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(root.get("salary"),
                minSalary);

    }

    public static Specification<Employee> salaryLessThanOrEqualTo(Double maxSalary) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(root.get("salary"),
                maxSalary);

    }

    public static Specification<Employee> filterEmployees(String firstName, String lastName, String email,
            String department, Double minSalary, Double maxSalary) {
        Specification<Employee> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        if (firstName != null && !firstName.isBlank()) {
            specification = specification.and(hasFirstName(firstName));
        }
        if (lastName != null && !lastName.isBlank()) {
            specification = specification.and(hasLastName(lastName));
        }
        if (email != null && !email.isBlank()) {
            specification = specification.and(hasEmail(email));
        }
        if (department != null && !department.isBlank()) {
            specification = specification.and(hasDepartment(department));
        }
        if (maxSalary != null) {
            specification = specification.and(salaryLessThanOrEqualTo(maxSalary));
        }
        if (minSalary != null) {
            specification = specification.and(salaryGreaterThanOrEqualTo(minSalary));
        }
        return specification;
    }

}
