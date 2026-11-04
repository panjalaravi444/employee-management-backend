package com.employeemanagement.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void constructor_WithMessage_ShouldSetMessage() {
        // Given
        String message = "Employee not found with id: 1";

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(message);

        // Then
        assertEquals(message, exception.getMessage());
        assertNull(exception.getResourceName());
        assertNull(exception.getFieldName());
        assertNull(exception.getFieldValue());
    }

    @Test
    void constructor_WithParameters_ShouldSetAllFields() {
        // Given
        String resourceName = "Employee";
        String fieldName = "id";
        Object fieldValue = 1L;

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(resourceName, fieldName, fieldValue);

        // Then
        assertEquals("Employee not found with id: 1", exception.getMessage());
        assertEquals(resourceName, exception.getResourceName());
        assertEquals(fieldName, exception.getFieldName());
        assertEquals(fieldValue, exception.getFieldValue());
    }

    @Test
    void constructor_WithStringFieldValue_ShouldFormatMessage() {
        // Given
        String resourceName = "Department";
        String fieldName = "name";
        Object fieldValue = "Engineering";

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(resourceName, fieldName, fieldValue);

        // Then
        assertEquals("Department not found with name: Engineering", exception.getMessage());
        assertEquals(resourceName, exception.getResourceName());
        assertEquals(fieldName, exception.getFieldName());
        assertEquals(fieldValue, exception.getFieldValue());
    }

    @Test
    void constructor_WithNullFieldValue_ShouldFormatMessage() {
        // Given
        String resourceName = "User";
        String fieldName = "username";
        Object fieldValue = null;

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(resourceName, fieldName, fieldValue);

        // Then
        assertEquals("User not found with username: null", exception.getMessage());
        assertEquals(resourceName, exception.getResourceName());
        assertEquals(fieldName, exception.getFieldName());
        assertNull(exception.getFieldValue());
    }

    @Test
    void constructor_WithEmptyMessage_ShouldSetEmptyMessage() {
        // Given
        String message = "";

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(message);

        // Then
        assertEquals("", exception.getMessage());
    }

    @Test
    void constructor_WithNullMessage_ShouldSetNullMessage() {
        // Given
        String message = null;

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(message);

        // Then
        assertNull(exception.getMessage());
    }

    @Test
    void getResourceName_ShouldReturnCorrectValue() {
        // Given
        ResourceNotFoundException exception = new ResourceNotFoundException("Employee", "id", 1L);

        // When
        String resourceName = exception.getResourceName();

        // Then
        assertEquals("Employee", resourceName);
    }

    @Test
    void getFieldName_ShouldReturnCorrectValue() {
        // Given
        ResourceNotFoundException exception = new ResourceNotFoundException("Employee", "id", 1L);

        // When
        String fieldName = exception.getFieldName();

        // Then
        assertEquals("id", fieldName);
    }

    @Test
    void getFieldValue_ShouldReturnCorrectValue() {
        // Given
        ResourceNotFoundException exception = new ResourceNotFoundException("Employee", "id", 1L);

        // When
        Object fieldValue = exception.getFieldValue();

        // Then
        assertEquals(1L, fieldValue);
    }

    @Test
    void isRuntimeException_ShouldBeRuntimeException() {
        // Given
        ResourceNotFoundException exception = new ResourceNotFoundException("Test message");

        // Then
        assertTrue(exception instanceof RuntimeException);
    }
}
