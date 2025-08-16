package com.gradlemedium206.paymentgateway.service;

import com.gradlemedium206.paymentgateway.dto.PaymentRequest;
import com.gradlemedium206.paymentgateway.dto.PaymentResponse;
import com.gradlemedium206.paymentgateway.dto.PaymentNotification;
import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;
import com.gradlemedium206.paymentgateway.exception.PaymentException;
import com.gradlemedium206.paymentgateway.repository.PaymentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Core service that orchestrates payment processing operations across different payment providers
 * with comprehensive payment management capabilities.
 * 
 * This service handles payment processing, status retrieval, payment cancellation,
 * payment history tracking, and provider selection based on payment method.
 */
@Service
public class PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final PaymentRepository paymentRepository;
    private final Map<String, PaymentProvider> paymentProviders;
    private final PaymentValidationService validationService;
    private final PaymentAuditService auditService;

    @Autowired
    public PaymentService(
            PaymentRepository paymentRepository,
            Map<String, PaymentProvider> paymentProviders,
            PaymentValidationService validationService,
            PaymentAuditService auditService) {
        this.paymentRepository = paymentRepository;
        this.paymentProviders = paymentProviders;
        this.validationService = validationService;
        this.auditService = auditService;
    }

    /**
     * Processes a payment request by selecting the appropriate payment provider
     * and handling the payment lifecycle including validation, processing, and audit logging.
     *
     * @param request The payment request containing all payment details
     * @return PaymentResponse with the result of the payment processing
     * @throws PaymentException if payment processing fails
     */
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment for order ID: {}", request.getOrderId());
        
        // Validate the payment request
        if (!validationService.validatePaymentRequest(request).isValid()) {
            throw new PaymentException("Invalid payment request", "INVALID_REQUEST");
        }
        
        // Check for duplicate payment
        if (validationService.checkDuplicatePayment(request.getOrderId())) {
            throw new PaymentException("Duplicate payment detected", "DUPLICATE_PAYMENT");
        }
        
        // Create initial payment record
        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCustomerId(request.getCustomerEmail()); // Using email as customer ID for now
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        
        // Save initial payment record
        payment = paymentRepository.save(payment);
        
        // Log payment initiation
        auditService.auditPaymentEvent(payment, "PAYMENT_INITIATED", 
                "Payment initiated for order " + request.getOrderId());
        
        try {
            // Select payment provider based on payment method
            PaymentProvider provider = selectPaymentProvider(request.getPaymentMethod());
            if (provider == null) {
                throw new PaymentException("No suitable payment provider found", "PROVIDER_NOT_FOUND");
            }
            
            // Set provider name in payment record
            payment.setProviderName(provider.getProviderName());
            paymentRepository.save(payment);
            
            // Process payment through selected provider
            PaymentResponse response = provider.processPayment(request);
            
            // Update payment record with response
            payment.setStatus(response.getStatus());
            payment.setTransactionId(response.getTransactionId());
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            
            // Log payment completion
            auditService.auditPaymentEvent(payment, "PAYMENT_PROCESSED", 
                    "Payment processed with status: " + response.getStatus());
            
            return response;
        } catch (Exception e) {
            // Update payment status to FAILED
            payment.setStatus(PaymentStatus.FAILED);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            
            // Log payment failure
            auditService.auditPaymentEvent(payment, "PAYMENT_FAILED", 
                    "Payment failed: " + e.getMessage());
            
            if (e instanceof PaymentException) {
                throw (PaymentException) e;
            }
            throw new PaymentException("Payment processing failed: " + e.getMessage(), "PROCESSING_ERROR", e);
        }
    }

    /**
     * Retrieves the current status of a payment.
     *
     * @param paymentId The unique identifier of the payment
     * @return PaymentResponse containing payment details and status
     * @throws PaymentException if payment not found
     */
    public PaymentResponse getPaymentStatus(String paymentId) {
        logger.info("Getting payment status for payment ID: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new PaymentException("Payment not found", "PAYMENT_NOT_FOUND"));
        
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(payment.getId());
        response.setTransactionId(payment.getTransactionId());
        response.setStatus(payment.getStatus());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setTimestamp(payment.getUpdatedAt());
        
        // For certain statuses, verify with provider for latest status
        if (payment.getStatus() == PaymentStatus.PROCESSING || 
            payment.getStatus() == PaymentStatus.PENDING) {
            try {
                // Only verify with provider if transactionId exists
                if (payment.getTransactionId() != null && payment.getProviderName() != null) {
                    PaymentProvider provider = paymentProviders.get(payment.getProviderName());
                    if (provider != null) {
                        PaymentResponse providerResponse = provider.verifyPayment(payment.getTransactionId());
                        
                        // Update payment record if status has changed
                        if (providerResponse.getStatus() != payment.getStatus()) {
                            payment.setStatus(providerResponse.getStatus());
                            payment.setUpdatedAt(LocalDateTime.now());
                            paymentRepository.save(payment);
                            
                            // Log status change
                            auditService.auditPaymentEvent(payment, "STATUS_UPDATED", 
                                    "Payment status updated to: " + providerResponse.getStatus());
                            
                            response.setStatus(providerResponse.getStatus());
                        }
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to verify payment status with provider: {}", e.getMessage());
                // Continue with local status if provider verification fails
            }
        }
        
        return response;
    }

    /**
     * Cancels a pending payment if possible.
     *
     * @param paymentId The unique identifier of the payment to cancel
     * @return true if payment was successfully cancelled, false otherwise
     * @throws PaymentException if payment not found or cannot be cancelled
     */
    @Transactional
    public boolean cancelPayment(String paymentId) {
        logger.info("Attempting to cancel payment: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new PaymentException("Payment not found", "PAYMENT_NOT_FOUND"));
        
        // Check if payment can be cancelled
        if (payment.getStatus() != PaymentStatus.PENDING && 
            payment.getStatus() != PaymentStatus.PROCESSING) {
            throw new PaymentException(
                "Cannot cancel payment with status: " + payment.getStatus(), 
                "INVALID_PAYMENT_STATE"
            );
        }
        
        try {
            // If there's a transaction ID and provider, try to cancel with provider
            boolean cancelled = false;
            if (payment.getTransactionId() != null && payment.getProviderName() != null) {
                PaymentProvider provider = paymentProviders.get(payment.getProviderName());
                if (provider != null) {
                    // This method is not defined in the interface but would be a good addition
                    // Provider implementations would need to handle this
                    // cancelled = provider.cancelPayment(payment.getTransactionId());
                    
                    // FIXME: Add cancelPayment method to PaymentProvider interface
                    // For now, just assume cancellation was successful
                    cancelled = true;
                }
            } else {
                // No provider involvement yet, can cancel directly
                cancelled = true;
            }
            
            if (cancelled) {
                payment.setStatus(PaymentStatus.CANCELLED);
                payment.setUpdatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
                
                // Log cancellation
                auditService.auditPaymentEvent(payment, "PAYMENT_CANCELLED", 
                        "Payment cancelled successfully");
                
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("Error cancelling payment: {}", e.getMessage());
            throw new PaymentException("Failed to cancel payment: " + e.getMessage(), "CANCEL_FAILED");
        }
    }
    
    /**
     * Updates the status of a payment based on a notification.
     *
     * @param transactionId The transaction ID from the payment provider
     * @param newStatus The new status to set
     * @param notification The notification containing additional payment details
     * @throws PaymentException if the payment cannot be found or updated
     */
    @Transactional
    public void updatePaymentStatus(String transactionId, String newStatus, PaymentNotification notification) {
        logger.info("Updating payment status for transaction: {} to {}", transactionId, newStatus);
        
        if (transactionId == null || transactionId.isEmpty()) {
            logger.error("Cannot update payment status: transaction ID is empty");
            throw new PaymentException("Transaction ID cannot be empty", "INVALID_TRANSACTION_ID");
        }
        
        // Find payment by transaction ID
        Payment payment = paymentRepository.findByTransactionId(transactionId)
            .orElseThrow(() -> {
                logger.warn("Payment not found for transaction ID: {}", transactionId);
                return new PaymentException("Payment not found for transaction ID: " + transactionId, "PAYMENT_NOT_FOUND");
            });
        
        // Convert string status to PaymentStatus enum
        PaymentStatus status;
        try {
            status = PaymentStatus.valueOf(newStatus);
        } catch (IllegalArgumentException e) {
            // If the status doesn't match exactly, try to map common external status values
            status = mapExternalStatusToInternal(newStatus);
        }
        
        // Update payment status
        payment.setStatus(status);
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        
        // Log the status change
        auditService.auditPaymentEvent(payment, "STATUS_UPDATED", 
                "Payment status updated to: " + status + " based on notification");
    }
    
    /**
     * Maps external provider-specific status values to internal PaymentStatus enum values.
     * This is needed because external providers may use different status terminology.
     *
     * @param externalStatus The external status string
     * @return The corresponding PaymentStatus enum value
     */
    private PaymentStatus mapExternalStatusToInternal(String externalStatus) {
        if (externalStatus == null) {
            return PaymentStatus.UNKNOWN;
        }
        
        String status = externalStatus.toUpperCase();
        
        if (status.contains("COMPLETE") || status.contains("SUCCESS") || status.equals("PAID")) {
            return PaymentStatus.COMPLETED;
        } else if (status.contains("FAIL") || status.contains("DECLINE") || status.contains("DENIED")) {
            return PaymentStatus.FAILED;
        } else if (status.contains("PENDING") || status.contains("WAITING")) {
            return PaymentStatus.PENDING;
        } else if (status.contains("CANCEL")) {
            return PaymentStatus.CANCELLED;
        } else if (status.contains("REFUND")) {
            return PaymentStatus.REFUNDED;
        } else {
            return PaymentStatus.UNKNOWN;
        }
    }

    /**
     * Retrieves payment history for a specific customer.
     *
     * @param customerId The unique identifier of the customer
     * @return List of Payment entities representing the customer's payment history
     */
    public List<Payment> getPaymentHistory(String customerId) {
        logger.info("Retrieving payment history for customer: {}", customerId);
        return paymentRepository.findByCustomerId(customerId);
    }

    /**
     * Selects the appropriate payment provider based on the payment method.
     *
     * @param paymentMethod The payment method to be used
     * @return The appropriate PaymentProvider for the given payment method
     * @throws PaymentException if no suitable provider found
     */
    public PaymentProvider selectPaymentProvider(PaymentMethod paymentMethod) {
        logger.debug("Selecting payment provider for method: {}", paymentMethod);
        
        // First try to find a provider that explicitly supports this method
        for (PaymentProvider provider : paymentProviders.values()) {
            if (provider.isSupported(paymentMethod)) {
                return provider;
            }
        }
        
        // Default provider selection based on payment method
        switch (paymentMethod) {
            case STRIPE:
                return paymentProviders.get("stripePaymentProvider");
            case PAYPAL:
                return paymentProviders.get("payPalPaymentProvider");
            case CREDIT_CARD:
            case DEBIT_CARD:
                // Default to Stripe for card payments
                return paymentProviders.get("stripePaymentProvider");
            case DIGITAL_WALLET:
                // Default to PayPal for digital wallets
                return paymentProviders.get("payPalPaymentProvider");
            case BANK_TRANSFER:
                // TODO: Implement bank transfer provider
                logger.warn("Bank transfer payments not fully implemented yet");
                throw new PaymentException("Payment method not supported", "UNSUPPORTED_PAYMENT_METHOD");
            default:
                throw new PaymentException("Unknown payment method: " + paymentMethod, "UNKNOWN_PAYMENT_METHOD");
        }
    }
}