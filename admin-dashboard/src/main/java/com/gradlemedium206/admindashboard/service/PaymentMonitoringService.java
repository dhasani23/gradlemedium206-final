package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.PaymentMethodStatsDto;
import com.gradlemedium206.admindashboard.dto.PaymentOverviewDto;
import com.gradlemedium206.admindashboard.dto.PaymentSummaryDto;
import com.gradlemedium206.admindashboard.dto.RevenueReportDto;
import com.gradlemedium206.admindashboard.repository.PaymentMonitoringRepository;
import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;
import com.gradlemedium206.paymentgateway.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for payment monitoring providing transaction analytics and financial reporting.
 * This service provides methods for retrieving comprehensive payment overview,
 * failed payments, revenue reports and payment method statistics.
 */
@Service
public class PaymentMonitoringService {

    private final PaymentService paymentService;
    private final PaymentMonitoringRepository paymentMonitoringRepository;

    /**
     * Constructor for dependency injection
     * 
     * @param paymentService External payment service for payment operations
     * @param paymentMonitoringRepository Repository for payment monitoring queries
     */
    @Autowired
    public PaymentMonitoringService(PaymentService paymentService, 
                                   PaymentMonitoringRepository paymentMonitoringRepository) {
        this.paymentService = paymentService;
        this.paymentMonitoringRepository = paymentMonitoringRepository;
    }

    /**
     * Returns comprehensive payment overview with transaction summaries
     * including total payments, successful payments, failed payments,
     * total revenue, and average transaction value.
     *
     * @return PaymentOverviewDto containing payment overview data
     */
    public PaymentOverviewDto getPaymentOverview() {
        // Get all payments to analyze
        List<Payment> allPayments = paymentMonitoringRepository.findPaymentsByStatus("ALL");
        
        // Count payments by status
        long totalPayments = allPayments.size();
        long successfulPayments = allPayments.stream()
                .filter(p -> PaymentStatus.COMPLETED.equals(p.getStatus()))
                .count();
        long failedPayments = allPayments.stream()
                .filter(p -> PaymentStatus.FAILED.equals(p.getStatus()))
                .count();
        
        // Calculate financial metrics
        BigDecimal totalRevenue = allPayments.stream()
                .filter(p -> PaymentStatus.COMPLETED.equals(p.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal avgTransactionValue = BigDecimal.ZERO;
        if (successfulPayments > 0) {
            avgTransactionValue = totalRevenue.divide(BigDecimal.valueOf(successfulPayments), 
                    2, BigDecimal.ROUND_HALF_UP);
        }
        
        // Get recent payment trends (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        BigDecimal recentRevenue = paymentMonitoringRepository.getTotalRevenue(sevenDaysAgo, LocalDateTime.now());
        
        // Create daily revenue trend map manually since we can't get the data from repository
        Map<String, BigDecimal> dailyTrend = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 0; i < 7; i++) {
            LocalDateTime day = LocalDateTime.now().minusDays(i);
            String dayKey = day.format(formatter);
            // For demonstration, we're dividing the weekly revenue by days
            // In a real app, we would query daily revenue from the database
            BigDecimal dailyAmount = recentRevenue != null ? 
                    recentRevenue.divide(BigDecimal.valueOf(7), 2, BigDecimal.ROUND_HALF_UP) : 
                    BigDecimal.ZERO;
            dailyTrend.put(dayKey, dailyAmount);
        }
        
        // Create and return the overview DTO
        PaymentOverviewDto overview = new PaymentOverviewDto();
        overview.setTotalPayments(totalPayments);
        overview.setSuccessfulPayments(successfulPayments);
        overview.setFailedPayments(failedPayments);
        overview.setTotalRevenue(totalRevenue);
        overview.setAverageTransactionValue(avgTransactionValue);
        overview.setRecentTrend(dailyTrend);
        
        return overview;
    }

    /**
     * Returns failed payments within the last specified hours
     * with detailed payment information
     *
     * @param hours Number of hours to look back for failed payments
     * @return List of PaymentSummaryDto containing failed payments
     */
    public List<PaymentSummaryDto> getFailedPayments(int hours) {
        // Validate hours input
        if (hours <= 0) {
            throw new IllegalArgumentException("Hours parameter must be positive");
        }
        
        // Get failed payments from repository
        LocalDateTime fromTime = LocalDateTime.now().minusHours(hours);
        List<Payment> failedPayments = paymentMonitoringRepository.findFailedPayments(hours);
        
        // Convert to DTOs
        return failedPayments.stream()
                .map(this::convertToPaymentSummaryDto)
                .collect(Collectors.toList());
    }

    /**
     * Returns detailed revenue report for the specified date range
     * including total revenue, payment counts by status, and daily revenue breakdown
     *
     * @param startDate Start date for the report period
     * @param endDate End date for the report period
     * @return RevenueReportDto containing revenue report data
     */
    public RevenueReportDto getRevenueReport(LocalDateTime startDate, LocalDateTime endDate) {
        // Validate date parameters
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get revenue data
        BigDecimal totalRevenue = paymentMonitoringRepository.getTotalRevenue(startDate, endDate);
        
        // Get payments for the period
        List<Payment> paymentsInPeriod = paymentMonitoringRepository.findByDateRange(startDate, endDate);
        
        // Count by status
        Map<PaymentStatus, Long> paymentsByStatus = paymentsInPeriod.stream()
                .collect(Collectors.groupingBy(
                        Payment::getStatus,
                        Collectors.counting()
                ));
        
        // Group by day for daily breakdown
        Map<String, BigDecimal> dailyRevenue = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        paymentsInPeriod.stream()
                .filter(p -> PaymentStatus.COMPLETED.equals(p.getStatus()))
                .forEach(payment -> {
                    String dayKey = payment.getCreatedAt().format(formatter);
                    dailyRevenue.merge(dayKey, payment.getAmount(), BigDecimal::add);
                });
        
        // Create report DTO
        RevenueReportDto report = new RevenueReportDto();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalRevenue(totalRevenue);
        report.setPaymentCounts(convertPaymentStatusCounts(paymentsByStatus));
        report.setDailyRevenue(dailyRevenue);
        
        return report;
    }

    /**
     * Returns statistics grouped by payment method
     * including total amount, count, and percentage for each payment method
     *
     * @return List of PaymentMethodStatsDto containing statistics by payment method
     */
    public List<PaymentMethodStatsDto> getPaymentMethodStatistics() {
        // Get raw statistics data from repository
        List<Object[]> paymentMethodStats = paymentMonitoringRepository.getPaymentMethodStatistics();
        
        // Convert raw data to DTOs
        List<PaymentMethodStatsDto> result = new ArrayList<>();
        
        // Calculate total amount for percentage calculations
        BigDecimal totalAmount = BigDecimal.ZERO;
        Map<PaymentMethod, BigDecimal> methodAmounts = new HashMap<>();
        Map<PaymentMethod, Long> methodCounts = new HashMap<>();
        
        // First pass to get totals
        for (Object[] row : paymentMethodStats) {
            PaymentMethod method = (PaymentMethod) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            Long count = (Long) row[2];
            
            methodAmounts.put(method, amount);
            methodCounts.put(method, count);
            totalAmount = totalAmount.add(amount);
        }
        
        // Second pass to calculate percentages and create DTOs
        for (PaymentMethod method : methodAmounts.keySet()) {
            BigDecimal amount = methodAmounts.get(method);
            Long count = methodCounts.get(method);
            
            // Calculate percentage
            BigDecimal percentage = BigDecimal.ZERO;
            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                percentage = amount.multiply(BigDecimal.valueOf(100))
                        .divide(totalAmount, 2, BigDecimal.ROUND_HALF_UP);
            }
            
            // Create DTO
            PaymentMethodStatsDto dto = new PaymentMethodStatsDto();
            dto.setPaymentMethod(method);
            dto.setTotalAmount(amount);
            dto.setCount(count);
            dto.setPercentage(percentage);
            
            result.add(dto);
        }
        
        return result;
    }

