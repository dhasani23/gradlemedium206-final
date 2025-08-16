package com.gradlemedium206.paymentgateway.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gradlemedium206.paymentgateway.dto.PaymentNotification;
import com.gradlemedium206.paymentgateway.exception.PaymentException;

import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;

/**
 * Service for handling payment notifications and webhooks from payment providers with event processing.
 * This service is responsible for processing webhook callbacks from various payment providers like 
 * Stripe and PayPal, validating their signatures, and dispatching appropriate actions based on
 * notification content.
 */
@Service
public class PaymentNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentNotificationService.class);
    
    private static final String PROVIDER_STRIPE = "stripe";
    private static final String PROVIDER_PAYPAL = "paypal";
    
    private final PaymentService paymentService;
    
    // Webhook secrets should be loaded from secure storage in a real implementation
    private final Map<String, String> providerSecrets = new HashMap<>();
    
    @Autowired
    public PaymentNotificationService(PaymentService paymentService) {
        this.paymentService = paymentService;
        
        // TODO: Load these from a secure vault in production
        providerSecrets.put(PROVIDER_STRIPE, "whsec_stripe_secret_key");
        providerSecrets.put(PROVIDER_PAYPAL, "webhook_paypal_secret_key");
    }
    
    /**
     * Handles webhook notifications from different payment providers.
     * Parses incoming webhook data, verifies its authenticity, and routes
     * to appropriate processing logic based on provider and event type.
     *
     * @param provider The payment provider sending the webhook (e.g., "stripe", "paypal")
     * @param payload The webhook payload as JSON string
     * @param headers HTTP headers containing authentication information
     * @throws PaymentException If webhook validation or processing fails
     */
    public void handleWebhook(String provider, String payload, Map<String, String> headers) {
        logger.info("Received webhook notification from provider: {}", provider);
        
        if (payload == null || payload.isEmpty()) {
            throw new PaymentException("Empty webhook payload received");
        }
        
        String signature = headers.get("X-" + provider.toUpperCase() + "-Signature");
        if (signature == null) {
            // PayPal uses a different header format
            if (PROVIDER_PAYPAL.equalsIgnoreCase(provider)) {
                signature = headers.get("PAYPAL-TRANSMISSION-SIG");
            }
            
            if (signature == null) {
                throw new PaymentException("Missing webhook signature in headers");
            }
        }
        
        // Verify webhook signature before processing
        if (!verifyWebhookSignature(payload, signature, provider)) {
            logger.error("Invalid webhook signature from provider: {}", provider);
            throw new PaymentException("Invalid webhook signature");
        }
        
        try {
            // Extract notification information and create PaymentNotification object
            PaymentNotification notification = extractNotification(provider, payload);
            processPaymentNotification(notification);
        } catch (Exception e) {
            logger.error("Error processing webhook notification: {}", e.getMessage(), e);
            throw new PaymentException("Failed to process webhook: " + e.getMessage(), e);
        }
    }
    
    /**
     * Processes payment notifications by updating payment status and triggering
     * any required follow-up actions based on the notification type.
     *
     * @param notification The payment notification containing event details
     */
    public void processPaymentNotification(PaymentNotification notification) {
        logger.info("Processing payment notification for transaction: {}, event: {}", 
                notification.getTransactionId(), notification.getEventType());
        
        switch (notification.getEventType()) {
            case "payment.succeeded":
            case "payment_intent.succeeded":
            case "PAYMENT.CAPTURE.COMPLETED":
                paymentService.updatePaymentStatus(notification.getTransactionId(), "COMPLETED", notification);
                break;
                
            case "payment.failed":
            case "payment_intent.payment_failed":
            case "PAYMENT.CAPTURE.DENIED":
                paymentService.updatePaymentStatus(notification.getTransactionId(), "FAILED", notification);
                break;
                
            case "refund.created":
            case "REFUND.COMPLETED":
                // FIXME: This should notify the RefundService instead
                logger.info("Refund notification received - needs to be implemented");
                break;
                
            case "charge.dispute.created":
            case "CUSTOMER.DISPUTE.CREATED":
                // TODO: Implement dispute handling logic
                logger.warn("Dispute notification received - handling not yet implemented");
                break;
                
            default:
                logger.info("Unhandled notification event type: {}", notification.getEventType());
        }
    }
    
    /**
     * Verifies the authenticity of a webhook notification using cryptographic signatures.
     * Different providers use different signature verification methods.
     *
     * @param payload The raw webhook payload
     * @param signature The signature provided in the webhook headers
     * @param provider The payment provider (e.g., "stripe", "paypal")
     * @return true if signature is valid, false otherwise
     */
    public boolean verifyWebhookSignature(String payload, String signature, String provider) {
        // Get the secret for the specified provider
        String providerSecret = providerSecrets.get(provider.toLowerCase());
        if (providerSecret == null) {
            logger.error("No webhook secret configured for provider: {}", provider);
            return false;
        }
        
        try {
            if (PROVIDER_STRIPE.equalsIgnoreCase(provider)) {
                return verifyStripeSignature(payload, signature, providerSecret);
            } else if (PROVIDER_PAYPAL.equalsIgnoreCase(provider)) {
                return verifyPayPalSignature(payload, signature, providerSecret);
            } else {
                logger.warn("Signature verification not implemented for provider: {}", provider);
                // For other providers, implement their specific verification logic
                // For now, return false to be safe
                return false;
            }
        } catch (Exception e) {
            logger.error("Error verifying webhook signature: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Extracts payment notification details from webhook payload based on provider.
     * 
     * @param provider The payment provider
     * @param payload The webhook payload
     * @return A PaymentNotification object with extracted information
     */
    private PaymentNotification extractNotification(String provider, String payload) {
        // In a real implementation, this would use a JSON parser to extract relevant fields
        // based on the provider's webhook format
        
        // For simplicity in this example, we'll create a basic notification
        // TODO: Implement proper JSON parsing for each provider format
        PaymentNotification notification = new PaymentNotification();
        
        if (PROVIDER_STRIPE.equalsIgnoreCase(provider)) {
            // Simulate extracting Stripe event information
            notification.setProvider(PROVIDER_STRIPE);
            notification.setEventType(payload.contains("succeeded") ? 
                    "payment_intent.succeeded" : "payment_intent.payment_failed");
            notification.setTransactionId(extractFieldFromJson(payload, "id"));
            notification.setAmount(extractFieldFromJson(payload, "amount"));
            
        } else if (PROVIDER_PAYPAL.equalsIgnoreCase(provider)) {
            // Simulate extracting PayPal event information
            notification.setProvider(PROVIDER_PAYPAL);
            notification.setEventType(payload.contains("COMPLETED") ? 
                    "PAYMENT.CAPTURE.COMPLETED" : "PAYMENT.CAPTURE.DENIED");
            notification.setTransactionId(extractFieldFromJson(payload, "id"));
            notification.setAmount(extractFieldFromJson(payload, "amount"));
        }
        
        return notification;
    }
    
    /**
     * Verifies a Stripe webhook signature.
     */
    private boolean verifyStripeSignature(String payload, String signature, String secret) {
        // In a real implementation, this would use Stripe's signature verification library
        // For this example, we'll implement a simplified HMAC verification
        
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            sha256Hmac.init(secretKey);
            String calculatedSignature = Base64.getEncoder()
                    .encodeToString(sha256Hmac.doFinal(payload.getBytes()));
            
            return signature.equals(calculatedSignature);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Error calculating signature: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Verifies a PayPal webhook signature.
     */
    private boolean verifyPayPalSignature(String payload, String signature, String secret) {
        // Similar to the Stripe implementation, but with PayPal's specific algorithm
        // For this example implementation, we'll use the same method
        
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            sha256Hmac.init(secretKey);
            String calculatedSignature = Base64.getEncoder()
                    .encodeToString(sha256Hmac.doFinal(payload.getBytes()));
            
            return signature.equals(calculatedSignature);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Error calculating signature: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Simple helper method to extract a field from JSON payload.
     * In a real implementation, this would use a proper JSON parser.
     */
    private String extractFieldFromJson(String jsonPayload, String fieldName) {
        // This is a simplified implementation
        int fieldPos = jsonPayload.indexOf("\"" + fieldName + "\":");
        if (fieldPos == -1) return "";
        
        int valueStart = jsonPayload.indexOf("\"", fieldPos + fieldName.length() + 2) + 1;
        int valueEnd = jsonPayload.indexOf("\"", valueStart);
        
        if (valueStart == -1 || valueEnd == -1) return "";
        return jsonPayload.substring(valueStart, valueEnd);
    }
}