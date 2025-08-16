package com.gradlemedium206.inventory.service;

import com.gradlemedium206.inventory.model.StockReservation;
import com.gradlemedium206.inventory.model.StockReservation.ReservationStatus;
import com.gradlemedium206.inventory.repository.StockReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing stock reservations for pending orders, reservation expiration, and reservation cleanup.
 * Handles the process of reserving stock for pending orders, releasing reservations, confirming reservations
 * after orders are completed, and cleaning up expired reservations.
 */
@Service
public class StockReservationService {
    
    private static final Logger logger = LoggerFactory.getLogger(StockReservationService.class);
    
    private final StockReservationRepository stockReservationRepository;
    private final StockService stockService;
    private final StockEventPublisher stockEventPublisher;
    
    @Value("${inventory.reservation.expirationMinutes:30}")
    private int reservationExpirationMinutes;

    /**
     * Constructor for StockReservationService with required dependencies.
     *
     * @param stockReservationRepository Repository for stock reservation data access
     * @param stockService Service for stock operations
     * @param stockEventPublisher Publisher for stock-related events
     */
    @Autowired
    public StockReservationService(
            StockReservationRepository stockReservationRepository,
            StockService stockService,
            StockEventPublisher stockEventPublisher) {
        this.stockReservationRepository = stockReservationRepository;
        this.stockService = stockService;
        this.stockEventPublisher = stockEventPublisher;
    }

    /**
     * Reserve stock for a pending order. This method creates a reservation record and
     * decreases the available stock count. If there's insufficient stock, throws an exception.
     *
     * @param productId The product ID for which stock is to be reserved
     * @param quantity The quantity of stock to reserve
     * @param orderId The order ID for which the reservation is being made
     * @return The created stock reservation
     * @throws IllegalArgumentException if parameters are invalid
     * @throws IllegalStateException if there is insufficient stock
     */
    @Transactional
    public StockReservation reserveStock(Long productId, Integer quantity, Long orderId) {
        // Validate parameters
        if (productId == null || quantity == null || orderId == null) {
            throw new IllegalArgumentException("Product ID, quantity, and order ID are required");
        }
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        logger.debug("Attempting to reserve {} units of product {} for order {}", quantity, productId, orderId);
        
        // Check if there's already a reservation for this order and product
        Optional<StockReservation> existingReservation = 
                stockReservationRepository.findByOrderIdAndProductId(orderId, productId);
        
        if (existingReservation.isPresent()) {
            logger.info("Reservation already exists for order {} and product {}. Updating quantity.",
                    orderId, productId);
            
            // Update the existing reservation
            StockReservation reservation = existingReservation.get();
            int additionalQuantity = quantity - reservation.getQuantity();
            
            // If additional quantity is needed, adjust the stock
            if (additionalQuantity > 0) {
                try {
                    // Try to adjust stock for additional quantity
                    stockService.adjustStock(productId, -additionalQuantity, 
                            "Additional reservation for order " + orderId);
                    reservation.setQuantity(quantity);
                } catch (IllegalArgumentException e) {
                    logger.error("Failed to reserve additional stock: {}", e.getMessage());
                    throw new IllegalStateException("Insufficient stock for additional reservation", e);
                }
            } else if (additionalQuantity < 0) {
                // Release some of the reservation
                int quantityToRelease = Math.abs(additionalQuantity);
                stockService.adjustStock(productId, quantityToRelease,
                        "Partial reservation release for order " + orderId);
                reservation.setQuantity(quantity);
            }
            
            // Update expiration time
            reservation.setExpirationTime(LocalDateTime.now().plusMinutes(reservationExpirationMinutes));
            return stockReservationRepository.save(reservation);
        }
        
        try {
            // Try to adjust stock
            stockService.adjustStock(productId, -quantity, "Reserved for order " + orderId);
            
            // Create a new reservation
            StockReservation reservation = new StockReservation();
            reservation.setProductId(productId);
            reservation.setOrderId(orderId);
            reservation.setQuantity(quantity);
            reservation.setStatus(ReservationStatus.ACTIVE);
            reservation.setCreatedDate(LocalDateTime.now());
            reservation.setExpirationTime(LocalDateTime.now().plusMinutes(reservationExpirationMinutes));
            
            StockReservation savedReservation = stockReservationRepository.save(reservation);
            
            // Publish reservation event
            stockEventPublisher.publishStockReservationEvent(
                savedReservation.getId(), 
                productId, 
                quantity
            );
            
            return savedReservation;
        } catch (IllegalArgumentException e) {
            logger.error("Failed to reserve stock: {}", e.getMessage());
            throw new IllegalStateException("Insufficient stock for reservation", e);
        }
    }

