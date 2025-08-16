package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.DashboardSummaryDto;
import com.gradlemedium206.admindashboard.dto.OrderTrendDto;
import com.gradlemedium206.admindashboard.dto.RevenueMetricsDto;
import com.gradlemedium206.admindashboard.dto.SystemOverviewDto;
import com.gradlemedium206.admindashboard.service.DashboardService;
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
 * Main dashboard controller that provides endpoints for administrative dashboard views and summary statistics.
 * This controller handles all primary dashboard views and summary data retrieval for the admin dashboard.
 */
@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private static final Logger logger = Logger.getLogger(DashboardController.class.getName());
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DashboardService dashboardService;

    /**
     * Constructor for DashboardController
     *
     * @param dashboardService Service for dashboard operations
     */
    @Autowired
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Returns main dashboard view with summary statistics
     *
     * @return ResponseEntity containing dashboard summary data
     */
    @GetMapping
    public ResponseEntity<DashboardSummaryDto> getDashboard() {
        logger.info("Getting dashboard summary");
        try {
            DashboardSummaryDto summary = dashboardService.getDashboardSummary();
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            logger.severe("Error retrieving dashboard summary: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns revenue metrics for specified date range
     *
     * @param startDate Start date in format yyyy-MM-dd
     * @param endDate End date in format yyyy-MM-dd
     * @return ResponseEntity containing revenue metrics
     */
    @GetMapping("/revenue")
    public ResponseEntity<RevenueMetricsDto> getRevenueMetrics(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        
        logger.info("Getting revenue metrics from " + startDate + " to " + endDate);
        
        try {
            // Parse string dates to LocalDateTime
            LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
            LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
            
            // Validate date range
            if (end.isBefore(start)) {
                logger.warning("Invalid date range: end date before start date");
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            RevenueMetricsDto metrics = dashboardService.getRevenueMetrics(start, end);
            return new ResponseEntity<>(metrics, HttpStatus.OK);
        } catch (DateTimeParseException e) {
            logger.warning("Invalid date format: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.severe("Error retrieving revenue metrics: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns order trends for specified number of days
     *
     * @param days Number of days to analyze
     * @return ResponseEntity containing order trend data
     */
    @GetMapping("/orders/trends")
    public ResponseEntity<List<OrderTrendDto>> getOrderTrends(
            @RequestParam(value = "days", defaultValue = "30") int days) {
        
        logger.info("Getting order trends for last " + days + " days");
        
        try {
            // Validate input
            if (days <= 0 || days > 365) {
                logger.warning("Invalid days parameter: " + days);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            List<OrderTrendDto> trends = dashboardService.getOrderTrends(days);
            return new ResponseEntity<>(trends, HttpStatus.OK);
        } catch (Exception e) {
            logger.severe("Error retrieving order trends: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns system overview with key metrics
     *
     * @return ResponseEntity containing system overview data
     */
    @GetMapping("/system/overview")
    public ResponseEntity<SystemOverviewDto> getSystemOverview() {
        logger.info("Getting system overview");
        
        try {
            SystemOverviewDto overview = dashboardService.getSystemOverview();
            return new ResponseEntity<>(overview, HttpStatus.OK);
        } catch (Exception e) {
            logger.severe("Error retrieving system overview: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}