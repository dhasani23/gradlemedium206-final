package com.gradlemedium206.paymentgateway.service;

import com.gradlemedium206.paymentgateway.config.StripeConfig;
import com.gradlemedium206.paymentgateway.dto.PaymentRequest;
import com.gradlemedium206.paymentgateway.dto.PaymentResponse;
import com.gradlemedium206.paymentgateway.dto.RefundRequest;
import com.gradlemedium206.paymentgateway.dto.RefundResponse;
import com.gradlemedium206.paymentgateway.enums.PaymentMethod;
import com.gradlemedium206.paymentgateway.enums.PaymentStatus;
import com.gradlemedium206.paymentgateway.exception.PaymentException;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.Webhook;
import com.stripe.param.ChargeCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of the PaymentProvider interface for Stripe payment processing.
 * This class handles all Stripe-specific payment operations including payment processing,
 * verification, refunds, payment intents, and webhook handling.
 */
@Service
public class StripePaymentProvider implements PaymentProvider {

    private static final Logger logger = LoggerFactory.getLogger(StripePaymentProvider.class);
    private final StripeConfig stripeConfig;

    /**
     * Constructor that initializes the Stripe API with the configured API key.
     *
     * @param stripeConfig Configuration for Stripe API
     */
    @Autowired
    public StripePaymentProvider(StripeConfig stripeConfig) {
        this.stripeConfig = stripeConfig;
        Stripe.apiKey = stripeConfig.getApiKey();
        // FIXME: Consider using a better approach for setting API key that doesn't store it in memory
    }

