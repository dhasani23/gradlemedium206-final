package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.ErrorRateDto;
import com.gradlemedium206.admindashboard.dto.PerformanceMetricDto;
import com.gradlemedium206.admindashboard.dto.SystemAlertDto;
import com.gradlemedium206.admindashboard.dto.SystemHealthDto;
import com.gradlemedium206.admindashboard.entity.SystemMetric;
import com.gradlemedium206.admindashboard.repository.SystemHealthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for system health monitoring and performance metrics collection.
 * This service provides methods to retrieve system health status, performance metrics,
 * error rates, and system alerts.
 */
@Service
public class SystemHealthService {

    private final SystemHealthRepository systemHealthRepository;

    /**
     * Constructor with dependency injection
     * @param systemHealthRepository Repository for system health queries
     */
    @Autowired
    public SystemHealthService(SystemHealthRepository systemHealthRepository) {
        this.systemHealthRepository = systemHealthRepository;
    }

    /**
     * Retrieves current system health status with key indicators
     * @return SystemHealthDto containing system health information
     */
    public SystemHealthDto getSystemHealth() {
        // Retrieve latest metrics for each system component
        List<SystemMetric> latestMetrics = systemHealthRepository.findLatestMetrics(10);
        
        // Calculate overall system health based on metrics
        double cpuUsage = extractMetricValue(latestMetrics, "CPU_USAGE");
        double memoryUsage = extractMetricValue(latestMetrics, "MEMORY_USAGE");
        double diskUsage = extractMetricValue(latestMetrics, "DISK_USAGE");
        double averageResponseTime = systemHealthRepository.findAverageResponseTime(1);
        
        // Create and populate the DTO
        SystemHealthDto systemHealthDto = new SystemHealthDto();
        systemHealthDto.setCpuUsage(cpuUsage);
        systemHealthDto.setMemoryUsage(memoryUsage);
        systemHealthDto.setDiskUsage(diskUsage);
        systemHealthDto.setAverageResponseTime(averageResponseTime);
        systemHealthDto.setHealthStatus(calculateHealthStatus(cpuUsage, memoryUsage, diskUsage, averageResponseTime));
        systemHealthDto.setTimestamp(LocalDateTime.now());
        
        return systemHealthDto;
    }

    /**
     * Retrieves performance metrics for the last specified hours
     * @param hours Number of hours to look back
     * @return List of performance metrics
     */
    public List<PerformanceMetricDto> getPerformanceMetrics(int hours) {
        // Validate input
        if (hours <= 0) {
            // FIXME: Consider throwing an IllegalArgumentException instead of defaulting
            hours = 1; // Default to 1 hour if invalid input
        }
        
        // Get metrics by type for performance indicators
        List<SystemMetric> cpuMetrics = systemHealthRepository.findMetricsByType("CPU_USAGE");
        List<SystemMetric> memoryMetrics = systemHealthRepository.findMetricsByType("MEMORY_USAGE");
        List<SystemMetric> responseTimeMetrics = systemHealthRepository.findMetricsByType("RESPONSE_TIME");
        
        // Filter metrics by time window (last specified hours)
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);
        
        // Process and convert to DTOs
        List<PerformanceMetricDto> performanceMetrics = new ArrayList<>();
        
        // TODO: Implement more efficient aggregation logic to handle large datasets
        // Process CPU metrics
        processMetrics(cpuMetrics, cutoffTime, "CPU_USAGE", performanceMetrics);
        
        // Process memory metrics
        processMetrics(memoryMetrics, cutoffTime, "MEMORY_USAGE", performanceMetrics);
        
        // Process response time metrics
        processMetrics(responseTimeMetrics, cutoffTime, "RESPONSE_TIME", performanceMetrics);
        
