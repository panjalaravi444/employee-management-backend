package com.employeemanagement.service;

import com.employeemanagement.dto.EmployeeDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Report Generation Service Tests")
class ReportGenerationServiceTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private Executor reportExecutor;

    @InjectMocks
    private ReportGenerationService reportGenerationService;

    private EmployeeDTO employeeDTO;
    private List<EmployeeDTO> employeeList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        employeeDTO = EmployeeDTO.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phone("+1-555-0100")
                .dateOfBirth(LocalDate.of(1990, 1, 15))
                .position("Senior Developer")
                .departmentId(1L)
                .departmentName("IT")
                .salary(120000.0)
                .hireDate(LocalDate.of(2020, 1, 20))
                .isActive(true)
                .build();

        EmployeeDTO employee2 = EmployeeDTO.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .phone("+1-555-0101")
                .dateOfBirth(LocalDate.of(1992, 5, 20))
                .position("Developer")
                .departmentId(1L)
                .departmentName("IT")
                .salary(100000.0)
                .hireDate(LocalDate.of(2021, 3, 10))
                .isActive(true)
                .build();

        employeeList = Arrays.asList(employeeDTO, employee2);

        // Mock executor to execute tasks synchronously for testing
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(reportExecutor).execute(any(Runnable.class));
    }

    @Test
    @DisplayName("Should generate employee report successfully")
    void testGenerateEmployeeReport() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(employeeDTO);

        CompletableFuture<ReportGenerationService.EmployeeReport> future = 
                reportGenerationService.generateEmployeeReport(1L);

        ReportGenerationService.EmployeeReport report = future.get();

        assertNotNull(report);
        assertEquals(1L, report.getEmployeeId());
        assertEquals("John Doe", report.getEmployeeName());
        assertEquals("john@example.com", report.getEmail());
        assertEquals("IT", report.getDepartment());
        assertEquals("Senior Developer", report.getPosition());
        assertEquals(120000.0, report.getSalary());
        assertEquals("Active", report.getStatus());
        assertNull(report.getError());

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("Should return error report when employee not found")
    void testGenerateEmployeeReportNotFound() throws Exception {
        when(employeeService.getEmployeeById(1L))
                .thenThrow(new RuntimeException("Employee not found"));

        CompletableFuture<ReportGenerationService.EmployeeReport> future = 
                reportGenerationService.generateEmployeeReport(1L);

        ReportGenerationService.EmployeeReport report = future.get();

        assertNotNull(report);
        assertNotNull(report.getError());
        assertTrue(report.getError().contains("Failed to generate report"));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("Should generate department report successfully")
    void testGenerateDepartmentReport() throws Exception {
        when(employeeService.getEmployeesByDepartment(1L)).thenReturn(employeeList);

        CompletableFuture<ReportGenerationService.DepartmentReport> future = 
                reportGenerationService.generateDepartmentReport(1L);

        ReportGenerationService.DepartmentReport report = future.get();

        assertNotNull(report);
        assertEquals(1L, report.getDepartmentId());
        assertEquals(2, report.getEmployeeCount());
        assertEquals(2, report.getActiveCount());
        assertEquals(220000.0, report.getTotalSalary());
        assertEquals(110000.0, report.getAverageSalary());
        assertEquals(2, report.getEmployees().size());
        assertNull(report.getError());

        verify(employeeService, times(2)).getEmployeesByDepartment(1L);
    }

    @Test
    @DisplayName("Should return error report when department employees fetch fails")
    void testGenerateDepartmentReportError() throws Exception {
        when(employeeService.getEmployeesByDepartment(1L))
                .thenThrow(new RuntimeException("Department not found"));

        CompletableFuture<ReportGenerationService.DepartmentReport> future = 
                reportGenerationService.generateDepartmentReport(1L);

        ReportGenerationService.DepartmentReport report = future.get();

        assertNotNull(report);
        assertNotNull(report.getError());
        assertTrue(report.getError().contains("Failed to generate department report"));

        verify(employeeService, atLeastOnce()).getEmployeesByDepartment(1L);
    }

    @Test
    @DisplayName("Should generate comprehensive report successfully")
    void testGenerateComprehensiveReport() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(employeeList);

        CompletableFuture<ReportGenerationService.ComprehensiveReport> future = 
                reportGenerationService.generateComprehensiveReport();

        ReportGenerationService.ComprehensiveReport report = future.get();

        assertNotNull(report);
        assertEquals(2, report.getEmployeeCount());
        assertEquals(2, report.getActiveCount());
        assertEquals(0, report.getInactiveCount());
        assertNotNull(report.getDepartmentDistribution());
        assertEquals(2, report.getEmployees().size());
        assertNull(report.getError());

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("Should return error report when comprehensive report fails")
    void testGenerateComprehensiveReportError() throws Exception {
        when(employeeService.getAllEmployees())
                .thenThrow(new RuntimeException("Failed to fetch employees"));

        CompletableFuture<ReportGenerationService.ComprehensiveReport> future = 
                reportGenerationService.generateComprehensiveReport();

        ReportGenerationService.ComprehensiveReport report = future.get();

        assertNotNull(report);
        assertNotNull(report.getError());
        assertTrue(report.getError().contains("Failed to generate comprehensive report"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("Should generate comprehensive report with mixed active/inactive employees")
    void testGenerateComprehensiveReportMixedStatus() throws Exception {
        EmployeeDTO inactiveEmployee = EmployeeDTO.builder()
                .id(3L)
                .firstName("Bob")
                .lastName("Wilson")
                .email("bob@example.com")
                .isActive(false)
                .departmentName("HR")
                .build();

        List<EmployeeDTO> mixedList = Arrays.asList(employeeDTO, inactiveEmployee);
        when(employeeService.getAllEmployees()).thenReturn(mixedList);

        CompletableFuture<ReportGenerationService.ComprehensiveReport> future = 
                reportGenerationService.generateComprehensiveReport();

        ReportGenerationService.ComprehensiveReport report = future.get();

        assertNotNull(report);
        assertEquals(2, report.getEmployeeCount());
        assertEquals(1, report.getActiveCount());
        assertEquals(1, report.getInactiveCount());
        assertTrue(report.getDepartmentDistribution().containsKey("IT"));
        assertTrue(report.getDepartmentDistribution().containsKey("HR"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("Should generate all reports in parallel successfully")
    void testGenerateAllReports() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L, 2L);
        when(employeeService.getEmployeeById(1L)).thenReturn(employeeDTO);
        when(employeeService.getEmployeeById(2L)).thenReturn(employeeDTO);

        CompletableFuture<Map<String, Object>> future = 
                reportGenerationService.generateAllReports(employeeIds);

        Map<String, Object> reports = future.get();

        assertNotNull(reports);
        assertEquals(2, reports.size());
        assertTrue(reports.containsKey("employee_1"));
        assertTrue(reports.containsKey("employee_2"));

        verify(employeeService, times(1)).getEmployeeById(1L);
        verify(employeeService, times(1)).getEmployeeById(2L);
    }

    @Test
    @DisplayName("Should return error map when parallel report generation fails")
    void testGenerateAllReportsError() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L);
        when(employeeService.getEmployeeById(1L))
                .thenThrow(new RuntimeException("Employee not found"));

        CompletableFuture<Map<String, Object>> future = 
                reportGenerationService.generateAllReports(employeeIds);

        Map<String, Object> reports = future.get();

        assertNotNull(reports);
        assertTrue(reports.containsKey("employee_1"));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("Should handle empty employee list for bulk reports")
    void testGenerateAllReportsEmptyList() throws Exception {
        List<Long> employeeIds = Arrays.asList();

        CompletableFuture<Map<String, Object>> future = 
                reportGenerationService.generateAllReports(employeeIds);

        Map<String, Object> reports = future.get();

        assertNotNull(reports);
        assertTrue(reports.isEmpty());

        verify(employeeService, never()).getEmployeeById(anyLong());
    }

    @Test
    @DisplayName("Should handle single employee for bulk reports")
    void testGenerateAllReportsSingleEmployee() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L);
        when(employeeService.getEmployeeById(1L)).thenReturn(employeeDTO);

        CompletableFuture<Map<String, Object>> future = 
                reportGenerationService.generateAllReports(employeeIds);

        Map<String, Object> reports = future.get();

        assertNotNull(reports);
        assertEquals(1, reports.size());
        assertTrue(reports.containsKey("employee_1"));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("Should handle partial failures in bulk reports")
    void testGenerateAllReportsPartialFailure() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L, 2L, 3L);
        when(employeeService.getEmployeeById(1L)).thenReturn(employeeDTO);
        when(employeeService.getEmployeeById(2L))
                .thenThrow(new RuntimeException("Employee 2 not found"));
        when(employeeService.getEmployeeById(3L)).thenReturn(employeeDTO);

        CompletableFuture<Map<String, Object>> future = 
                reportGenerationService.generateAllReports(employeeIds);

        Map<String, Object> reports = future.get();

        assertNotNull(reports);
        assertEquals(3, reports.size());
        assertTrue(reports.containsKey("employee_1"));
        assertTrue(reports.containsKey("employee_2"));
        assertTrue(reports.containsKey("employee_3"));

        verify(employeeService, times(1)).getEmployeeById(1L);
        verify(employeeService, times(1)).getEmployeeById(2L);
        verify(employeeService, times(1)).getEmployeeById(3L);
    }

    @Test
    @DisplayName("Should calculate department statistics correctly")
    void testGenerateDepartmentReportStatistics() throws Exception {
        EmployeeDTO inactiveEmployee = EmployeeDTO.builder()
                .id(3L)
                .firstName("Bob")
                .lastName("Wilson")
                .email("bob@example.com")
                .isActive(false)
                .departmentName("IT")
                .salary(80000.0)
                .build();

        List<EmployeeDTO> deptEmployees = Arrays.asList(employeeDTO, inactiveEmployee);
        when(employeeService.getEmployeesByDepartment(1L)).thenReturn(deptEmployees);

        CompletableFuture<ReportGenerationService.DepartmentReport> future = 
                reportGenerationService.generateDepartmentReport(1L);

        ReportGenerationService.DepartmentReport report = future.get();

        assertNotNull(report);
        assertEquals(2, report.getEmployeeCount());
        assertEquals(1, report.getActiveCount());
        assertEquals(200000.0, report.getTotalSalary());
        assertEquals(100000.0, report.getAverageSalary());

        verify(employeeService, times(2)).getEmployeesByDepartment(1L);
    }
}
