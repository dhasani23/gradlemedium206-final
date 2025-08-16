package com.gradlemedium206.orderprocessing.service;

import com.gradlemedium206.orderprocessing.dto.ReturnRequestDTO;
import java.util.List;

/**
 * Service interface defining return request operations.
 * 
 * This interface provides a contract for managing return requests within the order processing system,
 * including creation, retrieval, approval, rejection, and processing of return requests.
 * Implementations of this service should handle the business logic related to
 * the return process while interacting with the appropriate repositories.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
public interface ReturnService {

    /**
     * Creates a new return request in the system.
     *
     * @param request The ReturnRequestDTO containing the return request details
     * @return The created ReturnRequestDTO with assigned ID and default status
     * @throws IllegalArgumentException if the request data is invalid
     * @throws RuntimeException if the associated order does not exist
     */
    ReturnRequestDTO createReturnRequest(ReturnRequestDTO request);

    /**
     * Retrieves a return request by its ID.
     *
     * @param requestId The ID of the return request to retrieve
     * @return The ReturnRequestDTO with the specified ID
     * @throws RuntimeException if no return request with the given ID exists
     */
    ReturnRequestDTO getReturnRequestById(Long requestId);

    /**
     * Retrieves all return requests associated with a specific order.
     *
     * @param orderId The ID of the order to get return requests for
     * @return A list of ReturnRequestDTOs associated with the specified order
     */
    List<ReturnRequestDTO> getReturnRequestsByOrderId(Long orderId);

    /**
     * Approves a return request, changing its status and potentially
     * initiating refund processes.
     *
     * @param requestId The ID of the return request to approve
     * @return The updated ReturnRequestDTO with approved status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in an approvable state
     */
    ReturnRequestDTO approveReturnRequest(Long requestId);

    /**
     * Rejects a return request with a specified reason.
     *
     * @param requestId The ID of the return request to reject
     * @param reason The reason for rejecting the return request
     * @return The updated ReturnRequestDTO with rejected status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in a rejectable state
     */
    ReturnRequestDTO rejectReturnRequest(Long requestId, String reason);

    /**
     * Processes an approved return request, handling inventory updates,
     * refund initiation, and any other required steps.
     *
     * @param requestId The ID of the return request to process
     * @return The updated ReturnRequestDTO reflecting processing status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in a processable state
     */
    ReturnRequestDTO processReturnRequest(Long requestId);
    
    /**
     * Calculates the refund amount for a return request based on order items,
     * their condition, and return policy.
     * 
     * @param requestId The ID of the return request to calculate refund for
     * @return The updated ReturnRequestDTO with calculated refund amount
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in an appropriate state
     * 
     * TODO: Implement this method in the future
     */
    // ReturnRequestDTO calculateRefundAmount(Long requestId);
    
    /**
     * Cancels a return request that is still in a cancellable state.
     * 
     * @param requestId The ID of the return request to cancel
     * @return The updated ReturnRequestDTO with cancelled status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in a cancellable state
     * 
     * TODO: Implement this method in the future
     */
    // ReturnRequestDTO cancelReturnRequest(Long requestId);
    
    // FIXME: Consider adding methods for partial returns and exchanges
}