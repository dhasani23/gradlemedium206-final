package com.gradlemedium206.admindashboard.controller;

import com.gradlemedium206.admindashboard.dto.ProductStatisticsDto;
import com.gradlemedium206.admindashboard.dto.ProductSummaryDto;
import com.gradlemedium206.admindashboard.service.ProductAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.logging.Logger;

/**
 * Controller for product catalog administration including product CRUD operations and category management.
 * Provides endpoints for managing products in the admin dashboard.
 */
@RestController
@RequestMapping("/api/admin/products")
public class ProductAdminController {

    private static final Logger logger = Logger.getLogger(ProductAdminController.class.getName());
    
    private final ProductAdminService productAdminService;
    
    @Autowired
    public ProductAdminController(ProductAdminService productAdminService) {
        this.productAdminService = productAdminService;
    }
    
    /**
     * Returns paginated list of all products for administration.
     * 
     * @param page The page number (zero-based)
     * @param size The size of each page
     * @return A list of product summaries with HTTP status
     */
    @GetMapping
    public ResponseEntity<List<ProductSummaryDto>> getAllProducts(
            @RequestParam(defaultValue = "0") int page, 
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Fetching products page " + page + " with size " + size);
        try {
            List<ProductSummaryDto> products = productAdminService.getAllProducts(page, size);
            return new ResponseEntity<>(products, HttpStatus.OK);
        } catch (Exception e) {
            logger.severe("Error fetching products: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns products with stock levels below the specified threshold.
     * Used for inventory management and restocking decisions.
     * 
     * @param threshold The stock threshold below which products are considered low stock
     * @return A list of low stock products with HTTP status
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductSummaryDto>> getLowStockProducts(
            @RequestParam(defaultValue = "5") int threshold) {
        
        logger.info("Fetching low stock products with threshold: " + threshold);
        try {
            List<ProductSummaryDto> lowStockProducts = productAdminService.getLowStockProducts(threshold);
            return new ResponseEntity<>(lowStockProducts, HttpStatus.OK);
        } catch (Exception e) {
            logger.severe("Error fetching low stock products: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Updates the status of a product (e.g., ACTIVE, INACTIVE, DISCONTINUED).
     * 
     * @param productId The ID of the product to update
     * @param status The new status for the product
     * @return Boolean indicating success or failure with HTTP status
     */
    @PutMapping("/{productId}/status")
    public ResponseEntity<Boolean> updateProductStatus(
            @PathVariable Long productId, 
            @RequestParam String status) {
        
        logger.info("Updating product status for product ID: " + productId + " to status: " + status);
        try {
            // Validate status input
            if (status == null || status.trim().isEmpty()) {
                return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
            }
            
            // FIXME: Add proper status validation against allowed values
            
            boolean updated = productAdminService.updateProductStatus(productId, status);
            if (updated) {
                return new ResponseEntity<>(true, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.severe("Error updating product status: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns comprehensive product statistics and metrics for the admin dashboard.
     * Includes counts by category, inventory status, and sales metrics.
     * 
     * @return Product statistics with HTTP status
     */
    @GetMapping("/statistics")
    public ResponseEntity<ProductStatisticsDto> getProductStatistics() {
        logger.info("Fetching product statistics");
        try {
            ProductStatisticsDto statistics = productAdminService.getProductStatistics();
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (Exception e) {
            logger.severe("Error fetching product statistics: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // TODO: Add endpoint for product category management
    // TODO: Add endpoint for bulk product status updates
    // TODO: Add endpoint for product search with advanced filters
}