        return performanceMetrics;
    }

    /**
     * Retrieves error rate metrics within the specified date range
     * @param startDate Start date for the metrics
     * @param endDate End date for the metrics
     * @return Error rate metrics data
     */
    public ErrorRateDto getErrorRateMetrics(LocalDateTime startDate, LocalDateTime endDate) {
        // Validate input dates
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            // FIXME: Consider proper exception handling for invalid date ranges
            startDate = LocalDateTime.now().minusDays(1);
            endDate = LocalDateTime.now();
        }
        
        // Retrieve error rate data from repository
        List<Object[]> errorRateData = systemHealthRepository.findErrorRateMetrics(startDate, endDate);
        
        // Process error rate data
        ErrorRateDto errorRateDto = new ErrorRateDto();
        errorRateDto.setStartDate(startDate);
        errorRateDto.setEndDate(endDate);
        
        // Extract and process error rates
        Map<String, Double> errorRatesByEndpoint = processErrorRates(errorRateData);
        errorRateDto.setErrorRatesByEndpoint(errorRatesByEndpoint);
        
        // Calculate overall error rate
        double overallErrorRate = errorRatesByEndpoint.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        
        errorRateDto.setOverallErrorRate(overallErrorRate);
        return errorRateDto;
    }

    /**
     * Retrieves list of current system alerts and warnings
     * @return List of system alerts
     */
    public List<SystemAlertDto> getSystemAlerts() {
        // Retrieve latest metrics to analyze for potential alerts
        List<SystemMetric> latestMetrics = systemHealthRepository.findLatestMetrics(20);
        
        List<SystemAlertDto> alerts = new ArrayList<>();
        
        // Check for high CPU usage alert
        checkResourceAlert(latestMetrics, "CPU_USAGE", 90.0, "HIGH_CPU_USAGE", 
                "CPU usage exceeds 90%", "Critical", alerts);
        
        // Check for high memory usage alert
        checkResourceAlert(latestMetrics, "MEMORY_USAGE", 85.0, "HIGH_MEMORY_USAGE", 
                "Memory usage exceeds 85%", "Warning", alerts);
        
        // Check for high disk usage alert
        checkResourceAlert(latestMetrics, "DISK_USAGE", 90.0, "HIGH_DISK_USAGE", 
                "Disk usage exceeds 90%", "Warning", alerts);
        
        // Check for slow response time alert
        double avgResponseTime = systemHealthRepository.findAverageResponseTime(1);
        if (avgResponseTime > 2000) { // 2000ms threshold
            SystemAlertDto alert = new SystemAlertDto();
            alert.setAlertId("SLOW_RESPONSE_TIME");
            alert.setMessage("Average response time exceeds 2000ms");
            alert.setSeverity("Warning");
            alert.setTimestamp(LocalDateTime.now());
            alerts.add(alert);
        }
        
        // TODO: Add additional alert checks based on other metrics or error rates
        
        return alerts;
    }

    /**
     * Extracts a specific metric value from a list of system metrics
     * @param metrics List of system metrics
     * @param metricType Type of metric to extract
     * @return Average value of the specified metric type
     */
    private double extractMetricValue(List<SystemMetric> metrics, String metricType) {
        return metrics.stream()
                .filter(metric -> metricType.equals(metric.getMetricType()))
                .mapToDouble(SystemMetric::getValue)
                .average()
                .orElse(0.0);
    }

    /**
     * Calculates the overall health status based on system metrics
     * @param cpuUsage CPU usage percentage
     * @param memoryUsage Memory usage percentage
     * @param diskUsage Disk usage percentage
     * @param responseTime Average response time
     * @return Health status string (GOOD, WARNING, CRITICAL)
     */
    private String calculateHealthStatus(double cpuUsage, double memoryUsage, double diskUsage, double responseTime) {
        // Logic to determine system health based on thresholds
        if (cpuUsage > 90 || memoryUsage > 90 || diskUsage > 95 || responseTime > 5000) {
            return "CRITICAL";
        } else if (cpuUsage > 70 || memoryUsage > 70 || diskUsage > 80 || responseTime > 2000) {
            return "WARNING";
        } else {
            return "GOOD";
        }
    }

    /**
     * Processes metrics of a specific type and adds them to the result list
     * @param metrics List of metrics to process
     * @param cutoffTime Cutoff time for filtering
     * @param metricType Type of metric
     * @param result List to add processed metrics to
     */
    private void processMetrics(List<SystemMetric> metrics, LocalDateTime cutoffTime, 
                               String metricType, List<PerformanceMetricDto> result) {
        metrics.stream()
                .filter(metric -> metric.getTimestamp().isAfter(cutoffTime))
                .forEach(metric -> {
                    PerformanceMetricDto dto = new PerformanceMetricDto();
                    dto.setMetricType(metricType);
                    dto.setValue(metric.getValue());
                    dto.setTimestamp(metric.getTimestamp());
                    result.add(dto);
                });
    }

    /**
     * Processes error rate data from database query
     * @param errorRateData Raw error rate data
     * @return Map of error rates by endpoint
     */
    private Map<String, Double> processErrorRates(List<Object[]> errorRateData) {
        // Transform raw data into a map of endpoint -> error rate
        return errorRateData.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],  // endpoint name
                        row -> (Double) row[1],  // error rate
                        (existing, replacement) -> existing  // In case of duplicate keys
                ));
    }

    /**
     * Checks if a resource metric exceeds threshold and creates an alert
     * @param metrics List of metrics to check
     * @param metricType Type of metric to check
     * @param threshold Threshold value
     * @param alertId ID for the alert
     * @param message Alert message
     * @param severity Alert severity
     * @param alerts List to add alerts to
     */
    private void checkResourceAlert(List<SystemMetric> metrics, String metricType, 
                                  double threshold, String alertId, String message,
                                  String severity, List<SystemAlertDto> alerts) {
        double value = extractMetricValue(metrics, metricType);
        if (value > threshold) {
            SystemAlertDto alert = new SystemAlertDto();
            alert.setAlertId(alertId);
            alert.setMessage(message);
            alert.setSeverity(severity);
            alert.setTimestamp(LocalDateTime.now());
            alerts.add(alert);
        }
    }
}