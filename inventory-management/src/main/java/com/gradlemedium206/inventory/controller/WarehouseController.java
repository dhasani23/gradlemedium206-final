package com.gradlemedium206.inventory.controller;

import com.gradlemedium206.inventory.model.Warehouse;
import com.gradlemedium206.inventory.model.WarehouseInventory;
import com.gradlemedium206.inventory.service.WarehouseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for warehouse management operations including warehouse inventory tracking and transfers.
 * This controller provides endpoints to manage warehouse operations including inventory queries and stock transfers.
 */
@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private static final Logger logger = LoggerFactory.getLogger(WarehouseController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    @Autowired
    private WarehouseService warehouseService;

    /**
     * Retrieves the current inventory for a specific warehouse.
     * 
     * @param warehouseId ID of the warehouse
     * @return ResponseEntity containing a list of warehouse inventory items
     */
    @GetMapping("/{warehouseId}/inventory")
    public ResponseEntity<List<WarehouseInventoryResponse>> getWarehouseInventory(@PathVariable Long warehouseId) {
        logger.info("Retrieving inventory for warehouse ID: {}", warehouseId);
        
        try {
            List<WarehouseInventory> inventoryList = warehouseService.getWarehouseInventory(warehouseId);
            List<WarehouseInventoryResponse> responseList = inventoryList.stream()
                .map(this::convertToInventoryResponse)
                .collect(Collectors.toList());
            return ResponseEntity.ok(responseList);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid warehouse ID: {}", warehouseId, e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving warehouse inventory", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Transfers stock between warehouses.
     * 
     * @param transferRequest Stock transfer request details
     * @return ResponseEntity containing the result of the transfer operation
     */
    @PostMapping("/transfer")
    public ResponseEntity<StockTransferResponse> transferStock(@RequestBody StockTransferRequest transferRequest) {
        logger.info("Processing stock transfer request from warehouse {} to warehouse {}", 
            transferRequest.getSourceWarehouseId(), transferRequest.getDestinationWarehouseId());
        
        try {
            // Validate request
            if (transferRequest.getSourceWarehouseId().equals(transferRequest.getDestinationWarehouseId())) {
                logger.warn("Source and destination warehouses are the same");
                return ResponseEntity.badRequest().build();
            }
            
            // Execute the transfer
            warehouseService.transferStock(
                transferRequest.getSourceWarehouseId(),
                transferRequest.getDestinationWarehouseId(),
                transferRequest.getProductId(),
                transferRequest.getQuantity()
            );
            
            // Create response
            StockTransferResponse response = new StockTransferResponse();
            response.setSourceWarehouseId(transferRequest.getSourceWarehouseId());
            response.setDestinationWarehouseId(transferRequest.getDestinationWarehouseId());
            response.setProductId(transferRequest.getProductId());
            response.setQuantity(transferRequest.getQuantity());
            response.setStatus("COMPLETED");
            response.setTransferDate(LocalDateTime.now().format(DATE_FORMATTER));
            response.setMessage("Stock transfer completed successfully");
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid stock transfer request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error processing stock transfer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves a list of all warehouses in the system.
     * 
     * @return ResponseEntity containing a list of warehouse details
     */
    @GetMapping
    public ResponseEntity<List<WarehouseResponse>> getAllWarehouses() {
        logger.info("Retrieving all warehouses");
        
        try {
            List<Warehouse> warehouses = warehouseService.getAllWarehouses();
            List<WarehouseResponse> responseList = warehouses.stream()
                .map(this::convertToWarehouseResponse)
                .collect(Collectors.toList());
            return ResponseEntity.ok(responseList);
        } catch (Exception e) {
            logger.error("Error retrieving warehouses", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Converts WarehouseInventory to WarehouseInventoryResponse
     */
    private WarehouseInventoryResponse convertToInventoryResponse(WarehouseInventory inventory) {
        WarehouseInventoryResponse response = new WarehouseInventoryResponse();
        response.setProductId(inventory.getProductId());
        response.setProductName("Product " + inventory.getProductId()); // In a real app, get name from product service
        response.setQuantityAvailable(inventory.getAvailableQuantity());
        response.setQuantityReserved(inventory.getReservedQuantity());
        response.setLocation(inventory.getLocationCode());
        return response;
    }
    
    /**
     * Converts Warehouse to WarehouseResponse
     */
    private WarehouseResponse convertToWarehouseResponse(Warehouse warehouse) {
        WarehouseResponse response = new WarehouseResponse();
        response.setWarehouseId(warehouse.getId());
        response.setName(warehouse.getName());
        response.setLocation(warehouse.getAddress());
        response.setType("Standard"); // Default type since not available in entity
        response.setCapacity(warehouse.getCapacity());
        response.setUsedCapacity(warehouse.getCapacity() - warehouse.getAvailableCapacity());
        response.setActive(warehouse.getActive());
        return response;
    }

    /**
     * Response class for warehouse inventory items
     */
    public static class WarehouseInventoryResponse {
        private Long productId;
        private String productName;
        private Integer quantityAvailable;
        private Integer quantityReserved;
        private String location;
        
        // Getters and Setters
        
        public Long getProductId() {
            return productId;
        }
        
        public void setProductId(Long productId) {
            this.productId = productId;
        }
        
        public String getProductName() {
            return productName;
        }
        
        public void setProductName(String productName) {
            this.productName = productName;
        }
        
        public Integer getQuantityAvailable() {
            return quantityAvailable;
        }
        
        public void setQuantityAvailable(Integer quantityAvailable) {
            this.quantityAvailable = quantityAvailable;
        }
        
        public Integer getQuantityReserved() {
            return quantityReserved;
        }
        
        public void setQuantityReserved(Integer quantityReserved) {
            this.quantityReserved = quantityReserved;
        }
        
        public String getLocation() {
            return location;
        }
        
        public void setLocation(String location) {
            this.location = location;
        }
    }
    
    /**
     * Request class for stock transfer operations
     */
    public static class StockTransferRequest {
        private Long sourceWarehouseId;
        private Long destinationWarehouseId;
        private Long productId;
        private Integer quantity;
        private String transferReason;
        private String referenceNumber;
        
        // Getters and Setters
        
        public Long getSourceWarehouseId() {
            return sourceWarehouseId;
        }
        
        public void setSourceWarehouseId(Long sourceWarehouseId) {
            this.sourceWarehouseId = sourceWarehouseId;
        }
        
        public Long getDestinationWarehouseId() {
            return destinationWarehouseId;
        }
        
        public void setDestinationWarehouseId(Long destinationWarehouseId) {
            this.destinationWarehouseId = destinationWarehouseId;
        }
        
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
        
        public String getTransferReason() {
            return transferReason;
        }
        
        public void setTransferReason(String transferReason) {
            this.transferReason = transferReason;
        }
        
        public String getReferenceNumber() {
            return referenceNumber;
        }
        
        public void setReferenceNumber(String referenceNumber) {
            this.referenceNumber = referenceNumber;
        }
    }
    
    /**
     * Response class for stock transfer operations
     */
    public static class StockTransferResponse {
        private Long transferId;
        private Long sourceWarehouseId;
        private Long destinationWarehouseId;
        private Long productId;
        private Integer quantity;
        private String status;
        private String transferDate;
        private String message;
        
        // Getters and Setters
        
        public Long getTransferId() {
            return transferId;
        }
        
        public void setTransferId(Long transferId) {
            this.transferId = transferId;
        }
        
        public Long getSourceWarehouseId() {
            return sourceWarehouseId;
        }
        
        public void setSourceWarehouseId(Long sourceWarehouseId) {
            this.sourceWarehouseId = sourceWarehouseId;
        }
        
        public Long getDestinationWarehouseId() {
            return destinationWarehouseId;
        }
        
        public void setDestinationWarehouseId(Long destinationWarehouseId) {
            this.destinationWarehouseId = destinationWarehouseId;
        }
        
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
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public String getTransferDate() {
            return transferDate;
        }
        
        public void setTransferDate(String transferDate) {
            this.transferDate = transferDate;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
    
    /**
     * Response class for warehouse details
     */
    public static class WarehouseResponse {
        private Long warehouseId;
        private String name;
        private String location;
        private String type;
        private Integer capacity;
        private Integer usedCapacity;
        private Boolean active;
        
        // Getters and Setters
        
        public Long getWarehouseId() {
            return warehouseId;
        }
        
        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getLocation() {
            return location;
        }
        
        public void setLocation(String location) {
            this.location = location;
        }
        
        public String getType() {
            return type;
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public Integer getCapacity() {
            return capacity;
        }
        
        public void setCapacity(Integer capacity) {
            this.capacity = capacity;
        }
        
        public Integer getUsedCapacity() {
            return usedCapacity;
        }
        
        public void setUsedCapacity(Integer usedCapacity) {
            this.usedCapacity = usedCapacity;
        }
        
        public Boolean getActive() {
            return active;
        }
        
        public void setActive(Boolean active) {
            this.active = active;
        }
    }
}