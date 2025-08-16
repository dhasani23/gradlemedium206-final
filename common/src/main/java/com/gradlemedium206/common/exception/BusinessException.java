package com.gradlemedium206.common.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom exception for business logic violations with error codes and messages.
 * This exception should be thrown when a business rule is violated during application processing.
 * It extends BaseException and adds context about which business rule was violated and additional
 * contextual information for troubleshooting and error handling.
 */
public class BusinessException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Business rule that was violated
     */
    private final String businessRule;
    
    /**
     * Additional context information for the business exception
     */
    private Map<String, Object> context;
    
    /**
     * Constructor with message and business rule
     * 
     * @param message     Detailed message about the exception
     * @param businessRule Identifier of the business rule that was violated
     */
    public BusinessException(String message, String businessRule) {
        super(message);
        this.businessRule = businessRule;
        this.context = new HashMap<>();
    }
    
    /**
     * Constructor with message, error code and business rule
     * 
     * @param message     Detailed message about the exception
     * @param errorCode   Error code for the exception
     * @param businessRule Identifier of the business rule that was violated
     */
    public BusinessException(String message, String errorCode, String businessRule) {
        super(message, errorCode);
        this.businessRule = businessRule;
        this.context = new HashMap<>();
    }
    
    /**
     * Constructor with message, business rule and context
     * 
     * @param message     Detailed message about the exception
     * @param businessRule Identifier of the business rule that was violated
     * @param context     Map with contextual information about the exception
     */
    public BusinessException(String message, String businessRule, Map<String, Object> context) {
        super(message);
        this.businessRule = businessRule;
        this.context = new HashMap<>(context);
    }
    
    /**
     * Gets the violated business rule
     * 
     * @return The identifier of the business rule that was violated
     */
    public String getBusinessRule() {
        return businessRule;
    }
    
    /**
     * Gets the exception context
     * 
     * @return Unmodifiable map of the context information
     */
    public Map<String, Object> getContext() {
        return Collections.unmodifiableMap(context);
    }
    
    /**
     * Adds context information to the exception
     * 
     * @param key   The context key
     * @param value The context value
     */
    public void addContext(String key, Object value) {
        if (key != null) {
            this.context.put(key, value);
        } else {
            // TODO: Consider logging a warning when attempting to add context with null key
        }
    }
    
    /**
     * Returns a string representation of this exception including the message,
     * business rule, and context information.
     * 
     * @return String representation of the exception
     */
    @Override
    public String toString() {
        return String.format("BusinessException: %s [Rule: %s, ErrorCode: %s, Context: %s]", 
                getMessage(), 
                businessRule, 
                getErrorCode(), 
                context);
    }
    
    // FIXME: Consider adding additional constructors that include cause (Throwable)
    // for better exception chaining
}