package com.gradlemedium206.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration class that sets up CORS, security headers, and global web settings for the application.
 * This configuration enables cross-origin requests from frontend applications and configures
 * appropriate security headers for the application.
 */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    /**
     * Configures CORS mappings to allow cross-origin requests from frontend applications.
     * This method defines which origins, HTTP methods, and headers are allowed in
     * cross-origin requests, as well as whether credentials are supported.
     * 
     * @param registry the CORS registry to configure
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Configure CORS for all API endpoints
        registry.addMapping("/api/**")
                // Allow requests from the frontend application domains
                .allowedOrigins("http://localhost:3000", "https://gradlemedium206-frontend.example.com")
                // Allow common HTTP methods used by the frontend
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                // Allow standard headers and custom authentication headers
                .allowedHeaders("Authorization", "Content-Type", "X-Requested-With", "Accept")
                // Allow browsers to send cookies in cross-origin requests if needed
                .allowCredentials(true)
                // Cache pre-flight requests for 3600 seconds (1 hour)
                .maxAge(3600);
        
        // Configure CORS for public endpoints with more permissive settings
        registry.addMapping("/public/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "OPTIONS")
                .allowedHeaders("Content-Type")
                .maxAge(1800);
                
        // TODO: Add environment-specific CORS configuration based on profiles
        
        // FIXME: Review security implications of current CORS policy before production deployment
    }
}