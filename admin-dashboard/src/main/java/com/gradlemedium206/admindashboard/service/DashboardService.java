package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.DashboardSummaryDto;
import com.gradlemedium206.admindashboard.dto.OrderTrendDto;
import com.gradlemedium206.admindashboard.dto.RevenueMetricsDto;
import com.gradlemedium206.admindashboard.dto.SystemOverviewDto;
import com.gradlemedium206.admindashboard.entity.DashboardMetric;
import com.gradlemedium206.admindashboard.repository.DashboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service layer for dashboard operations providing summary statistics and KPI calculations.
 * This service processes data from various repositories to generate meaningful dashboard metrics
 * and KPIs for the admin dashboard.
 *
 * @author GradleMedium206 Team
 */
@Service
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);
    
    private final DashboardRepository dashboardRepository;

    /**
     * Constructor injection for repository dependency
     *
     * @param dashboardRepository Repository for dashboard data access
     */
    @Autowired
    public DashboardService(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    /**
     * Returns comprehensive dashboard summary with key metrics and KPIs.
     * This method aggregates various statistics from the system to provide
     * a complete overview of the business operations.
     *
     * @return DashboardSummaryDto containing summary statistics and KPIs
     */
    public DashboardSummaryDto getDashboardSummary() {
        logger.info("Generating comprehensive dashboard summary");
        
        try {
            DashboardSummaryDto summary = new DashboardSummaryDto();
            
            // Fetch basic statistics
            Long totalUsers = dashboardRepository.findTotalUsers();
            Long totalProducts = dashboardRepository.findTotalProducts();
            Long totalOrders = dashboardRepository.findTotalOrders();
            BigDecimal totalRevenue = dashboardRepository.findTotalRevenue();
            
            // Set summary data
            summary.setTotalUsers(totalUsers);
            summary.setTotalProducts(totalProducts);
            summary.setTotalOrders(totalOrders);
            summary.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
            
            // Calculate average order value
            if (totalOrders != null && totalOrders > 0 && totalRevenue != null) {
                BigDecimal averageOrderValue = totalRevenue.divide(
                    new BigDecimal(totalOrders), 2, RoundingMode.HALF_UP);
                summary.setAverageOrderValue(averageOrderValue);
            } else {
                summary.setAverageOrderValue(BigDecimal.ZERO);
            }
            
            // Get trends for last 30 days
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(30);
            List<OrderTrendDto> orderTrends = getOrderTrends(30);
            summary.setRecentOrderTrends(orderTrends);
            
            // Get revenue metrics for the same period
            RevenueMetricsDto revenueMetrics = getRevenueMetrics(startDate, endDate);
            summary.setRevenueMetrics(revenueMetrics);
            
            // Get system overview
            SystemOverviewDto systemOverview = getSystemOverview();
            summary.setSystemOverview(systemOverview);
            
            return summary;
        } catch (Exception e) {
            logger.error("Error generating dashboard summary", e);
            throw new RuntimeException("Failed to generate dashboard summary", e);
        }
    }

    /**
     * Returns revenue metrics for the specified date range.
     * This method calculates various revenue-related metrics such as
     * total revenue, average daily revenue, and growth rates.
     *
     * @param startDate Start date of the period to analyze
     * @param endDate End date of the period to analyze
     * @return RevenueMetricsDto containing revenue metrics
     */
    public RevenueMetricsDto getRevenueMetrics(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Calculating revenue metrics between {} and {}", startDate, endDate);
        
        try {
            RevenueMetricsDto metrics = new RevenueMetricsDto();
            
            // Set date range
            metrics.setStartDate(startDate);
            metrics.setEndDate(endDate);
            
            // Calculate days in the period
            long daysInPeriod = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate()) + 1;
            metrics.setDaysInPeriod((int) daysInPeriod);
            
            // Get daily order counts to calculate daily revenue
            List<Object[]> dailyOrderCounts = dashboardRepository.findDailyOrdersCount(startDate, endDate);
            
            // Calculate total revenue for the period
            BigDecimal totalRevenue = BigDecimal.ZERO;
            Map<LocalDate, BigDecimal> dailyRevenue = new HashMap<>();
            
            // Process daily order data
            for (Object[] row : dailyOrderCounts) {
                LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
                Long count = ((Number) row[1]).longValue();
                
                // This is a simplified calculation - in a real system we would get actual order values
                // FIXME: Replace with actual daily revenue calculation when data is available
                BigDecimal dailyValue = estimateDailyRevenue(date, count);
                dailyRevenue.put(date, dailyValue);
                totalRevenue = totalRevenue.add(dailyValue);
            }
            
            metrics.setTotalRevenue(totalRevenue);
            metrics.setDailyRevenue(dailyRevenue);
            
            // Calculate average daily revenue
            if (daysInPeriod > 0) {
                BigDecimal avgDailyRevenue = totalRevenue.divide(
                    new BigDecimal(daysInPeriod), 2, RoundingMode.HALF_UP);
                metrics.setAverageDailyRevenue(avgDailyRevenue);
            }
            
            // Calculate growth metrics (comparing with previous period of same length)
            calculateGrowthMetrics(metrics, startDate, endDate);
            
            return metrics;
        } catch (Exception e) {
            logger.error("Error calculating revenue metrics", e);
            throw new RuntimeException("Failed to calculate revenue metrics", e);
        }
    }

    /**
     * Returns order trends for the last specified number of days.
     * This method provides daily order counts and trends for analysis.
     *
     * @param days Number of days to include in the trend analysis
     * @return List of OrderTrendDto objects containing daily order trends
     */
    public List<OrderTrendDto> getOrderTrends(int days) {
        logger.info("Generating order trends for last {} days", days);
        
        try {
            // Calculate date range
            LocalDateTime endDate = LocalDateTime.now();
            LocalDateTime startDate = endDate.minusDays(days);
            
            // Get daily order counts
            List<Object[]> dailyOrderCounts = dashboardRepository.findDailyOrdersCount(startDate, endDate);
            
            // Convert to DTOs
            List<OrderTrendDto> trends = new ArrayList<>();
            
            for (Object[] row : dailyOrderCounts) {
                OrderTrendDto trend = new OrderTrendDto();
                trend.setDate(((java.sql.Date) row[0]).toLocalDate());
                trend.setOrderCount(((Number) row[1]).longValue());
                
                // Calculate average order value (simplified implementation)
                // TODO: Implement actual average order value calculation based on real data
                trend.setAverageOrderValue(estimateAverageOrderValue(trend.getDate(), trend.getOrderCount()));
                
                trends.add(trend);
            }
            
            // Fill in missing dates with zero values
            fillMissingDates(trends, startDate.toLocalDate(), endDate.toLocalDate());
            
            return trends;
        } catch (Exception e) {
            logger.error("Error generating order trends", e);
            throw new RuntimeException("Failed to generate order trends", e);
        }
    }

    /**
     * Returns system overview with key statistics and health indicators.
     * This method gathers various system metrics to provide a comprehensive
     * overview of the system's health and performance.
     *
     * @return SystemOverviewDto containing system health metrics
     */
    public SystemOverviewDto getSystemOverview() {
        logger.info("Generating system overview");
        
        try {
            SystemOverviewDto overview = new SystemOverviewDto();
            
            // Set basic system information
            overview.setTimestamp(LocalDateTime.now());
            
            // TODO: Implement real system metrics collection from Spring Actuator
            // For now, using placeholder values
            overview.setCpuUsage(35.5);
            overview.setMemoryUsage(42.7);
            overview.setDiskUsage(67.2);
            
            // Set application health indicators
            Map<String, String> healthIndicators = new HashMap<>();
            healthIndicators.put("Database", "UP");
            healthIndicators.put("Payment Service", "UP");
            healthIndicators.put("Email Service", "UP");
            healthIndicators.put("Cache", "UP");
            overview.setHealthIndicators(healthIndicators);
            
            // Set active sessions count (placeholder)
            overview.setActiveSessions(125L);
            
            // Set average response time (placeholder in ms)
            overview.setAverageResponseTime(78.5);
            
            return overview;
        } catch (Exception e) {
            logger.error("Error generating system overview", e);
            throw new RuntimeException("Failed to generate system overview", e);
        }
    }
    
    /**
     * Calculates growth metrics by comparing current period with previous period.
     * 
     * @param metrics The RevenueMetricsDto to update with growth information
     * @param currentStartDate Start date of current period
     * @param currentEndDate End date of current period
     */
    private void calculateGrowthMetrics(RevenueMetricsDto metrics, 
                                        LocalDateTime currentStartDate, 
                                        LocalDateTime currentEndDate) {
        // Calculate the same length previous period
        long daysInPeriod = ChronoUnit.DAYS.between(currentStartDate.toLocalDate(), 
                                                    currentEndDate.toLocalDate());
        LocalDateTime previousStartDate = currentStartDate.minusDays(daysInPeriod + 1);
        LocalDateTime previousEndDate = currentEndDate.minusDays(daysInPeriod + 1);
        
        // Get previous period revenue (simplified)
        // FIXME: Implement proper comparison with previous period when historical data is available
        BigDecimal previousRevenue = estimatePreviousPeriodRevenue(previousStartDate, previousEndDate);
        metrics.setPreviousPeriodRevenue(previousRevenue);
        
        // Calculate growth percentage
        if (previousRevenue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal growth = metrics.getTotalRevenue().subtract(previousRevenue)
                                      .multiply(new BigDecimal(100))
                                      .divide(previousRevenue, 2, RoundingMode.HALF_UP);
            metrics.setGrowthPercentage(growth);
        }
    }
    
    /**
     * Fills in any missing dates in the trend data with zero values.
     * 
     * @param trends The list of trend DTOs to process
     * @param startDate The start date of the period
     * @param endDate The end date of the period
     */
    private void fillMissingDates(List<OrderTrendDto> trends, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, OrderTrendDto> trendMap = new HashMap<>();
        
        // Create map of existing dates
        for (OrderTrendDto trend : trends) {
            trendMap.put(trend.getDate(), trend);
        }
        
        // Check for missing dates and fill them in
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            if (!trendMap.containsKey(date)) {
                OrderTrendDto emptyTrend = new OrderTrendDto();
                emptyTrend.setDate(date);
                emptyTrend.setOrderCount(0L);
                emptyTrend.setAverageOrderValue(BigDecimal.ZERO);
                trends.add(emptyTrend);
            }
            date = date.plusDays(1);
        }
        
        // Sort by date
        trends.sort((a, b) -> a.getDate().compareTo(b.getDate()));
    }
    
    /**
     * Estimates daily revenue based on order count.
     * This is a temporary implementation until actual revenue data is available.
     * 
     * @param date The date
     * @param orderCount The number of orders on that date
     * @return Estimated daily revenue
     */
    private BigDecimal estimateDailyRevenue(LocalDate date, Long orderCount) {
        // FIXME: Replace with actual revenue data when available
        BigDecimal avgOrderValue = new BigDecimal("45.00");
        return avgOrderValue.multiply(new BigDecimal(orderCount));
    }
    
    /**
     * Estimates average order value for a given date.
     * This is a temporary implementation until actual order value data is available.
     * 
     * @param date The date
     * @param orderCount The number of orders on that date
     * @return Estimated average order value
     */
    private BigDecimal estimateAverageOrderValue(LocalDate date, Long orderCount) {
        // TODO: Implement based on actual order data
        // For now, returning a fixed value with small variation based on day of week
        BigDecimal baseValue = new BigDecimal("45.00");
        int dayOfWeek = date.getDayOfWeek().getValue();
        
        // Weekend orders tend to be larger
        if (dayOfWeek >= 6) {
            return baseValue.multiply(new BigDecimal("1.15"));
        }
        
        return baseValue;
    }
    
    /**
     * Estimates revenue for a previous period.
     * This is a temporary implementation until historical data is available.
     * 
     * @param startDate Start date of the previous period
     * @param endDate End date of the previous period
     * @return Estimated previous period revenue
     */
    private BigDecimal estimatePreviousPeriodRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        // FIXME: Implement proper historical data lookup when available
        // For now, return a value that's ~10% less than current period on average
        BigDecimal currentPeriodRevenue = BigDecimal.ZERO;
        
        try {
            List<Object[]> dailyOrderCounts = dashboardRepository.findDailyOrdersCount(startDate, endDate);
            
            for (Object[] row : dailyOrderCounts) {
                LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
                Long count = ((Number) row[1]).longValue();
                BigDecimal dailyValue = estimateDailyRevenue(date, count);
                currentPeriodRevenue = currentPeriodRevenue.add(dailyValue);
            }
        } catch (Exception e) {
            logger.warn("Error fetching previous period data, using estimated value", e);
            // If we can't get real data, just return a placeholder value
            return new BigDecimal("40000.00");
        }
        
        return currentPeriodRevenue;
    }
}