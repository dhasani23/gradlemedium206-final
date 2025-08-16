package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.PaymentMethodStatsDto;
import com.gradlemedium206.admindashboard.dto.PaymentOverviewDto;
import com.gradlemedium206.admindashboard.dto.PaymentSummaryDto;
import com.gradlemedium206.admindashboard.dto.RevenueReportDto;
import com.gradlemedium206.admindashboard.service.PaymentMonitoringService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controller for payment transaction monitoring and financial reporting dashboards.
 * This controller provides endpoints for monitoring payment transactions, generating
 * financial reports, and analyzing payment method usage statistics.
 */
@RestController
@RequestMapping("/api/admin/payments")
public class PaymentMonitoringController {

    private static final Logger logger = Logger.getLogger(PaymentMonitoringController.class.getName());
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PaymentMonitoringService paymentMonitoringService;

    /**
     * Constructor for PaymentMonitoringController
     * 
     * @param paymentMonitoringService Service for payment monitoring operations
     */
    @Autowired
    public PaymentMonitoringController(PaymentMonitoringService paymentMonitoringService) {
        this.paymentMonitoringService = paymentMonitoringService;
    }

    /**
     * Returns payment overview with transaction summaries
     * 
     * @return ResponseEntity containing payment overview data
     */
    @GetMapping("/overview")
    public ResponseEntity<PaymentOverviewDto> getPaymentOverview() {
        logger.info("Fetching payment overview");
        try {
            PaymentOverviewDto overview = paymentMonitoringService.getPaymentOverview();
            return ResponseEntity.ok(overview);
        } catch (Exception e) {
            logger.severe("Error fetching payment overview: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns failed payments within specified hours
     * 
     * @param hours Number of past hours to check for failed payments
     * @return ResponseEntity containing list of failed payments
     */
    @GetMapping("/failed")
    public ResponseEntity<List<PaymentSummaryDto>> getFailedPayments(@RequestParam(defaultValue = "24") int hours) {
        logger.info("Fetching failed payments for the last " + hours + " hours");
        
        if (hours <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            List<PaymentSummaryDto> failedPayments = paymentMonitoringService.getFailedPayments(hours);
            return ResponseEntity.ok(failedPayments);
        } catch (Exception e) {
            logger.severe("Error fetching failed payments: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns detailed revenue report for date range
     * 
     * @param startDate Start date in yyyy-MM-dd format
     * @param endDate End date in yyyy-MM-dd format
     * @return ResponseEntity containing revenue report
     */
    @GetMapping("/revenue")
    public ResponseEntity<RevenueReportDto> getRevenueReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        logger.info("Fetching revenue report from " + startDate + " to " + endDate);
        
        try {
            // Parse and validate the date strings
            LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
            LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
            
            // Verify that end date is after start date
            if (end.isBefore(start)) {
                return ResponseEntity.badRequest().build();
            }
            
            RevenueReportDto report = paymentMonitoringService.getRevenueReport(start, end);
            return ResponseEntity.ok(report);
        } catch (DateTimeParseException e) {
            logger.warning("Invalid date format in request: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Error generating revenue report: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns payment method statistics
     * 
     * @return ResponseEntity containing payment method statistics
     */
    @GetMapping("/methods/stats")
    public ResponseEntity<List<PaymentMethodStatsDto>> getPaymentMethodStatistics() {
        logger.info("Fetching payment method statistics");
        
        try {
            List<PaymentMethodStatsDto> stats = paymentMonitoringService.getPaymentMethodStatistics();
            
            // Check if we have any data
            if (stats == null || stats.isEmpty()) {
                // Return empty list with 204 No Content
                return ResponseEntity.noContent().build();
            }
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.severe("Error fetching payment method statistics: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for payment reconciliation reports
    
    // FIXME: The date parsing logic needs to be made more robust to handle different formats
}