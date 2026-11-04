# Swagger/OpenAPI Implementation Guide

This document explains the Swagger/OpenAPI implementation in the Employee Management System backend.

---

## Table of Contents
- [What is Swagger/OpenAPI?](#what-is-swaggeropenapi)
- [Why Use Swagger?](#why-use-swagger)
- [Implementation Details](#implementation-details)
- [Accessing Swagger UI](#accessing-swagger-ui)
- [Configuration](#configuration)
- [Annotations Explained](#annotations-explained)
- [Security Configuration](#security-configuration)
- [Best Practices](#best-practices)

---

## What is Swagger/OpenAPI?

**Swagger** is a set of tools for implementing the OpenAPI Specification (OAS). It provides:

- **Interactive API Documentation**: Auto-generated documentation from code
- **API Testing**: Try out API endpoints directly from the browser
- **Client SDK Generation**: Generate client libraries in various languages
- **Server Stub Generation**: Generate server stubs from API specifications

**OpenAPI Specification (OAS)**: A standard for defining REST APIs. It describes the API's structure, endpoints, request/response formats, authentication, etc.

---

## Why Use Swagger?

**Benefits for Developers:**
- **No manual documentation**: Documentation is generated from code annotations
- **Always up-to-date**: Documentation stays in sync with the code
- **Interactive testing**: Test APIs without Postman or curl
- **Better collaboration**: Share API documentation with frontend developers
- **Standardization**: Follow industry best practices for API design

**Benefits for Frontend Developers:**
- **Clear API contracts**: Know exactly what endpoints expect and return
- **Type safety**: Generate TypeScript types from OpenAPI spec
- **Faster integration**: Understand API structure without backend help

---

## Implementation Details

### 1. Dependency Added

**File:** `build.gradle`

```gradle
// Swagger/OpenAPI Documentation
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0'
```

**What this does:**
- Adds SpringDoc OpenAPI library (modern replacement for Swagger 2)
- Includes Swagger UI for interactive documentation
- Integrates with Spring Boot 3.x

---

### 2. Configuration Class Created

**File:** `src/main/java/com/employeemanagement/config/OpenApiConfig.java`

```java
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeManagementOpenAPI() {
        // API information
        Info info = new Info()
                .title("Employee Management API")
                .version("1.0.0")
                .description("REST API for managing employees and departments")
                .contact(contact)
                .license(license);

        // JWT Security Scheme
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(info)
                .components(components)
                .addSecurityItem(securityRequirement);
    }
}
```

**What this does:**
- Configures API metadata (title, version, description)
- Sets up JWT authentication scheme
- Defines server URLs (dev and prod)
- Adds security requirements globally

---

### 3. Controller Annotations Added

**Example:** `EmployeeController.java`

```java
@RestController
@RequestMapping("/v1/employees")
@Tag(name = "Employee Management", description = "APIs for managing employee records")
public class EmployeeController {

    @PostMapping
    @Operation(summary = "Create a new employee", description = "Creates a new employee record in the system")
    @ApiResponses(value = {
        @ApiResponseAnnotation(responseCode = "201", description = "Employee created successfully"),
        @ApiResponseAnnotation(responseCode = "400", description = "Invalid input data"),
        @ApiResponseAnnotation(responseCode = "409", description = "Employee email already exists")
    })
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        // Implementation
    }
}
```

**What this does:**
- `@Tag`: Groups endpoints in Swagger UI
- `@Operation`: Describes what the endpoint does
- `@ApiResponses`: Documents possible response codes
- `@Parameter`: Describes path/query parameters

---

## Accessing Swagger UI

### Development Environment

**URL:** `http://localhost:8080/api/swagger-ui/index.html`

**Alternative URLs:**
- `http://localhost:8080/api/swagger-ui.html` (legacy)
- `http://localhost:8080/api/v3/api-docs` (OpenAPI JSON spec)

### Production Environment

**URL:** `https://api.company.com/swagger-ui/index.html`

**Note:** In production, you may want to disable Swagger UI for security reasons.

---

## Configuration

### Disable Swagger in Production

**File:** `application-prod.yml`

```yaml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

### Custom Path

**File:** `application.yml`

```yaml
springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

### Grouping Controllers

**File:** `application.yml`

```yaml
springdoc:
  group-configs:
    - group: 'public'
      paths-to-match: '/v1/public/**'
    - group: 'admin'
      paths-to-match: '/v1/admin/**'
```

---

## Annotations Explained

### @Tag

Groups endpoints in Swagger UI.

```java
@Tag(name = "Employee Management", description = "APIs for managing employee records")
```

**Result:** Creates a section in Swagger UI called "Employee Management"

---

### @Operation

Describes what an endpoint does.

```java
@Operation(
    summary = "Create a new employee",
    description = "Creates a new employee record in the system"
)
```

**Result:** Shows summary and description in Swagger UI

---

### @ApiResponses

Documents possible HTTP response codes.

```java
@ApiResponses(value = {
    @ApiResponseAnnotation(responseCode = "201", description = "Employee created successfully"),
    @ApiResponseAnnotation(responseCode = "400", description = "Invalid input data"),
    @ApiResponseAnnotation(responseCode = "409", description = "Employee email already exists")
})
```

**Result:** Shows expected response codes in Swagger UI

---

### @Parameter

Describes path or query parameters.

```java
@Parameter(description = "Employee ID")
@PathVariable Long id
```

**Result:** Shows parameter description in Swagger UI

---

### @Schema

Describes request/response body structure.

```java
@Schema(description = "Employee data transfer object")
public class EmployeeDTO {
    @Schema(description = "Employee first name", example = "John")
    private String firstName;
}
```

**Result:** Shows field descriptions and examples in Swagger UI

---

## Security Configuration

### JWT Authentication

The OpenAPI config includes JWT authentication:

```java
SecurityScheme securityScheme = new SecurityScheme()
        .type(SecurityScheme.Type.HTTP)
        .scheme("bearer")
        .bearerFormat("JWT")
        .description("Please enter a valid JWT token");
```

**How to use in Swagger UI:**

1. Click the "Authorize" button (lock icon) in Swagger UI
2. Enter your JWT token (without "Bearer " prefix)
3. Click "Authorize"
4. All requests will now include the token in the Authorization header

**Example:**
```
Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Complete API Documentation

### Authentication Endpoints

**Tag:** Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|--------------|
| POST | `/v1/auth/login` | Authenticate user and get JWT token | No |

**Request Body:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin"
}
```

---

### Employee Management Endpoints

**Tag:** Employee Management

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|--------------|
| POST | `/v1/employees` | Create new employee | Yes |
| GET | `/v1/employees` | Get all employees | Yes |
| GET | `/v1/employees/{id}` | Get employee by ID | Yes |
| PUT | `/v1/employees/{id}` | Update employee | Yes |
| DELETE | `/v1/employees/{id}` | Delete employee | Yes |
| GET | `/v1/employees/active/list` | Get active employees | Yes |
| GET | `/v1/employees/department/{departmentId}` | Get employees by department | Yes |
| GET | `/v1/employees/search?term={term}` | Search employees | Yes |
| PUT | `/v1/employees/{id}/deactivate` | Deactivate employee | Yes |

---

### Department Management Endpoints

**Tag:** Department Management

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|--------------|
| POST | `/v1/departments` | Create new department | Yes |
| GET | `/v1/departments` | Get all departments | Yes |
| GET | `/v1/departments/{id}` | Get department by ID | Yes |
| PUT | `/v1/departments/{id}` | Update department | Yes |
| DELETE | `/v1/departments/{id}` | Delete department | Yes |
| GET | `/v1/departments/search?term={term}` | Search departments | Yes |

---

## Using Swagger UI

### Step 1: Access Swagger UI

Open browser: `http://localhost:8080/api/swagger-ui/index.html`

### Step 2: Authenticate

1. Click the "Authorize" button (🔓 icon)
2. Enter your JWT token from login endpoint
3. Click "Authorize"
4. Close the dialog

### Step 3: Test an Endpoint

1. Expand an endpoint (e.g., POST /v1/employees)
2. Click "Try it out"
3. Fill in the request body
4. Click "Execute"
5. View the response

### Step 4: Download OpenAPI Spec

Click the JSON/YAML links at the bottom to download the API specification.

---

## Best Practices

### 1. Keep Descriptions Clear

```java
@Operation(
    summary = "Create a new employee",
    description = "Creates a new employee record in the system. Email must be unique."
)
```

### 2. Document All Response Codes

```java
@ApiResponses(value = {
    @ApiResponseAnnotation(responseCode = "200", description = "Success"),
    @ApiResponseAnnotation(responseCode = "400", description = "Bad request"),
    @ApiResponseAnnotation(responseCode = "401", description = "Unauthorized"),
    @ApiResponseAnnotation(responseCode = "404", description = "Not found"),
    @ApiResponseAnnotation(responseCode = "500", description = "Internal server error")
})
```

### 3. Use Examples

```java
@Schema(example = "John")
private String firstName;
```

### 4. Group Related Endpoints

```java
@Tag(name = "Employee Management", description = "APIs for managing employee records")
```

### 5. Disable in Production

```yaml
# application-prod.yml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

### 6. Version Your API

```java
@RequestMapping("/v1/employees")  // v1 indicates version
```

### 7. Use Proper HTTP Methods

- **GET**: Retrieve data
- **POST**: Create new data
- **PUT**: Update existing data
- **DELETE**: Remove data
- **PATCH**: Partial update

---

## Troubleshooting

### Swagger UI Not Accessible

**Problem:** 404 error when accessing Swagger UI

**Solution:**
1. Check if dependency is added correctly
2. Verify server is running
3. Check context path: `http://localhost:8080/api/swagger-ui/index.html`
4. Check if Swagger is disabled in configuration

### JWT Authentication Not Working

**Problem:** Requests fail with 401 Unauthorized

**Solution:**
1. Make sure you clicked "Authorize" in Swagger UI
2. Enter token without "Bearer " prefix
3. Verify token is not expired
4. Check SecurityConfig allows the endpoint

### Annotations Not Showing

**Problem:** Endpoints not documented in Swagger UI

**Solution:**
1. Verify annotations are imported correctly
2. Check if controller has `@RestController`
3. Ensure `@Tag` is on the controller class
4. Restart the application

---

## Advanced Features

### Custom Response Examples

```java
@Operation(
    responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Success",
            content = @Content(
                mediaType = "application/json",
                examples = {
                    @ExampleObject(
                        name = "Example 1",
                        value = "{\"id\": 1, \"firstName\": \"John\"}"
                    )
                }
            )
        )
    }
)
```

### Request Body Validation

```java
@Schema(
    description = "Employee data",
    requiredProperties = {"firstName", "lastName", "email"}
)
public class EmployeeDTO {
    @Schema(description = "First name", required = true, example = "John")
    @NotBlank
    private String firstName;
}
```

### External Documentation

```java
@Operation(
    externalDocs = @ExternalDocumentation(
        description = "Employee Management Guide",
        url = "https://docs.company.com/employees"
    )
)
```

---

## Summary

**What was implemented:**
1. Added SpringDoc OpenAPI dependency to `build.gradle`
2. Created `OpenApiConfig.java` configuration class
3. Added Swagger annotations to all controllers:
   - `AuthController` - Authentication endpoints
   - `EmployeeController` - Employee management endpoints
   - `DepartmentController` - Department management endpoints
4. Configured JWT authentication for Swagger UI
5. Set up dev and prod server URLs

**Key benefits:**
- Interactive API documentation at `/swagger-ui/index.html`
- JWT authentication support
- Clear API contracts for frontend developers
- Easy API testing without additional tools
- OpenAPI spec available for client generation

**Access Swagger UI:**
- Development: `http://localhost:8080/api/swagger-ui/index.html`
- Production: Disable for security (configured in `application-prod.yml`)