    /**
     * Processes a payment through the Stripe API.
     *
     * @param request Payment request containing payment details
     * @return Payment response with transaction results
     */
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment through Stripe for order: {}", request.getOrderId());
        try {
            // Create charge parameters
            ChargeCreateParams params = ChargeCreateParams.builder()
                    .setAmount(request.getAmount().longValue() * 100) // Convert to cents
                    .setCurrency(request.getCurrency().toLowerCase())
                    .setSource(request.getCardToken())
                    .setDescription(request.getDescription())
                    .putMetadata("orderId", request.getOrderId())
                    .build();

            // Create charge
            Charge charge = Charge.create(params);
            logger.info("Payment processed successfully. Transaction ID: {}", charge.getId());
            
            // Build response
            return PaymentResponse.builder()
                    .paymentId(charge.getId())
                    .transactionId(charge.getId())
                    .status(charge.getPaid() ? PaymentStatus.COMPLETED : PaymentStatus.FAILED)
                    .amount(request.getAmount())
                    .currency(request.getCurrency())
                    .message(charge.getStatus())
                    .timestamp(LocalDateTime.now())
                    .build();
        } catch (StripeException e) {
            logger.error("Error processing payment through Stripe", e);
            throw new PaymentException("Failed to process payment: " + e.getMessage(), "STRIPE_PAYMENT_ERROR");
        }
    }

    /**
     * Verifies payment status with Stripe.
     *
     * @param transactionId The transaction ID to verify
     * @return Payment response with verification results
     */
    @Override
    public PaymentResponse verifyPayment(String transactionId) {
        logger.info("Verifying payment with transaction ID: {}", transactionId);
        try {
            // Retrieve charge from Stripe
            Charge charge = Charge.retrieve(transactionId);
            
            // Convert Stripe status to application status
            PaymentStatus status;
            if (charge.getPaid() && !charge.getRefunded()) {
                status = PaymentStatus.COMPLETED;
            } else if (charge.getRefunded()) {
                status = PaymentStatus.REFUNDED;
            } else {
                status = PaymentStatus.FAILED;
            }
            
            // Build response
            return PaymentResponse.builder()
                    .paymentId(charge.getId())
                    .transactionId(charge.getId())
                    .status(status)
                    .amount(new java.math.BigDecimal(charge.getAmount()).divide(new java.math.BigDecimal("100"))) // Convert from cents
                    .currency(charge.getCurrency().toUpperCase())
                    .message(charge.getStatus())
                    .timestamp(LocalDateTime.now())
                    .build();
        } catch (StripeException e) {
            logger.error("Error verifying payment with Stripe", e);
            throw new PaymentException("Failed to verify payment: " + e.getMessage(), "STRIPE_VERIFICATION_ERROR");
        }
    }

    /**
     * Processes a refund through Stripe.
     *
     * @param request Refund request containing refund details
     * @return Refund response with refund results
     */
    @Override
    public RefundResponse processRefund(RefundRequest request) {
        logger.info("Processing refund for payment ID: {}", request.getPaymentId());
        try {
            // Create refund parameters
            RefundCreateParams params = RefundCreateParams.builder()
                    .setCharge(request.getPaymentId())
                    .setAmount(request.getAmount().longValue() * 100) // Convert to cents
                    .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
                    .putMetadata("reason", request.getReason())
                    .putMetadata("requestedBy", request.getRequestedBy())
                    .build();
            
            // Create refund
            Refund refund = Refund.create(params);
            logger.info("Refund processed successfully. Refund ID: {}", refund.getId());
            
            // Build response
            return RefundResponse.builder()
                    .refundId(refund.getId())
                    .paymentId(request.getPaymentId())
                    .amount(request.getAmount())
                    .status(refund.getStatus())
                    .message("Refund processed successfully")
                    .timestamp(LocalDateTime.now())
                    .build();
        } catch (StripeException e) {
            logger.error("Error processing refund through Stripe", e);
            throw new PaymentException("Failed to process refund: " + e.getMessage(), "STRIPE_REFUND_ERROR");
        }
    }

    /**
     * Creates a payment intent in Stripe which is used for dynamic payment flows.
     *
     * @param request Payment request containing payment details
     * @return Client secret for the payment intent
     */
    public String createPaymentIntent(PaymentRequest request) {
        logger.info("Creating payment intent for order: {}", request.getOrderId());
        try {
            // Create payment intent parameters
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(request.getAmount().longValue() * 100) // Convert to cents
                    .setCurrency(request.getCurrency().toLowerCase())
                    .setDescription(request.getDescription())
                    .putMetadata("orderId", request.getOrderId())
                    .setReceiptEmail(request.getCustomerEmail())
                    // Use automatic payment methods - simplified approach
                    .putExtraParam("automatic_payment_methods[enabled]", "true")
                    .build();
            
            // Create payment intent
            PaymentIntent paymentIntent = PaymentIntent.create(params);
            logger.info("Payment intent created successfully. Intent ID: {}", paymentIntent.getId());
            
            // Return client secret for frontend processing
            return paymentIntent.getClientSecret();
        } catch (StripeException e) {
            logger.error("Error creating payment intent in Stripe", e);
            throw new PaymentException("Failed to create payment intent: " + e.getMessage(), "STRIPE_INTENT_ERROR");
        }
    }

    /**
     * Handles webhook events from Stripe.
     *
     * @param payload The webhook payload
     * @param signature The Stripe signature header
     */
    public void handleWebhook(String payload, String signature) {
        logger.info("Received Stripe webhook");
        try {
            // Verify webhook signature
            Event event = Webhook.constructEvent(
                    payload,
                    signature,
                    stripeConfig.getWebhookSecret()
            );
            
            // Process different event types
            switch (event.getType()) {
                case "payment_intent.succeeded":
                    handlePaymentIntentSucceeded(event);
                    break;
                case "payment_intent.payment_failed":
                    handlePaymentIntentFailed(event);
                    break;
                case "charge.refunded":
                    handleChargeRefunded(event);
                    break;
                default:
                    logger.info("Unhandled event type: {}", event.getType());
            }
        } catch (SignatureVerificationException e) {
            logger.error("Invalid Stripe webhook signature", e);
            throw new PaymentException("Invalid Stripe webhook signature", "STRIPE_WEBHOOK_VERIFICATION_ERROR");
        } catch (Exception e) {
            logger.error("Error processing Stripe webhook", e);
            throw new PaymentException("Error processing Stripe webhook: " + e.getMessage(), "STRIPE_WEBHOOK_ERROR");
        }
    }

    /**
     * Handles payment intent succeeded event from Stripe webhook.
     *
     * @param event Stripe event
     */
    private void handlePaymentIntentSucceeded(Event event) {
        // Extract payment intent from event
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
        if (paymentIntent != null) {
            String orderId = paymentIntent.getMetadata().get("orderId");
            logger.info("Payment succeeded for order: {}", orderId);
            
            // TODO: Update order status or notify order service about successful payment
        }
    }

    /**
     * Handles payment intent failed event from Stripe webhook.
     *
     * @param event Stripe event
     */
    private void handlePaymentIntentFailed(Event event) {
        // Extract payment intent from event
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
        if (paymentIntent != null) {
            String orderId = paymentIntent.getMetadata().get("orderId");
            logger.info("Payment failed for order: {}", orderId);
            
            // TODO: Update order status or notify order service about failed payment
        }
    }

    /**
     * Handles charge refunded event from Stripe webhook.
     *
     * @param event Stripe event
     */
    private void handleChargeRefunded(Event event) {
        // Extract charge from event
        Charge charge = (Charge) event.getDataObjectDeserializer().getObject().orElse(null);
        if (charge != null) {
            String orderId = charge.getMetadata().get("orderId");
            logger.info("Charge refunded for order: {}", orderId);
            
            // TODO: Update order status or notify order service about refund
        }
    }

    /**
     * Returns the name of the payment provider.
     *
     * @return "Stripe" as the provider name
     */
    @Override
    public String getProviderName() {
        return "Stripe";
    }

    /**
     * Checks if the payment method is supported by Stripe.
     *
     * @param paymentMethod Payment method to check
     * @return true if the payment method is supported
     */
    @Override
    public boolean isSupported(PaymentMethod paymentMethod) {
        return paymentMethod == PaymentMethod.CREDIT_CARD ||
               paymentMethod == PaymentMethod.DEBIT_CARD ||
               paymentMethod == PaymentMethod.STRIPE;
    }
}