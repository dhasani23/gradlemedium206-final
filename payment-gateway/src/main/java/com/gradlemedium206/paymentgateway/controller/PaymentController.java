package com.gradlemedium206.paymentgateway.controller;

import com.gradlemedium206.paymentgateway.dto.PaymentRequest;
import com.gradlemedium206.paymentgateway.dto.PaymentResponse;
import com.gradlemedium206.paymentgateway.dto.RefundRequest;
import com.gradlemedium206.paymentgateway.dto.RefundResponse;
import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.exception.PaymentException;
import com.gradlemedium206.paymentgateway.service.PaymentService;
import com.gradlemedium206.paymentgateway.service.RefundService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller that handles payment-related HTTP requests and coordinates payment operations
 * with comprehensive payment endpoints.
 * 
 * This controller exposes REST endpoints for payment processing, status checking,
 * cancellation, refunding, payment history retrieval, and webhook handling.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentService paymentService;
    private final RefundService refundService;
    
    /**
     * Constructor for dependency injection
     * 
     * @param paymentService Service handling payment operations
     * @param refundService Service handling refund operations
     */
    @Autowired
    public PaymentController(PaymentService paymentService, RefundService refundService) {
        this.paymentService = paymentService;
        this.refundService = refundService;
    }
    
    /**
     * Processes a payment request
     * 
     * @param request The payment request containing payment details
     * @return ResponseEntity containing payment response with status code
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("Received payment request for order: {}", request.getOrderId());
        
        try {
            if (!request.validate()) {
                logger.warn("Invalid payment request received: {}", request);
                return ResponseEntity.badRequest().build();
            }
            
            PaymentResponse response = paymentService.processPayment(request);
            
            if (response.isSuccessful()) {
                logger.info("Payment processed successfully for order: {}", request.getOrderId());
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Payment processing failed for order: {}", request.getOrderId());
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(response);
            }
        } catch (PaymentException e) {
            logger.error("Error processing payment: {}", e.getMessage(), e);
            PaymentResponse errorResponse = createErrorResponse(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            logger.error("Unexpected error processing payment: {}", e.getMessage(), e);
            PaymentResponse errorResponse = createErrorResponse("An unexpected error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Gets payment status by ID
     * 
     * @param paymentId Unique identifier of the payment
     * @return ResponseEntity containing payment response with status information
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentStatus(@PathVariable String paymentId) {
        logger.info("Fetching payment status for payment ID: {}", paymentId);
        
        try {
            PaymentResponse response = paymentService.getPaymentStatus(paymentId);
            return ResponseEntity.ok(response);
        } catch (PaymentException e) {
            logger.warn("Payment not found: {}", paymentId);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error retrieving payment status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Cancels a payment by ID
     * 
     * @param paymentId Unique identifier of the payment to cancel
     * @return ResponseEntity indicating success or failure of cancellation
     */
    @DeleteMapping("/{paymentId}")
    public ResponseEntity<Void> cancelPayment(@PathVariable String paymentId) {
        logger.info("Attempting to cancel payment with ID: {}", paymentId);
        
        try {
            boolean cancelled = paymentService.cancelPayment(paymentId);
            
            if (cancelled) {
                logger.info("Payment successfully cancelled: {}", paymentId);
                return ResponseEntity.ok().build();
            } else {
                logger.warn("Payment could not be cancelled: {}", paymentId);
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
        } catch (PaymentException e) {
            if (e.getMessage().contains("not found")) {
                logger.warn("Payment not found for cancellation: {}", paymentId);
                return ResponseEntity.notFound().build();
            } else {
                logger.error("Error cancelling payment: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
        } catch (Exception e) {
            logger.error("Unexpected error cancelling payment: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Processes a refund request
     * 
     * @param request The refund request containing refund details
     * @return ResponseEntity containing refund response with status code
     */
    @PostMapping("/refunds")
    public ResponseEntity<RefundResponse> processRefund(@Valid @RequestBody RefundRequest request) {
        logger.info("Received refund request for payment: {}", request.getPaymentId());
        
        try {
            // Validate request
            if (!request.validate()) {
                logger.warn("Invalid refund request received: {}", request);
                return ResponseEntity.badRequest().build();
            }
            
            // Check if payment exists and can be refunded
            if (!refundService.isPaymentRefundable(request.getPaymentId())) {
                logger.warn("Payment {} is not eligible for refund", request.getPaymentId());
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            
            // Process the refund
            RefundResponse response = refundService.processRefund(request);
            
            if (response.isSuccessful()) {
                logger.info("Refund processed successfully for payment: {}", request.getPaymentId());
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Refund processing failed for payment: {}", request.getPaymentId());
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
            }
        } catch (PaymentException e) {
            logger.error("Error processing refund: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.error("Unexpected error processing refund: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Gets payment history for a specific customer
     * 
     * @param customerId Unique identifier of the customer
     * @return ResponseEntity containing list of payments
     */
    @GetMapping("/history/{customerId}")
    public ResponseEntity<List<Payment>> getPaymentHistory(@PathVariable String customerId) {
        logger.info("Fetching payment history for customer: {}", customerId);
        
        try {
            List<Payment> payments = paymentService.getPaymentHistory(customerId);
            
            if (payments.isEmpty()) {
                logger.info("No payment history found for customer: {}", customerId);
                return ResponseEntity.noContent().build();
            }
            
            // Mask sensitive data before returning
            payments.forEach(this::maskSensitivePaymentData);
            
            logger.info("Returning {} payment records for customer: {}", payments.size(), customerId);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            logger.error("Error retrieving payment history: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Handles payment provider webhooks
     * 
     * @param provider Payment provider name (e.g., "stripe", "paypal")
     * @param payload Webhook payload received from the provider
     * @param headers HTTP headers containing provider-specific verification information
     * @return ResponseEntity indicating successful receipt of the webhook
     */
    @PostMapping("/webhooks/{provider}")
    public ResponseEntity<Void> handleWebhook(
            @PathVariable String provider,
            @RequestBody String payload,
            @RequestHeader HttpHeaders headers) {
        
        logger.info("Received webhook from provider: {}", provider);
        
        try {
            // Validate webhook signature/authenticity
            if (!validateWebhookAuthenticity(provider, payload, headers)) {
                logger.warn("Invalid webhook signature from provider: {}", provider);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // Process webhook based on provider
            processWebhook(provider, payload, headers);
            
            // Return 200 OK to acknowledge receipt
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // Even if processing fails, return 200 to prevent retries from the provider
            // The error will be logged for manual intervention
            logger.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.ok().build();
        }
    }
    
    /**
     * Creates an error response for failed payment processing
     * 
     * @param errorMessage Error message to include in response
     * @return PaymentResponse with error information
     */
    private PaymentResponse createErrorResponse(String errorMessage) {
        PaymentResponse response = new PaymentResponse();
        response.setStatus(null); // No status since payment failed
        response.setMessage(errorMessage);
        return response;
    }
    
    /**
     * Masks sensitive payment data before returning to clients
     * 
     * @param payment Payment entity to mask
     */
    private void maskSensitivePaymentData(Payment payment) {
        // In a real implementation, we would mask card numbers, etc.
        // For now, we'll just nullify the transaction ID which could be sensitive
        if (payment.getTransactionId() != null) {
            String maskedTransactionId = maskString(payment.getTransactionId());
            payment.setTransactionId(maskedTransactionId);
        }
        
        // TODO: Add additional masking logic for other sensitive fields
    }
    
    /**
     * Masks a string, showing only the last 4 characters
     * 
     * @param input String to mask
     * @return Masked string
     */
    private String maskString(String input) {
        if (input == null || input.length() <= 4) {
            return input;
        }
        
        int visibleChars = 4;
        int charsToMask = input.length() - visibleChars;
        StringBuilder mask = new StringBuilder();
        for (int i = 0; i < charsToMask; i++) {
            mask.append("*");
        }
        return mask.toString() + input.substring(charsToMask);
    }
    
    /**
     * Validates webhook authenticity based on provider-specific rules
     * 
     * @param provider Payment provider name
     * @param payload Webhook payload
     * @param headers HTTP headers
     * @return true if webhook is authentic, false otherwise
     */
    private boolean validateWebhookAuthenticity(String provider, String payload, HttpHeaders headers) {
        switch (provider.toLowerCase()) {
            case "stripe":
                // TODO: Implement Stripe webhook signature validation
                // FIXME: This is a placeholder implementation
                return headers.containsKey("Stripe-Signature");
                
            case "paypal":
                // TODO: Implement PayPal webhook validation
                return headers.containsKey("Paypal-Auth");
                
            default:
                logger.warn("Unknown payment provider for webhook: {}", provider);
                return false;
        }
    }
    
    /**
     * Processes webhook data based on provider
     * 
     * @param provider Payment provider name
     * @param payload Webhook payload
     * @param headers HTTP headers
     */
    private void processWebhook(String provider, String payload, HttpHeaders headers) {
        // TODO: Implement webhook processing for different providers
        // This would typically involve:
        // 1. Parsing the payload based on provider format
        // 2. Identifying the event type (payment.succeeded, payment.failed, etc.)
        // 3. Updating local payment records accordingly
        // 4. Triggering any necessary follow-up actions
        
        logger.info("Processing webhook from provider: {} (implementation pending)", provider);
    }
}