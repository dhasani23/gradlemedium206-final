package com.gradlemedium206.paymentgateway.service;

import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;
import com.gradlemedium206.paymentgateway.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for generating payment analytics, reports, and business intelligence with comprehensive metrics.
 * This service provides various methods for analyzing payment data, generating reports, calculating metrics,
 * and providing insights into payment processing performance and revenue trends.
 */
@Service
public class PaymentAnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentAnalyticsService.class);
    
    private final PaymentRepository paymentRepository;
    
    @Autowired
    public PaymentAnalyticsService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }
    
    /**
     * Generates a comprehensive payment analytics report for the specified date range.
     * The report includes transaction counts, success rates, volume by payment method,
     * average transaction value, and daily/weekly trends.
     *
     * @param startDate The start date of the reporting period
     * @param endDate The end date of the reporting period
     * @return PaymentReport containing detailed payment analytics
     */
    public PaymentReport generatePaymentReport(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Generating payment report for period: {} to {}", startDate, endDate);
        
        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        
        if (payments.isEmpty()) {
            logger.warn("No payment data found for the specified period");
            return createEmptyReport(startDate, endDate);
        }
        
        // Calculate total transaction count and value
        int totalTransactions = payments.size();
        BigDecimal totalAmount = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate success rate
        long successfulTransactions = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .count();
        double successRate = (double) successfulTransactions / totalTransactions * 100.0;
        
        // Calculate volume by payment method
        Map<PaymentMethod, BigDecimal> volumeByMethod = new HashMap<>();
        Map<PaymentMethod, Integer> countByMethod = new HashMap<>();
        
        for (Payment payment : payments) {
            PaymentMethod method = payment.getPaymentMethod();
            volumeByMethod.putIfAbsent(method, BigDecimal.ZERO);
            countByMethod.putIfAbsent(method, 0);
            
            volumeByMethod.put(method, volumeByMethod.get(method).add(payment.getAmount()));
            countByMethod.put(method, countByMethod.get(method) + 1);
        }
        
        // Calculate daily trends
        Map<LocalDate, BigDecimal> dailyVolume = new HashMap<>();
        for (Payment payment : payments) {
            LocalDate date = payment.getCreatedAt().toLocalDate();
            dailyVolume.putIfAbsent(date, BigDecimal.ZERO);
            dailyVolume.put(date, dailyVolume.get(date).add(payment.getAmount()));
        }
        
        // Calculate average transaction value
        BigDecimal averageTransactionValue = totalTransactions > 0 
                ? totalAmount.divide(new BigDecimal(totalTransactions), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        // Build the report
        PaymentReport report = new PaymentReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalTransactions(totalTransactions);
        report.setTotalAmount(totalAmount);
        report.setSuccessfulTransactions((int) successfulTransactions);
        report.setSuccessRate(successRate);
        report.setVolumeByPaymentMethod(volumeByMethod);
        report.setCountByPaymentMethod(countByMethod);
        report.setDailyVolume(dailyVolume);
        report.setAverageTransactionValue(averageTransactionValue);
        
        logger.info("Payment report generated successfully with {} transactions", totalTransactions);
        return report;
    }
    
    /**
     * Gets payment metrics for the specified period (daily, weekly, monthly, yearly).
     * Aggregates key payment metrics such as transaction count, volume, success rate,
     * and failure rate for the specified time period.
     *
     * @param period String representing the period type (daily, weekly, monthly, yearly)
     * @return PaymentMetrics containing aggregated metrics for the period
     */
    public PaymentMetrics getPaymentMetrics(String period) {
        logger.info("Getting payment metrics for period: {}", period);
        
        LocalDateTime startDate;
        LocalDateTime endDate = LocalDateTime.now();
        String periodLabel;
        
        // Determine date range based on period
        switch (period.toLowerCase()) {
            case "daily":
                startDate = endDate.truncatedTo(ChronoUnit.DAYS);
                periodLabel = "Today";
                break;
            case "weekly":
                startDate = endDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                        .truncatedTo(ChronoUnit.DAYS);
                periodLabel = "This Week";
                break;
            case "monthly":
                startDate = endDate.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
                periodLabel = "This Month";
                break;
            case "yearly":
                startDate = endDate.withDayOfYear(1).truncatedTo(ChronoUnit.DAYS);
                periodLabel = "This Year";
                break;
            default:
                // Default to last 30 days if period is not recognized
                startDate = endDate.minusDays(30).truncatedTo(ChronoUnit.DAYS);
                periodLabel = "Last 30 Days";
                logger.warn("Unknown period '{}', defaulting to last 30 days", period);
                break;
        }
        
        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        
        // Calculate metrics
        int totalCount = payments.size();
        BigDecimal totalVolume = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long successCount = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .count();
        
        long failureCount = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.FAILED)
                .count();
        
        double successRate = totalCount > 0 ? (double) successCount / totalCount * 100.0 : 0.0;
        double failureRate = totalCount > 0 ? (double) failureCount / totalCount * 100.0 : 0.0;
        
        // Calculate growth compared to previous period
        LocalDateTime previousPeriodStart = getPreviousPeriodStart(startDate, period.toLowerCase());
        LocalDateTime previousPeriodEnd = startDate.minusNanos(1);
        
        List<Payment> previousPayments = paymentRepository.findPaymentsByDateRange(previousPeriodStart, previousPeriodEnd);
        
        int previousCount = previousPayments.size();
        BigDecimal previousVolume = previousPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        double countGrowth = previousCount > 0 
                ? ((double) totalCount - previousCount) / previousCount * 100.0 
                : (totalCount > 0 ? 100.0 : 0.0);
        
        double volumeGrowth = previousVolume.compareTo(BigDecimal.ZERO) > 0
                ? (totalVolume.subtract(previousVolume)).divide(previousVolume, 4, RoundingMode.HALF_UP)
                  .multiply(new BigDecimal(100)).doubleValue()
                : (totalVolume.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0);
        
        // Create and return metrics
        PaymentMetrics metrics = new PaymentMetrics();
        metrics.setPeriod(periodLabel);
        metrics.setTotalCount(totalCount);
        metrics.setTotalVolume(totalVolume);
        metrics.setSuccessCount((int) successCount);
        metrics.setFailureCount((int) failureCount);
        metrics.setSuccessRate(successRate);
        metrics.setFailureRate(failureRate);
        metrics.setCountGrowth(countGrowth);
        metrics.setVolumeGrowth(volumeGrowth);
        metrics.setStartDate(startDate);
        metrics.setEndDate(endDate);
        
        logger.info("Payment metrics generated for period: {}", periodLabel);
        return metrics;
    }
    
    /**
     * Calculates the success rate of payments processed by a specific payment provider.
     * Success rate is defined as the percentage of payments with COMPLETED status
     * out of all payment attempts processed by the provider.
     *
     * @param provider The name of the payment provider (e.g., "Stripe", "PayPal")
     * @return Double representing the success rate percentage
     */
    public Double getSuccessRate(String provider) {
        logger.info("Calculating success rate for provider: {}", provider);
        
        // Get all payments for the provider in the last 30 days for a reasonable sample size
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        
        // Filter payments by provider
        List<Payment> providerPayments = payments.stream()
                .filter(p -> provider.equalsIgnoreCase(p.getProviderName()))
                .collect(Collectors.toList());
        
        if (providerPayments.isEmpty()) {
            logger.warn("No payment data found for provider: {}", provider);
            return 0.0;
        }
        
        // Calculate success rate
        long totalCount = providerPayments.size();
        long successCount = providerPayments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .count();
        
        double successRate = (double) successCount / totalCount * 100.0;
        
        logger.info("Success rate for provider {}: {}%", provider, String.format("%.2f", successRate));
        return successRate;
    }
    
    /**
     * Gets revenue analytics for the specified timeframe, breaking down revenue by various 
     * dimensions such as payment method, currency, time periods, and geographic regions.
     *
     * @param timeframe String representing the timeframe (daily, weekly, monthly, yearly)
     * @return RevenueAnalytics containing detailed revenue breakdown and trends
     */
    public RevenueAnalytics getRevenueAnalytics(String timeframe) {
        logger.info("Generating revenue analytics for timeframe: {}", timeframe);
        
        // Determine date range based on timeframe
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate;
        int dataPoints;
        String groupingFormat;
        
        switch (timeframe.toLowerCase()) {
            case "daily":
                startDate = endDate.minusDays(7);
                dataPoints = 7;  // Last 7 days
                groupingFormat = "yyyy-MM-dd";
                break;
            case "weekly":
                startDate = endDate.minusWeeks(12);
                dataPoints = 12;  // Last 12 weeks
                groupingFormat = "w-yyyy"; // Week of year
                break;
            case "monthly":
                startDate = endDate.minusMonths(12);
                dataPoints = 12;  // Last 12 months
                groupingFormat = "MMM yyyy";
                break;
            case "yearly":
                startDate = endDate.minusYears(5);
                dataPoints = 5;   // Last 5 years
                groupingFormat = "yyyy";
                break;
            default:
                // Default to last 30 days
                startDate = endDate.minusDays(30);
                dataPoints = 30;
                groupingFormat = "yyyy-MM-dd";
                logger.warn("Unknown timeframe '{}', defaulting to daily for last 30 days", timeframe);
                break;
        }
        
        List<Payment> payments = paymentRepository.findPaymentsByDateRange(startDate, endDate);
        
        if (payments.isEmpty()) {
            logger.warn("No payment data found for the specified timeframe");
            return createEmptyRevenueAnalytics(timeframe, startDate, endDate);
        }
        
        // Group by time periods
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(groupingFormat);
        Map<String, BigDecimal> revenueByTimePeriod = new HashMap<>();
        
        // Group by payment method
        Map<PaymentMethod, BigDecimal> revenueByPaymentMethod = new HashMap<>();
        
        // Group by currency
        Map<String, BigDecimal> revenueByCurrency = new HashMap<>();
        
        // Process payments for analytics
        for (Payment payment : payments) {
            // Only include completed payments in revenue calculations
            if (payment.getStatus() != PaymentStatus.COMPLETED) {
                continue;
            }
            
            // Add to time period breakdown
            String timePeriod = payment.getCreatedAt().format(formatter);
            revenueByTimePeriod.putIfAbsent(timePeriod, BigDecimal.ZERO);
            revenueByTimePeriod.put(timePeriod, 
                    revenueByTimePeriod.get(timePeriod).add(payment.getAmount()));
            
            // Add to payment method breakdown
            PaymentMethod method = payment.getPaymentMethod();
            revenueByPaymentMethod.putIfAbsent(method, BigDecimal.ZERO);
            revenueByPaymentMethod.put(method,
                    revenueByPaymentMethod.get(method).add(payment.getAmount()));
            
            // Add to currency breakdown
            String currency = payment.getCurrency();
            revenueByCurrency.putIfAbsent(currency, BigDecimal.ZERO);
            revenueByCurrency.put(currency,
                    revenueByCurrency.get(currency).add(payment.getAmount()));
        }
        
        // Calculate total revenue
        BigDecimal totalRevenue = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Build revenue analytics
        RevenueAnalytics analytics = new RevenueAnalytics();
        analytics.setTimeframe(timeframe);
        analytics.setStartDate(startDate);
        analytics.setEndDate(endDate);
        analytics.setTotalRevenue(totalRevenue);
        analytics.setRevenueByTimePeriod(revenueByTimePeriod);
        analytics.setRevenueByPaymentMethod(revenueByPaymentMethod);
        analytics.setRevenueByCurrency(revenueByCurrency);
        
        // Calculate revenue trend (percentage change)
        if ("daily".equalsIgnoreCase(timeframe) || "weekly".equalsIgnoreCase(timeframe)) {
            calculateShortTermTrend(analytics, startDate, endDate);
        } else {
            calculateLongTermTrend(analytics, timeframe);
        }
        
        logger.info("Revenue analytics generated for timeframe: {}", timeframe);
        return analytics;
    }
    
    /**
     * Calculates short-term revenue trends (daily/weekly) by comparing consecutive periods
     */
    private void calculateShortTermTrend(RevenueAnalytics analytics, LocalDateTime startDate, LocalDateTime endDate) {
        // Calculate mid-point to divide the time period in half
        LocalDateTime midPoint = startDate.plus(
                ChronoUnit.SECONDS.between(startDate, endDate) / 2, ChronoUnit.SECONDS);
        
        // Calculate revenue in first half
        List<Payment> firstHalfPayments = paymentRepository.findPaymentsByDateRange(startDate, midPoint);
        BigDecimal firstHalfRevenue = firstHalfPayments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate revenue in second half
        List<Payment> secondHalfPayments = paymentRepository.findPaymentsByDateRange(midPoint, endDate);
        BigDecimal secondHalfRevenue = secondHalfPayments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate percentage change
        double trend = 0.0;
        if (firstHalfRevenue.compareTo(BigDecimal.ZERO) > 0) {
            trend = (secondHalfRevenue.subtract(firstHalfRevenue))
                    .divide(firstHalfRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100)).doubleValue();
        } else if (secondHalfRevenue.compareTo(BigDecimal.ZERO) > 0) {
            trend = 100.0; // If first half was zero but second half has revenue, that's 100% growth
        }
        
        analytics.setTrend(trend);
    }
    
    /**
     * Calculates long-term revenue trends (monthly/yearly) by comparing with previous equivalent period
     */
    private void calculateLongTermTrend(RevenueAnalytics analytics, String timeframe) {
        LocalDateTime currentEnd = LocalDateTime.now();
        LocalDateTime currentStart;
        LocalDateTime previousStart;
        LocalDateTime previousEnd;
        
        // Set up appropriate time periods based on timeframe
        if ("monthly".equalsIgnoreCase(timeframe)) {
            currentStart = currentEnd.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
            previousEnd = currentStart.minusNanos(1);
            previousStart = previousEnd.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
        } else { // yearly
            currentStart = currentEnd.withDayOfYear(1).truncatedTo(ChronoUnit.DAYS);
            previousEnd = currentStart.minusNanos(1);
            previousStart = previousEnd.withDayOfYear(1).truncatedTo(ChronoUnit.DAYS);
        }
        
        // Calculate current period revenue
        List<Payment> currentPayments = paymentRepository.findPaymentsByDateRange(currentStart, currentEnd);
        BigDecimal currentRevenue = currentPayments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate previous period revenue
        List<Payment> previousPayments = paymentRepository.findPaymentsByDateRange(previousStart, previousEnd);
        BigDecimal previousRevenue = previousPayments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate percentage change
        double trend = 0.0;
        if (previousRevenue.compareTo(BigDecimal.ZERO) > 0) {
            trend = (currentRevenue.subtract(previousRevenue))
                    .divide(previousRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100)).doubleValue();
        } else if (currentRevenue.compareTo(BigDecimal.ZERO) > 0) {
            trend = 100.0; // If previous period was zero but current period has revenue
        }
        
        analytics.setTrend(trend);
        analytics.setPreviousPeriodRevenue(previousRevenue);
    }
    
    /**
     * Creates an empty payment report when no data is available
     */
    private PaymentReport createEmptyReport(LocalDateTime startDate, LocalDateTime endDate) {
        PaymentReport report = new PaymentReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalTransactions(0);
        report.setTotalAmount(BigDecimal.ZERO);
        report.setSuccessfulTransactions(0);
        report.setSuccessRate(0.0);
        report.setVolumeByPaymentMethod(new HashMap<>());
        report.setCountByPaymentMethod(new HashMap<>());
        report.setDailyVolume(new HashMap<>());
        report.setAverageTransactionValue(BigDecimal.ZERO);
        return report;
    }
    
    /**
     * Creates an empty revenue analytics object when no data is available
     */
    private RevenueAnalytics createEmptyRevenueAnalytics(String timeframe, LocalDateTime startDate, LocalDateTime endDate) {
        RevenueAnalytics analytics = new RevenueAnalytics();
        analytics.setTimeframe(timeframe);
        analytics.setStartDate(startDate);
        analytics.setEndDate(endDate);
        analytics.setTotalRevenue(BigDecimal.ZERO);
        analytics.setRevenueByTimePeriod(new HashMap<>());
        analytics.setRevenueByPaymentMethod(new HashMap<>());
        analytics.setRevenueByCurrency(new HashMap<>());
        analytics.setTrend(0.0);
        return analytics;
    }
    
    /**
     * Determines the start date for the previous period based on the current period
     */
    private LocalDateTime getPreviousPeriodStart(LocalDateTime currentPeriodStart, String period) {
        switch (period) {
            case "daily":
                return currentPeriodStart.minusDays(1);
            case "weekly":
                return currentPeriodStart.minusWeeks(1);
            case "monthly":
                return currentPeriodStart.minusMonths(1);
            case "yearly":
                return currentPeriodStart.minusYears(1);
            default:
                return currentPeriodStart.minusDays(30);
        }
    }
    
    /**
     * Helper method to format date as string for consistent date representation
     */
    private String formatDate(LocalDateTime date) {
        return date.format(DateTimeFormatter.ISO_DATE);
    }
    
    // DTO classes for analytics results
    
    /**
     * DTO representing payment metrics for a specific period
     */
    public static class PaymentMetrics {
        private String period;
        private int totalCount;
        private BigDecimal totalVolume;
        private int successCount;
        private int failureCount;
        private double successRate;
        private double failureRate;
        private double countGrowth;
        private double volumeGrowth;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        
        // Getters and setters
        public String getPeriod() { return period; }
        public void setPeriod(String period) { this.period = period; }
        
        public int getTotalCount() { return totalCount; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
        
        public BigDecimal getTotalVolume() { return totalVolume; }
        public void setTotalVolume(BigDecimal totalVolume) { this.totalVolume = totalVolume; }
        
        public int getSuccessCount() { return successCount; }
        public void setSuccessCount(int successCount) { this.successCount = successCount; }
        
        public int getFailureCount() { return failureCount; }
        public void setFailureCount(int failureCount) { this.failureCount = failureCount; }
        
        public double getSuccessRate() { return successRate; }
        public void setSuccessRate(double successRate) { this.successRate = successRate; }
        
        public double getFailureRate() { return failureRate; }
        public void setFailureRate(double failureRate) { this.failureRate = failureRate; }
        
        public double getCountGrowth() { return countGrowth; }
        public void setCountGrowth(double countGrowth) { this.countGrowth = countGrowth; }
        
        public double getVolumeGrowth() { return volumeGrowth; }
        public void setVolumeGrowth(double volumeGrowth) { this.volumeGrowth = volumeGrowth; }
        
        public LocalDateTime getStartDate() { return startDate; }
        public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
        
        public LocalDateTime getEndDate() { return endDate; }
        public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    }
    
    /**
     * DTO representing a detailed payment analytics report
     */
    public static class PaymentReport {
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private int totalTransactions;
        private BigDecimal totalAmount;
        private int successfulTransactions;
        private double successRate;
        private Map<PaymentMethod, BigDecimal> volumeByPaymentMethod;
        private Map<PaymentMethod, Integer> countByPaymentMethod;
        private Map<LocalDate, BigDecimal> dailyVolume;
        private BigDecimal averageTransactionValue;
        
        // Getters and setters
        public LocalDateTime getStartDate() { return startDate; }
        public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
        
        public LocalDateTime getEndDate() { return endDate; }
        public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
        
        public int getTotalTransactions() { return totalTransactions; }
        public void setTotalTransactions(int totalTransactions) { this.totalTransactions = totalTransactions; }
        
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        
        public int getSuccessfulTransactions() { return successfulTransactions; }
        public void setSuccessfulTransactions(int successfulTransactions) { 
            this.successfulTransactions = successfulTransactions; 
        }
        
        public double getSuccessRate() { return successRate; }
        public void setSuccessRate(double successRate) { this.successRate = successRate; }
        
        public Map<PaymentMethod, BigDecimal> getVolumeByPaymentMethod() { return volumeByPaymentMethod; }
        public void setVolumeByPaymentMethod(Map<PaymentMethod, BigDecimal> volumeByPaymentMethod) {
            this.volumeByPaymentMethod = volumeByPaymentMethod;
        }
        
        public Map<PaymentMethod, Integer> getCountByPaymentMethod() { return countByPaymentMethod; }
        public void setCountByPaymentMethod(Map<PaymentMethod, Integer> countByPaymentMethod) {
            this.countByPaymentMethod = countByPaymentMethod;
        }
        
        public Map<LocalDate, BigDecimal> getDailyVolume() { return dailyVolume; }
        public void setDailyVolume(Map<LocalDate, BigDecimal> dailyVolume) { 
            this.dailyVolume = dailyVolume; 
        }
        
        public BigDecimal getAverageTransactionValue() { return averageTransactionValue; }
        public void setAverageTransactionValue(BigDecimal averageTransactionValue) {
            this.averageTransactionValue = averageTransactionValue;
        }
    }
    
    /**
     * DTO representing revenue analytics and trends
     */
    public static class RevenueAnalytics {
        private String timeframe;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private BigDecimal totalRevenue;
        private Map<String, BigDecimal> revenueByTimePeriod;
        private Map<PaymentMethod, BigDecimal> revenueByPaymentMethod;
        private Map<String, BigDecimal> revenueByCurrency;
        private double trend;
        private BigDecimal previousPeriodRevenue;
        
        // Getters and setters
        public String getTimeframe() { return timeframe; }
        public void setTimeframe(String timeframe) { this.timeframe = timeframe; }
        
        public LocalDateTime getStartDate() { return startDate; }
        public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
        
        public LocalDateTime getEndDate() { return endDate; }
        public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
        
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
        
        public Map<String, BigDecimal> getRevenueByTimePeriod() { return revenueByTimePeriod; }
        public void setRevenueByTimePeriod(Map<String, BigDecimal> revenueByTimePeriod) {
            this.revenueByTimePeriod = revenueByTimePeriod;
        }
        
        public Map<PaymentMethod, BigDecimal> getRevenueByPaymentMethod() { return revenueByPaymentMethod; }
        public void setRevenueByPaymentMethod(Map<PaymentMethod, BigDecimal> revenueByPaymentMethod) {
            this.revenueByPaymentMethod = revenueByPaymentMethod;
        }
        
        public Map<String, BigDecimal> getRevenueByCurrency() { return revenueByCurrency; }
        public void setRevenueByCurrency(Map<String, BigDecimal> revenueByCurrency) {
            this.revenueByCurrency = revenueByCurrency;
        }
        
        public double getTrend() { return trend; }
        public void setTrend(double trend) { this.trend = trend; }
        
        public BigDecimal getPreviousPeriodRevenue() { return previousPeriodRevenue; }
        public void setPreviousPeriodRevenue(BigDecimal previousPeriodRevenue) {
            this.previousPeriodRevenue = previousPeriodRevenue;
        }
    }
}