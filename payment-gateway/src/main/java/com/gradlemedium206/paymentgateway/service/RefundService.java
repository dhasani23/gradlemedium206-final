package com.gradlemedium206.paymentgateway.service;

import com.gradlemedium206.paymentgateway.dto.RefundRequest;
import com.gradlemedium206.paymentgateway.dto.RefundResponse;
import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.entity.Refund;
import com.gradlemedium206.paymentgateway.exception.PaymentException;
import com.gradlemedium206.paymentgateway.repository.RefundRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service responsible for handling refund operations and refund processing workflows with multi-provider support.
 * This service coordinates refund operations across multiple payment providers and manages the refund lifecycle.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Service
public class RefundService {

    private static final Logger logger = LoggerFactory.getLogger(RefundService.class);
    
    private final RefundRepository refundRepository;
    private final List<PaymentProvider> paymentProviders;

    /**
     * Constructor for dependency injection
     *
     * @param refundRepository The repository for refund entity operations
     * @param paymentProviders List of available payment providers
     */
    @Autowired
    public RefundService(RefundRepository refundRepository, List<PaymentProvider> paymentProviders) {
        this.refundRepository = refundRepository;
        this.paymentProviders = paymentProviders;
    }

    /**
     * Processes a refund request by selecting the appropriate payment provider and
     * coordinating the refund workflow.
     *
     * @param request The refund request containing payment ID, amount, reason, etc.
     * @return RefundResponse containing the result of the refund operation
     * @throws PaymentException if refund processing fails
     */
    @Transactional
    public RefundResponse processRefund(RefundRequest request) {
        logger.info("Processing refund for payment ID: {}", request.getPaymentId());
        
        // Validate the refund request
        if (!request.validate()) {
            logger.error("Invalid refund request for payment ID: {}", request.getPaymentId());
            throw new PaymentException("Invalid refund request");
        }
        
        // Find the provider that can handle this refund based on the original payment
        PaymentProvider provider = selectProviderForRefund(request.getPaymentId());
        
        // Create a refund entity to track the refund
        String refundId = generateRefundId();
        Refund refund = createRefundEntity(refundId, request);
        
        try {
            // Process the refund through the provider
            RefundResponse response = provider.processRefund(request);
            
            // Update the refund entity with the results
            updateRefundEntity(refund, response);
            
            logger.info("Refund processed successfully. Refund ID: {}", refundId);
            return response;
        } catch (Exception e) {
            logger.error("Failed to process refund for payment ID: {}", request.getPaymentId(), e);
            
            // Mark the refund as failed
            refund.markAsFailed(e.getMessage());
            refundRepository.save(refund);
            
            throw new PaymentException("Refund processing failed: " + e.getMessage(), e);
        }
    }

    /**
     * Gets the current status of a refund by its ID.
     *
     * @param refundId The ID of the refund to check
     * @return String representing the current status of the refund
     * @throws PaymentException if refund is not found
     */
    public String getRefundStatus(String refundId) {
        logger.debug("Getting status for refund ID: {}", refundId);
        
        Optional<Refund> refundOpt = refundRepository.findById(refundId);
        if (!refundOpt.isPresent()) {
            logger.warn("Refund not found with ID: {}", refundId);
            throw new PaymentException("Refund not found with ID: " + refundId);
        }
        
        return refundOpt.get().getStatus();
    }

    /**
     * Cancels a pending refund if it hasn't been processed yet.
     *
     * @param refundId The ID of the refund to cancel
     * @return boolean indicating whether the cancellation was successful
     * @throws PaymentException if refund is not found or cannot be cancelled
     */
    @Transactional
    public boolean cancelRefund(String refundId) {
        logger.info("Attempting to cancel refund with ID: {}", refundId);
        
        Optional<Refund> refundOpt = refundRepository.findById(refundId);
        if (!refundOpt.isPresent()) {
            logger.warn("Refund not found with ID: {}", refundId);
            throw new PaymentException("Refund not found with ID: " + refundId);
        }
        
        Refund refund = refundOpt.get();
        
        // Check if the refund can be cancelled (must be in PENDING status)
        if (!refund.isPending()) {
            logger.warn("Cannot cancel refund with ID: {} as it is not in PENDING status", refundId);
            return false;
        }
        
        // Update refund status to CANCELLED
        refund.setStatus("CANCELLED");
        refundRepository.save(refund);
        
        logger.info("Successfully cancelled refund with ID: {}", refundId);
        return true;
    }

