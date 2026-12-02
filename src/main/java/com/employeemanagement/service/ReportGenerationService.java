package com.employeemanagement.service;

import com.employeemanagement.dto.EmployeeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * Service for generating reports using CompletableFuture
 * Demonstrates: CompletableFuture, thenApply, thenCompose, thenCombine, exceptionally
 */
@Slf4j
@Service
public class ReportGenerationService {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    @Qualifier("reportExecutor")
    private Executor reportExecutor;

    /**
     * Generate employee report asynchronously
     * Demonstrates: CompletableFuture.supplyAsync, thenApply
     */
    public CompletableFuture<EmployeeReport> generateEmployeeReport(Long employeeId) {
        log.info("Generating employee report for id: {} - Thread: {}", employeeId, Thread.currentThread().getName());
        
        try {
            Thread.sleep(500);
            log.info("About to fetch employee with id: {}", employeeId);
            EmployeeDTO employee = employeeService.getEmployeeById(employeeId);
            log.info("Fetched employee data for report: {} - Thread: {}", employee.getEmail(), Thread.currentThread().getName());
            
            return CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(300);
                    // Simulate additional processing
                    EmployeeReport report = new EmployeeReport();
                    report.setEmployeeId(employee.getId());
                    report.setEmployeeName(employee.getFirstName() + " " + employee.getLastName());
                    report.setEmail(employee.getEmail());
                    report.setDepartment(employee.getDepartmentName());
                    report.setPosition(employee.getPosition());
                    report.setSalary(employee.getSalary());
                    report.setStatus(employee.getIsActive() ? "Active" : "Inactive");
                    log.info("Employee report generated for: {} - Thread: {}", employee.getEmail(), Thread.currentThread().getName());
                    return report;
                } catch (Exception e) {
                    log.error("Failed to generate report", e);
                    throw new RuntimeException("Failed to generate report", e);
                }
            }, reportExecutor)
            .exceptionally(ex -> {
                log.error("Exception in report generation", ex);
                EmployeeReport errorReport = new EmployeeReport();
                errorReport.setError("Failed to generate report: " + ex.getMessage());
                return errorReport;
            });
        } catch (Exception e) {
            log.error("Failed to fetch employee for report", e);
            EmployeeReport errorReport = new EmployeeReport();
            errorReport.setError("Failed to fetch employee: " + e.getMessage());
            return CompletableFuture.completedFuture(errorReport);
        }
    }

    /**
     * Generate department report combining employee data
     * Demonstrates: thenCombine for combining two futures
     */
    public CompletableFuture<DepartmentReport> generateDepartmentReport(Long departmentId) {
        log.info("Generating department report for id: {} - Thread: {}", departmentId, Thread.currentThread().getName());
        
        try {
            Thread.sleep(400);
            List<EmployeeDTO> employees = employeeService.getEmployeesByDepartment(departmentId);
            log.info("Fetched {} employees for department report - Thread: {}", employees.size(), Thread.currentThread().getName());
            
            return CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(300);
                    DepartmentStats stats = new DepartmentStats();
                    stats.setTotalEmployees(employees.size());
                    stats.setActiveEmployees((int) employees.stream().filter(EmployeeDTO::getIsActive).count());
                    stats.setTotalSalary(employees.stream().mapToDouble(EmployeeDTO::getSalary).sum());
                    stats.setAverageSalary(stats.getTotalEmployees() > 0 ? stats.getTotalSalary() / stats.getTotalEmployees() : 0);
                    
                    DepartmentReport report = new DepartmentReport();
                    report.setDepartmentId(departmentId);
                    report.setEmployeeCount(employees.size());
                    report.setActiveCount(stats.getActiveEmployees());
                    report.setTotalSalary(stats.getTotalSalary());
                    report.setAverageSalary(stats.getAverageSalary());
                    report.setEmployees(employees);
                    log.info("Department report generated for id: {} - Thread: {}", departmentId, Thread.currentThread().getName());
                    return report;
                } catch (Exception e) {
                    log.error("Failed to calculate stats", e);
                    throw new RuntimeException("Failed to calculate stats", e);
                }
            }, reportExecutor)
            .exceptionally(ex -> {
                log.error("Exception in department report generation", ex);
                DepartmentReport errorReport = new DepartmentReport();
                errorReport.setError("Failed to generate department report: " + ex.getMessage());
                return errorReport;
            });
        } catch (Exception e) {
            log.error("Failed to fetch employees for department", e);
            DepartmentReport errorReport = new DepartmentReport();
            errorReport.setError("Failed to fetch employees: " + e.getMessage());
            return CompletableFuture.completedFuture(errorReport);
        }
    }

    /**
     * Generate comprehensive report with multiple sections
     * Demonstrates: thenCompose for chaining dependent operations
     */
    public CompletableFuture<ComprehensiveReport> generateComprehensiveReport() {
        log.info("Generating comprehensive report - Thread: {}", Thread.currentThread().getName());
        
        try {
            Thread.sleep(500);
            List<EmployeeDTO> employees = employeeService.getAllEmployees();
            log.info("Fetched {} employees for comprehensive report - Thread: {}", employees.size(), Thread.currentThread().getName());
            
            return CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(300);
                    ReportStatistics stats = new ReportStatistics();
                    stats.setTotalEmployees(employees.size());
                    stats.setActiveEmployees((int) employees.stream().filter(EmployeeDTO::getIsActive).count());
                    stats.setInactiveEmployees(employees.size() - stats.getActiveEmployees());
                    
                    // Group by department
                    Map<String, Long> departmentCounts = employees.stream()
                        .collect(Collectors.groupingBy(
                            emp -> emp.getDepartmentName() != null ? emp.getDepartmentName() : "Unassigned",
                            Collectors.counting()
                        ));
                    stats.setDepartmentDistribution(departmentCounts);
                    
                    ComprehensiveReport report = new ComprehensiveReport();
                    report.setEmployeeCount(stats.getTotalEmployees());
                    report.setActiveCount(stats.getActiveEmployees());
                    report.setInactiveCount(stats.getInactiveEmployees());
                    report.setDepartmentDistribution(stats.getDepartmentDistribution());
                    report.setEmployees(employees);
                    log.info("Comprehensive report generated - Thread: {}", Thread.currentThread().getName());
                    return report;
                } catch (Exception e) {
                    log.error("Failed to calculate statistics", e);
                    throw new RuntimeException("Failed to calculate statistics", e);
                }
            }, reportExecutor)
            .exceptionally(ex -> {
                log.error("Exception in comprehensive report generation", ex);
                ComprehensiveReport errorReport = new ComprehensiveReport();
                errorReport.setError("Failed to generate comprehensive report: " + ex.getMessage());
                return errorReport;
            });
        } catch (Exception e) {
            log.error("Failed to fetch all employees", e);
            ComprehensiveReport errorReport = new ComprehensiveReport();
            errorReport.setError("Failed to fetch employees: " + e.getMessage());
            return CompletableFuture.completedFuture(errorReport);
        }
    }

    /**
     * Generate multiple reports in parallel
     * Demonstrates: CompletableFuture.allOf for parallel execution
     */
    public CompletableFuture<Map<String, Object>> generateAllReports(List<Long> employeeIds) {
        log.info("Generating reports for {} employees in parallel", employeeIds.size());
        
        try {
            // Fetch all employees synchronously first
            Map<Long, EmployeeDTO> employeeMap = new ConcurrentHashMap<>();
            for (Long empId : employeeIds) {
                try {
                    EmployeeDTO employee = employeeService.getEmployeeById(empId);
                    employeeMap.put(empId, employee);
                } catch (Exception e) {
                    log.error("Failed to fetch employee id: {}", empId, e);
                }
            }
            log.info("Fetched {} employees for bulk reports - Thread: {}", employeeMap.size(), Thread.currentThread().getName());
            
            // Create futures for each employee report (async processing only)
            List<CompletableFuture<EmployeeReport>> reportFutures = employeeIds.stream()
                .map(empId -> CompletableFuture.supplyAsync(() -> {
                    try {
                        Thread.sleep(300);
                        EmployeeDTO employee = employeeMap.get(empId);
                        if (employee == null) {
                            EmployeeReport errorReport = new EmployeeReport();
                            errorReport.setError("Employee not found");
                            return errorReport;
                        }
                        EmployeeReport report = new EmployeeReport();
                        report.setEmployeeId(employee.getId());
                        report.setEmployeeName(employee.getFirstName() + " " + employee.getLastName());
                        report.setEmail(employee.getEmail());
                        report.setDepartment(employee.getDepartmentName());
                        report.setPosition(employee.getPosition());
                        report.setSalary(employee.getSalary());
                        report.setStatus(employee.getIsActive() ? "Active" : "Inactive");
                        return report;
                    } catch (Exception e) {
                        log.error("Failed to generate report for employee id: {}", empId, e);
                        EmployeeReport errorReport = new EmployeeReport();
                        errorReport.setError("Failed: " + e.getMessage());
                        return errorReport;
                    }
                }, reportExecutor))
                .toList();

            // Wait for all to complete
            return CompletableFuture.allOf(reportFutures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    Map<String, Object> results = new ConcurrentHashMap<>();
                    for (int i = 0; i < employeeIds.size(); i++) {
                        try {
                            EmployeeReport report = reportFutures.get(i).get();
                            results.put("employee_" + employeeIds.get(i), report);
                        } catch (Exception e) {
                            results.put("employee_" + employeeIds.get(i), "Error: " + e.getMessage());
                        }
                    }
                    log.info("All {} reports generated", employeeIds.size());
                    return results;
                })
                .exceptionally(ex -> {
                    log.error("Exception in parallel report generation", ex);
                    Map<String, Object> errorResults = new ConcurrentHashMap<>();
                    errorResults.put("error", "Failed to generate reports: " + ex.getMessage());
                    return errorResults;
                });
        } catch (Exception e) {
            log.error("Failed to fetch employees for bulk reports", e);
            Map<String, Object> errorResults = new ConcurrentHashMap<>();
            errorResults.put("error", "Failed to fetch employees: " + e.getMessage());
            return CompletableFuture.completedFuture(errorResults);
        }
    }

    // ==================== DTO Classes ====================

    public static class EmployeeReport {
        private Long employeeId;
        private String employeeName;
        private String email;
        private String department;
        private String position;
        private Double salary;
        private String status;
        private String error;

        // Getters and Setters
        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
        public String getEmployeeName() { return employeeName; }
        public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        public Double getSalary() { return salary; }
        public void setSalary(Double salary) { this.salary = salary; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    public static class DepartmentStats {
        private int totalEmployees;
        private int activeEmployees;
        private double totalSalary;
        private double averageSalary;

        public int getTotalEmployees() { return totalEmployees; }
        public void setTotalEmployees(int totalEmployees) { this.totalEmployees = totalEmployees; }
        public int getActiveEmployees() { return activeEmployees; }
        public void setActiveEmployees(int activeEmployees) { this.activeEmployees = activeEmployees; }
        public double getTotalSalary() { return totalSalary; }
        public void setTotalSalary(double totalSalary) { this.totalSalary = totalSalary; }
        public double getAverageSalary() { return averageSalary; }
        public void setAverageSalary(double averageSalary) { this.averageSalary = averageSalary; }
    }

    public static class DepartmentReport {
        private Long departmentId;
        private int employeeCount;
        private int activeCount;
        private double totalSalary;
        private double averageSalary;
        private List<EmployeeDTO> employees;
        private String error;

        public Long getDepartmentId() { return departmentId; }
        public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
        public int getEmployeeCount() { return employeeCount; }
        public void setEmployeeCount(int employeeCount) { this.employeeCount = employeeCount; }
        public int getActiveCount() { return activeCount; }
        public void setActiveCount(int activeCount) { this.activeCount = activeCount; }
        public double getTotalSalary() { return totalSalary; }
        public void setTotalSalary(double totalSalary) { this.totalSalary = totalSalary; }
        public double getAverageSalary() { return averageSalary; }
        public void setAverageSalary(double averageSalary) { this.averageSalary = averageSalary; }
        public List<EmployeeDTO> getEmployees() { return employees; }
        public void setEmployees(List<EmployeeDTO> employees) { this.employees = employees; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    public static class ReportStatistics {
        private int totalEmployees;
        private int activeEmployees;
        private int inactiveEmployees;
        private Map<String, Long> departmentDistribution;

        public int getTotalEmployees() { return totalEmployees; }
        public void setTotalEmployees(int totalEmployees) { this.totalEmployees = totalEmployees; }
        public int getActiveEmployees() { return activeEmployees; }
        public void setActiveEmployees(int activeEmployees) { this.activeEmployees = activeEmployees; }
        public int getInactiveEmployees() { return inactiveEmployees; }
        public void setInactiveEmployees(int inactiveEmployees) { this.inactiveEmployees = inactiveEmployees; }
        public Map<String, Long> getDepartmentDistribution() { return departmentDistribution; }
        public void setDepartmentDistribution(Map<String, Long> departmentDistribution) { this.departmentDistribution = departmentDistribution; }
    }

    private static class ReportData {
        List<EmployeeDTO> employees;
        ReportStatistics stats;

        ReportData(List<EmployeeDTO> employees, ReportStatistics stats) {
            this.employees = employees;
            this.stats = stats;
        }
    }

    public static class ComprehensiveReport {
        private int employeeCount;
        private int activeCount;
        private int inactiveCount;
        private Map<String, Long> departmentDistribution;
        private List<EmployeeDTO> employees;
        private String error;

        public int getEmployeeCount() { return employeeCount; }
        public void setEmployeeCount(int employeeCount) { this.employeeCount = employeeCount; }
        public int getActiveCount() { return activeCount; }
        public void setActiveCount(int activeCount) { this.activeCount = activeCount; }
        public int getInactiveCount() { return inactiveCount; }
        public void setInactiveCount(int inactiveCount) { this.inactiveCount = inactiveCount; }
        public Map<String, Long> getDepartmentDistribution() { return departmentDistribution; }
        public void setDepartmentDistribution(Map<String, Long> departmentDistribution) { this.departmentDistribution = departmentDistribution; }
        public List<EmployeeDTO> getEmployees() { return employees; }
        public void setEmployees(List<EmployeeDTO> employees) { this.employees = employees; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}
