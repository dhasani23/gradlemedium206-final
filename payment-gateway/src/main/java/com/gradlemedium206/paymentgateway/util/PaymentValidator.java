package com.gradlemedium206.paymentgateway.util;

import com.gradlemedium206.paymentgateway.dto.PaymentRequest;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Utility class for payment validation logic including card validation, amount validation,
 * and business rule checks. This class provides methods to validate different aspects
 * of payment requests to ensure data integrity and business rule compliance.
 * 
 * @author gradlemedium206
 */
public class PaymentValidator {
    
    // Constants for validation
    private static final BigDecimal MIN_PAYMENT_AMOUNT = BigDecimal.ONE;
    private static final BigDecimal MAX_PAYMENT_AMOUNT = new BigDecimal("100000.00");
    private static final Pattern CARD_TOKEN_PATTERN = Pattern.compile("^tok_[a-zA-Z0-9]{24}$");
    
    // Set of supported currencies
    private static final Set<String> SUPPORTED_CURRENCIES = new HashSet<>(Arrays.asList(
            "USD", "EUR", "GBP", "CAD", "AUD", "JPY", "CNY", "INR"
    ));
    
    /**
     * Validates payment request for completeness and correctness.
     * Checks all required fields and their format.
     * 
     * @param request The payment request to validate
     * @return true if the request is valid, false otherwise
     */
    public boolean validatePaymentRequest(PaymentRequest request) {
        // Check if request is null
        if (request == null) {
            return false;
        }
        
        // Check for required fields
        if (isEmpty(request.getOrderId()) || 
            request.getAmount() == null ||
            isEmpty(request.getCurrency()) ||
            request.getPaymentMethod() == null ||
            isEmpty(request.getCustomerEmail())) {
            return false;
        }
        
        // Validate amount
        if (!validateAmount(request.getAmount())) {
            return false;
        }
        
        // Validate currency
        if (!validateCurrency(request.getCurrency())) {
            return false;
        }
        
        // If payment method requires a card token, validate it
        if (isCardBasedPayment(request) && !validateCardToken(request.getCardToken())) {
            return false;
        }
        
        // Email validation (basic format check)
        if (!validateEmail(request.getCustomerEmail())) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validates payment amount is positive and within allowed limits.
     * 
     * @param amount The payment amount to validate
     * @return true if the amount is valid, false otherwise
     */
    public boolean validateAmount(BigDecimal amount) {
        if (amount == null) {
            return false;
        }
        
        // Check if amount is positive and within limits
        return amount.compareTo(MIN_PAYMENT_AMOUNT) >= 0 && 
               amount.compareTo(MAX_PAYMENT_AMOUNT) <= 0;
    }
    
    /**
     * Validates currency code is supported by the payment system.
     * 
     * @param currency The currency code to validate
     * @return true if the currency is supported, false otherwise
     */
    public boolean validateCurrency(String currency) {
        if (isEmpty(currency)) {
            return false;
        }
        
        // Check if currency is in our supported list
        return SUPPORTED_CURRENCIES.contains(currency.toUpperCase());
    }
    
    /**
     * Validates card token format and integrity.
     * For security, card details are tokenized before they reach our system.
     * This method validates the token format.
     * 
     * @param token The card token to validate
     * @return true if the token format is valid, false otherwise
     */
    public boolean validateCardToken(String token) {
        if (isEmpty(token)) {
            return false;
        }
        
        // Validate token format using regex pattern
        // Most payment providers use specific formats for their tokens
        return CARD_TOKEN_PATTERN.matcher(token).matches();
    }
    
    /**
     * Helper method to check if a string is null or empty.
     * 
     * @param str The string to check
     * @return true if the string is null or empty, false otherwise
     */
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Helper method to determine if the payment method is card-based and requires token validation.
     * 
     * @param request The payment request
     * @return true if the payment method is card-based, false otherwise
     */
    private boolean isCardBasedPayment(PaymentRequest request) {
        // FIXME: Replace with actual implementation based on PaymentMethod enum
        // This is a simplified check and should be updated to use the actual enum values
        String methodName = request.getPaymentMethod().toString();
        return methodName.contains("CREDIT_CARD") || methodName.contains("DEBIT_CARD");
    }
    
    /**
     * Validates email format using a simple regex pattern.
     * 
     * @param email The email to validate
     * @return true if the email format is valid, false otherwise
     */
    private boolean validateEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        
        // TODO: Implement proper email validation or use a validation library
        // This is a very basic validation and should be improved
        return email.contains("@") && email.contains(".");
    }
}