package com.employeemanagement.controller;

import com.employeemanagement.dto.EmployeeDTO;
import com.employeemanagement.service.ReportGenerationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Report Controller Tests")
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportGenerationService reportGenerationService;

    @MockBean
    private com.employeemanagement.security.JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private ReportGenerationService.EmployeeReport employeeReport;
    private ReportGenerationService.DepartmentReport departmentReport;
    private ReportGenerationService.ComprehensiveReport comprehensiveReport;
    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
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

        employeeReport = new ReportGenerationService.EmployeeReport();
        employeeReport.setEmployeeId(1L);
        employeeReport.setEmployeeName("John Doe");
        employeeReport.setEmail("john@example.com");
        employeeReport.setDepartment("IT");
        employeeReport.setPosition("Senior Developer");
        employeeReport.setSalary(120000.0);
        employeeReport.setStatus("Active");

        departmentReport = new ReportGenerationService.DepartmentReport();
        departmentReport.setDepartmentId(1L);
        departmentReport.setEmployeeCount(5);
        departmentReport.setActiveCount(4);
        departmentReport.setTotalSalary(500000.0);
        departmentReport.setAverageSalary(100000.0);
        departmentReport.setEmployees(Arrays.asList(employeeDTO));

        comprehensiveReport = new ReportGenerationService.ComprehensiveReport();
        comprehensiveReport.setEmployeeCount(10);
        comprehensiveReport.setActiveCount(8);
        comprehensiveReport.setInactiveCount(2);
        Map<String, Long> deptDistribution = new HashMap<>();
        deptDistribution.put("IT", 5L);
        deptDistribution.put("HR", 3L);
        deptDistribution.put("Finance", 2L);
        comprehensiveReport.setDepartmentDistribution(deptDistribution);
        comprehensiveReport.setEmployees(Arrays.asList(employeeDTO));
    }

    @Test
    @DisplayName("Should generate employee report and return 200")
    void testGenerateEmployeeReport() throws Exception {
        when(reportGenerationService.generateEmployeeReport(1L))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(employeeReport));

        var mvcResult = mockMvc.perform(get("/v1/reports/employee/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Employee report generated"))
                .andExpect(jsonPath("$.data.employeeId").value(1))
                .andExpect(jsonPath("$.data.employeeName").value("John Doe"))
                .andExpect(jsonPath("$.data.email").value("john@example.com"));

        verify(reportGenerationService, times(1)).generateEmployeeReport(1L);
    }

    @Test
    @DisplayName("Should return error when employee report generation fails")
    void testGenerateEmployeeReportError() throws Exception {
        ReportGenerationService.EmployeeReport errorReport = new ReportGenerationService.EmployeeReport();
        errorReport.setError("Employee not found");

        when(reportGenerationService.generateEmployeeReport(1L))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(errorReport));

        var mvcResult = mockMvc.perform(get("/v1/reports/employee/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.error").exists());

        verify(reportGenerationService, times(1)).generateEmployeeReport(1L);
    }

    @Test
    @DisplayName("Should generate department report and return 200")
    void testGenerateDepartmentReport() throws Exception {
        when(reportGenerationService.generateDepartmentReport(1L))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(departmentReport));

        var mvcResult = mockMvc.perform(get("/v1/reports/department/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Department report generated"))
                .andExpect(jsonPath("$.data.departmentId").value(1))
                .andExpect(jsonPath("$.data.employeeCount").value(5))
                .andExpect(jsonPath("$.data.activeCount").value(4));

        verify(reportGenerationService, times(1)).generateDepartmentReport(1L);
    }

    @Test
    @DisplayName("Should return error when department report generation fails")
    void testGenerateDepartmentReportError() throws Exception {
        ReportGenerationService.DepartmentReport errorReport = new ReportGenerationService.DepartmentReport();
        errorReport.setError("Department not found");

        when(reportGenerationService.generateDepartmentReport(1L))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(errorReport));

        var mvcResult = mockMvc.perform(get("/v1/reports/department/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.error").exists());

        verify(reportGenerationService, times(1)).generateDepartmentReport(1L);
    }

    @Test
    @DisplayName("Should generate comprehensive report and return 200")
    void testGenerateComprehensiveReport() throws Exception {
        when(reportGenerationService.generateComprehensiveReport())
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(comprehensiveReport));

        var mvcResult = mockMvc.perform(get("/v1/reports/comprehensive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Comprehensive report generated"))
                .andExpect(jsonPath("$.data.employeeCount").value(10))
                .andExpect(jsonPath("$.data.activeCount").value(8))
                .andExpect(jsonPath("$.data.inactiveCount").value(2))
                .andExpect(jsonPath("$.data.departmentDistribution.IT").value(5));

        verify(reportGenerationService, times(1)).generateComprehensiveReport();
    }

    @Test
    @DisplayName("Should return error when comprehensive report generation fails")
    void testGenerateComprehensiveReportError() throws Exception {
        ReportGenerationService.ComprehensiveReport errorReport = new ReportGenerationService.ComprehensiveReport();
        errorReport.setError("Failed to fetch employees");

        when(reportGenerationService.generateComprehensiveReport())
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(errorReport));

        var mvcResult = mockMvc.perform(get("/v1/reports/comprehensive")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.error").exists());

        verify(reportGenerationService, times(1)).generateComprehensiveReport();
    }

    @Test
    @DisplayName("Should generate bulk reports and return 200")
    void testGenerateBulkReports() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L, 2L, 3L);
        Map<String, Object> reports = new HashMap<>();
        reports.put("employee_1", employeeReport);
        reports.put("employee_2", employeeReport);
        reports.put("employee_3", employeeReport);

        when(reportGenerationService.generateAllReports(employeeIds))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(reports));

        var mvcResult = mockMvc.perform(post("/v1/reports/bulk")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeIds)))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Bulk reports generated"))
                .andExpect(jsonPath("$.data.employee_1").exists())
                .andExpect(jsonPath("$.data.employee_2").exists())
                .andExpect(jsonPath("$.data.employee_3").exists());

        verify(reportGenerationService, times(1)).generateAllReports(employeeIds);
    }

    @Test
    @DisplayName("Should return error when bulk report generation fails")
    void testGenerateBulkReportsError() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L, 2L, 3L);
        Map<String, Object> errorReports = new HashMap<>();
        errorReports.put("error", "Failed to generate reports");

        when(reportGenerationService.generateAllReports(employeeIds))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(errorReports));

        var mvcResult = mockMvc.perform(post("/v1/reports/bulk")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeIds)))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.error").exists());

        verify(reportGenerationService, times(1)).generateAllReports(employeeIds);
    }

    @Test
    @DisplayName("Should handle empty employee list for bulk reports")
    void testGenerateBulkReportsEmptyList() throws Exception {
        List<Long> employeeIds = Arrays.asList();
        Map<String, Object> reports = new HashMap<>();

        when(reportGenerationService.generateAllReports(employeeIds))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(reports));

        var mvcResult = mockMvc.perform(post("/v1/reports/bulk")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeIds)))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(reportGenerationService, times(1)).generateAllReports(employeeIds);
    }

    @Test
    @DisplayName("Should handle single employee in bulk reports")
    void testGenerateBulkReportsSingleEmployee() throws Exception {
        List<Long> employeeIds = Arrays.asList(1L);
        Map<String, Object> reports = new HashMap<>();
        reports.put("employee_1", employeeReport);

        when(reportGenerationService.generateAllReports(employeeIds))
                .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(reports));

        var mvcResult = mockMvc.perform(post("/v1/reports/bulk")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeIds)))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employee_1").exists());

        verify(reportGenerationService, times(1)).generateAllReports(employeeIds);
    }
}
