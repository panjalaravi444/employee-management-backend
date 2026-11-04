package com.employeemanagement.controller;

import com.employeemanagement.dto.DepartmentDTO;
import com.employeemanagement.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/departments")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
@Tag(name = "Department Management", description = "APIs for managing department records")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @PostMapping
    @Operation(summary = "Create a new department", description = "Creates a new department record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Department created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<DepartmentDTO>> createDepartment(
            @Valid @RequestBody DepartmentDTO departmentDTO) {
        log.info("POST request to create department");
        DepartmentDTO createdDepartment = departmentService.createDepartment(departmentDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(com.employeemanagement.dto.ApiResponse.success("Department created successfully", createdDepartment));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a department", description = "Updates an existing department record by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Department updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Department not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<DepartmentDTO>> updateDepartment(
            @Parameter(description = "Department ID") @PathVariable Long id,
            @Valid @RequestBody DepartmentDTO departmentDTO) {
        log.info("PUT request to update department with id: {}", id);
        DepartmentDTO updatedDepartment = departmentService.updateDepartment(id, departmentDTO);
        return ResponseEntity
                .ok(com.employeemanagement.dto.ApiResponse.success("Department updated successfully", updatedDepartment));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID", description = "Retrieves a department record by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Department retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Department not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<DepartmentDTO>> getDepartmentById(
            @Parameter(description = "Department ID") @PathVariable Long id) {
        log.info("GET request to fetch department with id: {}", id);
        DepartmentDTO department = departmentService.getDepartmentById(id);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Department fetched successfully", department));
    }

    @GetMapping
    @Operation(summary = "Get all departments", description = "Retrieves a list of all departments")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Departments retrieved successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<List<DepartmentDTO>>> getAllDepartments() {
        log.info("GET request to fetch all departments");
        List<DepartmentDTO> departments = departmentService.getAllDepartments();
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("All departments fetched successfully", departments));
    }

    @GetMapping("/search")
    @Operation(summary = "Search departments", description = "Searches departments by name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<List<DepartmentDTO>>> searchDepartments(
            @Parameter(description = "Search term") @RequestParam String term) {
        log.info("GET request to search departments with term: {}", term);
        List<DepartmentDTO> departments = departmentService.searchDepartments(term);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Departments search successful", departments));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a department", description = "Deletes a department record by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Department deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Department not found"),
        @ApiResponse(responseCode = "409", description = "Department has associated employees")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<Void>> deleteDepartment(
            @Parameter(description = "Department ID") @PathVariable Long id) {
        log.info("DELETE request to delete department with id: {}", id);
        departmentService.deleteDepartment(id);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Department deleted successfully", null));
    }
}