    /**
     * Gets the refund history for a specific payment ID.
     *
     * @param paymentId The ID of the payment to get refund history for
     * @return List of Refund entities associated with the payment
     */
    public List<Refund> getRefundHistory(String paymentId) {
        logger.debug("Getting refund history for payment ID: {}", paymentId);
        return refundRepository.findByPaymentId(paymentId);
    }

    /**
     * Selects the appropriate payment provider based on the original payment.
     *
     * @param paymentId ID of the original payment
     * @return PaymentProvider that can handle the refund
     * @throws PaymentException if no suitable provider is found
     */
    private PaymentProvider selectProviderForRefund(String paymentId) {
        // In a real implementation, we would look up the payment to determine which provider processed it
        // For now, we'll use a simple strategy - try each provider until one can process the refund
        
        // TODO: Implement more sophisticated provider selection based on original payment details
        
        for (PaymentProvider provider : paymentProviders) {
            try {
                logger.debug("Checking if provider {} can handle refund for payment ID: {}", 
                        provider.getProviderName(), paymentId);
                
                // In a real implementation, we would check if this provider handled the original payment
                // For now, we'll just return the first provider in the list
                return provider;
            } catch (Exception e) {
                // Continue to next provider
                logger.debug("Provider {} cannot handle refund for payment ID: {}", 
                        provider.getProviderName(), paymentId);
            }
        }
        
        // If no provider can handle this refund
        logger.error("No suitable payment provider found for payment ID: {}", paymentId);
        throw new PaymentException("No suitable payment provider found for payment ID: " + paymentId);
    }

    /**
     * Creates a new refund entity to track the refund.
     *
     * @param refundId Unique ID for the new refund
     * @param request The refund request
     * @return Newly created Refund entity
     */
    private Refund createRefundEntity(String refundId, RefundRequest request) {
        // In a real implementation, we would fetch the Payment entity
        // For now, we'll create a simplified version
        
        Refund refund = new Refund();
        refund.setId(refundId);
        refund.setAmount(request.getAmount());
        refund.setReason(request.getReason());
        refund.setRequestedBy(request.getRequestedBy());
        refund.setStatus("PENDING");
        refund.setCreatedAt(LocalDateTime.now());
        
        // Save and return the refund
        return refundRepository.save(refund);
    }

    /**
     * Updates the refund entity with the results from the payment provider.
     *
     * @param refund The refund entity to update
     * @param response The response from the payment provider
     */
    private void updateRefundEntity(Refund refund, RefundResponse response) {
        refund.setStatus(response.getStatus());
        refund.setProcessedAt(response.getTimestamp());
        // We might set processed_by to the system user or authenticated user
        refund.setProcessedBy("SYSTEM");
        
        refundRepository.save(refund);
    }

    /**
     * Generates a unique refund ID.
     *
     * @return String representing a unique refund ID
     */
    private String generateRefundId() {
        return "REF-" + UUID.randomUUID().toString();
    }
    
    /**
     * Checks whether a payment has any pending refunds.
     *
     * @param paymentId The ID of the payment to check
     * @return boolean indicating whether the payment has pending refunds
     */
    public boolean hasPendingRefunds(String paymentId) {
        List<Refund> pendingRefunds = refundRepository.findByPaymentIdAndStatus(paymentId, "PENDING");
        return !pendingRefunds.isEmpty();
    }
    
    /**
     * Gets the total refunded amount for a payment.
     *
     * @param paymentId The ID of the payment
     * @return Total amount refunded for the payment
     * 
     * FIXME: This method doesn't account for failed or cancelled refunds
     */
    public java.math.BigDecimal getTotalRefundedAmount(String paymentId) {
        List<Refund> refunds = refundRepository.findByPaymentId(paymentId);
        return refunds.stream()
                .filter(refund -> "PROCESSED".equals(refund.getStatus()))
                .map(Refund::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
    
    /**
     * Determines whether a payment can be refunded based on its current status
     * and previous refund history.
     *
     * @param paymentId The ID of the payment to check
     * @return boolean indicating whether the payment can be refunded
     * 
     * TODO: Implement more sophisticated refund eligibility rules
     */
    public boolean isPaymentRefundable(String paymentId) {
        // In a real implementation, we would check:
        // 1. If the payment is in a refundable state (e.g., COMPLETED)
        // 2. If the payment has been fully refunded already
        // 3. Time-based restrictions (e.g., refunds only allowed within 30 days)
        // 4. Business rules specific to payment type
        
        // For now, we'll just check if there are any processed refunds
        List<Refund> processedRefunds = refundRepository.findByPaymentIdAndStatus(paymentId, "PROCESSED");
        return processedRefunds.isEmpty(); // Only allow refunds if no processed refunds exist
    }
}