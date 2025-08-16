package com.gradlemedium206.paymentgateway.exception;

import com.gradlemedium206.common.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Global exception handler for payment module exceptions and error responses.
 * This class provides centralized exception handling for the payment gateway module,
 * converting different types of exceptions into standardized error responses.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
@ControllerAdvice
public class PaymentExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(PaymentExceptionHandler.class);
    
    /**
     * Handles payment-specific exceptions and converts them to HTTP responses with
     * appropriate status codes and error messages.
     * 
     * @param ex the payment exception to handle
     * @param request the current web request
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorResponse> handlePaymentException(PaymentException ex, WebRequest request) {
        logger.error("Payment Exception: {}", ex.getMessage(), ex);
        
        HttpStatus status = HttpStatus.BAD_REQUEST;
        
        // Determine appropriate HTTP status based on error code if available
        if (ex.getErrorCode() != null) {
            switch (ex.getErrorCode()) {
                case "PAYMENT_NOT_FOUND":
                    status = HttpStatus.NOT_FOUND;
                    break;
                case "PAYMENT_UNAUTHORIZED":
                    status = HttpStatus.UNAUTHORIZED;
                    break;
                case "PAYMENT_FORBIDDEN":
                    status = HttpStatus.FORBIDDEN;
                    break;
                case "PAYMENT_PROVIDER_ERROR":
                    status = HttpStatus.SERVICE_UNAVAILABLE;
                    break;
                default:
                    // Use default BAD_REQUEST for other payment errors
                    break;
            }
        }
        
        String path = extractPath(request);
        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                path,
                ex.getErrorCode()
        );
        
        // Add payment ID to the error response if available
        if (ex.getPaymentId() != null && !ex.getPaymentId().isEmpty()) {
            errorResponse.addFieldError("paymentId", ex.getPaymentId());
        }
        
        return new ResponseEntity<>(errorResponse, status);
    }
    
    /**
     * Handles validation exceptions and converts them to HTTP responses with
     * appropriate status codes, error messages, and field-level validation errors.
     * 
     * @param ex the validation exception to handle
     * @param request the current web request
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, WebRequest request) {
        logger.error("Validation Exception: {}", ex.getMessage(), ex);
        
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String path = extractPath(request);
        
        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                path,
                ex.getErrorCode()
        );
        
        // Add all field errors to the response
        Map<String, String> fieldErrors = ex.getFieldErrors();
        if (fieldErrors != null && !fieldErrors.isEmpty()) {
            errorResponse.setFieldErrors(fieldErrors);
        }
        
        return new ResponseEntity<>(errorResponse, status);
    }
    
    /**
     * Handles generic exceptions and converts them to HTTP responses with
     * appropriate status codes and error messages.
     * 
     * @param ex the exception to handle
     * @param request the current web request
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        // Log the full exception with stack trace for unexpected errors
        logger.error("Unexpected Error: {}", ex.getMessage(), ex);
        
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String path = extractPath(request);
        
        // Create a generic error response with limited information for security reasons
        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                "An unexpected error occurred while processing the payment request.",
                path
        );
        
        // FIXME: Consider adding more detailed error information in development environments
        // and more generic information in production environments for security
        
        return new ResponseEntity<>(errorResponse, status);
    }
    
    /**
     * Extracts the request path from the WebRequest object
     * 
     * @param request the web request
     * @return the request path or "unknown" if not available
     */
    private String extractPath(WebRequest request) {
        if (request instanceof ServletWebRequest) {
            HttpServletRequest httpRequest = ((ServletWebRequest) request).getRequest();
            return httpRequest.getRequestURI();
        }
        return "unknown";
    }
    
    // TODO: Add specialized handlers for other payment-related exceptions as needed
    
    // TODO: Add support for handling validation errors from request body validation (@Valid annotations)
}