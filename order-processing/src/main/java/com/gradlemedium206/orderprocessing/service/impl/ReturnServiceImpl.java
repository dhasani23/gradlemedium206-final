package com.gradlemedium206.orderprocessing.service.impl;

import com.gradlemedium206.orderprocessing.dto.ReturnRequestDTO;
import com.gradlemedium206.orderprocessing.enums.ReturnStatus;
import com.gradlemedium206.orderprocessing.model.Order;
import com.gradlemedium206.orderprocessing.model.OrderItem;
import com.gradlemedium206.orderprocessing.model.ReturnRequest;
import com.gradlemedium206.orderprocessing.repository.OrderRepository;
import com.gradlemedium206.orderprocessing.repository.ReturnRequestRepository;
import com.gradlemedium206.orderprocessing.service.ReturnService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ReturnService interface providing return request functionality.
 * 
 * This class handles all business logic related to return requests including 
 * creation, retrieval, approval, rejection, and processing of return requests.
 * It interacts with the ReturnRequestRepository and OrderRepository to persist
 * and retrieve return request data.
 * 
 * @author GradleMedium206
 * @version 1.0
 */
@Service
public class ReturnServiceImpl implements ReturnService {

    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;

    /**
     * Constructor with dependency injection
     * 
     * @param returnRequestRepository Repository for return request data access
     * @param orderRepository Repository for order data access
     */
    @Autowired
    public ReturnServiceImpl(ReturnRequestRepository returnRequestRepository, 
                             OrderRepository orderRepository) {
        this.returnRequestRepository = returnRequestRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Creates a new return request in the system.
     *
     * @param requestDTO The ReturnRequestDTO containing the return request details
     * @return The created ReturnRequestDTO with assigned ID and default status
     * @throws IllegalArgumentException if the request data is invalid
     * @throws RuntimeException if the associated order does not exist
     */
    @Override
    @Transactional
    public ReturnRequestDTO createReturnRequest(ReturnRequestDTO requestDTO) {
        // Validate the return request
        if (!validateReturnRequest(requestDTO)) {
            throw new IllegalArgumentException("Invalid return request data");
        }

        // Find the order for which return is requested
        Order order = orderRepository.findById(requestDTO.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + requestDTO.getOrderId()));

        // Calculate refund amount if not provided
        BigDecimal refundAmount = requestDTO.getReturnAmount();
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            refundAmount = calculateRefundAmount(order.getId());
            requestDTO.setReturnAmount(refundAmount);
        }

        // Create and persist the return request entity
        ReturnRequest returnRequest = new ReturnRequest();
        returnRequest.setOrder(order);
        returnRequest.setReturnReason(requestDTO.getReturnReason());
        returnRequest.setStatus(ReturnStatus.CREATED);
        returnRequest.setRequestDate(LocalDateTime.now());
        returnRequest.setReturnAmount(refundAmount);
        returnRequest.setAdminNotes(requestDTO.getAdminNotes());

        // Save the return request
        ReturnRequest savedRequest = returnRequestRepository.save(returnRequest);
        
