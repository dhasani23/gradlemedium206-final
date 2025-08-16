package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.InventoryMovementDto;
import com.gradlemedium206.admindashboard.dto.InventoryOverviewDto;
import com.gradlemedium206.admindashboard.dto.StockAlertDto;
import com.gradlemedium206.admindashboard.service.InventoryDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for inventory monitoring dashboard with stock level alerts and inventory reports.
 * Provides endpoints for inventory overview, stock alerts, inventory movements, and valuation.
 */
@RestController
@RequestMapping("/api/dashboard/inventory")
public class InventoryDashboardController {

    private static final Logger LOGGER = Logger.getLogger(InventoryDashboardController.class.getName());
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    private final InventoryDashboardService inventoryDashboardService;

    /**
     * Constructor for dependency injection.
     *
     * @param inventoryDashboardService Service for inventory dashboard operations
     */
    @Autowired
    public InventoryDashboardController(InventoryDashboardService inventoryDashboardService) {
        this.inventoryDashboardService = inventoryDashboardService;
    }

    /**
     * Returns inventory overview with stock levels.
     * This provides a comprehensive view of current inventory status.
     *
     * @return ResponseEntity containing InventoryOverviewDto with inventory status information
     */
    @GetMapping("/overview")
    public ResponseEntity<InventoryOverviewDto> getInventoryOverview() {
        LOGGER.log(Level.INFO, "Request received for inventory overview");
        
        try {
            InventoryOverviewDto overview = inventoryDashboardService.getInventoryOverview();
            return ResponseEntity.ok(overview);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving inventory overview", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns low stock alerts based on the provided threshold.
     * Products with stock levels below the threshold are returned as alerts.
     *
     * @param threshold Minimum stock level threshold for alert generation
     * @return ResponseEntity containing list of StockAlertDto objects
     */
    @GetMapping("/alerts")
    public ResponseEntity<List<StockAlertDto>> getLowStockAlerts(@RequestParam(defaultValue = "10") int threshold) {
        LOGGER.log(Level.INFO, "Request received for low stock alerts with threshold: {0}", threshold);
        
        // Validate threshold parameter
        if (threshold < 0) {
            LOGGER.log(Level.WARNING, "Invalid threshold value: {0}", threshold);
            return ResponseEntity.badRequest().build();
        }
        
        try {
            List<StockAlertDto> alerts = inventoryDashboardService.getLowStockAlerts(threshold);
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving low stock alerts", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns inventory movements for the specified date range.
     * This provides historical data on inventory changes for analysis.
     *
     * @param startDate Start date for inventory movement history (format: yyyy-MM-ddTHH:mm:ss)
     * @param endDate End date for inventory movement history (format: yyyy-MM-ddTHH:mm:ss)
     * @return ResponseEntity containing list of InventoryMovementDto objects
     */
    @GetMapping("/movements")
    public ResponseEntity<List<InventoryMovementDto>> getInventoryMovements(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        LOGGER.log(Level.INFO, "Request received for inventory movements from {0} to {1}", 
                new Object[]{startDate, endDate});
        
        // Parse and validate date parameters
        LocalDateTime parsedStartDate;
        LocalDateTime parsedEndDate;
        
        try {
            parsedStartDate = LocalDateTime.parse(startDate, DATE_FORMATTER);
            parsedEndDate = LocalDateTime.parse(endDate, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            LOGGER.log(Level.WARNING, "Invalid date format", e);
            return ResponseEntity.badRequest().build();
        }
        
        // Validate date range
        if (parsedStartDate.isAfter(parsedEndDate)) {
            LOGGER.log(Level.WARNING, "Start date is after end date");
            return ResponseEntity.badRequest().build();
        }
        
        try {
            List<InventoryMovementDto> movements = inventoryDashboardService
                    .getInventoryMovements(parsedStartDate, parsedEndDate);
            return ResponseEntity.ok(movements);
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid parameters for inventory movements", e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving inventory movements", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns total inventory value.
     * This calculates the monetary value of all products currently in stock.
     *
     * @return ResponseEntity containing BigDecimal representing the total monetary value
     */
    @GetMapping("/value")
    public ResponseEntity<BigDecimal> getInventoryValue() {
        LOGGER.log(Level.INFO, "Request received for inventory value");
        
        try {
            BigDecimal value = inventoryDashboardService.getInventoryValue();
            return ResponseEntity.ok(value);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving inventory value", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for inventory turnover metrics
    
    // TODO: Add endpoint for inventory forecasting based on historical data
    
    // FIXME: Consider implementing caching for frequently accessed inventory data
}