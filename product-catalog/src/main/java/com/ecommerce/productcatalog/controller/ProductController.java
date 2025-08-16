package com.ecommerce.productcatalog.controller;

import com.ecommerce.productcatalog.dto.ProductDTO;
import com.ecommerce.productcatalog.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * REST controller for product-related API endpoints.
 * This controller handles all HTTP requests related to products,
 * including retrieving, creating, updating, and deleting products,
 * as well as various search and filter operations.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    /**
     * Constructor for dependency injection.
     *
     * @param productService Service for product operations
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get all products endpoint.
     *
     * @return ResponseEntity containing a list of all products
     */
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        logger.debug("REST request to get all products");
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get active products endpoint.
     *
     * @return ResponseEntity containing a list of active products
     */
    @GetMapping("/active")
    public ResponseEntity<List<ProductDTO>> getActiveProducts() {
        logger.debug("REST request to get all active products");
        List<ProductDTO> products = productService.getActiveProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get product by ID endpoint.
     *
     * @param id Product ID
     * @return ResponseEntity containing the requested product
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        logger.debug("REST request to get Product with id: {}", id);
        try {
            ProductDTO product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (NoSuchElementException e) {
            logger.warn("Product not found with id: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get product by SKU endpoint.
     *
     * @param sku Product SKU
     * @return ResponseEntity containing the requested product
     */
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductDTO> getProductBySku(@PathVariable String sku) {
        logger.debug("REST request to get Product with SKU: {}", sku);
        
        if (sku == null || sku.trim().isEmpty()) {
            logger.warn("Invalid SKU parameter: empty or null");
            return ResponseEntity.badRequest().build();
        }
        
        try {
            ProductDTO product = productService.getProductBySku(sku);
            return ResponseEntity.ok(product);
        } catch (NoSuchElementException e) {
            logger.warn("Product not found with SKU: {}", sku);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Create product endpoint.
     *
     * @param productDTO Product data transfer object
     * @return ResponseEntity containing the created product
     */
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO productDTO) {
        logger.debug("REST request to create Product: {}", productDTO);
        
        // Basic validation
        if (productDTO.getName() == null || productDTO.getName().trim().isEmpty()) {
            logger.warn("Cannot create product with empty name");
            return ResponseEntity.badRequest().build();
        }
        
        if (productDTO.getSku() == null || productDTO.getSku().trim().isEmpty()) {
            logger.warn("Cannot create product with empty SKU");
            return ResponseEntity.badRequest().build();
        }
        
        try {
            ProductDTO result = productService.createProduct(productDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (Exception e) {
            logger.error("Error creating product", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update product endpoint.
     *
     * @param id Product ID
     * @param productDTO Product data transfer object
     * @return ResponseEntity containing the updated product
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        logger.debug("REST request to update Product with id: {}", id);
        
        // Check if IDs match to avoid confusion
        if (productDTO.getId() != null && !productDTO.getId().equals(id)) {
            logger.warn("Product ID mismatch: path ID {} does not match body ID {}", id, productDTO.getId());
            return ResponseEntity.badRequest().build();
        }
        
        // Set the ID to ensure it's updated correctly
        productDTO.setId(id);
        
        try {
            ProductDTO result = productService.updateProduct(id, productDTO);
            return ResponseEntity.ok(result);
        } catch (NoSuchElementException e) {
            logger.warn("Product not found with id: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error updating product with id: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete product endpoint.
     *
     * @param id Product ID
     * @return ResponseEntity with no content on successful deletion
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.debug("REST request to delete Product with id: {}", id);
        
        try {
            productService.deleteProduct(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            logger.warn("Product not found with id: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error deleting product with id: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get products by category endpoint.
     *
     * @param categoryId Category ID
     * @return ResponseEntity containing a list of products in the category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Long categoryId) {
        logger.debug("REST request to get products by category id: {}", categoryId);
        
        if (categoryId == null || categoryId <= 0) {
            logger.warn("Invalid category ID: {}", categoryId);
            return ResponseEntity.badRequest().build();
        }
        
        List<ProductDTO> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(products);
    }

    /**
     * Get featured products endpoint.
     *
     * @return ResponseEntity containing a list of featured products
     */
    @GetMapping("/featured")
    public ResponseEntity<List<ProductDTO>> getFeaturedProducts() {
        logger.debug("REST request to get featured products");
        List<ProductDTO> products = productService.getFeaturedProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Search products endpoint.
     *
     * @param searchTerm Search term
     * @return ResponseEntity containing a list of products matching the search term
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam(required = false) String searchTerm) {
        logger.debug("REST request to search products with term: {}", searchTerm);
        
        List<ProductDTO> products;
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            // If no search term is provided, return all active products
            logger.debug("No search term provided, returning active products");
            products = productService.getActiveProducts();
        } else {
            // Search products by the provided term
            products = productService.searchProducts(searchTerm);
        }
        
        return ResponseEntity.ok(products);
    }

    /**
     * TODO: Add batch operations for bulk product updates
     */

    /**
     * TODO: Implement pagination for large product lists
     */
 
    /**
     * FIXME: Add proper validation for all incoming DTOs
     */
}