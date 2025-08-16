package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing order history and audit trail.
 * 
 * This entity captures changes in order status over time, recording who made the change,
 * when it was made, and any notes associated with the status change. It serves as an
 * audit log for tracking the order lifecycle and provides a history of all status transitions.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Entity
@Table(name = "order_history")
public class OrderHistory extends BaseEntity {

    /**
     * The order this history entry belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    /**
     * Previous status of the order
     */
    @Column(name = "previous_status", nullable = false)
    private String previousStatus;
    
    /**
     * New status of the order
     */
    @Column(name = "new_status", nullable = false)
    private String newStatus;
    
    /**
     * Date and time of the status change
     */
    @Column(name = "change_date", nullable = false)
    private LocalDateTime changeDate;
    
    /**
     * User who made the change
     */
    @Column(name = "changed_by", nullable = false)
    private String changedBy;
    
    /**
     * Notes about the status change
     */
    @Column(name = "notes", length = 500)
    private String notes;
    
    /**
     * Default constructor required by JPA
     */
    public OrderHistory() {
        // Required by JPA
    }
    
    /**
     * Create a new history entry for an order status change
     * 
     * @param order The order being modified
     * @param previousStatus Previous status of the order
     * @param newStatus New status of the order
     * @param changedBy User who made the change
     */
    public OrderHistory(Order order, String previousStatus, String newStatus, String changedBy) {
        this.order = order;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changeDate = LocalDateTime.now();
    }
    
    /**
     * Create a new history entry for an order status change with notes
     * 
     * @param order The order being modified
     * @param previousStatus Previous status of the order
     * @param newStatus New status of the order
     * @param changedBy User who made the change
     * @param notes Notes about the status change
     */
    public OrderHistory(Order order, String previousStatus, String newStatus, String changedBy, String notes) {
        this(order, previousStatus, newStatus, changedBy);
        this.notes = notes;
    }
    
    /**
     * Record a status change in the order history
     * 
     * @param oldStatus Previous status of the order
     * @param newStatus New status of the order
     * @param user User who made the change
     */
    public void recordStatusChange(String oldStatus, String newStatus, String user) {
        this.previousStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = user;
        this.changeDate = LocalDateTime.now();
        
        // FIXME: Consider adding validation to ensure statuses are valid enum values
        // TODO: Add notification trigger for significant status changes
    }
    
    /**
     * Determines if this status change is a significant milestone in the order lifecycle
     * that may require special handling or notifications
     * 
     * @return true if this is a significant status change, false otherwise
     */
    public boolean isSignificantChange() {
        // Example implementation - consider order cancelled or completed as significant
        return "CANCELLED".equals(newStatus) || 
               "COMPLETED".equals(newStatus) || 
               "SHIPPED".equals(newStatus);
    }
    
    // Getters and Setters

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public LocalDateTime getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(LocalDateTime changeDate) {
        this.changeDate = changeDate;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        OrderHistory that = (OrderHistory) o;
        return Objects.equals(order, that.order) && 
               Objects.equals(changeDate, that.changeDate) && 
               Objects.equals(changedBy, that.changedBy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), order, changeDate, changedBy);
    }

    @Override
    public String toString() {
        return "OrderHistory{" +
                "orderId=" + (order != null ? order.getId() : null) +
                ", previousStatus='" + previousStatus + '\'' +
                ", newStatus='" + newStatus + '\'' +
                ", changeDate=" + changeDate +
                ", changedBy='" + changedBy + '\'' +
                '}';
    }
}