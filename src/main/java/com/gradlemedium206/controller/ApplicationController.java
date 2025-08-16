package com.gradlemedium206.controller;

import org.springframework.boot.actuate.health.Health;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Main application controller that provides health check endpoints and 
 * application information APIs.
 * <p>
 * This controller exposes endpoints for monitoring and obtaining metadata
 * about the running application.
 */
@RestController
@RequestMapping("/api/system")
public class ApplicationController {

    /**
     * Name of the application
     */
    private final String applicationName;
    
    /**
     * Version of the application
     */
    private final String version;
    
    /**
     * Constructor that initializes application metadata.
     */
    public ApplicationController() {
        this.applicationName = "GradleMedium206";
        this.version = "1.0.0";
        // TODO: Consider loading these values from configuration properties
    }
    
    /**
     * Provides health status of the application.
     * This endpoint can be used by monitoring systems to check if the application
     * is running properly.
     *
     * @return ResponseEntity containing health status information
     */
    @GetMapping("/health")
    public ResponseEntity<Health> health() {
        try {
            // Perform any necessary health checks here
            boolean systemHealthy = checkSystemHealth();
            
            if (systemHealthy) {
                return new ResponseEntity<>(
                    Health.up()
                        .withDetail("status", "UP")
                        .withDetail("timestamp", System.currentTimeMillis())
                        .build(), 
                    HttpStatus.OK
                );
            } else {
                // FIXME: Add more detailed health diagnostics when system is down
                return new ResponseEntity<>(
                    Health.down()
                        .withDetail("status", "DOWN")
                        .withDetail("timestamp", System.currentTimeMillis())
                        .withDetail("message", "System is not functioning properly")
                        .build(),
                    HttpStatus.SERVICE_UNAVAILABLE
                );
            }
        } catch (Exception e) {
            return new ResponseEntity<>(
                Health.down()
                    .withDetail("status", "ERROR")
                    .withDetail("timestamp", System.currentTimeMillis())
                    .withDetail("error", e.getMessage())
                    .build(),
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
    
    /**
     * Returns basic information about the application.
     * This endpoint provides metadata about the running application instance.
     *
     * @return ResponseEntity containing application information
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> info() {
        Map<String, String> info = new HashMap<>();
        info.put("name", applicationName);
        info.put("version", version);
        info.put("runtime", System.getProperty("java.version"));
        info.put("environment", getEnvironment());
        
        return new ResponseEntity<>(info, HttpStatus.OK);
    }
    
    /**
     * Checks if the system is healthy by performing various health checks.
     * 
     * @return true if the system is healthy, false otherwise
     */
    private boolean checkSystemHealth() {
        // In a real application, this would check database connections, 
        // external services, memory usage, etc.
        
        // TODO: Implement proper health checks for all system components
        // For now, just return true for demonstration
        return true;
    }
    
    /**
     * Gets the current environment the application is running in.
     * 
     * @return the environment name (e.g., "development", "production")
     */
    private String getEnvironment() {
        // In a real application, this would be determined from Spring profiles
        // or environment variables
        
        String env = System.getProperty("spring.profiles.active");
        return env != null ? env : "development";
    }
}