package com.employeemanagement.service;

import com.employeemanagement.dto.EmployeeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Service for handling email notifications asynchronously
 * Demonstrates: @Async, execute() vs submit(), Callable vs Runnable
 */
@Slf4j
@Service
public class EmailNotificationService {

    @Autowired
    private EmployeeService employeeService;

    /**
     * Sends welcome email asynchronously using @Async
     * Demonstrates: @Async annotation with custom executor
     * This is equivalent to executor.execute() - fire and forget
     */
    @Async("emailExecutor")
    public void sendWelcomeEmail(Long employeeId) {
        log.info("Sending welcome email for employee id: {} - Thread: {}", employeeId, Thread.currentThread().getName());
        try {
            // Simulate email sending delay
            Thread.sleep(1000);
            EmployeeDTO employee = employeeService.getEmployeeById(employeeId);
            log.info("Welcome email sent successfully to: {} - Thread: {}", employee.getEmail(), Thread.currentThread().getName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Email sending interrupted for employee id: {}", employeeId);
        } catch (Exception e) {
            log.error("Failed to send welcome email to employee id: {}", employeeId, e);
        }
    }

    /**
     * Sends welcome email and returns CompletableFuture
     * Demonstrates: submit() with Callable, CompletableFuture
     * Allows caller to get result or handle completion
     */
    @Async("emailExecutor")
    public CompletableFuture<String> sendWelcomeEmailWithResult(Long employeeId) {
        log.info("Sending welcome email with result for employee id: {} - Thread: {}", employeeId, Thread.currentThread().getName());
        try {
            Thread.sleep(1000);
            EmployeeDTO employee = employeeService.getEmployeeById(employeeId);
            String result = "Welcome email sent to: " + employee.getEmail();
            log.info(result + " - Thread: {}", Thread.currentThread().getName());
            return CompletableFuture.completedFuture(result);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(new RuntimeException("Email sending interrupted"));
        } catch (Exception e) {
            log.error("Failed to send welcome email to employee id: {}", employeeId, e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Sends bulk emails to multiple employees
     * Demonstrates: processing multiple tasks in parallel
     */
    @Async("emailExecutor")
    public void sendBulkEmails(java.util.List<Long> employeeIds) {
        log.info("Sending bulk emails to {} employees - Thread: {}", employeeIds.size(), Thread.currentThread().getName());
        
        // Process emails in parallel using CompletableFuture
        java.util.List<CompletableFuture<Void>> futures = employeeIds.stream()
            .map(empId -> CompletableFuture.runAsync(() -> {
                try {
                    Thread.sleep(500);
                    EmployeeDTO employee = employeeService.getEmployeeById(empId);
                    log.info("Bulk email sent to: {} - Thread: {}", employee.getEmail(), Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    log.error("Failed to send bulk email to employee id: {}", empId, e);
                }
            }))
            .toList();

        // Wait for all emails to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("All bulk emails completed - Thread: {}", Thread.currentThread().getName());
    }

    /**
     * Sends deactivation notification
     * Demonstrates: Runnable-like behavior with @Async
     */
    @Async("emailExecutor")
    public void sendDeactivationNotification(Long employeeId) {
        log.info("Sending deactivation notification for employee id: {} - Thread: {}", employeeId, Thread.currentThread().getName());
        try {
            Thread.sleep(800);
            EmployeeDTO employee = employeeService.getEmployeeById(employeeId);
            log.info("Deactivation notification sent to: {} - Thread: {}", employee.getEmail(), Thread.currentThread().getName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Deactivation notification interrupted for employee id: {}", employeeId);
        } catch (Exception e) {
            log.error("Failed to send deactivation notification to employee id: {}", employeeId, e);
        }
    }
}
