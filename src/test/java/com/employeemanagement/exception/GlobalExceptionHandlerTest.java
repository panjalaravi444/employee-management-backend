package com.employeemanagement.exception;

import com.employeemanagement.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
    }

    @Test
    void handleResourceNotFoundException_Success() {
        // Given
        ResourceNotFoundException ex = new ResourceNotFoundException("Employee not found with id: 1");

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleResourceNotFoundException(ex, webRequest);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getSuccess());
        assertEquals("Resource Not Found", response.getBody().getMessage());
        assertEquals("Employee not found with id: 1", response.getBody().getError());
    }

    @Test
    void handleBadRequestException_Success() {
        // Given
        BadRequestException ex = new BadRequestException("Invalid request data");

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleBadRequestException(ex, webRequest);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getSuccess());
        assertEquals("Bad Request", response.getBody().getMessage());
        assertEquals("Invalid request data", response.getBody().getError());
    }

    @Test
    void handleValidationExceptions_Success() {
        // Given
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
        List<ObjectError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("employeeDTO", "firstName", "must not be blank"));
        fieldErrors.add(new FieldError("employeeDTO", "email", "must be a valid email"));

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(fieldErrors);

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleValidationExceptions(ex, webRequest);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getSuccess());
        assertEquals("Validation Failed", response.getBody().getMessage());
        assertTrue(response.getBody().getError().contains("firstName"));
        assertTrue(response.getBody().getError().contains("email"));
    }

    @Test
    void handleValidationExceptions_SingleFieldError() {
        // Given
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
        List<ObjectError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("employeeDTO", "firstName", "must not be blank"));

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(fieldErrors);

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleValidationExceptions(ex, webRequest);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getError().contains("firstName"));
    }

    @Test
    void handleValidationExceptions_NoFieldErrors() {
        // Given
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(new ArrayList<>());

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleValidationExceptions(ex, webRequest);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation Failed", response.getBody().getMessage());
    }

    @Test
    void handleGlobalException_Success() {
        // Given
        Exception ex = new Exception("Unexpected error occurred");

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleGlobalException(ex, webRequest);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().getSuccess());
        assertEquals("Internal Server Error", response.getBody().getMessage());
        assertEquals("Unexpected error occurred", response.getBody().getError());
    }

    @Test
    void handleGlobalException_NullPointerException() {
        // Given
        Exception ex = new NullPointerException("Null value encountered");

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleGlobalException(ex, webRequest);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Null value encountered", response.getBody().getError());
    }

    @Test
    void handleResourceNotFoundException_NullMessage() {
        // Given
        ResourceNotFoundException ex = new ResourceNotFoundException(null);

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleResourceNotFoundException(ex, webRequest);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Resource Not Found", response.getBody().getMessage());
    }

    @Test
    void handleBadRequestException_NullMessage() {
        // Given
        BadRequestException ex = new BadRequestException(null);

        // When
        ResponseEntity<ApiResponse<?>> response = globalExceptionHandler.handleBadRequestException(ex, webRequest);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad Request", response.getBody().getMessage());
    }
}
