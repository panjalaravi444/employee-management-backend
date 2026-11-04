package com.employeemanagement.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // AuthResponse Tests
    @Test
    void authResponse_Builder_ShouldCreateAuthResponse() {
        // When
        AuthResponse authResponse = AuthResponse.builder()
                .token("jwt_token")
                .username("admin")
                .build();

        // Then
        assertNotNull(authResponse);
        assertEquals("jwt_token", authResponse.getToken());
        assertEquals("admin", authResponse.getUsername());
    }

    @Test
    void authResponse_NoArgsConstructor_ShouldCreateAuthResponse() {
        // When
        AuthResponse authResponse = new AuthResponse();

        // Then
        assertNotNull(authResponse);
        assertNull(authResponse.getToken());
        assertNull(authResponse.getUsername());
    }

    @Test
    void authResponse_AllArgsConstructor_ShouldCreateAuthResponse() {
        // When
        AuthResponse authResponse = new AuthResponse("jwt_token", "admin");

        // Then
        assertEquals("jwt_token", authResponse.getToken());
        assertEquals("admin", authResponse.getUsername());
    }

    @Test
    void authResponse_Setters_ShouldSetValues() {
        // Given
        AuthResponse authResponse = new AuthResponse();

        // When
        authResponse.setToken("new_token");
        authResponse.setUsername("user");

        // Then
        assertEquals("new_token", authResponse.getToken());
        assertEquals("user", authResponse.getUsername());
    }

    @Test
    void authResponse_EqualsAndHashCode_ShouldWork() {
        // Given
        AuthResponse response1 = new AuthResponse("token", "admin");
        AuthResponse response2 = new AuthResponse("token", "admin");

        // Then
        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    // DepartmentDTO Tests
    @Test
    void departmentDTO_Builder_ShouldCreateDepartmentDTO() {
        // When
        DepartmentDTO departmentDTO = DepartmentDTO.builder()
                .id(1L)
                .name("Engineering")
                .description("Software Engineering")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Then
        assertNotNull(departmentDTO);
        assertEquals(1L, departmentDTO.getId());
        assertEquals("Engineering", departmentDTO.getName());
        assertEquals("Software Engineering", departmentDTO.getDescription());
        assertNotNull(departmentDTO.getCreatedAt());
        assertNotNull(departmentDTO.getUpdatedAt());
    }

    @Test
    void departmentDTO_NoArgsConstructor_ShouldCreateDepartmentDTO() {
        // When
        DepartmentDTO departmentDTO = new DepartmentDTO();

        // Then
        assertNotNull(departmentDTO);
        assertNull(departmentDTO.getId());
        assertNull(departmentDTO.getName());
        assertNull(departmentDTO.getDescription());
    }

    @Test
    void departmentDTO_AllArgsConstructor_ShouldCreateDepartmentDTO() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        DepartmentDTO departmentDTO = new DepartmentDTO(1L, "HR", "Human Resources", now, now);

        // Then
        assertEquals(1L, departmentDTO.getId());
        assertEquals("HR", departmentDTO.getName());
        assertEquals("Human Resources", departmentDTO.getDescription());
        assertEquals(now, departmentDTO.getCreatedAt());
        assertEquals(now, departmentDTO.getUpdatedAt());
    }

    @Test
    void departmentDTO_Setters_ShouldSetValues() {
        // Given
        DepartmentDTO departmentDTO = new DepartmentDTO();

        // When
        departmentDTO.setId(2L);
        departmentDTO.setName("Finance");
        departmentDTO.setDescription("Finance Department");
        departmentDTO.setCreatedAt(LocalDateTime.now());
        departmentDTO.setUpdatedAt(LocalDateTime.now());

        // Then
        assertEquals(2L, departmentDTO.getId());
        assertEquals("Finance", departmentDTO.getName());
        assertEquals("Finance Department", departmentDTO.getDescription());
    }

    @Test
    void departmentDTO_Validation_NullName_ShouldFail() {
        // Given
        DepartmentDTO departmentDTO = DepartmentDTO.builder()
                .name(null)
                .build();

        // When
        Set<ConstraintViolation<DepartmentDTO>> violations = validator.validate(departmentDTO);

        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Department name is required")));
    }

    @Test
    void departmentDTO_Validation_ShortName_ShouldFail() {
        // Given
        DepartmentDTO departmentDTO = DepartmentDTO.builder()
                .name("A")
                .build();

        // When
        Set<ConstraintViolation<DepartmentDTO>> violations = validator.validate(departmentDTO);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void departmentDTO_Validation_LongName_ShouldFail() {
        // Given
        DepartmentDTO departmentDTO = DepartmentDTO.builder()
                .name("A".repeat(101))
                .build();

        // When
        Set<ConstraintViolation<DepartmentDTO>> violations = validator.validate(departmentDTO);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void departmentDTO_Validation_LongDescription_ShouldFail() {
        // Given
        DepartmentDTO departmentDTO = DepartmentDTO.builder()
                .name("Engineering")
                .description("A".repeat(501))
                .build();

        // When
        Set<ConstraintViolation<DepartmentDTO>> violations = validator.validate(departmentDTO);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void departmentDTO_EqualsAndHashCode_ShouldWork() {
        // Given
        DepartmentDTO dto1 = DepartmentDTO.builder().id(1L).name("Engineering").build();
        DepartmentDTO dto2 = DepartmentDTO.builder().id(1L).name("Engineering").build();

        // Then
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    // ApiResponse Tests
    @Test
    void apiResponse_Builder_ShouldCreateApiResponse() {
        // When
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .success(true)
                .message("Success")
                .data("test data")
                .error(null)
                .build();

        // Then
        assertNotNull(apiResponse);
        assertTrue(apiResponse.getSuccess());
        assertEquals("Success", apiResponse.getMessage());
        assertEquals("test data", apiResponse.getData());
        assertNull(apiResponse.getError());
        assertNotNull(apiResponse.getTimestamp());
    }

    @Test
    void apiResponse_NoArgsConstructor_ShouldCreateApiResponse() {
        // When
        ApiResponse<String> apiResponse = new ApiResponse<>();

        // Then
        assertNotNull(apiResponse);
        assertTrue(apiResponse.getSuccess());
        assertNull(apiResponse.getMessage());
        assertNull(apiResponse.getData());
        assertNull(apiResponse.getError());
        assertNotNull(apiResponse.getTimestamp());
    }

    @Test
    void apiResponse_AllArgsConstructor_ShouldCreateApiResponse() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        ApiResponse<String> apiResponse = new ApiResponse<>(true, "Success", "data", now, null);

        // Then
        assertTrue(apiResponse.getSuccess());
        assertEquals("Success", apiResponse.getMessage());
        assertEquals("data", apiResponse.getData());
        assertEquals(now, apiResponse.getTimestamp());
        assertNull(apiResponse.getError());
    }

    @Test
    void apiResponse_Setters_ShouldSetValues() {
        // Given
        ApiResponse<String> apiResponse = new ApiResponse<>();

        // When
        apiResponse.setSuccess(false);
        apiResponse.setMessage("Error");
        apiResponse.setData(null);
        apiResponse.setError("Validation failed");

        // Then
        assertFalse(apiResponse.getSuccess());
        assertEquals("Error", apiResponse.getMessage());
        assertNull(apiResponse.getData());
        assertEquals("Validation failed", apiResponse.getError());
    }

    @Test
    void apiResponse_SuccessStaticMethod_ShouldCreateSuccessResponse() {
        // When
        ApiResponse<String> apiResponse = ApiResponse.success("Operation successful", "test data");

        // Then
        assertTrue(apiResponse.getSuccess());
        assertEquals("Operation successful", apiResponse.getMessage());
        assertEquals("test data", apiResponse.getData());
        assertNull(apiResponse.getError());
        assertNotNull(apiResponse.getTimestamp());
    }

    @Test
    void apiResponse_ErrorStaticMethod_ShouldCreateErrorResponse() {
        // When
        ApiResponse<String> apiResponse = ApiResponse.error("Operation failed", "Resource not found");

        // Then
        assertFalse(apiResponse.getSuccess());
        assertEquals("Operation failed", apiResponse.getMessage());
        assertNull(apiResponse.getData());
        assertEquals("Resource not found", apiResponse.getError());
        assertNotNull(apiResponse.getTimestamp());
    }

    @Test
    void apiResponse_SuccessWithNullData_ShouldCreateSuccessResponse() {
        // When
        ApiResponse<String> apiResponse = ApiResponse.success("Success", null);

        // Then
        assertTrue(apiResponse.getSuccess());
        assertEquals("Success", apiResponse.getMessage());
        assertNull(apiResponse.getData());
        assertNull(apiResponse.getError());
    }

    @Test
    void apiResponse_ErrorWithNullError_ShouldCreateErrorResponse() {
        // When
        ApiResponse<String> apiResponse = ApiResponse.error("Error", null);

        // Then
        assertFalse(apiResponse.getSuccess());
        assertEquals("Error", apiResponse.getMessage());
        assertNull(apiResponse.getData());
        assertNull(apiResponse.getError());
    }

    @Test
    void apiResponse_GenericType_ShouldWorkWithDifferentTypes() {
        // When
        ApiResponse<String> stringResponse = ApiResponse.success("Success", "string data");
        ApiResponse<Integer> intResponse = ApiResponse.success("Success", 123);
        ApiResponse<Object> objectResponse = ApiResponse.success("Success", new Object());

        // Then
        assertEquals("string data", stringResponse.getData());
        assertEquals(123, intResponse.getData());
        assertNotNull(objectResponse.getData());
    }

    @Test
    void apiResponse_EqualsAndHashCode_ShouldWork() {
        // Given
        ApiResponse<String> response1 = ApiResponse.success("Success", "data");
        ApiResponse<String> response2 = ApiResponse.success("Success", "data");

        // Then
        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void apiResponse_DefaultValues_ShouldBeSet() {
        // When
        ApiResponse<String> apiResponse = new ApiResponse<>();

        // Then
        assertTrue(apiResponse.getSuccess());
        assertNotNull(apiResponse.getTimestamp());
    }
}
