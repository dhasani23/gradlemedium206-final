package com.gradlemedium206.orderprocessing.dto;

import com.gradlemedium206.common.dto.BaseDto;
import com.gradlemedium206.orderprocessing.enums.ReturnStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Transfer Object for return request information.
 * 
 * This class encapsulates the data related to a customer return request
 * and is used for transferring return information between system layers.
 * It extends the BaseDto to inherit common fields and behaviors.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public class ReturnRequestDTO extends BaseDto {

    /**
     * ID of the order for which the return is requested
     */
    private Long orderId;
    
    /**
     * Reason provided by the customer for the return request
     */
    private String returnReason;
    
    /**
     * Current status of the return request in the processing workflow
     */
    private ReturnStatus status;
    
    /**
     * Date and time when the return was initially requested
     */
    private LocalDateTime requestDate;
    
    /**
     * Amount to be refunded to the customer for this return
     */
    private BigDecimal returnAmount;
    
    /**
     * Internal notes added by administrators during return processing
     */
    private String adminNotes;
    
    /**
     * Default constructor
     */
    public ReturnRequestDTO() {
        // Default empty constructor
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param id The unique identifier
     * @param createdAt Creation timestamp
     * @param updatedAt Last update timestamp
     * @param orderId ID of the order being returned
     * @param returnReason Reason for the return
     * @param status Current status of the return request
     * @param requestDate Date when return was requested
     * @param returnAmount Amount to be refunded
     * @param adminNotes Administrative notes
     */
    public ReturnRequestDTO(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, 
                          Long orderId, String returnReason, ReturnStatus status,
                          LocalDateTime requestDate, BigDecimal returnAmount, String adminNotes) {
        super(id, createdAt, updatedAt);
        this.orderId = orderId;
        this.returnReason = returnReason;
        this.status = status;
        this.requestDate = requestDate;
        this.returnAmount = returnAmount;
        this.adminNotes = adminNotes;
    }
    
    /**
     * Gets the ID of the order for which return is requested
     * 
     * @return The order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Sets the ID of the order for which return is requested
     * 
     * @param orderId The order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    /**
     * Gets the reason for the return request
     * 
     * @return The return reason
     */
    public String getReturnReason() {
        return returnReason;
    }
    
    /**
     * Sets the reason for the return request
     * 
     * @param returnReason The return reason to set
     */
    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }
    
    /**
     * Gets the current status of the return request
     * 
     * @return The return status
     */
    public ReturnStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the current status of the return request
     * 
     * @param status The return status to set
     */
    public void setStatus(ReturnStatus status) {
        this.status = status;
    }
    
    /**
     * Gets the date when the return was requested
     * 
     * @return The request date
     */
    public LocalDateTime getRequestDate() {
        return requestDate;
    }
    
    /**
     * Sets the date when the return was requested
     * 
     * @param requestDate The request date to set
     */
    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }
    
    /**
     * Gets the amount to be refunded
     * 
     * @return The return amount
     */
    public BigDecimal getReturnAmount() {
        return returnAmount;
    }
    
    /**
     * Sets the amount to be refunded
     * 
     * @param returnAmount The return amount to set
     */
    public void setReturnAmount(BigDecimal returnAmount) {
        this.returnAmount = returnAmount;
    }
    
    /**
     * Gets the administrative notes for the return request
     * 
     * @return The admin notes
     */
    public String getAdminNotes() {
        return adminNotes;
    }
    
    /**
     * Sets the administrative notes for the return request
     * 
     * @param adminNotes The admin notes to set
     */
    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }
    
    /**
     * Checks if the return request is in a terminal state
     * 
     * @return true if the return status is a terminal state
     */
    public boolean isCompleted() {
        return status != null && status.isTerminalState();
    }
    
    /**
     * Checks if the return request can be cancelled
     * 
     * @return true if the return can be cancelled in its current state
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }
    
    /**
     * Creates a string representation of the ReturnRequestDTO
     * 
     * @return A string with the DTO's fields
     */
    @Override
    public String toString() {
        return "ReturnRequestDTO{" +
                "id=" + getId() +
                ", orderId=" + orderId +
                ", returnReason='" + returnReason + '\'' +
                ", status=" + status +
                ", requestDate=" + requestDate +
                ", returnAmount=" + returnAmount +
                ", adminNotes='" + (adminNotes != null ? adminNotes.substring(0, Math.min(20, adminNotes.length())) + "..." : null) + '\'' +
                ", createdAt=" + getCreatedAt() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
    
    /**
     * Calculates the hash code for this DTO based on its ID and orderId
     * 
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderId);
    }
    
    /**
     * Checks if this DTO is equal to another object
     * 
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }
        
        ReturnRequestDTO other = (ReturnRequestDTO) obj;
        return Objects.equals(orderId, other.orderId);
    }
    
    /**
     * Builder class for creating ReturnRequestDTO instances using the builder pattern
     */
    public static class Builder {
        private Long id;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Long orderId;
        private String returnReason;
        private ReturnStatus status;
        private LocalDateTime requestDate;
        private BigDecimal returnAmount;
        private String adminNotes;
        
        public Builder() {
            // Default constructor
        }
        
        public Builder withId(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder withCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public Builder withUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }
        
        public Builder withOrderId(Long orderId) {
            this.orderId = orderId;
            return this;
        }
        
        public Builder withReturnReason(String returnReason) {
            this.returnReason = returnReason;
            return this;
        }
        
        public Builder withStatus(ReturnStatus status) {
            this.status = status;
            return this;
        }
        
        public Builder withRequestDate(LocalDateTime requestDate) {
            this.requestDate = requestDate;
            return this;
        }
        
        public Builder withReturnAmount(BigDecimal returnAmount) {
            this.returnAmount = returnAmount;
            return this;
        }
        
        public Builder withAdminNotes(String adminNotes) {
            this.adminNotes = adminNotes;
            return this;
        }
        
        public ReturnRequestDTO build() {
            ReturnRequestDTO dto = new ReturnRequestDTO();
            dto.setId(id);
            dto.setCreatedAt(createdAt);
            dto.setUpdatedAt(updatedAt);
            dto.orderId = orderId;
            dto.returnReason = returnReason;
            dto.status = status;
            dto.requestDate = requestDate;
            dto.returnAmount = returnAmount;
            dto.adminNotes = adminNotes;
            return dto;
        }
    }
    
    // TODO: Add validation annotations for field constraints
    
    // TODO: Implement serialization methods for JSON/XML conversion if needed
    
    // FIXME: Consider adding tracking for return item details and quantities
}