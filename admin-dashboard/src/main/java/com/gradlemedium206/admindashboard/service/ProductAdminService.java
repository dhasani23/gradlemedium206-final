package com.gradlemedium206.admindashboard.service;

import com.gradlemedium206.admindashboard.dto.ProductStatisticsDto;
import com.gradlemedium206.admindashboard.dto.ProductSummaryDto;
import com.gradlemedium206.admindashboard.repository.ProductAdminRepository;
import com.gradlemedium206.productcatalog.entity.Product;
import com.gradlemedium206.productcatalog.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for product administration operations including product management and category operations.
 * Provides functionalities for administrative tasks related to product catalog.
 */
@Service
public class ProductAdminService {

    private final ProductService productService;
    private final ProductAdminRepository productAdminRepository;

    /**
     * Constructor for dependency injection
     * 
     * @param productService External product service for product operations
     * @param productAdminRepository Repository for product administration queries
     */
    @Autowired
    public ProductAdminService(ProductService productService, ProductAdminRepository productAdminRepository) {
        this.productService = productService;
        this.productAdminRepository = productAdminRepository;
    }

    /**
     * Returns paginated list of all products with summary information
     * 
     * @param page Page number (zero-based)
     * @param size Number of items per page
     * @return List of product summary DTOs
     */
    public List<ProductSummaryDto> getAllProducts(int page, int size) {
        // Get paginated product list from repository
        List<Product> products = productAdminRepository.findAll(PageRequest.of(page, size)).getContent();
        
        // Convert to DTOs
        return products.stream()
                .map(this::convertToProductSummaryDto)
                .collect(Collectors.toList());
    }

    /**
     * Returns products with stock below the specified threshold
     * 
     * @param threshold Stock level threshold
     * @return List of product summary DTOs with low stock
     */
    public List<ProductSummaryDto> getLowStockProducts(int threshold) {
        // Get products with low stock
        List<Product> lowStockProducts = productAdminRepository.findLowStockProducts(threshold);
        
        // Convert to DTOs
        return lowStockProducts.stream()
                .map(this::convertToProductSummaryDto)
                .collect(Collectors.toList());
    }

    /**
     * Returns comprehensive product statistics and metrics
     * 
     * @return Product statistics DTO with various metrics
     */
    public ProductStatisticsDto getProductStatistics() {
        ProductStatisticsDto statistics = new ProductStatisticsDto();
        
        // Calculate total product count
        long totalProducts = productAdminRepository.count();
        statistics.setTotalProducts(totalProducts);
        
        // Calculate active product count
        long activeProducts = productAdminRepository.countProductsByStatus("ACTIVE");
        statistics.setActiveProducts(activeProducts);
        
        // Get top selling products
        List<Object[]> topSellingProducts = productAdminRepository.findTopSellingProducts(5);
        statistics.setTopSellingProducts(convertToProductSummaryList(topSellingProducts));
        
        // Count products by category
        Map<String, Long> productsByCategory = getProductCountByCategory();
        statistics.setProductsByCategory(productsByCategory);
        
        // Calculate out of stock products
        long outOfStockProducts = productAdminRepository.countProductsByStatus("OUT_OF_STOCK");
        statistics.setOutOfStockProducts(outOfStockProducts);
        
        // FIXME: Add average price calculation when price field is accessible
        // TODO: Add product rating distribution when rating system is implemented
        
        return statistics;
    }

    /**
     * Updates product status and returns success indicator
     * 
     * @param productId ID of the product to update
     * @param status New status for the product
     * @return true if update was successful, false otherwise
     */
    public boolean updateProductStatus(Long productId, String status) {
        try {
            // Validate status
            if (!isValidStatus(status)) {
                return false;
            }
            
            // Get product from product service
            // FIXME: Implement proper error handling when product service returns null
            Product product = productAdminRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
            
            // Update status
            // TODO: Use a proper enum for status instead of strings
            product.setStatus(status);
            productAdminRepository.save(product);
            
            return true;
        } catch (Exception e) {
            // Log the error
            System.err.println("Error updating product status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Helper method to convert a Product entity to ProductSummaryDto
     * 
     * @param product Product entity
     * @return ProductSummaryDto with key product information
     */
    private ProductSummaryDto convertToProductSummaryDto(Product product) {
        ProductSummaryDto dto = new ProductSummaryDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setSku(product.getSku());
        dto.setPrice(product.getPrice());
        dto.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : "Uncategorized");
        dto.setStatus(product.getStatus());
        
        // Set stock information if available
        // TODO: Connect with inventory service to get real-time stock information
        dto.setStockLevel(getStockLevelForProduct(product.getId()));
        
        return dto;
    }

    /**
     * Helper method to get stock level for a product
     * This is a placeholder and should be replaced with actual inventory service call
     * 
     * @param productId Product ID
     * @return Current stock level
     */
    private int getStockLevelForProduct(Long productId) {
        // TODO: Replace with actual inventory service integration
        // This is just a simulation
        return (int) (Math.random() * 100);
    }

    /**
     * Helper method to convert top selling products result to summary DTOs
     * 
     * @param topSellingProducts List of object arrays with [Product, SalesCount]
     * @return List of product summary DTOs
     */
    private List<ProductSummaryDto> convertToProductSummaryList(List<Object[]> topSellingProducts) {
        List<ProductSummaryDto> result = new ArrayList<>();
        
        for (Object[] productData : topSellingProducts) {
            Product product = (Product) productData[0];
            Long salesCount = (Long) productData[1];
            
            ProductSummaryDto dto = convertToProductSummaryDto(product);
            dto.setSalesCount(salesCount);
            result.add(dto);
        }
        
        return result;
    }

    /**
     * Helper method to get product counts by category
     * 
     * @return Map of category name to product count
     */
    private Map<String, Long> getProductCountByCategory() {
        // This would ideally be a repository method, but for now we'll simulate it
        Map<String, Long> result = new HashMap<>();
        
        // Get all products grouped by category
        // TODO: Replace with actual repository method that does this in the database
        
        // Sample data
        result.put("Electronics", 42L);
        result.put("Clothing", 78L);
        result.put("Books", 53L);
        result.put("Home & Kitchen", 64L);
        
        return result;
    }

    /**
     * Validates if a status string is valid
     * 
     * @param status Status to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidStatus(String status) {
        // TODO: Use an enum instead of hardcoded strings
        return status != null && (
                status.equals("ACTIVE") ||
                status.equals("INACTIVE") ||
                status.equals("OUT_OF_STOCK") ||
                status.equals("DISCONTINUED")
        );
    }
}