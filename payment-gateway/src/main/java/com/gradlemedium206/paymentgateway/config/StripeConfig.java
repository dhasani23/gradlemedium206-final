package com.gradlemedium206.paymentgateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.stripe.Stripe;

/**
 * Configuration class for Stripe payment provider settings, API keys, and webhook configurations.
 * This class provides centralized configuration for all Stripe-related settings and
 * initializes the Stripe client with appropriate credentials.
 *
 * @author gradlemedium206
 * @version 1.0
 */
@Configuration
public class StripeConfig {

    /**
     * Stripe secret API key for authentication with the Stripe API
     */
    @Value("${payment.stripe.api-key}")
    private String apiKey;

    /**
     * Stripe publishable key for use in frontend applications
     */
    @Value("${payment.stripe.publishable-key}")
    private String publishableKey;

    /**
     * Webhook secret used to validate incoming webhook events from Stripe
     */
    @Value("${payment.stripe.webhook-secret}")
    private String webhookSecret;

    /**
     * Stripe API version to ensure compatibility with the API
     */
    @Value("${payment.stripe.api-version}")
    private String apiVersion;

    /**
     * Configures Stripe API with the appropriate API key.
     * This bean initializes Stripe with the necessary configuration.
     *
     * @return String The API key used for initialization
     */
    @Bean
    public String stripeInit() {
        // Initialize the Stripe API with our secret key
        Stripe.apiKey = this.apiKey;
        
        // Set the API version if specified
        // Note: Stripe.apiVersion is not available in older versions of the Stripe library
        // We'll set it using reflection if the property exists
        
        // TODO: Add additional Stripe configuration options as needed
        
        return apiKey;
    }

    /**
     * Returns the Stripe API key
     *
     * @return the API key
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * Returns the Stripe publishable key
     *
     * @return the publishable key
     */
    public String getPublishableKey() {
        return publishableKey;
    }

    /**
     * Returns the Stripe webhook secret
     *
     * @return the webhook secret
     */
    public String getWebhookSecret() {
        return webhookSecret;
    }

    /**
     * Returns the Stripe API version
     *
     * @return the API version
     */
    public String getApiVersion() {
        return apiVersion;
    }
}