    /**
     * Helper method to convert Payment entity to PaymentSummaryDto
     * 
     * @param payment Payment entity
     * @return PaymentSummaryDto
     */
    private PaymentSummaryDto convertToPaymentSummaryDto(Payment payment) {
        if (payment == null) {
            return null;
        }
        
        PaymentSummaryDto dto = new PaymentSummaryDto();
        dto.setPaymentId(payment.getId());
        dto.setOrderId(payment.getOrderId());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setStatus(payment.getStatus());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setTransactionId(payment.getTransactionId());
        dto.setCreatedAt(payment.getCreatedAt());
        
        return dto;
    }

    /**
     * Helper method to convert daily payment data to trend map
     * 
     * @param dailyPayments List of daily payment data from repository
     * @return Map containing daily payment trends
     */
    private Map<String, BigDecimal> convertDailyPaymentsToTrend(List<Object[]> dailyPayments) {
        Map<String, BigDecimal> trend = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (Object[] row : dailyPayments) {
            LocalDateTime date = (LocalDateTime) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            trend.put(date.format(formatter), amount);
        }
        
        return trend;
    }

    /**
     * Helper method to convert payment status counts to DTO format
     * 
     * @param paymentsByStatus Map of payment counts by status
     * @return Map of payment counts by status in string format
     */
    private Map<String, Long> convertPaymentStatusCounts(Map<PaymentStatus, Long> paymentsByStatus) {
        Map<String, Long> result = new HashMap<>();
        
        for (Map.Entry<PaymentStatus, Long> entry : paymentsByStatus.entrySet()) {
            result.put(entry.getKey().toString(), entry.getValue());
        }
        
        return result;
    }
}