package com.gradlemedium206.paymentgateway.service;

import com.gradlemedium206.paymentgateway.dto.PaymentRequest;
import com.gradlemedium206.paymentgateway.dto.PaymentResponse;
import com.gradlemedium206.paymentgateway.dto.RefundRequest;
import com.gradlemedium206.paymentgateway.dto.RefundResponse;
import com.gradlemedium206.paymentgateway.enums.PaymentMethod;

/**
 * Interface defining common payment provider operations for different payment gateways.
 * This interface serves as a contract for implementations of various payment providers
 * such as Stripe, PayPal, etc. Each provider must implement the standard payment operations
 * defined here to ensure consistent behavior across the payment gateway module.
 */
public interface PaymentProvider {
    
    /**
     * Processes payment through the provider.
     * 
     * @param request The payment request containing all necessary payment information
     * @return PaymentResponse containing the result of the payment processing operation
     * @throws com.gradlemedium206.paymentgateway.exception.PaymentException if payment processing fails
     */
    PaymentResponse processPayment(PaymentRequest request);
    
    /**
     * Verifies the status of a payment with the provider.
     * 
     * @param transactionId The transaction ID received from the payment provider
     * @return PaymentResponse containing the current status of the payment
     * @throws com.gradlemedium206.paymentgateway.exception.PaymentException if verification fails
     */
    PaymentResponse verifyPayment(String transactionId);
    
    /**
     * Processes refund through the provider.
     * 
     * @param request The refund request containing all necessary refund information
     * @return RefundResponse containing the result of the refund processing operation
     * @throws com.gradlemedium206.paymentgateway.exception.PaymentException if refund processing fails
     */
    RefundResponse processRefund(RefundRequest request);
    
    /**
     * Returns the name of the payment provider.
     * 
     * @return String representing the name of the payment provider
     */
    String getProviderName();
    
    /**
     * Checks if a specific payment method is supported by this provider.
     * 
     * @param paymentMethod The payment method to check
     * @return boolean indicating whether the payment method is supported
     */
    boolean isSupported(PaymentMethod paymentMethod);
    
    // TODO: Add method for handling provider-specific callbacks/webhooks
    
    // FIXME: Consider adding transaction rollback functionality for failed payments
}