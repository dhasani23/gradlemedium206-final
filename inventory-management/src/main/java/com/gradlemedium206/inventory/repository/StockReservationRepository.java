package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.StockReservation;
import com.gradlemedium206.inventory.model.StockReservation.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA repository for stock reservation entity operations including reservation queries and management.
 * This repository provides methods to query stock reservations by various criteria including order ID,
 * product ID, expiration time, and status.
 */
@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    
    /**
     * Find all stock reservations associated with a specific order.
     * 
     * @param orderId the ID of the order to find reservations for
     * @return a list of stock reservations for the given order
     */
    List<StockReservation> findByOrderId(Long orderId);
    
    /**
     * Find all stock reservations for a specific product.
     * This is useful for inventory management when tracking reserved quantities for a product.
     * 
     * @param productId the ID of the product to find reservations for
     * @return a list of stock reservations for the given product
     */
    List<StockReservation> findByProductId(Long productId);
    
    /**
     * Find all expired stock reservations based on expiration time.
     * This is useful for cleanup processes that release expired reservations.
     * 
     * @param expirationTime reservations that expire before this time will be returned
     * @return a list of expired stock reservations
     */
    List<StockReservation> findByExpirationTimeBefore(LocalDateTime expirationTime);
    
    /**
     * Find all stock reservations with a specific status.
     * Common statuses include ACTIVE, EXPIRED, CONFIRMED, CANCELLED.
     * 
     * @param status the reservation status to filter by
     * @return a list of stock reservations with the specified status
     */
    List<StockReservation> findByStatus(ReservationStatus status);
    
    /**
     * Find stock reservation for a specific order and product.
     * 
     * @param orderId the ID of the order
     * @param productId the ID of the product
     * @return Optional stock reservation if found
     */
    Optional<StockReservation> findByOrderIdAndProductId(Long orderId, Long productId);
    
    /**
     * Find all stock reservations with a specific status and expiration time before the specified time.
     * 
     * @param status the reservation status to filter by
     * @param expirationTime reservations that expire before this time will be returned
     * @return a list of stock reservations
     */
    List<StockReservation> findByStatusAndExpirationTimeBefore(ReservationStatus status, LocalDateTime expirationTime);
    
    /**
     * Find all stock reservations for a specific product and status.
     * 
     * @param productId the ID of the product
     * @param status the reservation status to filter by
     * @return a list of stock reservations
     */
    List<StockReservation> findByProductIdAndStatus(Long productId, ReservationStatus status);
}