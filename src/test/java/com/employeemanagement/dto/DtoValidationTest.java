package com.employeemanagement.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // AuthRequest Tests
    @Test
    void authRequest_ValidData_ShouldPass() {
        // Given
        AuthRequest authRequest = new AuthRequest("admin", "password");

        // When
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(authRequest);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void authRequest_NullUsername_ShouldFail() {
        // Given
        AuthRequest authRequest = new AuthRequest(null, "password");

        // When
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(authRequest);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Username is required")));
    }

    @Test
    void authRequest_BlankUsername_ShouldFail() {
        // Given
        AuthRequest authRequest = new AuthRequest("", "password");

        // When
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(authRequest);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Username is required")));
    }

    @Test
    void authRequest_NullPassword_ShouldFail() {
        // Given
        AuthRequest authRequest = new AuthRequest("admin", null);

        // When
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(authRequest);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Password is required")));
    }

    @Test
    void authRequest_BlankPassword_ShouldFail() {
        // Given
        AuthRequest authRequest = new AuthRequest("admin", "");

        // When
        Set<ConstraintViolation<AuthRequest>> violations = validator.validate(authRequest);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Password is required")));
    }

    // EmployeeDTO Tests
    @Test
    void employeeDTO_ValidData_ShouldPass() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .isActive(true)
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void employeeDTO_NullFirstName_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName(null)
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("First name is required")));
    }

    @Test
    void employeeDTO_ShortFirstName_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("J")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void employeeDTO_LongFirstName_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("A".repeat(51))
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void employeeDTO_InvalidEmail_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("invalid-email")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Email should be valid")));
    }

    @Test
    void employeeDTO_NullEmail_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email(null)
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Email is required")));
    }

    @Test
    void employeeDTO_InvalidPhone_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("123")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void employeeDTO_FutureDateOfBirth_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.now().plusDays(1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Date of birth should not be in future")));
    }

    @Test
    void employeeDTO_NullSalary_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(null)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Salary is required")));
    }

    @Test
    void employeeDTO_ZeroSalary_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(0.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void employeeDTO_FutureHireDate_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(1L)
                .salary(50000.0)
                .hireDate(LocalDate.now().plusDays(1))
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Hire date should not be in future")));
    }

    @Test
    void employeeDTO_NullDepartmentId_ShouldFail() {
        // Given
        EmployeeDTO employee = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .departmentId(null)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .build();

        // When
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(employee);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Department ID is required")));
    }
}
