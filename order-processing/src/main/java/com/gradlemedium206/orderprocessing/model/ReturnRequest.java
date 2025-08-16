package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.entity.BaseEntity;
import com.gradlemedium206.orderprocessing.enums.ReturnStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing a return request for an order.
 * 
 * This entity stores all information related to customer return requests including
 * the related order, reason for return, current status, requested date, and amount to be refunded.
 * It extends BaseEntity to inherit common fields like id, createdAt, and updatedAt.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Entity
@Table(name = "return_requests")
public class ReturnRequest extends BaseEntity {

    /**
     * The order for which the return is requested
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Reason for the return request provided by the customer
     */
    @Column(name = "return_reason", nullable = false, length = 500)
    private String returnReason;

    /**
     * Current status of the return request
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReturnStatus status;

    /**
     * Date when the return was requested
     */
    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate;

    /**
     * Amount to be refunded
     */
    @Column(name = "return_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal returnAmount;

    /**
     * Administrative notes for the return request
     */
    @Column(name = "admin_notes", length = 1000)
    private String adminNotes;

    /**
     * Default constructor required by JPA
     */
    public ReturnRequest() {
        // Required by JPA
    }

    /**
     * Create a new return request with basic information
     * 
     * @param order The order for which the return is requested
     * @param returnReason Reason for the return request
     * @param returnAmount Amount to be refunded
     */
    public ReturnRequest(Order order, String returnReason, BigDecimal returnAmount) {
        this.order = order;
        this.returnReason = returnReason;
        this.returnAmount = returnAmount;
        this.requestDate = LocalDateTime.now();
        this.status = ReturnStatus.CREATED;
        this.adminNotes = "";
    }

    /**
     * Approve the return request.
     * Changes status to APPROVED and adds a note about approval.
     * 
     * @throws IllegalStateException if the return request cannot be approved in its current state
     */
    public void approve() {
        // Only allow approval from specific statuses
        if (status != ReturnStatus.CREATED && status != ReturnStatus.SUBMITTED && 
            status != ReturnStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Return request cannot be approved from status: " + status);
        }
        
        status = ReturnStatus.APPROVED;
        addAdminNote("Return request approved on " + LocalDateTime.now());
    }

    /**
     * Reject the return request with a reason.
     * Changes status to REJECTED and adds the rejection reason as a note.
     * 
     * @param reason The reason for rejecting the return request
     * @throws IllegalArgumentException if reason is null or empty
     * @throws IllegalStateException if the return request cannot be rejected in its current state
     */
    public void reject(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Rejection reason cannot be empty");
        }
        
        // Only allow rejection from specific statuses
        if (status != ReturnStatus.CREATED && status != ReturnStatus.SUBMITTED && 
            status != ReturnStatus.UNDER_REVIEW && status != ReturnStatus.INSPECTION_IN_PROGRESS) {
            throw new IllegalStateException("Return request cannot be rejected from status: " + status);
        }
        
        if (status == ReturnStatus.INSPECTION_IN_PROGRESS) {
            status = ReturnStatus.DENIED_AFTER_INSPECTION;
        } else {
            status = ReturnStatus.REJECTED;
        }
        
        addAdminNote("Return request rejected: " + reason);
    }

    /**
     * Process the return request.
     * Advances the return request through its workflow based on current status.
     * 
     * @throws IllegalStateException if the return request is in a terminal state or cannot be processed
     */
    public void process() {
        if (status.isTerminalState()) {
            throw new IllegalStateException("Cannot process return request in terminal state: " + status);
        }
        
        // State machine logic for processing return request
        switch (status) {
            case CREATED:
                status = ReturnStatus.SUBMITTED;
                addAdminNote("Return request submitted for processing");
                break;
            case SUBMITTED:
                status = ReturnStatus.UNDER_REVIEW;
                addAdminNote("Return request under review");
                break;
            case UNDER_REVIEW:
                status = ReturnStatus.AWAITING_ITEM;
                addAdminNote("Customer instructed to return item(s)");
                break;
            case APPROVED:
                status = ReturnStatus.AWAITING_ITEM;
                addAdminNote("Customer instructed to return item(s)");
                break;
            case AWAITING_ITEM:
                status = ReturnStatus.ITEM_IN_TRANSIT;
                addAdminNote("Item(s) in transit to warehouse");
                break;
            case ITEM_IN_TRANSIT:
                status = ReturnStatus.ITEM_RECEIVED;
                addAdminNote("Item(s) received at warehouse");
                break;
            case ITEM_RECEIVED:
                status = ReturnStatus.INSPECTION_IN_PROGRESS;
                addAdminNote("Item(s) inspection started");
                break;
            case INSPECTION_IN_PROGRESS:
                status = ReturnStatus.REFUND_IN_PROGRESS;
                addAdminNote("Item(s) inspection passed, processing refund");
                break;
            case REFUND_IN_PROGRESS:
                status = ReturnStatus.REFUND_ISSUED;
                addAdminNote("Refund issued for amount: " + returnAmount);
                break;
            case REFUND_ISSUED:
                status = ReturnStatus.COMPLETED;
                addAdminNote("Return process completed");
                break;
            default:
                throw new IllegalStateException("Cannot process return request from current state: " + status);
        }
    }

    /**
     * Add an administrative note to the return request.
     * Notes are separated by newline characters.
     * 
     * @param note The note to add
     * @throws IllegalArgumentException if note is null or empty
     */
    private void addAdminNote(String note) {
        if (note == null || note.trim().isEmpty()) {
            throw new IllegalArgumentException("Admin note cannot be empty");
        }
        
        if (adminNotes == null || adminNotes.trim().isEmpty()) {
            adminNotes = note;
        } else {
            adminNotes += "\n" + note;
        }
    }

    /**
     * Check if this return request can be cancelled in its current state
     * 
     * @return true if the return request can be cancelled
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }

    /**
     * Check if the return request is eligible for refund
     * 
     * @return true if the return request is eligible for refund
     */
    public boolean isEligibleForRefund() {
        return status != null && status.canProceedToRefund();
    }

    // Getters and Setters

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public ReturnStatus getStatus() {
        return status;
    }

    public void setStatus(ReturnStatus status) {
        this.status = status;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public BigDecimal getReturnAmount() {
        return returnAmount;
    }

    public void setReturnAmount(BigDecimal returnAmount) {
        this.returnAmount = returnAmount;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        ReturnRequest that = (ReturnRequest) o;
        return Objects.equals(getId(), that.getId()) &&
               Objects.equals(order, that.order) &&
               Objects.equals(requestDate, that.requestDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), order, requestDate);
    }

    @Override
    public String toString() {
        return "ReturnRequest{" +
                "id=" + getId() +
                ", order=" + (order != null ? order.getOrderNumber() : "null") +
                ", status=" + status +
                ", requestDate=" + requestDate +
                ", returnAmount=" + returnAmount +
                '}';
    }
    
    // TODO: Add validation for return eligibility based on order age
    // TODO: Implement integration with inventory management for returned items
    // FIXME: Need to implement proper security checks for status transitions
}