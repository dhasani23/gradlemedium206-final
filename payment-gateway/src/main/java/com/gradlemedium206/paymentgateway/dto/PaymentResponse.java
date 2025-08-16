package com.gradlemedium206.paymentgateway.dto;

import com.gradlemedium206.paymentgateway.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO for payment response data containing transaction results, status, and processing details.
 * This class encapsulates all the information returned from a payment provider after
 * processing a payment request, including transaction identifiers, status, and financial details.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class PaymentResponse {

    private String paymentId;
    private String transactionId;
    private PaymentStatus status;
    private BigDecimal amount;
    private String currency;
    private String message;
    private LocalDateTime timestamp;

    /**
     * Default constructor for PaymentResponse.
     */
    public PaymentResponse() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Constructs a PaymentResponse with all required fields.
     *
     * @param paymentId     Unique payment identifier
     * @param transactionId Transaction ID from payment provider
     * @param status        Current payment status
     * @param amount        Payment amount
     * @param currency      Currency code
     * @param message       Response message from payment provider
     * @param timestamp     Timestamp of payment processing
     */
    public PaymentResponse(String paymentId, String transactionId, PaymentStatus status, 
                           BigDecimal amount, String currency, String message, 
                           LocalDateTime timestamp) {
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.status = status;
        this.amount = amount;
        this.currency = currency;
        this.message = message;
        this.timestamp = timestamp;
    }

    /**
     * Returns true if the payment was successful.
     * A payment is considered successful if its status is COMPLETED.
     *
     * @return true if payment status is COMPLETED, false otherwise
     */
    public boolean isSuccessful() {
        // We could directly check if status == PaymentStatus.COMPLETED,
        // but using the enum's method provides better encapsulation and
        // protects against future changes to what defines "successful"
        return status != null && status.isSuccessful();
    }

    /**
     * Returns the unique payment identifier.
     *
     * @return the payment ID
     */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * Sets the unique payment identifier.
     *
     * @param paymentId the payment ID to set
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * Returns the transaction ID from the payment provider.
     *
     * @return the transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Sets the transaction ID from the payment provider.
     *
     * @param transactionId the transaction ID to set
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * Returns the current payment status.
     *
     * @return the payment status
     */
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Sets the current payment status.
     *
     * @param status the payment status to set
     */
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    /**
     * Returns the payment amount.
     *
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount.
     *
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Returns the currency code.
     *
     * @return the currency code
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Sets the currency code.
     *
     * @param currency the currency code to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * Returns the response message from the payment provider.
     *
     * @return the response message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the response message from the payment provider.
     *
     * @param message the response message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Returns the timestamp of payment processing.
     *
     * @return the payment processing timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp of payment processing.
     *
     * @param timestamp the payment processing timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        PaymentResponse that = (PaymentResponse) o;
        
        return Objects.equals(paymentId, that.paymentId) &&
               Objects.equals(transactionId, that.transactionId) &&
               status == that.status &&
               Objects.equals(amount, that.amount) &&
               Objects.equals(currency, that.currency) &&
               Objects.equals(message, that.message) &&
               Objects.equals(timestamp, that.timestamp);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(paymentId, transactionId, status, amount, currency, message, timestamp);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "PaymentResponse{" +
               "paymentId='" + paymentId + '\'' +
               ", transactionId='" + transactionId + '\'' +
               ", status=" + status +
               ", amount=" + amount +
               ", currency='" + currency + '\'' +
               ", message='" + message + '\'' +
               ", timestamp=" + timestamp +
               '}';
    }

    /**
     * Creates a builder for the PaymentResponse.
     *
     * @return a new PaymentResponseBuilder instance
     */
    public static PaymentResponseBuilder builder() {
        return new PaymentResponseBuilder();
    }
    
    /**
     * Builder class for creating PaymentResponse instances with a fluent API.
     */
    public static class PaymentResponseBuilder {
        private String paymentId;
        private String transactionId;
        private PaymentStatus status;
        private BigDecimal amount;
        private String currency;
        private String message;
        private LocalDateTime timestamp;
        
        public PaymentResponseBuilder paymentId(String paymentId) {
            this.paymentId = paymentId;
            return this;
        }
        
        public PaymentResponseBuilder transactionId(String transactionId) {
            this.transactionId = transactionId;
            return this;
        }
        
        public PaymentResponseBuilder status(PaymentStatus status) {
            this.status = status;
            return this;
        }
        
        public PaymentResponseBuilder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }
        
        public PaymentResponseBuilder currency(String currency) {
            this.currency = currency;
            return this;
        }
        
        public PaymentResponseBuilder message(String message) {
            this.message = message;
            return this;
        }
        
        public PaymentResponseBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public PaymentResponse build() {
            return new PaymentResponse(paymentId, transactionId, status, amount, currency, message, timestamp);
        }
    }
}