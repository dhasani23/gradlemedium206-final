package com.gradlemedium206.inventory.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.PrePersist;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a reservation of product stock for a specific order.
 * Reservations have a limited lifetime and can be confirmed or cancelled.
 */
@Entity
@Table(name = "stock_reservation")
public class StockReservation {

    /**
     * Possible states for a stock reservation.
     */
    public enum ReservationStatus {
        ACTIVE,    // Reservation is active and holding inventory
        EXPIRED,   // Reservation has expired and is no longer valid
        CONFIRMED, // Reservation has been confirmed (order completed)
        CANCELLED  // Reservation has been explicitly cancelled
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "expiration_time", nullable = false)
    private LocalDateTime expirationTime;

    @Column(name = "confirmed_date")
    private LocalDateTime confirmedDate;

    /**
     * Default constructor required by JPA.
     */
    public StockReservation() {
    }

    /**
     * Creates a new stock reservation with specified details.
     *
     * @param productId The ID of the product being reserved
     * @param orderId The ID of the order this reservation belongs to
     * @param quantity The quantity of stock being reserved
     * @param expirationTime When this reservation expires
     */
    public StockReservation(Long productId, Long orderId, Integer quantity, LocalDateTime expirationTime) {
        this.productId = productId;
        this.orderId = orderId;
        this.quantity = quantity;
        this.expirationTime = expirationTime;
        this.status = ReservationStatus.ACTIVE;
    }

    /**
     * Set initial values when persisting a new entity.
     */
    @PrePersist
    public void prePersist() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (status == null) {
            status = ReservationStatus.ACTIVE;
        }
    }

    /**
     * Checks if the reservation has expired based on the current time.
     *
     * @return true if the reservation has expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expirationTime) || status == ReservationStatus.EXPIRED;
    }

    /**
     * Confirms the reservation, changing its status to CONFIRMED.
     * Sets the confirmation date to the current time.
     */
    public void confirm() {
        // FIXME: Add validation to prevent confirming already expired reservations
        if (status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.CONFIRMED;
            this.confirmedDate = LocalDateTime.now();
        } else {
            // TODO: Consider throwing an exception if the reservation can't be confirmed
        }
    }

    /**
     * Cancels the reservation, changing its status to CANCELLED.
     */
    public void cancel() {
        if (status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.CANCELLED;
        } else {
            // TODO: Consider throwing an exception if the reservation can't be cancelled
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

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(LocalDateTime expirationTime) {
        this.expirationTime = expirationTime;
    }

    public LocalDateTime getConfirmedDate() {
        return confirmedDate;
    }

    public void setConfirmedDate(LocalDateTime confirmedDate) {
        this.confirmedDate = confirmedDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockReservation that = (StockReservation) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "StockReservation{" +
                "id=" + id +
                ", productId=" + productId +
                ", orderId=" + orderId +
                ", quantity=" + quantity +
                ", status=" + status +
                ", expirationTime=" + expirationTime +
                '}';
    }
}