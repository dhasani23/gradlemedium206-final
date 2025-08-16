package com.gradlemedium206.admindashboard.repository;

import com.gradlemedium206.admindashboard.entity.SystemMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for system health data access providing performance metrics
 * and system monitoring queries. This repository allows retrieving system
 * performance data for real-time monitoring and historical analysis.
 *
 * @author GradleMedium206 Team
 */
@Repository
public interface SystemHealthRepository extends JpaRepository<SystemMetric, Long> {

    /**
     * Finds the latest system metrics up to the specified limit, ordered by timestamp.
     *
     * @param limit Maximum number of metrics to return
     * @return List of latest system metrics
     */
    @Query("SELECT m FROM SystemMetric m ORDER BY m.timestamp DESC")
    List<SystemMetric> findLatestMetrics(@Param("limit") int limit);

    /**
     * Finds metrics filtered by their type (e.g., CPU, Memory, Disk, Network).
     *
     * @param metricType The type of metric to filter by
     * @return List of metrics of the specified type
     */
    @Query("SELECT m FROM SystemMetric m WHERE m.metricType = :metricType ORDER BY m.timestamp DESC")
    List<SystemMetric> findMetricsByType(@Param("metricType") String metricType);

    /**
     * Calculates and returns average response time over the last specified hours.
     *
     * @param hours Number of hours to look back
     * @return Average response time value
     */
    @Query("SELECT AVG(m.metricValue) FROM SystemMetric m WHERE m.metricType = 'RESPONSE_TIME' " +
           "AND m.timestamp >= :startTime")
    Double findAverageResponseTime(@Param("startTime") LocalDateTime startTime);

    /**
     * Default implementation that calculates the time range based on hours parameter
     *
     * @param hours Number of hours to look back
     * @return Average response time value
     */
    default Double findAverageResponseTime(int hours) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return findAverageResponseTime(startTime);
    }

    /**
     * Finds error rate metrics within the specified date range.
     * Returns array of [timestamp, error_rate] pairs.
     *
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of Object arrays containing timestamp and error rate
     */
    @Query("SELECT m.timestamp, m.metricValue FROM SystemMetric m " +
           "WHERE m.metricType = 'ERROR_RATE' " +
           "AND m.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY m.timestamp ASC")
    List<Object[]> findErrorRateMetrics(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate);

    /**
     * Finds all metrics for a specific component within a time range.
     * 
     * @param componentName The name of the component
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of metrics for the specified component
     */
    @Query("SELECT m FROM SystemMetric m " +
           "WHERE m.componentName = :componentName " +
           "AND m.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY m.timestamp ASC")
    List<SystemMetric> findMetricsByComponent(@Param("componentName") String componentName,
                                             @Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);

    /**
     * Finds system metrics with critical or warning status.
     *
     * @return List of metrics with alert status
     */
    @Query("SELECT m FROM SystemMetric m " +
           "WHERE m.status IN ('ERROR', 'WARNING') " +
           "ORDER BY m.timestamp DESC")
    List<SystemMetric> findAlertMetrics();

    /**
     * Calculates overall system health score based on recent metrics.
     * 
     * @param hoursBack Number of hours to analyze
     * @return A health score between 0.0 and 1.0
     */
    @Query(value = "SELECT AVG(CASE " +
                  "WHEN m.status = 'OK' THEN 1.0 " +
                  "WHEN m.status = 'WARNING' THEN 0.5 " +
                  "ELSE 0.0 END) " +
                  "FROM SystemMetric m " +
                  "WHERE m.timestamp >= :startTime")
    Double calculateHealthScore(@Param("startTime") LocalDateTime startTime);
    
    /**
     * Default implementation that calculates the time range based on hours parameter
     * 
     * @param hours Number of hours to look back
     * @return A health score between 0.0 and 1.0
     */
    default Double calculateHealthScore(int hours) {
        // FIXME: Adjust calculation algorithm based on production metrics behavior
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return calculateHealthScore(startTime);
    }
}