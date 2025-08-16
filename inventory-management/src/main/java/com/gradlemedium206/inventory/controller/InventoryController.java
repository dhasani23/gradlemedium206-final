package com.gradlemedium206.inventory.controller;

import com.gradlemedium206.inventory.service.InventoryService;
import com.gradlemedium206.inventory.service.StockReservationService;
import com.gradlemedium206.inventory.model.Inventory;
import com.gradlemedium206.inventory.model.StockReservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.logging.Logger;

/**
 * REST controller for inventory management operations including stock level queries,
 * inventory updates, and reservation management.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final Logger logger = Logger.getLogger(InventoryController.class.getName());

    private final InventoryService inventoryService;
    private final StockReservationService stockReservationService;

    /**
     * Constructor for dependency injection of required services.
     *
     * @param inventoryService Service for inventory management operations
     * @param stockReservationService Service for stock reservation management
     */
    @Autowired
    public InventoryController(InventoryService inventoryService, StockReservationService stockReservationService) {
        this.inventoryService = inventoryService;
        this.stockReservationService = stockReservationService;
    }

    /**
     * Get inventory information for a specific product.
     * 
     * @param productId The ID of the product to retrieve inventory for
     * @return ResponseEntity containing the inventory information
     */
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventoryByProductId(@PathVariable Long productId) {
        logger.info("Retrieving inventory for product ID: " + productId);
        
        try {
            Inventory inventory = inventoryService.getInventoryByProductId(productId);
            
            if (inventory == null) {
                logger.warning("Inventory not found for product ID: " + productId);
                return ResponseEntity.notFound().build();
            }
            
            // Create response DTO from inventory entity
            InventoryResponse response = new InventoryResponse(
                inventory.getProductId(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity(),
                inventory.getTotalQuantity(),
                inventory.getLastUpdated()
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error retrieving inventory: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update inventory information for a product.
     * 
     * @param inventoryRequest The inventory update request containing product ID and quantities
     * @return ResponseEntity containing the updated inventory information
     */
    @PutMapping
    public ResponseEntity<InventoryResponse> updateInventory(@Valid @RequestBody InventoryRequest inventoryRequest) {
        logger.info("Updating inventory for product ID: " + inventoryRequest.getProductId());
        
        try {
            // Validate request
            if (inventoryRequest.getAvailableQuantity() < 0) {
                logger.warning("Invalid available quantity: " + inventoryRequest.getAvailableQuantity());
                return ResponseEntity.badRequest().build();
            }
            
            // Create or update inventory using service
            Inventory inventory = new Inventory();
            inventory.setProductId(inventoryRequest.getProductId());
            inventory.updateQuantities(
                inventoryRequest.getAvailableQuantity(),
                inventoryRequest.getReservedQuantity() != null ? 
                    inventoryRequest.getReservedQuantity() : 0
            );
            
            // Call service to persist changes
            Inventory updatedInventory = inventoryService.updateInventory(inventory);
            
            // Convert to response object
            InventoryResponse response = new InventoryResponse(
                updatedInventory.getProductId(),
                updatedInventory.getAvailableQuantity(),
                updatedInventory.getReservedQuantity(),
                updatedInventory.getTotalQuantity(),
                updatedInventory.getLastUpdated()
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error updating inventory: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reserve stock for pending orders.
     * 
     * @param reservationRequest The stock reservation request
     * @return ResponseEntity containing the stock reservation response
     */
    @PostMapping("/reserve")
    public ResponseEntity<StockReservationResponse> reserveStock(
            @Valid @RequestBody StockReservationRequest reservationRequest) {
        logger.info("Reserving stock for product ID: " + reservationRequest.getProductId() + 
                    ", quantity: " + reservationRequest.getQuantity());
        
        try {
            // Validate request
            if (reservationRequest.getQuantity() <= 0) {
                logger.warning("Invalid quantity for reservation: " + reservationRequest.getQuantity());
                return ResponseEntity.badRequest().build();
            }
            
            // Check if sufficient stock is available
            boolean available = inventoryService.checkStockAvailability(
                reservationRequest.getProductId(), 
                reservationRequest.getQuantity()
            );
            
            if (!available) {
                logger.warning("Insufficient stock available for product ID: " + 
                               reservationRequest.getProductId());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                    .body(new StockReservationResponse(
                                        null, 
                                        reservationRequest.getProductId(),
                                        reservationRequest.getOrderId(),
                                        reservationRequest.getQuantity(),
                                        "FAILED",
                                        null,
                                        "Insufficient stock available"));
            }
            
            // Create reservation using service
            StockReservation reservation = stockReservationService.reserveStock(
                reservationRequest.getProductId(),
                reservationRequest.getQuantity(),
                reservationRequest.getOrderId()
            );
            
            // Create response
            StockReservationResponse response = new StockReservationResponse(
                reservation.getId(),
                reservation.getProductId(),
                reservation.getOrderId(),
                reservation.getQuantity(),
                reservation.getStatus().name(),
                reservation.getExpirationTime(),
                "Stock successfully reserved"
            );
            
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.severe("Error reserving stock: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Release a stock reservation.
     * 
     * @param reservationId The ID of the reservation to release
     * @return ResponseEntity with no content on success
     */
    @DeleteMapping("/reserve/{reservationId}")
    public ResponseEntity<Void> releaseReservation(@PathVariable Long reservationId) {
        logger.info("Releasing reservation ID: " + reservationId);
        
        try {
            // Release the reservation
            stockReservationService.releaseReservation(reservationId);
            
            // Return success with no content
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.severe("Error releasing reservation: " + e.getMessage());
            
            // If it's a "not found" exception, return 404
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * DTO class for inventory requests.
     */
    public static class InventoryRequest {
        private Long productId;
        private Integer availableQuantity;
        private Integer reservedQuantity;
        
        // Getters and setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public Integer getAvailableQuantity() { return availableQuantity; }
        public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
        
        public Integer getReservedQuantity() { return reservedQuantity; }
        public void setReservedQuantity(Integer reservedQuantity) { this.reservedQuantity = reservedQuantity; }
    }
    
    /**
     * DTO class for inventory responses.
     */
    public static class InventoryResponse {
        private Long productId;
        private Integer availableQuantity;
        private Integer reservedQuantity;
        private Integer totalQuantity;
        private LocalDateTime lastUpdated;
        
        public InventoryResponse(Long productId, Integer availableQuantity, 
                               Integer reservedQuantity, Integer totalQuantity,
                               LocalDateTime lastUpdated) {
            this.productId = productId;
            this.availableQuantity = availableQuantity;
            this.reservedQuantity = reservedQuantity;
            this.totalQuantity = totalQuantity;
            this.lastUpdated = lastUpdated;
        }
        
        // Getters
        public Long getProductId() { return productId; }
        public Integer getAvailableQuantity() { return availableQuantity; }
        public Integer getReservedQuantity() { return reservedQuantity; }
        public Integer getTotalQuantity() { return totalQuantity; }
        public LocalDateTime getLastUpdated() { return lastUpdated; }
    }
    
    /**
     * DTO class for stock reservation requests.
     */
    public static class StockReservationRequest {
        private Long productId;
        private Long orderId;
        private Integer quantity;
        
        // Getters and setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
    
    /**
     * DTO class for stock reservation responses.
     */
    public static class StockReservationResponse {
        private Long reservationId;
        private Long productId;
        private Long orderId;
        private Integer quantity;
        private String status;
        private LocalDateTime expirationTime;
        private String message;
        
        public StockReservationResponse(Long reservationId, Long productId, 
                                     Long orderId, Integer quantity, 
                                     String status, LocalDateTime expirationTime,
                                     String message) {
            this.reservationId = reservationId;
            this.productId = productId;
            this.orderId = orderId;
            this.quantity = quantity;
            this.status = status;
            this.expirationTime = expirationTime;
            this.message = message;
        }
        
        // Getters
        public Long getReservationId() { return reservationId; }
        public Long getProductId() { return productId; }
        public Long getOrderId() { return orderId; }
        public Integer getQuantity() { return quantity; }
        public String getStatus() { return status; }
        public LocalDateTime getExpirationTime() { return expirationTime; }
        public String getMessage() { return message; }
    }
}