        // Convert back to DTO and return
        return convertToDto(savedRequest);
    }

    /**
     * Retrieves a return request by its ID.
     *
     * @param requestId The ID of the return request to retrieve
     * @return The ReturnRequestDTO with the specified ID
     * @throws RuntimeException if no return request with the given ID exists
     */
    @Override
    @Transactional(readOnly = true)
    public ReturnRequestDTO getReturnRequestById(Long requestId) {
        ReturnRequest returnRequest = returnRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Return request not found with ID: " + requestId));
        
        return convertToDto(returnRequest);
    }

    /**
     * Retrieves all return requests associated with a specific order.
     *
     * @param orderId The ID of the order to get return requests for
     * @return A list of ReturnRequestDTOs associated with the specified order
     */
    @Override
    @Transactional(readOnly = true)
    public List<ReturnRequestDTO> getReturnRequestsByOrderId(Long orderId) {
        // Verify that the order exists
        if (!orderRepository.existsById(orderId)) {
            throw new RuntimeException("Order not found with ID: " + orderId);
        }
        
        List<ReturnRequest> returnRequests = returnRequestRepository.findByOrderId(orderId);
        
        return returnRequests.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Approves a return request, changing its status to APPROVED.
     *
     * @param requestId The ID of the return request to approve
     * @return The updated ReturnRequestDTO with approved status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in an approvable state
     */
    @Override
    @Transactional
    public ReturnRequestDTO approveReturnRequest(Long requestId) {
        ReturnRequest returnRequest = returnRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Return request not found with ID: " + requestId));
        
        try {
            // The approve() method in ReturnRequest handles state validation
            returnRequest.approve();
            return convertToDto(returnRequestRepository.save(returnRequest));
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Cannot approve return request: " + e.getMessage());
        }
    }

    /**
     * Rejects a return request with a specified reason.
     *
     * @param requestId The ID of the return request to reject
     * @param reason The reason for rejecting the return request
     * @return The updated ReturnRequestDTO with rejected status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in a rejectable state
     */
    @Override
    @Transactional
    public ReturnRequestDTO rejectReturnRequest(Long requestId, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Rejection reason cannot be empty");
        }

        ReturnRequest returnRequest = returnRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Return request not found with ID: " + requestId));
        
        try {
            // The reject() method in ReturnRequest handles state validation
            returnRequest.reject(reason);
            return convertToDto(returnRequestRepository.save(returnRequest));
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Cannot reject return request: " + e.getMessage());
        }
    }

    /**
     * Processes an approved return request, handling state transition.
     *
     * @param requestId The ID of the return request to process
     * @return The updated ReturnRequestDTO reflecting processing status
     * @throws RuntimeException if the return request cannot be found
     * @throws IllegalStateException if the return request is not in a processable state
     */
    @Override
    @Transactional
    public ReturnRequestDTO processReturnRequest(Long requestId) {
        ReturnRequest returnRequest = returnRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Return request not found with ID: " + requestId));
        
        try {
            // The process() method in ReturnRequest handles the state machine logic
            returnRequest.process();
            return convertToDto(returnRequestRepository.save(returnRequest));
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Cannot process return request: " + e.getMessage());
        }
    }

    /**
     * Validates return request data to ensure it's valid for processing.
     * Implements necessary business rules for return eligibility.
     *
     * @param requestDTO The return request DTO to validate
     * @return true if the request is valid, false otherwise
     */
    private boolean validateReturnRequest(ReturnRequestDTO requestDTO) {
        // Basic validation
        if (requestDTO == null) {
            return false;
        }
        
        if (requestDTO.getOrderId() == null) {
            return false;
        }
        
        if (requestDTO.getReturnReason() == null || requestDTO.getReturnReason().trim().isEmpty()) {
            return false;
        }
        
        // Check if order exists
        Order order;
        try {
            order = orderRepository.findById(requestDTO.getOrderId())
                    .orElse(null);
        } catch (Exception e) {
            return false;
        }
        
        if (order == null) {
            return false;
        }
        
        // Check if order is eligible for return
        // For example, check if the order date is recent enough
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30); // 30-day return policy
        if (order.getOrderDate().isBefore(cutoffDate)) {
            // Order is too old for return
            return false;
        }
        
        // Check if order has items
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return false;
        }
        
        // TODO: Add more validation rules as needed
        
        return true;
    }

    /**
     * Calculates the refund amount for an order based on order items.
     * This is a complex calculation that considers various factors like item price,
     * condition, and any applicable fees.
     *
     * @param orderId The ID of the order to calculate refund for
     * @return The calculated refund amount
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateRefundAmount(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        
        // Basic implementation: refund the total amount
        // In a real system, this would consider partial returns, shipping costs, etc.
        BigDecimal refundAmount = order.getTotalAmount();
        
        // Apply potential return fees or adjustments
        // For now, we'll implement a simplified version:
        BigDecimal returnFee = new BigDecimal("5.00"); // $5 return fee
        
        if (refundAmount.compareTo(returnFee) > 0) {
            refundAmount = refundAmount.subtract(returnFee);
        } else {
            refundAmount = BigDecimal.ZERO;
        }
        
        // FIXME: Implement a more sophisticated refund calculation algorithm
        // that considers item condition, restocking fees, and shipping costs
        
        return refundAmount;
    }
    
    /**
     * Converts a ReturnRequest entity to a ReturnRequestDTO.
     *
     * @param returnRequest The entity to convert
     * @return The converted DTO
     */
    private ReturnRequestDTO convertToDto(ReturnRequest returnRequest) {
        if (returnRequest == null) {
            return null;
        }
        
        ReturnRequestDTO dto = new ReturnRequestDTO();
        dto.setId(returnRequest.getId());
        dto.setCreatedAt(returnRequest.getCreatedAt());
        dto.setUpdatedAt(returnRequest.getUpdatedAt());
        dto.setOrderId(returnRequest.getOrder() != null ? returnRequest.getOrder().getId() : null);
        dto.setReturnReason(returnRequest.getReturnReason());
        dto.setStatus(returnRequest.getStatus());
        dto.setRequestDate(returnRequest.getRequestDate());
        dto.setReturnAmount(returnRequest.getReturnAmount());
        dto.setAdminNotes(returnRequest.getAdminNotes());
        
        return dto;
    }
    
    /**
     * Converts a ReturnRequestDTO to a ReturnRequest entity.
     *
     * @param dto The DTO to convert
     * @return The converted entity
     */
    private ReturnRequest convertToEntity(ReturnRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        
        ReturnRequest entity = new ReturnRequest();
        
        // Only set ID if it's not a new entity
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        
        // Find the associated order
        if (dto.getOrderId() != null) {
            Order order = orderRepository.findById(dto.getOrderId()).orElse(null);
            entity.setOrder(order);
        }
        
        entity.setReturnReason(dto.getReturnReason());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : ReturnStatus.CREATED);
        entity.setRequestDate(dto.getRequestDate() != null ? dto.getRequestDate() : LocalDateTime.now());
        entity.setReturnAmount(dto.getReturnAmount() != null ? dto.getReturnAmount() : BigDecimal.ZERO);
        entity.setAdminNotes(dto.getAdminNotes());
        
        return entity;
    }
    
    // TODO: Implement method to handle partial returns for specific order items
    
    // TODO: Add support for return shipping label generation
    
    // FIXME: Add proper validation for return eligibility based on product categories
}