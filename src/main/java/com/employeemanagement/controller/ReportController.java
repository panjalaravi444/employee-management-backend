package com.employeemanagement.controller;

import com.employeemanagement.service.ReportGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for report generation endpoints
 * Demonstrates: CompletableFuture usage in REST APIs
 */
@Slf4j
@RestController
@RequestMapping("/v1/reports")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
@Tag(name = "Report Generation", description = "APIs for generating reports using CompletableFuture")
public class ReportController {

    @Autowired
    private ReportGenerationService reportGenerationService;

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Generate employee report", description = "Generates a detailed report for a single employee asynchronously")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Report generated successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<ReportGenerationService.EmployeeReport>> generateEmployeeReport(
            @Parameter(description = "Employee ID") @PathVariable Long employeeId) {
        log.info("GET request to generate employee report for id: {}", employeeId);
        
        try {
            ReportGenerationService.EmployeeReport report = reportGenerationService.generateEmployeeReport(employeeId).join();
            return ResponseEntity.ok(
                com.employeemanagement.dto.ApiResponse.success("Employee report generated", report));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(com.employeemanagement.dto.ApiResponse.error("Failed to generate report", ex.getMessage()));
        }
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Generate department report", description = "Generates a department report with statistics asynchronously")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Department report generated successfully"),
        @ApiResponse(responseCode = "404", description = "Department not found")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<ReportGenerationService.DepartmentReport>> generateDepartmentReport(
            @Parameter(description = "Department ID") @PathVariable Long departmentId) {
        log.info("GET request to generate department report for id: {}", departmentId);
        
        try {
            ReportGenerationService.DepartmentReport report = reportGenerationService.generateDepartmentReport(departmentId).join();
            return ResponseEntity.ok(
                com.employeemanagement.dto.ApiResponse.success("Department report generated", report));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(com.employeemanagement.dto.ApiResponse.error("Failed to generate report", ex.getMessage()));
        }
    }

    @GetMapping("/comprehensive")
    @Operation(summary = "Generate comprehensive report", description = "Generates a comprehensive report with all employee statistics")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Comprehensive report generated successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<ReportGenerationService.ComprehensiveReport>> generateComprehensiveReport() {
        log.info("GET request to generate comprehensive report");
        
        try {
            ReportGenerationService.ComprehensiveReport report = reportGenerationService.generateComprehensiveReport().join();
            return ResponseEntity.ok(
                com.employeemanagement.dto.ApiResponse.success("Comprehensive report generated", report));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(com.employeemanagement.dto.ApiResponse.error("Failed to generate report", ex.getMessage()));
        }
    }

    @PostMapping("/bulk")
    @Operation(summary = "Generate multiple employee reports", description = "Generates reports for multiple employees in parallel")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "All reports generated successfully")
    })
    public ResponseEntity<com.employeemanagement.dto.ApiResponse<Map<String, Object>>> generateBulkReports(
            @Parameter(description = "List of employee IDs") @RequestBody List<Long> employeeIds) {
        log.info("POST request to generate bulk reports for {} employees", employeeIds.size());
        
        try {
            Map<String, Object> reports = reportGenerationService.generateAllReports(employeeIds).join();
            return ResponseEntity.ok(
                com.employeemanagement.dto.ApiResponse.success("Bulk reports generated", reports));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(com.employeemanagement.dto.ApiResponse.error("Failed to generate reports", ex.getMessage()));
        }
    }
}
