package com.ecommerce.productcatalog.controller;

import com.ecommerce.productcatalog.dto.ProductSearchDTO;
import com.ecommerce.productcatalog.service.ProductSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * REST controller for product search API endpoints.
 * This controller provides endpoints for searching products, getting product suggestions,
 * performing advanced searches with filters, and reindexing products.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
@RestController
@RequestMapping("/api/products/search")
public class ProductSearchController {

    private static final Logger logger = LoggerFactory.getLogger(ProductSearchController.class);
    
    private final ProductSearchService productSearchService;
    
    /**
     * Constructor to initialize the ProductSearchController with required dependencies.
     *
     * @param productSearchService service for product search operations
     */
    @Autowired
    public ProductSearchController(ProductSearchService productSearchService) {
        this.productSearchService = productSearchService;
    }
    
    /**
     * Search products endpoint.
     * Accepts a ProductSearchDTO with search criteria and returns matching products.
     *
     * @param searchRequest the search request with filters, sorting, and pagination
     * @return ResponseEntity containing ProductSearchDTO with search results
     */
    @PostMapping
    public ResponseEntity<ProductSearchDTO> searchProducts(@RequestBody ProductSearchDTO searchRequest) {
        logger.debug("Searching products with criteria: {}", searchRequest);
        
        try {
            // Validate incoming search request
            if (searchRequest == null) {
                searchRequest = new ProductSearchDTO();
            }
            
            // Execute search
            ProductSearchDTO results = productSearchService.searchProducts(searchRequest);
            
            logger.info("Found {} products matching search criteria", results.getTotalResults());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Error searching products: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get product suggestions for autocomplete functionality.
     * Returns a list of product name suggestions based on the partial query.
     *
     * @param query the partial query to get suggestions for
     * @return ResponseEntity containing a list of product name suggestions
     */
    @GetMapping("/suggest")
    public ResponseEntity<List<String>> getProductSuggestions(@RequestParam String query) {
        logger.debug("Getting product suggestions for query: {}", query);
        
        try {
            if (query == null || query.trim().isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            
            List<String> suggestions = productSearchService.suggestProducts(query);
            
            logger.info("Found {} product suggestions for query '{}'", suggestions.size(), query);
            return ResponseEntity.ok(suggestions);
        } catch (Exception e) {
            logger.error("Error getting product suggestions: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Reindex all products endpoint.
     * Rebuilds the entire product search index. This is an admin-only operation.
     *
     * @return ResponseEntity with no content on success
     */
    @PostMapping("/reindex")
    // TODO: Add authentication to ensure only admin users can access this endpoint
    public ResponseEntity<Void> reindexProducts() {
        logger.info("Starting reindex of all products");
        
        try {
            productSearchService.reindexAllProducts();
            logger.info("Product reindexing completed successfully");
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error reindexing products: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Advanced product search with filters.
     * Provides a REST endpoint for advanced searching with multiple filter parameters.
     *
     * @param query the search query text
     * @param categoryId the category ID to filter products by
     * @param minPrice the minimum price filter
     * @param maxPrice the maximum price filter
     * @param page the page number (zero-based)
     * @param size the page size
     * @return ResponseEntity containing ProductSearchDTO with search results
     */
    @GetMapping("/advanced")
    public ResponseEntity<ProductSearchDTO> advancedSearch(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.debug("Advanced search - query: {}, categoryId: {}, priceRange: {} to {}, page: {}, size: {}",
                query, categoryId, minPrice, maxPrice, page, size);
        
        try {
            // Validate parameters
            if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
                logger.warn("Invalid price range: min price {} is greater than max price {}", minPrice, maxPrice);
                return ResponseEntity.badRequest().build();
            }
            
            if (page < 0) {
                page = 0;
            }
            
            if (size <= 0) {
                size = 10;
            } else if (size > 100) {
                // FIXME: Make this limit configurable via application properties
                size = 100; // Prevent excessive page sizes
            }
            
            // Build search request from parameters
            ProductSearchDTO searchRequest = ProductSearchDTO.builder()
                    .query(query)
                    .categoryId(categoryId)
                    .minPrice(minPrice)
                    .maxPrice(maxPrice)
                    .page(page)
                    .size(size)
                    .build();
            
            // Execute search
            ProductSearchDTO results = productSearchService.searchProducts(searchRequest);
            
            logger.info("Advanced search found {} products", results.getTotalResults());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Error performing advanced search: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Health check endpoint to verify search service is operational.
     *
     * @return ResponseEntity with status message
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        // TODO: Implement more comprehensive health check that verifies Elasticsearch connectivity
        return ResponseEntity.ok("Search service is operational");
    }
}