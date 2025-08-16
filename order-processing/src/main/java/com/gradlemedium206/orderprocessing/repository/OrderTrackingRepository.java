package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.model.OrderTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for OrderTracking entity operations.
 * This repository provides methods to interact with order tracking data in the database.
 */
@Repository
public interface OrderTrackingRepository extends JpaRepository<OrderTracking, Long> {
    
    /**
     * Finds tracking information for a specific order by its ID.
     *
     * @param orderId the ID of the order to find tracking information for
     * @return an Optional containing the tracking information if found, empty otherwise
     */
    Optional<OrderTracking> findByOrderId(Long orderId);
    
    /**
     * Finds tracking information by the tracking number provided by the carrier.
     *
     * @param trackingNumber the tracking number to search for
     * @return an Optional containing the tracking information if found, empty otherwise
     */
    Optional<OrderTracking> findByTrackingNumber(String trackingNumber);
    
    /**
     * Finds all tracking information associated with a specific carrier.
     *
     * @param carrier the name of the shipping carrier to search for
     * @return a List of OrderTracking entities associated with the specified carrier
     */
    List<OrderTracking> findByCarrier(String carrier);
    
    // TODO: Add method to find tracking information by delivery status
    
    // FIXME: The findByOrderId method assumes a one-to-one relationship between Order and OrderTracking,
    // but we might need to support multiple tracking entries per order in the future
}