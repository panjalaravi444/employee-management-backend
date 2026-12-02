package com.employeemanagement.service;

import com.employeemanagement.dto.EmployeeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service for scheduled tasks using ScheduledExecutorService
 * Demonstrates: ScheduledThreadPool, schedule(), scheduleAtFixedRate(), scheduleWithFixedDelay()
 */
@Slf4j
@Service
public class ScheduledTaskService {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    @Qualifier("scheduledExecutor")
    private ScheduledExecutorService scheduledExecutor;

    /**
     * Starts scheduled tasks after application startup
     * Demonstrates: scheduleAtFixedRate() for periodic tasks
     */
    public void startScheduledTasks() {
        log.info("Starting scheduled tasks");
        
        // Schedule birthday check - runs every day at 9 AM
        // In production, use cron expression with @Scheduled
        scheduleBirthdayReminderTask();
        
        // Schedule daily report generation
        scheduleDailyReportTask();
        
        // Schedule periodic cleanup
        scheduleCleanupTask();
    }

    /**
     * Birthday reminder task using ScheduledExecutorService
     * Demonstrates: scheduleAtFixedRate() - fixed interval between starts
     */
    private void scheduleBirthdayReminderTask() {
        scheduledExecutor.scheduleAtFixedRate(() -> {
            log.info("Running birthday reminder check - Thread: {}", Thread.currentThread().getName());
            try {
                checkBirthdays();
            } catch (Exception e) {
                log.error("Error in birthday reminder task", e);
            }
        }, 0, 24, TimeUnit.HOURS); // Run every 24 hours
        
        log.info("Birthday reminder task scheduled");
    }

    /**
     * Daily report generation task
     * Demonstrates: scheduleWithFixedDelay() - fixed delay between completions
     */
    private void scheduleDailyReportTask() {
        scheduledExecutor.scheduleWithFixedDelay(() -> {
            log.info("Running daily report generation - Thread: {}", Thread.currentThread().getName());
            try {
                generateDailyReport();
            } catch (Exception e) {
                log.error("Error in daily report task", e);
            }
        }, 1, 24, TimeUnit.HOURS); // Start after 1 hour, then every 24 hours
        
        log.info("Daily report task scheduled");
    }

    /**
     * Cleanup task using schedule() - one-time delayed execution
     */
    private void scheduleCleanupTask() {
        scheduledExecutor.schedule(() -> {
            log.info("Running cleanup task - Thread: {}", Thread.currentThread().getName());
            try {
                performCleanup();
            } catch (Exception e) {
                log.error("Error in cleanup task", e);
            }
        }, 7, TimeUnit.DAYS); // Run once after 7 days
        
        log.info("Cleanup task scheduled for 7 days from now");
    }

    /**
     * Check for employees with birthdays today
     */
    private void checkBirthdays() {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentDay = today.getDayOfMonth();
        
        List<EmployeeDTO> allEmployees = employeeService.getAllEmployees();
        
        List<EmployeeDTO> birthdayEmployees = allEmployees.stream()
            .filter(emp -> emp.getDateOfBirth() != null)
            .filter(emp -> {
                LocalDate dob = emp.getDateOfBirth();
                return dob.getMonthValue() == currentMonth && dob.getDayOfMonth() == currentDay;
            })
            .toList();
        
        if (!birthdayEmployees.isEmpty()) {
            log.info("Found {} employees with birthdays today", birthdayEmployees.size());
            for (EmployeeDTO emp : birthdayEmployees) {
                log.info("Birthday: {} ({})", emp.getFirstName() + " " + emp.getLastName(), emp.getEmail());
                // In real implementation, send birthday email notification
            }
        } else {
            log.info("No birthdays today");
        }
    }

    /**
     * Generate daily report
     */
    private void generateDailyReport() {
        List<EmployeeDTO> allEmployees = employeeService.getAllEmployees();
        List<EmployeeDTO> activeEmployees = employeeService.getActiveEmployees();
        
        log.info("Daily Report - Total Employees: {}, Active: {}, Inactive: {}", 
            allEmployees.size(), activeEmployees.size(), allEmployees.size() - activeEmployees.size());
        
        // In real implementation, save report to database or send via email
    }

    /**
     * Perform cleanup operations
     */
    private void performCleanup() {
        log.info("Performing cleanup operations");
        // In real implementation: clean up old logs, temporary files, etc.
    }

    /**
     * Schedule a one-time task with delay
     * Demonstrates: schedule() for delayed one-time execution
     */
    public void scheduleOneTimeTask(Runnable task, long delay, TimeUnit unit) {
        scheduledExecutor.schedule(() -> {
            log.info("Executing one-time task - Thread: {}", Thread.currentThread().getName());
            try {
                task.run();
            } catch (Exception e) {
                log.error("Error in one-time task", e);
            }
        }, delay, unit);
        
        log.info("One-time task scheduled for {} {}", delay, unit);
    }

    /**
     * Shutdown scheduled executor gracefully
     */
    public void shutdown() {
        log.info("Shutting down scheduled executor");
        scheduledExecutor.shutdown();
        try {
            if (!scheduledExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduledExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduledExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // ==================== Spring @Scheduled Examples ====================

    /**
     * Alternative using Spring's @Scheduled annotation
     * Runs every day at 9 AM
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void dailyBirthdayCheck() {
        log.info("Running scheduled birthday check via @Scheduled - Thread: {}", Thread.currentThread().getName());
        checkBirthdays();
    }

    /**
     * Runs every hour
     */
    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    public void hourlyHealthCheck() {
        log.info("Running hourly health check - Thread: {}", Thread.currentThread().getName());
        // Health check logic
    }

    /**
     * Runs with fixed delay (waits for completion before starting next)
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes
    public void periodicDataSync() {
        log.info("Running periodic data sync - Thread: {}", Thread.currentThread().getName());
        // Data synchronization logic
    }

    /**
     * Runs with initial delay
     */
    @Scheduled(initialDelay = 10000, fixedRate = 60000) // Start after 10s, then every minute
    public void delayedPeriodicTask() {
        log.info("Running delayed periodic task - Thread: {}", Thread.currentThread().getName());
        // Task logic
    }
}