    /**
     * Release a stock reservation, returning the reserved quantity back to available stock.
     *
     * @param reservationId The ID of the reservation to release
     * @throws IllegalArgumentException if reservation is not found
     */
    @Transactional
    public void releaseReservation(Long reservationId) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation ID is required");
        }
        
        logger.debug("Attempting to release reservation with ID: {}", reservationId);
        
        // Find the reservation
        Optional<StockReservation> reservationOptional = stockReservationRepository.findById(reservationId);
        
        if (!reservationOptional.isPresent()) {
            logger.error("Reservation not found for ID: {}", reservationId);
            throw new IllegalArgumentException("Reservation not found for ID: " + reservationId);
        }
        
        StockReservation reservation = reservationOptional.get();
        
        // Don't release already confirmed reservations
        if (ReservationStatus.CONFIRMED.equals(reservation.getStatus())) {
            logger.warn("Attempted to release a confirmed reservation: {}", reservationId);
            return;
        }
        
        // Return stock
        stockService.adjustStock(
                reservation.getProductId(),
                reservation.getQuantity(),
                "Released reservation for order " + reservation.getOrderId());
        
        // Update reservation status
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCreatedDate(LocalDateTime.now());
        stockReservationRepository.save(reservation);
        
        // Publish event
        stockEventPublisher.publishStockReservationEvent(
            reservationId,
            reservation.getProductId(),
            reservation.getQuantity()
        );
        
        logger.info("Released reservation {} for product {} and order {}", 
                reservationId, reservation.getProductId(), reservation.getOrderId());
    }

    /**
     * Confirm a stock reservation when an order is completed. This finalizes the stock deduction.
     *
     * @param reservationId The ID of the reservation to confirm
     * @throws IllegalArgumentException if reservation is not found
     */
    @Transactional
    public void confirmReservation(Long reservationId) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation ID is required");
        }
        
        logger.debug("Attempting to confirm reservation with ID: {}", reservationId);
        
        // Find the reservation
        Optional<StockReservation> reservationOptional = stockReservationRepository.findById(reservationId);
        
        if (!reservationOptional.isPresent()) {
            logger.error("Reservation not found for ID: {}", reservationId);
            throw new IllegalArgumentException("Reservation not found for ID: " + reservationId);
        }
        
        StockReservation reservation = reservationOptional.get();
        
        // Check if already confirmed
        if (ReservationStatus.CONFIRMED.equals(reservation.getStatus())) {
            logger.warn("Reservation already confirmed: {}", reservationId);
            return;
        }
        
        // Check if the reservation was released
        if (ReservationStatus.CANCELLED.equals(reservation.getStatus())) {
            logger.error("Cannot confirm a cancelled reservation: {}", reservationId);
            throw new IllegalStateException("Cannot confirm a cancelled reservation: " + reservationId);
        }
        
        // No need to adjust stock here since it was already adjusted during reservation
        // Just update the reservation status
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setConfirmedDate(LocalDateTime.now());
        stockReservationRepository.save(reservation);
        
        // Publish event
        stockEventPublisher.publishStockReservationEvent(
            reservationId,
            reservation.getProductId(),
            reservation.getQuantity()
        );
        
        logger.info("Confirmed reservation {} for product {} and order {}", 
                reservationId, reservation.getProductId(), reservation.getOrderId());
    }

    /**
     * Clean up expired reservations automatically. This method returns the reserved
     * quantities back to available stock for all reservations that have expired.
     * This method is scheduled to run periodically.
     *
     * @return The number of reservations that were cleaned up
     */
    @Transactional
    @Scheduled(fixedRateString = "${inventory.reservation.cleanupIntervalMs:300000}")
    public int cleanupExpiredReservations() {
        logger.debug("Starting cleanup of expired reservations");
        
        // Find all expired and pending reservations
        List<StockReservation> expiredReservations = 
                stockReservationRepository.findByStatusAndExpirationTimeBefore(
                        ReservationStatus.ACTIVE, 
                        LocalDateTime.now());
        
        int count = 0;
        
        // Process each expired reservation
        for (StockReservation reservation : expiredReservations) {
            try {
                // Return stock
                stockService.adjustStock(
                        reservation.getProductId(),
                        reservation.getQuantity(),
                        "Expired reservation for order " + reservation.getOrderId());
                
                // Update reservation status
                reservation.setStatus(ReservationStatus.EXPIRED);
                reservation.setConfirmedDate(LocalDateTime.now()); // Using confirmed date field for expiration
                stockReservationRepository.save(reservation);
                
                // Publish event
                stockEventPublisher.publishStockReservationEvent(
                    reservation.getId(),
                    reservation.getProductId(),
                    reservation.getQuantity()
                );
                
                count++;
            } catch (Exception e) {
                logger.error("Error cleaning up reservation {}: {}", reservation.getId(), e.getMessage(), e);
                // Continue with next reservation even if one fails
            }
        }
        
        if (count > 0) {
            logger.info("Cleaned up {} expired reservations", count);
        }
        
        return count;
    }
    
    /**
     * Get a specific reservation by ID.
     *
     * @param reservationId The ID of the reservation to retrieve
     * @return The reservation, if found
     * @throws IllegalArgumentException if reservation is not found
     */
    public StockReservation getReservation(Long reservationId) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation ID is required");
        }
        
        return stockReservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation not found for ID: " + reservationId));
    }
    
    /**
     * Get all reservations for a specific order.
     *
     * @param orderId The ID of the order
     * @return List of reservations for the order
     */
    public List<StockReservation> getReservationsByOrder(Long orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID is required");
        }
        
        return stockReservationRepository.findByOrderId(orderId);
    }
    
    /**
     * Get all pending reservations for a specific product.
     *
     * @param productId The ID of the product
     * @return List of pending reservations for the product
     */
    public List<StockReservation> getPendingReservationsForProduct(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        
        return stockReservationRepository.findByProductIdAndStatus(productId, ReservationStatus.ACTIVE);
    }
}