package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.ErrorRateDto;
import com.gradlemedium206.admindashboard.dto.PerformanceMetricDto;
import com.gradlemedium206.admindashboard.dto.SystemAlertDto;
import com.gradlemedium206.admindashboard.dto.SystemHealthDto;
import com.gradlemedium206.admindashboard.service.SystemHealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for system health monitoring and performance metrics display.
 * This controller provides endpoints for accessing system health status, performance metrics,
 * error rates, and system alerts for administrative monitoring purposes.
 */
@RestController
@RequestMapping("/api/admin/system-health")
public class SystemHealthController {

    private static final Logger LOGGER = Logger.getLogger(SystemHealthController.class.getName());
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Service for system health monitoring
     */
    private final SystemHealthService systemHealthService;

    /**
     * Constructor with dependency injection
     *
     * @param systemHealthService service for system health monitoring
     */
    @Autowired
    public SystemHealthController(SystemHealthService systemHealthService) {
        this.systemHealthService = systemHealthService;
    }

    /**
     * Retrieves the current system health status with key health indicators
     *
     * @return ResponseEntity containing the system health data
     */
    @GetMapping("/status")
    public ResponseEntity<SystemHealthDto> getSystemHealth() {
        try {
            LOGGER.info("Retrieving system health status");
            SystemHealthDto healthStatus = systemHealthService.getSystemHealth();
            return ResponseEntity.ok(healthStatus);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving system health status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves performance metrics for the specified time period
     *
     * @param hours the number of past hours to retrieve metrics for
     * @return ResponseEntity containing a list of performance metrics
     */
    @GetMapping("/performance")
    public ResponseEntity<List<PerformanceMetricDto>> getPerformanceMetrics(
            @RequestParam(name = "hours", defaultValue = "24") int hours) {
        
        try {
            LOGGER.info("Retrieving performance metrics for last " + hours + " hours");
            
            // Validate input parameter
            if (hours <= 0 || hours > 720) { // Max 30 days (720 hours)
                LOGGER.warning("Invalid hours parameter: " + hours);
                return ResponseEntity.badRequest().build();
            }
            
            List<PerformanceMetricDto> metrics = systemHealthService.getPerformanceMetrics(hours);
            return ResponseEntity.ok(metrics);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving performance metrics", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves error rate metrics for the specified date range
     *
     * @param startDate the start date in yyyy-MM-dd format
     * @param endDate the end date in yyyy-MM-dd format
     * @return ResponseEntity containing error rate data
     */
    @GetMapping("/error-rates")
    public ResponseEntity<ErrorRateDto> getErrorRateMetrics(
            @RequestParam(name = "startDate") String startDate,
            @RequestParam(name = "endDate") String endDate) {
        
        try {
            LOGGER.info("Retrieving error rate metrics from " + startDate + " to " + endDate);
            
            // Parse and validate date parameters
            LocalDateTime startDateTime;
            LocalDateTime endDateTime;
            
            try {
                // Parse dates with time at start of day and end of day
                startDateTime = LocalDate.parse(startDate, DATE_FORMATTER).atStartOfDay();
                endDateTime = LocalDate.parse(endDate, DATE_FORMATTER).plusDays(1).atStartOfDay();
                
                // Validate date range
                if (startDateTime.isAfter(endDateTime)) {
                    LOGGER.warning("Invalid date range: start date after end date");
                    return ResponseEntity.badRequest().build();
                }
                
                // FIXME: Limit date range to prevent performance issues with large data sets
                if (startDateTime.plusDays(90).isBefore(endDateTime)) {
                    LOGGER.warning("Date range too large (exceeds 90 days)");
                    return ResponseEntity.badRequest().build();
                }
                
            } catch (DateTimeParseException e) {
                LOGGER.warning("Invalid date format: " + e.getMessage());
                return ResponseEntity.badRequest().build();
            }
            
            ErrorRateDto errorRateData = systemHealthService.getErrorRateMetrics(
                    startDateTime, endDateTime);
            return ResponseEntity.ok(errorRateData);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving error rate metrics", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves current system alerts and warnings
     *
     * @return ResponseEntity containing a list of system alerts
     */
    @GetMapping("/alerts")
    public ResponseEntity<List<SystemAlertDto>> getSystemAlerts() {
        try {
            LOGGER.info("Retrieving system alerts");
            List<SystemAlertDto> alerts = systemHealthService.getSystemAlerts();
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving system alerts", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for retrieving historical health metrics with pagination
    // TODO: Add endpoint for acknowledging system alerts
    // TODO: Add endpoint for system resource utilization (CPU, memory, disk)
}