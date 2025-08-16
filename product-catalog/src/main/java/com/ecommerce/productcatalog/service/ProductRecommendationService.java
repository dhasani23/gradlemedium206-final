package com.ecommerce.productcatalog.service;

import com.ecommerce.productcatalog.dto.ProductDTO;
import com.ecommerce.productcatalog.model.Product;
import com.ecommerce.productcatalog.model.ProductRecommendation;
import com.ecommerce.productcatalog.repository.ProductRecommendationRepository;
import com.ecommerce.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing and retrieving product recommendations.
 * Provides functionality for retrieving, generating, and updating product recommendations.
 * 
 * @author eCommerce Product Catalog Team
 */
@Service
public class ProductRecommendationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductRecommendationService.class);
    private static final double DEFAULT_SCORE_THRESHOLD = 0.3;
    
    private final ProductRecommendationRepository recommendationRepository;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    
    /**
     * Constructs a new ProductRecommendationService with required repositories.
     * 
     * @param recommendationRepository Repository for product recommendations
     * @param productRepository Repository for products
     * @param productMapper Mapper for converting between products and DTOs
     */
    @Autowired
    public ProductRecommendationService(
            ProductRecommendationRepository recommendationRepository, 
            ProductRepository productRepository,
            ProductMapper productMapper) {
        this.recommendationRepository = recommendationRepository;
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }
    
    /**
     * Get product recommendations for a given product.
     * Returns a list of recommended products sorted by relevance score.
     * 
     * @param productId ID of the product to get recommendations for
     * @param limit Maximum number of recommendations to return
     * @return List of recommended product DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getRecommendations(Long productId, int limit) {
        logger.debug("Getting up to {} recommendations for product ID: {}", limit, productId);
        
        // Validate inputs
        if (productId == null || productId <= 0) {
            logger.warn("Invalid product ID provided: {}", productId);
            return Collections.emptyList();
        }
        
        if (limit <= 0) {
            logger.warn("Invalid limit provided: {}, using default", limit);
            limit = 10; // Default to 10 recommendations
        }
        
        // Get active recommendations for the product, sorted by score in descending order
        List<ProductRecommendation> recommendations = recommendationRepository
                .findBySourceProductIdAndActiveTrue(productId)
                .stream()
                .sorted(Comparator.comparing(ProductRecommendation::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .collect(Collectors.toList());
        
        // Map the recommended products to DTOs
        return mapToProductDTOs(recommendations);
    }
    
    /**
     * Get product recommendations of a specific type for a given product.
     * Allows filtering recommendations by type (e.g., "similar", "complementary", "frequently-bought-together").
     * 
     * @param productId ID of the product to get recommendations for
     * @param recommendationType Type of recommendation to filter by
     * @param limit Maximum number of recommendations to return
     * @return List of recommended product DTOs of the specified type
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getRecommendationsByType(Long productId, String recommendationType, int limit) {
        logger.debug("Getting up to {} recommendations of type '{}' for product ID: {}", 
                    limit, recommendationType, productId);
        
        // Validate inputs
        if (productId == null || productId <= 0) {
            logger.warn("Invalid product ID provided: {}", productId);
            return Collections.emptyList();
        }
        
        if (recommendationType == null || recommendationType.trim().isEmpty()) {
            logger.warn("Invalid recommendation type provided");
            return Collections.emptyList();
        }
        
        if (limit <= 0) {
            logger.warn("Invalid limit provided: {}, using default", limit);
            limit = 10; // Default to 10 recommendations
        }
        
        // Get active recommendations of the specified type for the product
        List<ProductRecommendation> recommendations = recommendationRepository
                .findBySourceProductIdAndRecommendationType(productId, recommendationType)
                .stream()
                .filter(ProductRecommendation::isActive)
                .sorted(Comparator.comparing(ProductRecommendation::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .collect(Collectors.toList());
        
        // Map the recommended products to DTOs
        return mapToProductDTOs(recommendations);
    }
    
    /**
     * Generate recommendations for a product.
     * This method analyzes product data and creates recommendation relationships.
     * 
     * @param productId ID of the product to generate recommendations for
     */
    @Transactional
    public void generateRecommendations(Long productId) {
        logger.info("Generating recommendations for product ID: {}", productId);
        
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            logger.warn("Cannot generate recommendations for non-existent product ID: {}", productId);
            return;
        }
        
        Product sourceProduct = optionalProduct.get();
        
        // Find potential similar products (e.g., in the same category)
        List<Product> similarProducts = findSimilarProducts(sourceProduct);
        
        // Generate similar product recommendations
        createRecommendationsForProducts(sourceProduct, similarProducts, "similar", 0.7);
        
        // Find complementary products (e.g., accessories)
        List<Product> complementaryProducts = findComplementaryProducts(sourceProduct);
        
        // Generate complementary product recommendations
        createRecommendationsForProducts(sourceProduct, complementaryProducts, "complementary", 0.6);
        
        logger.info("Successfully generated recommendations for product ID: {}", productId);
    }
    
    /**
     * Update the score of a product recommendation.
     * 
     * @param recommendationId ID of the recommendation to update
     * @param newScore New score for the recommendation
     */
    @Transactional
    public void updateRecommendationScore(Long recommendationId, Double newScore) {
        logger.debug("Updating score for recommendation ID: {} to {}", recommendationId, newScore);
        
        if (recommendationId == null || recommendationId <= 0) {
            logger.warn("Invalid recommendation ID provided: {}", recommendationId);
            return;
        }
        
        if (newScore == null || newScore < 0 || newScore > 1) {
            logger.warn("Invalid score provided: {}. Score must be between 0 and 1.", newScore);
            return;
        }
        
        Optional<ProductRecommendation> optionalRecommendation = recommendationRepository.findById(recommendationId);
        if (optionalRecommendation.isPresent()) {
            ProductRecommendation recommendation = optionalRecommendation.get();
            recommendation.setScore(newScore);
            recommendationRepository.save(recommendation);
            logger.debug("Score updated successfully for recommendation ID: {}", recommendationId);
        } else {
            logger.warn("Recommendation with ID {} not found", recommendationId);
        }
    }
    
    /**
     * Get popular products based on recommendations.
     * Returns products that are frequently recommended to users.
     * 
     * @param limit Maximum number of products to return
     * @return List of popular product DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getPopularProducts(int limit) {
        logger.debug("Getting up to {} popular products based on recommendations", limit);
        
        if (limit <= 0) {
            logger.warn("Invalid limit provided: {}, using default", limit);
            limit = 10; // Default to 10 popular products
        }
        
        // Implement a more sophisticated algorithm for finding popular products
        // For now, we'll use a simple approach: find products with the most recommendations
        
        // Get all active recommendations
        List<ProductRecommendation> allRecommendations = recommendationRepository.findAll()
                .stream()
                .filter(ProductRecommendation::isActive)
                .filter(r -> r.getScore() != null && r.getScore() >= DEFAULT_SCORE_THRESHOLD)
                .collect(Collectors.toList());
        
        // Count recommendations per product
        Map<Long, Long> productCounts = new HashMap<>();
        for (ProductRecommendation rec : allRecommendations) {
            Long productId = rec.getRecommendedProduct().getId();
            productCounts.put(productId, productCounts.getOrDefault(productId, 0L) + 1);
        }
        
        // Find the top N products by recommendation count
        List<Long> popularProductIds = productCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // Retrieve the product details
        List<Product> popularProducts = productRepository.findAllById(popularProductIds);
        
        // Sort the products to match the order of popularProductIds
        popularProducts.sort(Comparator.comparing(p -> {
            int idx = popularProductIds.indexOf(p.getId());
            return idx == -1 ? Integer.MAX_VALUE : idx;
        }));
        
        // Convert to DTOs
        return popularProducts.stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    // Helper Methods
    
    /**
     * Find products similar to the given product.
     * This is a simplified implementation. In a real system, this might use
     * machine learning models, collaborative filtering, or content-based approaches.
     * 
     * @param sourceProduct The product to find similar products for
     * @return List of similar products
     */
    private List<Product> findSimilarProducts(Product sourceProduct) {
        // For demonstration, find products in the same category
        if (sourceProduct.getCategory() != null) {
            return productRepository.findByCategoryId(sourceProduct.getCategory().getId()).stream()
                    .filter(p -> !p.getId().equals(sourceProduct.getId())) // Exclude the source product
                    .filter(Product::isActive)
                    .limit(10) // Limit to 10 for performance
                    .collect(Collectors.toList());
        }
        
        // TODO: Implement more sophisticated similarity algorithm
        return Collections.emptyList();
    }
    
    /**
     * Find products that complement the given product.
     * This is a simplified implementation. In a real system, this might use
     * purchase history analysis, bundle data, or other advanced techniques.
     * 
     * @param sourceProduct The product to find complementary products for
     * @return List of complementary products
     */
    private List<Product> findComplementaryProducts(Product sourceProduct) {
        // For demonstration, use a simple approach
        // In a real system, this would be based on purchase patterns, expert rules, etc.
        
        // TODO: Implement more sophisticated complementary product algorithm
        return productRepository.findByActiveTrue().stream()
                .filter(p -> !p.getId().equals(sourceProduct.getId()))
                .limit(5) // Limit to 5 for demonstration
                .collect(Collectors.toList());
    }
    
    /**
     * Create recommendations between a source product and a list of target products.
     * 
     * @param sourceProduct The source product
     * @param targetProducts List of products to recommend
     * @param recommendationType Type of recommendation
     * @param baseScore Base score for the recommendations
     */
    private void createRecommendationsForProducts(
            Product sourceProduct, 
            List<Product> targetProducts, 
            String recommendationType, 
            double baseScore) {
        
        // For each target product, create or update a recommendation
        for (int i = 0; i < targetProducts.size(); i++) {
            Product targetProduct = targetProducts.get(i);
            
            // Calculate a score that decreases with the position in the list
            double score = Math.max(0.1, baseScore - (i * 0.05));
            
            // Check if recommendation already exists
            List<ProductRecommendation> existingRecs = recommendationRepository
                    .findBySourceProductIdAndRecommendationType(sourceProduct.getId(), recommendationType)
                    .stream()
                    .filter(r -> r.getRecommendedProduct().getId().equals(targetProduct.getId()))
                    .collect(Collectors.toList());
            
            if (!existingRecs.isEmpty()) {
                // Update existing recommendation
                ProductRecommendation existing = existingRecs.get(0);
                existing.setScore(score);
                existing.setActive(true);
                recommendationRepository.save(existing);
            } else {
                // Create new recommendation
                ProductRecommendation recommendation = new ProductRecommendation(
                        sourceProduct, 
                        targetProduct, 
                        recommendationType, 
                        score, 
                        true);
                recommendationRepository.save(recommendation);
            }
        }
    }
    
    /**
     * Map a list of product recommendations to product DTOs.
     * 
     * @param recommendations List of product recommendations
     * @return List of product DTOs
     */
    private List<ProductDTO> mapToProductDTOs(List<ProductRecommendation> recommendations) {
        return recommendations.stream()
                .map(ProductRecommendation::getRecommendedProduct)
                .filter(Objects::nonNull)
                .filter(Product::isActive)
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * TODO: Add methods to evaluate the effectiveness of recommendations
     * e.g., conversion rates, click-through rates, etc.
     */
    
    /**
     * FIXME: Implement caching for frequently accessed recommendations
     * to improve performance for popular products
     */
}