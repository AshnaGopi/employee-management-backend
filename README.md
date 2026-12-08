# Employee Management System – Backend

A RESTful Employee Management System built using Java, Spring Boot, Spring Security, JWT authentication, and MySQL.

## Tech Stack

- Java
- Spring Boot
- Spring Data JPA / Hibernate
- Spring Security
- JWT Authentication
- MySQL
- Flyway Database Migration
- Maven
- JUnit 5 and Mockito
- Swagger / OpenAPI

## Features

- Employee CRUD operations
- Employee search and filtering
- Pagination and sorting
- Input validation and global exception handling
- JWT-based authentication
- Role-based authorization (ADMIN and EMPLOYEE)
- Password encryption
- Database schema versioning with Flyway
- Swagger API documentation
- Unit and integration tests

## Prerequisites

- Java 21 or later
- MySQL 8+
- Git

## Environment Variables

Configure the following environment variables before running the application:

| Variable       | Description                       |
| -------------- | --------------------------------- |
| DB_URL         | MySQL database connection URL     |
| DB_USERNAME    | Database username                 |
| DB_PASSWORD    | Database password                 |
| JWT_SECRET     | Base64-encoded JWT signing secret |
| ADMIN_EMAIL    | Initial administrator email       |
| ADMIN_PASSWORD | Initial administrator password    |
| FRONTEND_URL   | Allowed frontend origin           |

Never commit actual credentials or secrets.

## Run Locally

1. Clone the repository:

   ```bash
   git clone https://github.com/AshnaGopi/employee-management-backend.git
   ```

2. Navigate to the project:

   ```bash
   cd employee-management-backend
   ```

3. Configure the required environment variables.

4. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows PowerShell:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

The backend runs on:

`http://localhost:8080`

## API Documentation

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

## Main API Endpoints

### Authentication

| Method | Endpoint             |
| ------ | -------------------- |
| POST   | `/api/auth/register` |
| POST   | `/api/auth/login`    |

### Employees

| Method | Endpoint                           |
| ------ | ---------------------------------- |
| POST   | `/api/employees`                   |
| GET    | `/api/employees`                   |
| GET    | `/api/employees/{id}`              |
| PUT    | `/api/employees/{id}`              |
| PATCH  | `/api/employees/{id}`              |
| DELETE | `/api/employees/{id}`              |
| GET    | `/api/employees/page`              |
| GET    | `/api/employees/search`            |
| GET    | `/api/employees/search/department` |

Protected endpoints require a JWT Bearer token.

Employee creation, updates, and deletion require the ADMIN role.

## Run Tests

On Windows:

```powershell
.\mvnw.cmd test
```

## Frontend

React + TypeScript frontend:

https://github.com/AshnaGopi/employee-management-frontend

---

Developed as a full-stack portfolio project.
