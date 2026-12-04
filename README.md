# Dynamic RBAC Authorization Engine

## 1. Project Overview

The Dynamic RBAC Authorization Engine is a Spring Boot application that implements Role-Based Access Control (RBAC).

It provides a database-driven authorization mechanism where users receive roles, and roles are associated with permissions. Access to protected APIs is granted dynamically based on the permissions assigned to the logged-in user.

The application does not rely on hardcoded role checks such as `hasRole("ADMIN")`. Instead, it uses a custom Spring Security `PermissionEvaluator` to verify permissions from the database at runtime.

## 2. Technologies Used

- Java 17
- Spring Boot 3.5.7
- Spring Security
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- JUnit 5
- Mockito
- JaCoCo
- SonarQube Maven Scanner Plugin

## 3. Project Structure

```text
src/main/java/com/techpulse/rbac
│
├── config
│   ├── InitialDataInitializer.java
│   └── SecurityConfig.java
│
├── controller
│   ├── RoleController.java
│   ├── PermissionController.java
│   ├── RoleAssignmentController.java
│   └── SecureDataController.java
│
├── dto
│   └── request
│
├── entity
│   ├── User.java
│   ├── Role.java
│   ├── Permission.java
│   ├── RolePermission.java
│   └── UserRole.java
│
├── exception
│   ├── DuplicateResourceException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
│
├── repository
│
├── security
│   ├── CustomPermissionEvaluator.java
│   └── CustomUserDetailsService.java
│
└── service
```

## 4. Database Design

The application uses five main entities:

| Entity | Purpose |
|---|---|
| User | Stores user information |
| Role | Stores available roles |
| Permission | Stores available permissions |
| UserRole | Maps users to roles |
| RolePermission | Maps roles to permissions |

The relationships are:

- One user can have multiple roles.
- One role can be assigned to multiple users.
- One role can have multiple permissions.
- One permission can be associated with multiple roles.

All role and permission mappings are stored in the database.

## 5. Authorization Flow

1. A user sends an API request with HTTP Basic authentication credentials.
2. Spring Security authenticates the user through `CustomUserDetailsService`.
3. The request reaches the controller.
4. The `@PreAuthorize` annotation invokes the custom permission evaluator.
5. `CustomPermissionEvaluator` checks the logged-in username and requested permission.
6. The repository checks the user's assigned roles and their associated permissions in the database.
7. If the permission exists, access is granted. Otherwise, access is denied.

### Example

```java
@PreAuthorize("hasPermission(null, 'ROLE_CREATE')")
@PostMapping
public ResponseEntity<?> createRole(...) {
    // Create role
}
```

The permission evaluator checks whether the authenticated user has the `ROLE_CREATE` permission.

## 6. Custom Permission Evaluator

The application implements Spring Security's `PermissionEvaluator` interface.

The evaluator checks permissions dynamically using the authenticated username and permission name.

This approach avoids hardcoded role-based authorization and allows administrators to create roles and assign permissions without changing application code.

## 7. API Endpoints

Base URL: `http://localhost:8080`

All API endpoints require HTTP Basic authentication.

| Method | Endpoint | Required Permission |
|---|---|---|
| POST | `/roles` | ROLE_CREATE |
| POST | `/permissions` | PERMISSION_CREATE |
| POST | `/roles/{roleId}/permissions/{permissionId}` | ROLE_ASSIGN |
| POST | `/users/{userId}/roles/{roleId}` | ROLE_ASSIGN |
| GET | `/secure-data` | SECURE_DATA_READ |

### Create Role

**POST** `/roles`

Example request:

```json
{
  "name": "MANAGER"
}
```

### Create Permission

**POST** `/permissions`

Example request:

```json
{
  "name": "EMPLOYEE_READ"
}
```

### Assign Permission to Role

**POST** `/roles/3/permissions/5`

This assigns permission ID `5` to role ID `3`, provided those records exist.

### Assign Role to User

**POST** `/users/2/roles/3`

This assigns role ID `3` to user ID `2`, provided those records exist.

### Access Secure Data

**GET** `/secure-data`

The authenticated user must have the `SECURE_DATA_READ` permission.

## 8. Initial Data Provisioning

The application initializes the default ADMIN and USER roles, required permissions, and bootstrap users through `InitialDataInitializer`.

Bootstrap credentials are supplied through application environment variables:

- `APP_BOOTSTRAP_ADMIN_USERNAME`
- `APP_BOOTSTRAP_ADMIN_PASSWORD`
- `APP_BOOTSTRAP_TEST_USER_USERNAME`
- `APP_BOOTSTRAP_TEST_USER_PASSWORD`

Both usernames must be different, and both passwords must contain at least 12 characters.

Passwords are encoded using BCrypt before being stored.

The initializer creates missing records and avoids duplicate role, permission, and user mappings.

The initializer is disabled under the `test` profile.

## 9. Exception Handling and Validation

The application uses centralized exception handling through `GlobalExceptionHandler`.

The main HTTP responses include:

| Status | Meaning |
|---|---|
| 400 | Bad Request – validation failure |
| 401 | Unauthorized – authentication failure |
| 403 | Forbidden – insufficient permission |
| 404 | Not Found – requested resource does not exist |
| 409 | Conflict – duplicate resource |
| 500 | Internal Server Error |

Request DTOs use validation annotations to validate incoming data.

## 10. Running the Application

### Requirements

- Java 17 or later
- Maven
- STS or another Java IDE

### Run using STS

1. Import the project into STS.
2. Configure the required bootstrap environment variables.
3. Run the main Spring Boot application class as **Spring Boot App**.

### Run using Maven

```bash
mvn spring-boot:run
```

### Run Tests

```bash
mvn clean verify
```

This command runs the tests and generates the JaCoCo coverage report.

Coverage report location:

```text
target/site/jacoco/index.html
```

## 11. Testing

The project includes unit tests for controllers, services, exception handling, and application configuration.

Mockito is used to mock dependencies during unit testing.

The latest JaCoCo report shows **86% instruction coverage**, exceeding the assignment's minimum requirement of 80%.

## 12. Design Decisions

- **Database-driven authorization:** Roles and permissions are stored in the database and checked at runtime.
- **Custom PermissionEvaluator:** Provides centralized and reusable permission checking.
- **Method-level security:** Uses `@PreAuthorize` to protect individual API methods.
- **BCrypt password encoding:** Passwords are not stored in plain text.
- **DTO validation:** Validates incoming API request data.
- **Global exception handling:** Provides consistent error responses.
- **H2 database:** Provides a lightweight database for development and testing.

## 13. Future Enhancements

- JWT-based authentication
- Frontend administration dashboard
- Deployment to a cloud platform
- Extended integration testing
- Continuous integration and quality analysis using SonarQube

**Jenkins Poll SCM automation testing.
