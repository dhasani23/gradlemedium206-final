package com.gradlemedium206.paymentgateway.enums;

/**
 * Enumeration defining supported payment methods in the system.
 * Each payment method has specific characteristics and processing requirements.
 * 
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
public enum PaymentMethod {
    
    /**
     * Credit card payment method (Visa, Mastercard, American Express, etc.)
     */
    CREDIT_CARD("Credit Card"),
    
    /**
     * Debit card payment method (linked directly to bank account)
     */
    DEBIT_CARD("Debit Card"),
    
    /**
     * PayPal payment method
     */
    PAYPAL("PayPal"),
    
    /**
     * Stripe payment method
     */
    STRIPE("Stripe"),
    
    /**
     * Direct bank transfer payment method
     */
    BANK_TRANSFER("Bank Transfer"),
    
    /**
     * Digital wallet payment methods (Apple Pay, Google Pay, etc.)
     */
    DIGITAL_WALLET("Digital Wallet");
    
    private final String displayName;
    
    /**
     * Constructor for PaymentMethod enum
     * 
     * @param displayName The user-friendly display name for the payment method
     */
    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }
    
    /**
     * Determines if the payment method is card-based (credit or debit card)
     * 
     * @return true if payment method is card-based, false otherwise
     */
    public boolean isCardBased() {
        return this == CREDIT_CARD || this == DEBIT_CARD;
    }
    
    /**
     * Returns the user-friendly display name for the payment method
     * 
     * @return the display name for the payment method
     */
    public String getDisplayName() {
        return this.displayName;
    }
    
    // TODO: Add method to return payment processor for each method
    
    // TODO: Add method to determine if payment method supports recurring payments
    
    // FIXME: Consider adding validation for region-specific payment methods
}