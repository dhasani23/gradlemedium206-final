package com.gradlemedium206.inventory.controller;

import com.gradlemedium206.inventory.service.StockService;
import com.gradlemedium206.inventory.service.ReorderService;
import com.gradlemedium206.inventory.model.Stock;
import com.gradlemedium206.inventory.model.StockMovement;
import com.gradlemedium206.inventory.model.Reorder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for stock management operations including stock adjustments, 
 * reorder management, and stock reporting
 */
@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;
    private final ReorderService reorderService;

    /**
     * Constructor for StockController with required dependencies
     * 
     * @param stockService    Service for stock management operations
     * @param reorderService  Service for reorder management
     */
    @Autowired
    public StockController(StockService stockService, ReorderService reorderService) {
        this.stockService = stockService;
        this.reorderService = reorderService;
    }

    /**
     * Adjust stock levels for a product
     * 
     * @param stockAdjustmentRequest  Request containing adjustment details
     * @return ResponseEntity with adjusted stock information
     */
    @PostMapping("/adjust")
    public ResponseEntity<StockResponse> adjustStock(@RequestBody StockAdjustmentRequest stockAdjustmentRequest) {
        try {
            // Validate request
            if (stockAdjustmentRequest.getProductId() == null || stockAdjustmentRequest.getAdjustment() == null) {
                return ResponseEntity.badRequest().build();
            }

            // Perform stock adjustment
            Stock adjustedStock = stockService.adjustStock(
                stockAdjustmentRequest.getProductId(),
                stockAdjustmentRequest.getAdjustment(),
                stockAdjustmentRequest.getReason()
            );
            
            // Convert to response DTO
            StockResponse response = convertToStockResponse(adjustedStock);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // Handle invalid adjustment values
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // Log the exception
            // logger.error("Error adjusting stock", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get stock movement history for a product within a date range
     * 
     * @param productId  The product ID
     * @param startDate  Start date for movement history
     * @param endDate    End date for movement history
     * @return List of stock movements
     */
    @GetMapping("/movements")
    public ResponseEntity<List<StockMovementResponse>> getStockMovements(
            @RequestParam Long productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            // Validate input parameters
            if (endDate.isBefore(startDate)) {
                return ResponseEntity.badRequest().build();
            }
            
            // Get stock movements from the service
            List<StockMovement> movements = stockService.getStockMovements(productId, startDate, endDate);
            
            // Convert to response DTOs
            List<StockMovementResponse> response = movements.stream()
                .map(this::convertToStockMovementResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Log the exception
            // logger.error("Error retrieving stock movements", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Trigger reorder process for low stock items
     * 
     * @param reorderRequest  Request containing reorder details
     * @return ResponseEntity with reorder information
     */
    @PostMapping("/reorder")
    public ResponseEntity<ReorderResponse> triggerReorder(@RequestBody ReorderRequest reorderRequest) {
        try {
            // Validate request
            if (reorderRequest.getProductId() == null || reorderRequest.getQuantity() == null) {
                return ResponseEntity.badRequest().build();
            }
            
            // Create reorder request through service
            Reorder reorder = reorderService.createReorderRequest(
                reorderRequest.getProductId(), 
                reorderRequest.getQuantity()
            );
            
            // Convert to response DTO
            ReorderResponse response = convertToReorderResponse(reorder);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // Handle invalid request values
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // Log the exception
            // logger.error("Error triggering reorder", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Helper method to convert Stock entity to StockResponse DTO
     */
    private StockResponse convertToStockResponse(Stock stock) {
        StockResponse response = new StockResponse();
        response.setId(stock.getId());
        response.setProductId(stock.getProductId());
        response.setWarehouseId(stock.getWarehouseId());
        response.setCurrentQuantity(stock.getCurrentQuantity());
        response.setReorderPoint(stock.getReorderPoint());
        response.setLastUpdated(stock.getLastUpdated());
        response.setNeedsReorder(stock.needsReorder());
        return response;
    }
    
    /**
     * Helper method to convert StockMovement entity to StockMovementResponse DTO
     */
    private StockMovementResponse convertToStockMovementResponse(StockMovement movement) {
        StockMovementResponse response = new StockMovementResponse();
        response.setId(movement.getId());
        response.setProductId(movement.getProductId());
        response.setWarehouseId(movement.getWarehouseId());
        response.setMovementType(movement.getMovementType());
        response.setQuantity(movement.getQuantity());
        response.setReason(movement.getReason());
        response.setReference(movement.getReference());
        response.setMovementDate(movement.getMovementDate());
        response.setUserId(movement.getUserId());
        return response;
    }
    
    /**
     * Helper method to convert Reorder entity to ReorderResponse DTO
     */
    private ReorderResponse convertToReorderResponse(Reorder reorder) {
        ReorderResponse response = new ReorderResponse();
        response.setId(reorder.getId());
        response.setProductId(reorder.getProductId());
        response.setSupplierId(reorder.getSupplierId());
        response.setReorderQuantity(reorder.getReorderQuantity());
        response.setStatus(reorder.getStatus().name());
        response.setCreatedDate(reorder.getCreatedDate());
        response.setLeadTime(reorder.getLeadTime());
        return response;
    }

    /**
     * DTO for stock adjustment request
     */
    public static class StockAdjustmentRequest {
        private Long productId;
        private Integer adjustment;
        private String reason;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getAdjustment() {
            return adjustment;
        }

        public void setAdjustment(Integer adjustment) {
            this.adjustment = adjustment;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    /**
     * DTO for stock response
     */
    public static class StockResponse {
        private Long id;
        private Long productId;
        private Long warehouseId;
        private Integer currentQuantity;
        private Integer reorderPoint;
        private LocalDateTime lastUpdated;
        private boolean needsReorder;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Long getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }

        public Integer getCurrentQuantity() {
            return currentQuantity;
        }

        public void setCurrentQuantity(Integer currentQuantity) {
            this.currentQuantity = currentQuantity;
        }

        public Integer getReorderPoint() {
            return reorderPoint;
        }

        public void setReorderPoint(Integer reorderPoint) {
            this.reorderPoint = reorderPoint;
        }

        public LocalDateTime getLastUpdated() {
            return lastUpdated;
        }

        public void setLastUpdated(LocalDateTime lastUpdated) {
            this.lastUpdated = lastUpdated;
        }

        public boolean isNeedsReorder() {
            return needsReorder;
        }

        public void setNeedsReorder(boolean needsReorder) {
            this.needsReorder = needsReorder;
        }
    }

    /**
     * DTO for stock movement response
     */
    public static class StockMovementResponse {
        private Long id;
        private Long productId;
        private Long warehouseId;
        private String movementType;
        private Integer quantity;
        private String reason;
        private String reference;
        private LocalDateTime movementDate;
        private Long userId;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Long getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }

        public String getMovementType() {
            return movementType;
        }

        public void setMovementType(String movementType) {
            this.movementType = movementType;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public String getReference() {
            return reference;
        }

        public void setReference(String reference) {
            this.reference = reference;
        }

        public LocalDateTime getMovementDate() {
            return movementDate;
        }

        public void setMovementDate(LocalDateTime movementDate) {
            this.movementDate = movementDate;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }
    }

    /**
     * DTO for reorder request
     */
    public static class ReorderRequest {
        private Long productId;
        private Integer quantity;
        private Long supplierId;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Long getSupplierId() {
            return supplierId;
        }

        public void setSupplierId(Long supplierId) {
            this.supplierId = supplierId;
        }
    }

    /**
     * DTO for reorder response
     */
    public static class ReorderResponse {
        private Long id;
        private Long productId;
        private Long supplierId;
        private Integer reorderQuantity;
        private String status;
        private LocalDateTime createdDate;
        private Integer leadTime;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Long getSupplierId() {
            return supplierId;
        }

        public void setSupplierId(Long supplierId) {
            this.supplierId = supplierId;
        }

        public Integer getReorderQuantity() {
            return reorderQuantity;
        }

        public void setReorderQuantity(Integer reorderQuantity) {
            this.reorderQuantity = reorderQuantity;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getCreatedDate() {
            return createdDate;
        }

        public void setCreatedDate(LocalDateTime createdDate) {
            this.createdDate = createdDate;
        }

        public Integer getLeadTime() {
            return leadTime;
        }

        public void setLeadTime(Integer leadTime) {
            this.leadTime = leadTime;
        }
    }
}