package com.employeemanagement.service;

import com.employeemanagement.dto.EmployeeDTO;
import com.employeemanagement.entity.Employee;
import com.employeemanagement.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service for handling bulk operations using ExecutorService
 * Demonstrates: ExecutorService, execute() vs submit(), Future, Callable
 */
@Slf4j
@Service
public class BulkOperationService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    @Qualifier("bulkOperationExecutor")
    private Executor bulkOperationExecutor;

    /**
     * Bulk import employees using ExecutorService with submit()
     * Demonstrates: submit() with Callable, Future, parallel processing
     */
    public BulkImportResult bulkImportEmployees(List<EmployeeDTO> employeeDTOs) {
        log.info("Starting bulk import of {} employees", employeeDTOs.size());
        long startTime = System.currentTimeMillis();

        List<CompletableFuture<EmployeeDTO>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Submit each import task to the executor
        for (EmployeeDTO employeeDTO : employeeDTOs) {
            CompletableFuture<EmployeeDTO> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // Simulate processing time
                    Thread.sleep(100);
                    // In real implementation, we would call employeeService.createEmployee(employeeDTO)
                    // For demo, we'll just simulate success
                    log.info("Imported employee: {} - Thread: {}", employeeDTO.getEmail(), Thread.currentThread().getName());
                    successCount.incrementAndGet();
                    return employeeDTO;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    failureCount.incrementAndGet();
                    throw new RuntimeException("Import interrupted", e);
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    log.error("Failed to import employee: {}", employeeDTO.getEmail(), e);
                    throw new RuntimeException("Import failed", e);
                }
            }, bulkOperationExecutor);
            futures.add(future);
        }

        // Wait for all tasks to complete
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        
        try {
            allFutures.get(30, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.error("Bulk import timed out");
        } catch (Exception e) {
            log.error("Error during bulk import", e);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        BulkImportResult result = new BulkImportResult();
        result.setTotalCount(employeeDTOs.size());
        result.setSuccessCount(successCount.get());
        result.setFailureCount(failureCount.get());
        result.setDurationMs(duration);
        
        log.info("Bulk import completed: {} succeeded, {} failed in {}ms", 
            successCount.get(), failureCount.get(), duration);
        
        return result;
    }

    /**
     * Bulk update salaries using ExecutorService
     * Demonstrates: execute() for fire-and-forget tasks
     */
    public void bulkUpdateSalaries(List<Long> employeeIds, double percentageIncrease) {
        log.info("Starting bulk salary update for {} employees", employeeIds.size());
        
        // Using execute() - fire and forget, no return value
        for (Long employeeId : employeeIds) {
            ((ThreadPoolTaskExecutor) bulkOperationExecutor).execute(() -> {
                try {
                    // Simulate database update
                    Thread.sleep(50);
                    log.info("Updated salary for employee id: {} by {}% - Thread: {}", 
                        employeeId, percentageIncrease, Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("Salary update interrupted for employee id: {}", employeeId);
                } catch (Exception e) {
                    log.error("Failed to update salary for employee id: {}", employeeId, e);
                }
            });
        }
        
        log.info("Submitted all salary update tasks");
    }

    /**
     * Bulk delete employees using submit() with Future
     * Demonstrates: submit() with Callable, tracking results
     */
    public List<Future<Boolean>> bulkDeleteEmployees(List<Long> employeeIds) {
        log.info("Starting bulk delete for {} employees", employeeIds.size());
        List<Future<Boolean>> futures = new ArrayList<>();

        for (Long employeeId : employeeIds) {
            Future<Boolean> future = ((ThreadPoolTaskExecutor) bulkOperationExecutor).submit(() -> {
                try {
                    Thread.sleep(100);
                    // In real implementation: employeeRepository.deleteById(employeeId)
                    log.info("Deleted employee id: {} - Thread: {}", employeeId, Thread.currentThread().getName());
                    return true;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("Delete interrupted for employee id: {}", employeeId);
                    return false;
                } catch (Exception e) {
                    log.error("Failed to delete employee id: {}", employeeId, e);
                    return false;
                }
            });
            futures.add(future);
        }

        return futures;
    }

    /**
     * Result class for bulk import operations
     */
    public static class BulkImportResult {
        private int totalCount;
        private int successCount;
        private int failureCount;
        private long durationMs;

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(int successCount) {
            this.successCount = successCount;
        }

        public int getFailureCount() {
            return failureCount;
        }

        public void setFailureCount(int failureCount) {
            this.failureCount = failureCount;
        }

        public long getDurationMs() {
            return durationMs;
        }

        public void setDurationMs(long durationMs) {
            this.durationMs = durationMs;
        }

        @Override
        public String toString() {
            return String.format("BulkImportResult{total=%d, success=%d, failure=%d, duration=%dms}",
                totalCount, successCount, failureCount, durationMs);
        }
    }
}
