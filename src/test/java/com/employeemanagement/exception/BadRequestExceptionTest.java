package com.employeemanagement.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BadRequestExceptionTest {

    @Test
    void constructor_WithMessage_ShouldSetMessage() {
        // Given
        String message = "Invalid request data";

        // When
        BadRequestException exception = new BadRequestException(message);

        // Then
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void constructor_WithMessageAndCause_ShouldSetMessageAndCause() {
        // Given
        String message = "Invalid request data";
        Throwable cause = new IllegalArgumentException("Invalid argument");

        // When
        BadRequestException exception = new BadRequestException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void constructor_WithNullMessage_ShouldSetNullMessage() {
        // Given
        String message = null;

        // When
        BadRequestException exception = new BadRequestException(message);

        // Then
        assertNull(exception.getMessage());
    }

    @Test
    void constructor_WithEmptyMessage_ShouldSetEmptyMessage() {
        // Given
        String message = "";

        // When
        BadRequestException exception = new BadRequestException(message);

        // Then
        assertEquals("", exception.getMessage());
    }

    @Test
    void constructor_WithNullCause_ShouldSetNullCause() {
        // Given
        String message = "Invalid request";
        Throwable cause = null;

        // When
        BadRequestException exception = new BadRequestException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void isRuntimeException_ShouldBeRuntimeException() {
        // Given
        BadRequestException exception = new BadRequestException("Test message");

        // Then
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void constructor_WithNestedException_ShouldPreserveCause() {
        // Given
        String message = "Validation failed";
        Throwable cause = new NullPointerException("Null value");

        // When
        BadRequestException exception = new BadRequestException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertTrue(exception.getCause() instanceof NullPointerException);
        assertEquals("Null value", exception.getCause().getMessage());
    }

    @Test
    void constructor_WithChainedExceptions_ShouldPreserveChain() {
        // Given
        String message = "Processing failed";
        Throwable rootCause = new IllegalArgumentException("Invalid input");
        Throwable cause = new RuntimeException("Wrapper", rootCause);

        // When
        BadRequestException exception = new BadRequestException(message, cause);

        // Then
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
        assertEquals(rootCause, exception.getCause().getCause());
    }
}
