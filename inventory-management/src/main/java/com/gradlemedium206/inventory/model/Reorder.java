package com.gradlemedium206.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.Table;
import javax.persistence.Enumerated;
import javax.persistence.EnumType;
import javax.persistence.PrePersist;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing reorder information including reorder points, 
 * reorder quantities, and supplier details.
 * 
 * This entity is used to track and manage inventory reordering process.
 * It includes information about when products should be reordered
 * and the quantity that should be ordered from suppliers.
 */
@Entity
@Table(name = "reorders")
public class Reorder {
    
    /**
     * Status values for reorder process
     */
    public enum ReorderStatus {
        PENDING,    // Initial state, waiting to be processed
        ORDERED,    // Order has been placed with supplier
        RECEIVED,   // Items have been received
        CANCELLED   // Order was cancelled
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    
    @Column(name = "reorder_point", nullable = false)
    private Integer reorderPoint;
    
    @Column(name = "reorder_quantity", nullable = false)
    private Integer reorderQuantity;
    
    @Column(name = "lead_time")
    private Integer leadTime;
    
    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ReorderStatus status;
    
    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "last_order_date")
    private LocalDateTime lastOrderDate;
    
    /**
     * Default constructor required by JPA
     */
    public Reorder() {
    }
    
    /**
     * Constructor with essential fields
     */
    public Reorder(Long productId, Long supplierId, Integer reorderPoint, Integer reorderQuantity, Integer leadTime) {
        this.productId = productId;
        this.supplierId = supplierId;
        this.reorderPoint = reorderPoint;
        this.reorderQuantity = reorderQuantity;
        this.leadTime = leadTime;
        this.status = ReorderStatus.PENDING;
    }
    
    /**
     * Set default values when persisting a new entity
     */
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (status == null) {
            status = ReorderStatus.PENDING;
        }
    }
    
    /**
     * Check if reorder should be triggered based on current stock
     * 
     * @param currentStock The current stock level to check against reorder point
     * @return true if stock level is at or below reorder point, false otherwise
     */
    public boolean shouldReorder(Integer currentStock) {
        // If current stock is null, assume we should reorder to be safe
        if (currentStock == null) {
            // FIXME: Log this situation as it should not normally occur
            return true;
        }
        
        // Compare current stock with reorder point
        return currentStock <= reorderPoint;
    }
    
    /**
     * Mark reorder as ordered
     */
    public void markAsOrdered() {
        if (status == ReorderStatus.PENDING) {
            this.status = ReorderStatus.ORDERED;
            this.lastOrderDate = LocalDateTime.now();
        } else {
            // TODO: Consider if we should throw an exception for invalid state transition
        }
    }
    
    /**
     * Mark reorder as received
     */
    public void markAsReceived() {
        if (status == ReorderStatus.ORDERED) {
            this.status = ReorderStatus.RECEIVED;
        } else {
            // TODO: Consider if we should throw an exception for invalid state transition
        }
    }
    
    /**
     * Cancel a pending reorder
     */
    public void cancel() {
        if (status == ReorderStatus.PENDING || status == ReorderStatus.ORDERED) {
            this.status = ReorderStatus.CANCELLED;
        } else {
            // TODO: Consider if we should throw an exception for invalid state transition
        }
    }

    // Getters and setters
    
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

    public Integer getReorderPoint() {
        return reorderPoint;
    }

    public void setReorderPoint(Integer reorderPoint) {
        this.reorderPoint = reorderPoint;
    }

    public Integer getReorderQuantity() {
        return reorderQuantity;
    }

    public void setReorderQuantity(Integer reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
    }

    public Integer getLeadTime() {
        return leadTime;
    }

    public void setLeadTime(Integer leadTime) {
        this.leadTime = leadTime;
    }

    public ReorderStatus getStatus() {
        return status;
    }

    public void setStatus(ReorderStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getLastOrderDate() {
        return lastOrderDate;
    }

    public void setLastOrderDate(LocalDateTime lastOrderDate) {
        this.lastOrderDate = lastOrderDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Reorder reorder = (Reorder) o;
        return Objects.equals(id, reorder.id) &&
               Objects.equals(productId, reorder.productId) &&
               Objects.equals(supplierId, reorder.supplierId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, supplierId);
    }

    @Override
    public String toString() {
        return "Reorder{" +
                "id=" + id +
                ", productId=" + productId +
                ", supplierId=" + supplierId +
                ", reorderPoint=" + reorderPoint +
                ", reorderQuantity=" + reorderQuantity +
                ", leadTime=" + leadTime +
                ", status=" + status +
                ", createdDate=" + createdDate +
                ", lastOrderDate=" + lastOrderDate +
                '}';
    }
}