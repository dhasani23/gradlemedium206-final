package com.gradlemedium206.admindashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the AdminDashboard module.
 * This class serves as the entry point for the AdminDashboard Spring Boot application
 * and configures component scanning for all admin-dashboard related components.
 * 
 * The AdminDashboard provides comprehensive management interfaces for system administrators
 * and business users including:
 * - User management
 * - Product catalog administration
 * - Inventory monitoring
 * - Order management
 * - Payment transaction monitoring
 * - System health monitoring
 * - Business analytics reporting
 */
@SpringBootApplication
public class AdminDashboardApplication {

    /**
     * Main method that launches the AdminDashboard application.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        try {
            // Initialize and start the Spring Boot application
            SpringApplication.run(AdminDashboardApplication.class, args);
            
            // Log successful startup
            System.out.println("AdminDashboard application started successfully");
        } catch (Exception e) {
            // Log startup failure
            System.err.println("Failed to start AdminDashboard application: " + e.getMessage());
            e.printStackTrace();
            
            // TODO: Implement proper logging framework integration
            // FIXME: Replace System.out/err with proper logging mechanism
            
            // Exit with error code
            System.exit(1);
        }
    }
}