package com.gradlemedium206.orderprocessing.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing order tracking information.
 * 
 * This entity stores detailed tracking information for orders, including
 * carrier information, tracking numbers, estimated delivery dates and 
 * current shipping status.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Entity
@Table(name = "order_tracking")
public class OrderTracking extends BaseEntity {

    /**
     * The order being tracked
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    /**
     * Tracking number from the shipping carrier
     */
    @Column(name = "tracking_number", nullable = false)
    private String trackingNumber;
    
    /**
     * Name of the shipping carrier
     */
    @Column(name = "carrier", nullable = false)
    private String carrier;
    
    /**
     * Estimated delivery date and time
     */
    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;
    
    /**
     * Current location of the package
     */
    @Column(name = "current_location")
    private String currentLocation;
    
    /**
     * Current delivery status
     */
    @Column(name = "delivery_status", nullable = false)
    private String deliveryStatus;

    /**
     * Default constructor required by JPA
     */
    public OrderTracking() {
        // Required by JPA
    }

    /**
     * Constructs a new OrderTracking with the essential information
     *
     * @param order The order being tracked
     * @param trackingNumber Tracking number from the shipping carrier
     * @param carrier Name of the shipping carrier
     * @param deliveryStatus Initial delivery status
     */
    public OrderTracking(Order order, String trackingNumber, String carrier, String deliveryStatus) {
        this.order = order;
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.deliveryStatus = deliveryStatus;
    }

    /**
     * Update the current location of the package
     *
     * @param location New location of the package
     */
    public void updateLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be null or empty");
        }
        
        this.currentLocation = location;
        
        // TODO: Consider logging location history instead of just current state
        // TODO: Trigger notification based on significant location changes
    }

    /**
     * Update the delivery status of the package
     *
     * @param status New delivery status
     */
    public void updateDeliveryStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery status cannot be null or empty");
        }
        
        // Store the previous status for event triggering
        String previousStatus = this.deliveryStatus;
        this.deliveryStatus = status;
        
        // FIXME: Need to implement validation for valid status transitions
        
        // If status changed to "Delivered", update the order status accordingly
        if ("Delivered".equalsIgnoreCase(status) && 
            !status.equalsIgnoreCase(previousStatus) && 
            order != null) {
            // TODO: Implement proper integration with OrderService to update order status
        }
    }

    /**
     * Check if the order has been delivered
     *
     * @return true if the order has been delivered, false otherwise
     */
    public boolean isDelivered() {
        return "Delivered".equalsIgnoreCase(deliveryStatus);
    }

    // Getters and Setters

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public LocalDateTime getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(LocalDateTime estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        OrderTracking that = (OrderTracking) o;
        return Objects.equals(order, that.order) && 
               Objects.equals(trackingNumber, that.trackingNumber) &&
               Objects.equals(carrier, that.carrier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), order, trackingNumber, carrier);
    }

    @Override
    public String toString() {
        return "OrderTracking{" +
                "orderId=" + (order != null ? order.getId() : null) +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", carrier='" + carrier + '\'' +
                ", estimatedDelivery=" + estimatedDelivery +
                ", currentLocation='" + currentLocation + '\'' +
                ", deliveryStatus='" + deliveryStatus + '\'' +
                '}';
    }
    
    // TODO: Add support for tracking history to maintain a log of status changes
    // TODO: Add integration with carrier APIs for real-time tracking updates
}