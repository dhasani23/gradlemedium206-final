package com.gradlemedium206.orderprocessing.controller;

import com.gradlemedium206.orderprocessing.dto.ReturnRequestDTO;
import com.gradlemedium206.orderprocessing.service.ReturnService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller handling return request HTTP requests.
 * This controller provides endpoints for creating, retrieving, and managing return requests.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@RestController
@RequestMapping("/api/returns")
public class ReturnController {

    private static final Logger logger = LoggerFactory.getLogger(ReturnController.class);

    private final ReturnService returnService;

    /**
     * Constructor with dependency injection.
     *
     * @param returnService The service for return operations
     */
    @Autowired
    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    /**
     * Creates a new return request based on the request data.
     *
     * @param request The return request data
     * @return ResponseEntity with the created ReturnRequestDTO and HTTP status
     */
    @PostMapping
    public ResponseEntity<ReturnRequestDTO> createReturnRequest(@Valid @RequestBody ReturnRequestDTO request) {
        logger.info("Creating new return request for order ID: {}", request.getOrderId());
        try {
            ReturnRequestDTO createdRequest = returnService.createReturnRequest(request);
            return new ResponseEntity<>(createdRequest, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid return request data: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (RuntimeException e) {
            logger.error("Failed to create return request: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a return request by its ID.
     *
     * @param requestId The ID of the return request to retrieve
     * @return ResponseEntity with the ReturnRequestDTO and HTTP status
     */
    @GetMapping("/{requestId}")
    public ResponseEntity<ReturnRequestDTO> getReturnRequestById(@PathVariable Long requestId) {
        logger.info("Retrieving return request with ID: {}", requestId);
        try {
            ReturnRequestDTO returnRequest = returnService.getReturnRequestById(requestId);
            return new ResponseEntity<>(returnRequest, HttpStatus.OK);
        } catch (RuntimeException e) {
            logger.error("Failed to retrieve return request {}: {}", requestId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Retrieves all return requests associated with a specific order.
     *
     * @param orderId The ID of the order to get return requests for
     * @return ResponseEntity with a list of ReturnRequestDTOs and HTTP status
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ReturnRequestDTO>> getReturnRequestsByOrderId(@PathVariable Long orderId) {
        logger.info("Retrieving return requests for order ID: {}", orderId);
        try {
            List<ReturnRequestDTO> returnRequests = returnService.getReturnRequestsByOrderId(orderId);
            return new ResponseEntity<>(returnRequests, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Failed to retrieve return requests for order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Approves a return request.
     *
     * @param requestId The ID of the return request to approve
     * @return ResponseEntity with the approved ReturnRequestDTO and HTTP status
     */
    @PutMapping("/{requestId}/approve")
    public ResponseEntity<ReturnRequestDTO> approveReturnRequest(@PathVariable Long requestId) {
        logger.info("Approving return request with ID: {}", requestId);
        try {
            ReturnRequestDTO approvedRequest = returnService.approveReturnRequest(requestId);
            return new ResponseEntity<>(approvedRequest, HttpStatus.OK);
        } catch (RuntimeException e) {
            if (e instanceof IllegalStateException) {
                logger.warn("Cannot approve return request {}: {}", requestId, e.getMessage());
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            logger.error("Failed to find return request {}: {}", requestId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error approving return request {}: {}", requestId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Rejects a return request with a specified reason.
     *
     * @param requestId The ID of the return request to reject
     * @param reason The reason for rejection
     * @return ResponseEntity with the rejected ReturnRequestDTO and HTTP status
     */
    @PutMapping("/{requestId}/reject")
    public ResponseEntity<ReturnRequestDTO> rejectReturnRequest(
            @PathVariable Long requestId,
            @RequestParam String reason) {
        logger.info("Rejecting return request with ID: {} for reason: {}", requestId, reason);
        try {
            ReturnRequestDTO rejectedRequest = returnService.rejectReturnRequest(requestId, reason);
            return new ResponseEntity<>(rejectedRequest, HttpStatus.OK);
        } catch (RuntimeException e) {
            if (e instanceof IllegalStateException) {
                logger.warn("Cannot reject return request {}: {}", requestId, e.getMessage());
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            logger.error("Failed to find return request {}: {}", requestId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error rejecting return request {}: {}", requestId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Processes an approved return request, handling inventory updates and refund initiation.
     *
     * @param requestId The ID of the return request to process
     * @return ResponseEntity with the processed ReturnRequestDTO and HTTP status
     */
    @PutMapping("/{requestId}/process")
    public ResponseEntity<ReturnRequestDTO> processReturnRequest(@PathVariable Long requestId) {
        logger.info("Processing return request with ID: {}", requestId);
        try {
            ReturnRequestDTO processedRequest = returnService.processReturnRequest(requestId);
            return new ResponseEntity<>(processedRequest, HttpStatus.OK);
        } catch (RuntimeException e) {
            if (e instanceof IllegalStateException) {
                logger.warn("Cannot process return request {}: {}", requestId, e.getMessage());
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            logger.error("Failed to find return request {}: {}", requestId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Error processing return request {}: {}", requestId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // TODO: Add endpoint for calculating refund amount once the service method is implemented
    // @GetMapping("/{requestId}/calculate-refund")
    // public ResponseEntity<ReturnRequestDTO> calculateRefundAmount(@PathVariable Long requestId) { ... }

    // TODO: Add endpoint for cancelling return requests once the service method is implemented
    // @PutMapping("/{requestId}/cancel")
    // public ResponseEntity<ReturnRequestDTO> cancelReturnRequest(@PathVariable Long requestId) { ... }

    // FIXME: Consider adding endpoints for partial returns and exchanges
}