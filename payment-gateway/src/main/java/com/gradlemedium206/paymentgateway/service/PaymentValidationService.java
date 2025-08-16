package com.gradlemedium206.paymentgateway.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gradlemedium206.paymentgateway.dto.PaymentRequest;
import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import com.gradlemedium206.paymentgateway.repository.PaymentRepository;
import com.gradlemedium206.paymentgateway.util.PaymentValidator;

/**
 * Service for validating payment requests, card details, and payment business rules
 * with comprehensive validation logic. This service coordinates all validation
 * aspects of payments before they are processed by the payment system.
 * 
 * @author GradleMedium206 Development Team
 */
@Service
public class PaymentValidationService {

    /**
     * Payment validator utility for handling specific validation logic
     */
    private final PaymentValidator paymentValidator;
    
    /**
     * Repository for checking payment data against existing records
     */
    @Autowired
    private PaymentRepository paymentRepository;

    /**
     * Constructor for dependency injection
     * 
     * @param paymentValidator the payment validator utility
     */
    @Autowired
    public PaymentValidationService(PaymentValidator paymentValidator) {
        this.paymentValidator = paymentValidator;
    }

    /**
     * Performs a comprehensive validation of a payment request checking all
     * aspects including amount, currency, card details, and business rules.
     * 
     * @param request the payment request to validate
     * @return ValidationResult containing validation status and any error messages
     */
    public ValidationResult validatePaymentRequest(PaymentRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Basic request validation
        if (request == null) {
            return new ValidationResult(false, "Payment request cannot be null");
        }
        
        // Validate required fields
        if (request.getOrderId() == null || request.getOrderId().trim().isEmpty()) {
            errors.add("Order ID is required");
        }
        
        if (request.getAmount() == null) {
            errors.add("Payment amount is required");
        } else if (!paymentValidator.validateAmount(request.getAmount())) {
            errors.add("Invalid payment amount");
        }
        
        if (request.getCurrency() == null || request.getCurrency().trim().isEmpty()) {
            errors.add("Currency is required");
        } else if (!paymentValidator.validateCurrency(request.getCurrency())) {
            errors.add("Unsupported currency: " + request.getCurrency());
        }
        
        if (request.getCustomerEmail() == null || request.getCustomerEmail().trim().isEmpty()) {
            errors.add("Customer email is required");
        }
        
        // Validate payment method specific requirements
        if (request.getPaymentMethod() == null) {
            errors.add("Payment method is required");
        } else {
            if ((request.getPaymentMethod() == PaymentMethod.CREDIT_CARD || 
                 request.getPaymentMethod() == PaymentMethod.DEBIT_CARD) &&
                (request.getCardToken() == null || request.getCardToken().trim().isEmpty() || 
                !paymentValidator.validateCardToken(request.getCardToken()))) {
                errors.add("Valid card token is required for card-based payments");
            }
        }
        
        // Check for duplicate payments
        if (request.getOrderId() != null && !request.getOrderId().trim().isEmpty()) {
            if (checkDuplicatePayment(request.getOrderId())) {
                errors.add("Duplicate payment detected for order: " + request.getOrderId());
            }
        }
        
        // Validate business rules
        if (!validateBusinessRules(request)) {
            errors.add("Payment request does not meet business rules");
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Validates that the payment request meets all business rules such as
     * transaction limits, allowed currencies, etc.
     * 
     * @param request the payment request to validate against business rules
     * @return true if business rules are met, false otherwise
     */
    public boolean validateBusinessRules(PaymentRequest request) {
        if (request == null) {
            return false;
        }
        
        try {
            // Check transaction amount limits
            // FIXME: These should be configurable based on payment method and user tier
            if (request.getAmount() != null) {
                // Maximum transaction amount check (arbitrary value, should be configurable)
                if (request.getAmount().doubleValue() > 10000.0) {
                    return false;
                }
                
                // Minimum transaction amount check
                if (request.getAmount().doubleValue() < 0.5) {
                    return false;
                }
            }
            
            // Check for allowed currency for payment method
            // TODO: Implement currency-payment method compatibility check
            
            // Check customer eligibility for payment method
            // TODO: Implement customer eligibility validation based on user history
            
            // Check for payment method availability in customer's region
            // TODO: Implement region-based payment method validation
            
            // All business rules passed
            return true;
        } catch (Exception e) {
            // Log the exception
            System.err.println("Error validating business rules: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a payment attempt for the given order ID already exists to prevent
     * duplicate payment processing.
     * 
     * @param orderId the order ID to check for duplicate payments
     * @return true if a payment already exists for this order ID, false otherwise
     */
    public boolean checkDuplicatePayment(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        
        // Query the repository to check for existing payments for this order
        return !paymentRepository.findByOrderId(orderId).isEmpty();
    }
    
    /**
     * Inner class representing the result of payment validation including
     * validation status and any error messages.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;
        
        /**
         * Constructor for simple validation result
         * 
         * @param valid whether the validation was successful
         * @param errorMessage optional error message
         */
        public ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errors = new ArrayList<>();
            if (errorMessage != null && !errorMessage.trim().isEmpty()) {
                this.errors.add(errorMessage);
            }
        }
        
        /**
         * Constructor for validation result with multiple errors
         * 
         * @param valid whether the validation was successful
         * @param errors list of error messages
         */
        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
        }
        
        /**
         * @return whether the validation was successful
         */
        public boolean isValid() {
            return valid;
        }
        
        /**
         * @return list of validation error messages
         */
        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }
        
        /**
         * @return the first error message or null if no errors
         */
        public String getFirstError() {
            return !errors.isEmpty() ? errors.get(0) : null;
        }
        
        /**
         * @return all error messages concatenated with newlines
         */
        public String getAllErrorsFormatted() {
            if (errors.isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (String error : errors) {
                sb.append(error).append("\n");
            }
            return sb.toString().trim();
        }
    }
}