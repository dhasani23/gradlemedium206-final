package com.gradlemedium206;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main Spring Boot application class that serves as the entry point for the entire application.
 * This class initializes the Spring context and bootstraps all modules through component scanning.
 * 
 * The application follows a multi-module architecture with components organized into different
 * functional domains:
 * - User Management
 * - Product Catalog
 * - Inventory Management
 * - Order Processing
 * - Payment Gateway
 * - Notification Service
 * - Admin Dashboard
 * 
 * @author GradleMedium206 Team
 * @version 1.0
 */
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.gradlemedium206",                     // Root package
    "com.gradlemedium206.common",              // Common utilities and shared components
    "com.gradlemedium206.usermanagement",      // User management functionality
    "com.gradlemedium206.productcatalog",      // Product catalog management
    "com.gradlemedium206.inventorymanagement", // Inventory tracking and management
    "com.gradlemedium206.orderprocessing",     // Order lifecycle management
    "com.gradlemedium206.paymentgateway",      // Payment processing integrations
    "com.gradlemedium206.notification",        // Notification services
    "com.gradlemedium206.admin"                // Administrative dashboard
})
public class GradleMedium206Application {

    /**
     * Main method that serves as the entry point for the application.
     * Bootstraps the Spring Boot application context and starts all configured services.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        // Configure any system properties if needed before application startup
        configureSystemProperties();
        
        // Launch the Spring Boot application
        SpringApplication.run(GradleMedium206Application.class, args);
        
        // Log application startup completion
        logApplicationStartup();
    }
    
    /**
     * Configures system properties needed for the application.
     * This is executed before Spring context initialization.
     * 
     * TODO: Move configuration to external properties file if it grows significantly
     */
    private static void configureSystemProperties() {
        // Set default timezone if needed
        // System.setProperty("user.timezone", "UTC");
        
        // Configure any necessary JVM parameters
        // FIXME: Review if any specific JVM parameters are needed for production
    }
    
    /**
     * Logs information about the application startup.
     * This is executed after the Spring context has been initialized.
     */
    private static void logApplicationStartup() {
        String javaVersion = System.getProperty("java.version");
        String osName = System.getProperty("os.name");
        
        System.out.println("==========================================================");
        System.out.println("  GradleMedium206 E-Commerce Platform Started Successfully");
        System.out.println("  Java Version: " + javaVersion);
        System.out.println("  Operating System: " + osName);
        System.out.println("==========================================================");
    }
}