package com.gradlemedium206.orderprocessing.repository;

import com.gradlemedium206.orderprocessing.model.ReturnRequest;
import com.gradlemedium206.orderprocessing.enums.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for ReturnRequest entity operations.
 * 
 * This repository provides database access methods for ReturnRequest entities,
 * including custom query methods for finding return requests by different criteria.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {
    
    /**
     * Find all return requests for a specific order
     * 
     * @param orderId the ID of the order
     * @return a list of return requests associated with the order
     */
    List<ReturnRequest> findByOrderId(Long orderId);
    
    /**
     * Find return requests by status
     * 
     * @param status the return status to search for
     * @return a list of return requests with the specified status
     */
    List<ReturnRequest> findByStatus(ReturnStatus status);
    
    /**
     * Find return request by order ID and status
     * 
     * @param orderId the ID of the order
     * @param status the return status to search for
     * @return an Optional containing the return request if found
     */
    Optional<ReturnRequest> findByOrderIdAndStatus(Long orderId, ReturnStatus status);
    
    /**
     * Find all return requests that are eligible for refund processing
     * This includes requests in INSPECTION_IN_PROGRESS and ITEM_RECEIVED statuses
     * 
     * @return a list of return requests eligible for refund
     */
    List<ReturnRequest> findByStatusIn(List<ReturnStatus> statuses);
    
    /**
     * Count return requests by status
     * 
     * @param status the return status to count
     * @return the number of return requests with the specified status
     */
    long countByStatus(ReturnStatus status);
    
    /**
     * Find most recent return request for a specific order
     * 
     * @param orderId the ID of the order
     * @return an Optional containing the most recent return request if found
     */
    Optional<ReturnRequest> findTopByOrderIdOrderByRequestDateDesc(Long orderId);
    
    // TODO: Add method to find return requests pending for more than X days
    // TODO: Add methods to support bulk processing of return requests
    
    // FIXME: Optimize query performance for large result sets
}