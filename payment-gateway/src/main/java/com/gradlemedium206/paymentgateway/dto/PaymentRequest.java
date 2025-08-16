package com.gradlemedium206.paymentgateway.dto;

import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import java.math.BigDecimal;

/**
 * Data Transfer Object (DTO) for payment request data containing payment details, 
 * customer information, and transaction metadata.
 * This class is used to receive payment information from clients and to transfer
 * payment data between layers of the application.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
public class PaymentRequest {
    
    // Order information
    private String orderId;
    
    // Payment details
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;
    
    // Customer information
    private String customerEmail;
    
    // Payment security
    private String cardToken;
    
    // Additional information
    private String description;
    
    /**
     * Default constructor
     */
    public PaymentRequest() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Full constructor for PaymentRequest
     * 
     * @param orderId The ID of the order being paid for
     * @param amount The payment amount
     * @param currency The currency code for the payment (e.g., USD, EUR)
     * @param paymentMethod The selected payment method
     * @param customerEmail The customer's email address
     * @param cardToken Tokenized card information (for card payments)
     * @param description Optional payment description
     */
    public PaymentRequest(String orderId, BigDecimal amount, String currency, 
            PaymentMethod paymentMethod, String customerEmail, String cardToken, 
            String description) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.customerEmail = customerEmail;
        this.cardToken = cardToken;
        this.description = description;
    }

    /**
     * Validates the payment request data to ensure it contains all required information
     * and that the data is in the correct format.
     * 
     * @return true if the payment request is valid, false otherwise
     */
    public boolean validate() {
        // Check for required fields
        if (orderId == null || orderId.trim().isEmpty()) {
            return false;
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (currency == null || currency.trim().isEmpty()) {
            return false;
        }
        
        if (paymentMethod == null) {
            return false;
        }
        
        if (customerEmail == null || !isValidEmail(customerEmail)) {
            return false;
        }
        
        // Card token is required for card-based payments
        if (paymentMethod.isCardBased() && (cardToken == null || cardToken.trim().isEmpty())) {
            return false;
        }
        
        // Add additional validation as needed
        
        return true;
    }
    
    /**
     * Validates an email address using a basic pattern check.
     * 
     * @param email The email address to validate
     * @return true if the email appears to be valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        // Basic email validation - can be enhanced with more sophisticated regex
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    // TODO: Add more sophisticated validation rules based on payment method
    
    // FIXME: Improve email validation with more comprehensive regex
    
    // Getters and setters
    
    /**
     * Gets the order ID
     * 
     * @return the order ID
     */
    public String getOrderId() {
        return orderId;
    }
    
    /**
     * Sets the order ID
     * 
     * @param orderId the order ID to set
     */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    /**
     * Gets the payment amount
     * 
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * Sets the payment amount
     * 
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * Gets the currency code
     * 
     * @return the currency code
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * Sets the currency code
     * 
     * @param currency the currency code to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    /**
     * Gets the payment method
     * 
     * @return the payment method
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * Sets the payment method
     * 
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Gets the customer email address
     * 
     * @return the customer email address
     */
    public String getCustomerEmail() {
        return customerEmail;
    }
    
    /**
     * Sets the customer email address
     * 
     * @param customerEmail the customer email address to set
     */
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }
    
    /**
     * Gets the tokenized card information
     * 
     * @return the tokenized card information
     */
    public String getCardToken() {
        return cardToken;
    }
    
    /**
     * Sets the tokenized card information
     * 
     * @param cardToken the tokenized card information to set
     */
    public void setCardToken(String cardToken) {
        this.cardToken = cardToken;
    }
    
    /**
     * Gets the payment description
     * 
     * @return the payment description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets the payment description
     * 
     * @param description the payment description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    @Override
    public String toString() {
        return "PaymentRequest{" +
                "orderId='" + orderId + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", customerEmail='" + customerEmail + '\'' +
                ", cardToken='" + (cardToken != null ? "[REDACTED]" : null) + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}