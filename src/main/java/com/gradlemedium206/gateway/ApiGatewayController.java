package com.gradlemedium206.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * API Gateway controller that provides unified access to endpoints from various modules
 * through a single interface. This controller serves as the central entry point for accessing
 * services across all modules in the application.
 * 
 * It provides discovery methods to help clients navigate available APIs and understand
 * the system architecture.
 */
@RestController
@RequestMapping("/api")
public class ApiGatewayController {

    /**
     * Map of module names to their base endpoints
     * This allows for centralized discovery of module APIs
     */
    private final Map<String, String> moduleEndpoints;
    
    /**
     * Constructor initializes the module endpoints map with all available modules
     * and their respective base endpoints
     */
    public ApiGatewayController() {
        moduleEndpoints = new HashMap<>();
        
        // Initialize module endpoints
        moduleEndpoints.put("user-management", "/api/users");
        moduleEndpoints.put("product-catalog", "/api/products");
        moduleEndpoints.put("inventory-management", "/api/inventory");
        moduleEndpoints.put("order-processing", "/api/orders");
        moduleEndpoints.put("payment-gateway", "/api/payments");
        moduleEndpoints.put("notification-service", "/api/notifications");
        moduleEndpoints.put("admin-dashboard", "/api/admin");
        
        // TODO: Load module endpoints dynamically from configuration
    }
    
    /**
     * Returns a list of all available modules and their endpoints
     * This helps API clients to discover available services
     * 
     * @return ResponseEntity containing a map of module names to their endpoints
     */
    @GetMapping("/modules")
    public ResponseEntity<Map<String, String>> getAvailableModules() {
        return new ResponseEntity<>(moduleEndpoints, HttpStatus.OK);
    }
    
    /**
     * Returns detailed information about a specific module
     * 
     * @param moduleName The name of the module to get information about
     * @return ResponseEntity containing information about the requested module
     */
    @GetMapping("/modules/{moduleName}")
    public ResponseEntity<String> getModuleInfo(@PathVariable String moduleName) {
        if (!moduleEndpoints.containsKey(moduleName)) {
            return new ResponseEntity<>("Module not found: " + moduleName, HttpStatus.NOT_FOUND);
        }
        
        // FIXME: This is a simplified implementation. In a production system, 
        // this should retrieve actual module information from a service registry
        String moduleInfo = getModuleDetails(moduleName);
        return new ResponseEntity<>(moduleInfo, HttpStatus.OK);
    }
    
    /**
     * Helper method to retrieve detailed information about a module
     * This is a placeholder for more sophisticated module information retrieval
     * 
     * @param moduleName The name of the module
     * @return String containing module details
     */
    private String getModuleDetails(String moduleName) {
        StringBuilder details = new StringBuilder();
        details.append("Module: ").append(moduleName).append("\n");
        details.append("Base Endpoint: ").append(moduleEndpoints.get(moduleName)).append("\n");
        
        // Add module-specific details
        switch (moduleName) {
            case "user-management":
                details.append("Description: User management module for authentication, authorization, and user profile management\n");
                details.append("Endpoints:\n");
                details.append("  - /api/users/auth/login: User login\n");
                details.append("  - /api/users/auth/register: User registration\n");
                details.append("  - /api/users/profile: User profile management\n");
                break;
                
            case "product-catalog":
                details.append("Description: Product catalog module for managing products and categories\n");
                details.append("Endpoints:\n");
                details.append("  - /api/products: Product CRUD operations\n");
                details.append("  - /api/products/categories: Category management\n");
                details.append("  - /api/products/search: Product search functionality\n");
                break;
                
            case "order-processing":
                details.append("Description: Order processing module for order management\n");
                details.append("Endpoints:\n");
                details.append("  - /api/orders: Order CRUD operations\n");
                details.append("  - /api/orders/status: Order status updates\n");
                break;
                
            // Additional cases can be added for other modules
                
            default:
                details.append("Description: No detailed information available\n");
                details.append("Please check module documentation for specific endpoints\n");
        }
        
        return details.toString();
    }
}