package com.employeemanagement.controller;

import com.employeemanagement.dto.EmployeeDTO;
import com.employeemanagement.service.EmployeeService;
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
@RequestMapping("/v1/employees")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
@Tag(name = "Employee Management", description = "APIs for managing employee records")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private com.employeemanagement.service.BulkOperationService bulkOperationService;

    @PostMapping
    @Operation(summary = "Create a new employee", description = "Creates a new employee record in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Employee created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Employee email already exists")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<EmployeeDTO>> createEmployee(
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        log.info("POST request to create employee");
        EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(com.employeemanagement.dto.ApiResponse.success("Employee created successfully", createdEmployee));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee", description = "Updates an existing employee record by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employee updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<EmployeeDTO>> updateEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        log.info("PUT request to update employee with id: {}", id);
        EmployeeDTO updatedEmployee = employeeService.updateEmployee(id, employeeDTO);
        return ResponseEntity
                .ok(com.employeemanagement.dto.ApiResponse.success("Employee updated successfully", updatedEmployee));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Retrieves an employee record by their ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employee retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<EmployeeDTO>> getEmployeeById(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        log.info("GET request to fetch employee with id: {}", id);
        EmployeeDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Employee fetched successfully", employee));
    }

    @GetMapping
    @Operation(summary = "Get all employees", description = "Retrieves a list of all employees")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employees retrieved successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<List<EmployeeDTO>>> getAllEmployees() {
        log.info("GET request to fetch all employees");
        List<EmployeeDTO> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("All employees fetched successfully", employees));
    }

    @GetMapping("/active/list")
    @Operation(summary = "Get active employees", description = "Retrieves a list of all active employees")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Active employees retrieved successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<List<EmployeeDTO>>> getActiveEmployees() {
        log.info("GET request to fetch active employees");
        List<EmployeeDTO> employees = employeeService.getActiveEmployees();
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Active employees fetched successfully", employees));
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get employees by department", description = "Retrieves all employees belonging to a specific department")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employees retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Department not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<List<EmployeeDTO>>> getEmployeesByDepartment(
            @Parameter(description = "Department ID") @PathVariable Long departmentId) {
        log.info("GET request to fetch employees by department: {}", departmentId);
        List<EmployeeDTO> employees = employeeService.getEmployeesByDepartment(departmentId);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Employees fetched successfully", employees));
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees", description = "Searches employees by first name or last name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<List<EmployeeDTO>>> searchEmployees(
            @Parameter(description = "Search term") @RequestParam String term) {
        log.info("GET request to search employees with term: {}", term);
        List<EmployeeDTO> employees = employeeService.searchEmployees(term);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Employees search successful", employees));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee", description = "Deletes an employee record by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employee deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<Void>> deleteEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        log.info("DELETE request to delete employee with id: {}", id);
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Employee deleted successfully", null));
    }

    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate an employee", description = "Deactivates an employee record by ID (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Employee deactivated successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<Void>> deactivateEmployee(
            @Parameter(description = "Employee ID") @PathVariable Long id) {
        log.info("PUT request to deactivate employee with id: {}", id);
        employeeService.deactivateEmployee(id);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Employee deactivated successfully", null));
    }

    @PostMapping("/bulk-import")
    @Operation(summary = "Bulk import employees", description = "Imports multiple employees in parallel using ExecutorService")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bulk import completed"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<com.employeemanagement.service.BulkOperationService.BulkImportResult>> bulkImportEmployees(
            @Valid @RequestBody List<EmployeeDTO> employeeDTOs) {
        log.info("POST request to bulk import {} employees", employeeDTOs.size());
        com.employeemanagement.service.BulkOperationService.BulkImportResult result = 
            bulkOperationService.bulkImportEmployees(employeeDTOs);
        return ResponseEntity.ok(com.employeemanagement.dto.ApiResponse.success("Bulk import completed", result));
    }
}
