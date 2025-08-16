package com.gradlemedium206.paymentgateway.exception;

import com.gradlemedium206.common.exception.BaseException;
import java.time.LocalDateTime;

/**
 * Custom exception class for payment-related errors and exceptional scenarios.
 * This class extends the BaseException to provide specialized handling for payment
 * processing errors with additional context such as error codes and payment identifiers.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class PaymentException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * The ID of the payment that caused the exception
     */
    private String paymentId;
    
    /**
     * Constructor with error message
     * 
     * @param message The error message describing the exception
     */
    public PaymentException(String message) {
        super(message);
    }
    
    /**
     * Constructor with error message and error code
     * 
     * @param message The error message describing the exception
     * @param errorCode The specific error code for the payment exception
     */
    public PaymentException(String message, String errorCode) {
        super(message, errorCode);
    }
    
    /**
     * Constructor with error message and cause
     * 
     * @param message The error message describing the exception
     * @param cause The underlying cause of the exception
     */
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructor with error message, error code, and payment ID
     * 
     * @param message The error message describing the exception
     * @param errorCode The specific error code for the payment exception
     * @param paymentId The ID of the payment that caused the exception
     */
    public PaymentException(String message, String errorCode, String paymentId) {
        super(message, errorCode);
        this.paymentId = paymentId;
    }
    
    /**
     * Constructor with error message, cause, and payment ID
     * 
     * @param message The error message describing the exception
     * @param cause The underlying cause of the exception
     * @param paymentId The ID of the payment that caused the exception
     */
    public PaymentException(String message, Throwable cause, String paymentId) {
        super(message, cause);
        this.paymentId = paymentId;
    }
    
    /**
     * Constructor with error message, error code, cause, and payment ID
     * 
     * @param message The error message describing the exception
     * @param errorCode The specific error code for the payment exception
     * @param cause The underlying cause of the exception
     * @param paymentId The ID of the payment that caused the exception
     */
    public PaymentException(String message, String errorCode, Throwable cause, String paymentId) {
        super(message, errorCode, cause);
        this.paymentId = paymentId;
    }
    
    /**
     * Constructor with error message, error code, and cause
     * 
     * @param message The error message describing the exception
     * @param errorCode The specific error code for the payment exception
     * @param cause The underlying cause of the exception
     */
    public PaymentException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
    
    /**
     * Gets the payment ID associated with this exception
     * 
     * @return The payment ID
     */
    public String getPaymentId() {
        return paymentId;
    }
    
    /**
     * Sets the payment ID associated with this exception
     * 
     * @param paymentId The payment ID to set
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
    
    /**
     * Creates a detailed message that includes the payment ID if available
     * 
     * @return A formatted error message with context information
     */
    @Override
    public String getMessage() {
        if (paymentId != null && !paymentId.isEmpty()) {
            return String.format("[Payment ID: %s] %s", paymentId, super.getMessage());
        }
        return super.getMessage();
    }
    
    /**
     * Creates a summarized representation of the payment exception with 
     * error code and payment ID if available
     * 
     * @return String representation of the exception
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getClass().getName());
        sb.append(": ").append(super.getMessage());
        
        if (getErrorCode() != null && !getErrorCode().isEmpty()) {
            sb.append(" [Error Code: ").append(getErrorCode()).append("]");
        }
        
        if (paymentId != null && !paymentId.isEmpty()) {
            sb.append(" [Payment ID: ").append(paymentId).append("]");
        }
        
        return sb.toString();
    }
}