package com.gradlemedium206.paymentgateway.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object for payment notifications received from payment providers.
 * Contains structured information about payment events like status changes,
 * successful payments, refunds, disputes, etc.
 */
public class PaymentNotification {
    
    private String provider;              // Payment provider (e.g., "stripe", "paypal")
    private String eventType;             // Type of event (e.g., "payment.succeeded", "PAYMENT.CAPTURE.COMPLETED")
    private String transactionId;         // Provider-specific transaction ID
    private String paymentId;             // Internal payment ID if available
    private String amount;                // Payment amount
    private String currency;              // Currency code
    private LocalDateTime timestamp;      // Event timestamp
    private Map<String, Object> rawData;  // Raw notification data from provider
    
    public PaymentNotification() {
        this.timestamp = LocalDateTime.now();
        this.rawData = new HashMap<>();
    }
    
    /**
     * Constructor with basic notification details
     */
    public PaymentNotification(String provider, String eventType, String transactionId) {
        this();
        this.provider = provider;
        this.eventType = eventType;
        this.transactionId = transactionId;
    }

    /**
     * @return the payment provider name
     */
    public String getProvider() {
        return provider;
    }

    /**
     * @param provider the provider to set
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * @return the event type
     */
    public String getEventType() {
        return eventType;
    }

    /**
     * @param eventType the event type to set
     */
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    /**
     * @return the transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * @param transactionId the transaction ID to set
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * @return the internal payment ID
     */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * @param paymentId the payment ID to set
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * @return the payment amount
     */
    public String getAmount() {
        return amount;
    }

    /**
     * @param amount the amount to set
     */
    public void setAmount(String amount) {
        this.amount = amount;
    }

    /**
     * @return the currency code
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * @param currency the currency to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * @return the raw notification data
     */
    public Map<String, Object> getRawData() {
        return rawData;
    }

    /**
     * @param rawData the raw data to set
     */
    public void setRawData(Map<String, Object> rawData) {
        this.rawData = rawData;
    }
    
    /**
     * Add a raw data field
     * 
     * @param key field name
     * @param value field value
     */
    public void addRawData(String key, Object value) {
        this.rawData.put(key, value);
    }
    
    /**
     * Get a value from raw data
     * 
     * @param key field name
     * @return the value or null if not found
     */
    public Object getRawValue(String key) {
        return this.rawData.get(key);
    }

    @Override
    public String toString() {
        return "PaymentNotification [provider=" + provider + ", eventType=" + eventType + ", transactionId="
                + transactionId + ", timestamp=" + timestamp + "]";
    }
}