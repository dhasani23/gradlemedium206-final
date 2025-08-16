package com.ecommerce.productcatalog.service;

import com.ecommerce.productcatalog.dto.ProductDTO;
import com.ecommerce.productcatalog.dto.ProductSearchDTO;
import com.ecommerce.productcatalog.model.Product;
import com.ecommerce.productcatalog.model.ProductAttribute;
import com.ecommerce.productcatalog.model.ProductImage;
import com.ecommerce.productcatalog.repository.ProductAttributeRepository;
import com.ecommerce.productcatalog.repository.ProductImageRepository;
import com.ecommerce.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core product service providing business logic for product operations.
 * This service handles all product-related operations including creating,
 * updating, retrieving, and deleting products. It also provides methods for
 * searching and filtering products.
 */
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductAttributeRepository productAttributeRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductSearchService productSearchService;
    private final ProductMapper productMapper;

    /**
     * Constructor for dependency injection.
     *
     * @param productRepository Repository for product data access
     * @param productAttributeRepository Repository for product attributes
     * @param productImageRepository Repository for product images
     * @param productSearchService Service for product search operations
     * @param productMapper Mapper for product entity-DTO conversion
     */
    @Autowired
    public ProductService(
            ProductRepository productRepository,
            ProductAttributeRepository productAttributeRepository,
            ProductImageRepository productImageRepository,
            ProductSearchService productSearchService,
            ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productAttributeRepository = productAttributeRepository;
        this.productImageRepository = productImageRepository;
        this.productSearchService = productSearchService;
        this.productMapper = productMapper;
    }

    /**
     * Get all products.
     *
     * @return List of all products as DTOs
     */
    @Cacheable(value = "productCache", key = "'allProducts'")
    public List<ProductDTO> getAllProducts() {
        logger.debug("Getting all products");
        List<Product> products = productRepository.findAll();
        return productMapper.toDTOList(products);
    }

    /**
     * Get all active products.
     *
     * @return List of active products as DTOs
     */
    @Cacheable(value = "productCache", key = "'activeProducts'")
    public List<ProductDTO> getActiveProducts() {
        logger.debug("Getting all active products");
        List<Product> products = productRepository.findByActiveTrue();
        return productMapper.toDTOList(products);
    }

    /**
     * Get product by ID.
     *
     * @param id Product ID
     * @return ProductDTO for the requested product
     * @throws NoSuchElementException if product is not found
     */
    @Cacheable(value = "productCache", key = "#id")
    public ProductDTO getProductById(Long id) {
        logger.debug("Getting product with ID: {}", id);
        return productRepository.findById(id)
                .map(productMapper::toDTO)
                .orElseThrow(() -> new NoSuchElementException("Product not found with ID: " + id));
    }

    /**
     * Get product by SKU.
     *
     * @param sku Product SKU
     * @return ProductDTO for the requested product
     * @throws NoSuchElementException if product is not found
     */
    @Cacheable(value = "productCache", key = "'sku_' + #sku")
    public ProductDTO getProductBySku(String sku) {
        logger.debug("Getting product with SKU: {}", sku);
        return productRepository.findBySku(sku)
                .map(productMapper::toDTO)
                .orElseThrow(() -> new NoSuchElementException("Product not found with SKU: " + sku));
    }

    /**
     * Create a new product.
     *
     * @param productDTO Product data transfer object
     * @return Created product as DTO
     */
    @Transactional
    @CacheEvict(value = "productCache", allEntries = true)
    public ProductDTO createProduct(ProductDTO productDTO) {
        logger.info("Creating new product with name: {}", productDTO.getName());
        
        // Convert DTO to entity
        Product product = productMapper.toEntity(productDTO);
        
        // Save the product
        Product savedProduct = productRepository.save(product);
        
        // Save attributes if provided
        if (productDTO.getAttributes() != null && !productDTO.getAttributes().isEmpty()) {
            // Link attributes to the saved product
            savedProduct.setAttributes(product.getAttributes().stream()
                    .peek(attr -> attr.setProduct(savedProduct))
                    .collect(Collectors.toList()));
            
            // Save attributes
            productAttributeRepository.saveAll(savedProduct.getAttributes());
        }
        
        // Save images if provided
        if (productDTO.getImages() != null && !productDTO.getImages().isEmpty()) {
            // Link images to the saved product
            savedProduct.setImages(product.getImages().stream()
                    .peek(img -> img.setProduct(savedProduct))
                    .collect(Collectors.toList()));
            
            // Save images
            productImageRepository.saveAll(savedProduct.getImages());
        }
        
        // Index the product for search
        try {
            productSearchService.indexProduct(savedProduct);
        } catch (Exception e) {
            // Log error but don't break the transaction
            logger.error("Error indexing product: {}", e.getMessage(), e);
            // TODO: Implement retry mechanism for failed indexing
        }
        
        return productMapper.toDTO(savedProduct);
    }

    /**
     * Update an existing product.
     *
     * @param id Product ID
     * @param productDTO Product data transfer object
     * @return Updated product as DTO
     * @throws NoSuchElementException if product is not found
     */
    @Transactional
    @CacheEvict(value = "productCache", allEntries = true)
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        logger.info("Updating product with ID: {}", id);
        
        // Validate product exists
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found with ID: " + id));
        
        // Update basic product properties
        productMapper.updateEntityFromDTO(existingProduct, productDTO);
        
        // Update and manage attributes
        if (productDTO.getAttributes() != null) {
            // Delete existing attributes
            productAttributeRepository.deleteByProductId(id);
            
            // Create new attributes from DTO
            if (!productDTO.getAttributes().isEmpty()) {
                List<ProductAttribute> newAttributes = productDTO.getAttributes().stream()
                        .map(attrDTO -> {
                            ProductAttribute attr = new ProductAttribute();
                            attr.setName(attrDTO.getName());
                            attr.setValue(attrDTO.getValue());
                            attr.setDataType(attrDTO.getDataType());
                            attr.setProduct(existingProduct);
                            return attr;
                        })
                        .collect(Collectors.toList());
                
                existingProduct.setAttributes(productAttributeRepository.saveAll(newAttributes));
            }
        }
        
        // Update and manage images
        if (productDTO.getImages() != null) {
            // Delete existing images
            productImageRepository.deleteByProductId(id);
            
            // Create new images from DTO
            if (!productDTO.getImages().isEmpty()) {
                List<ProductImage> newImages = productDTO.getImages().stream()
                        .map(imgDTO -> {
                            ProductImage img = new ProductImage();
                            img.setUrl(imgDTO.getUrl());
                            img.setAltText(imgDTO.getAltText());
                            img.setPrimary(imgDTO.isPrimary());
                            img.setSortOrder(imgDTO.getSortOrder());
                            img.setProduct(existingProduct);
                            return img;
                        })
                        .collect(Collectors.toList());
                
                existingProduct.setImages(productImageRepository.saveAll(newImages));
            }
        }
        
        // Save updated product
        Product updatedProduct = productRepository.save(existingProduct);
        
        // Update search index
        try {
            productSearchService.updateProductInIndex(updatedProduct);
        } catch (Exception e) {
            logger.error("Error updating product in search index: {}", e.getMessage(), e);
            // FIXME: Need to handle search index update failure more gracefully
        }
        
        return productMapper.toDTO(updatedProduct);
    }

    /**
     * Delete a product.
     *
     * @param id Product ID
     * @throws NoSuchElementException if product is not found
     */
    @Transactional
    @CacheEvict(value = "productCache", allEntries = true)
    public void deleteProduct(Long id) {
        logger.info("Deleting product with ID: {}", id);
        
        // Check if product exists
        if (!productRepository.existsById(id)) {
            throw new NoSuchElementException("Product not found with ID: " + id);
        }
        
        // Delete related attributes
        productAttributeRepository.deleteByProductId(id);
        
        // Delete related images
        productImageRepository.deleteByProductId(id);
        
        // Delete the product
        productRepository.deleteById(id);
        
        // Remove from search index
        try {
            productSearchService.removeProductFromIndex(id);
        } catch (Exception e) {
            logger.error("Error removing product from search index: {}", e.getMessage(), e);
            // TODO: Implement cleanup job for orphaned index entries
        }
    }

    /**
     * Get products by category.
     *
     * @param categoryId Category ID
     * @return List of products in the category
     */
    @Cacheable(value = "productCache", key = "'category_' + #categoryId")
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        logger.debug("Getting products for category ID: {}", categoryId);
        List<Product> products = productRepository.findByCategoryId(categoryId);
        return productMapper.toDTOList(products);
    }

    /**
     * Get featured products.
     *
     * @return List of featured products
     */
    @Cacheable(value = "productCache", key = "'featuredProducts'")
    public List<ProductDTO> getFeaturedProducts() {
        logger.debug("Getting featured products");
        List<Product> products = productRepository.findByFeaturedTrue();
        return productMapper.toDTOList(products);
    }

    /**
     * Search products by name.
     *
     * @param searchTerm Search term
     * @return List of products matching the search term
     */
    public List<ProductDTO> searchProducts(String searchTerm) {
        logger.debug("Searching products with term: {}", searchTerm);
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getActiveProducts();
        }
        
        try {
            // Create a search DTO with the search term
            ProductSearchDTO searchDTO = new ProductSearchDTO();
            searchDTO.setQuery(searchTerm);
            
            // Try to use the search service for better performance and features
            return productSearchService.searchProducts(searchDTO).getResults();
        } catch (Exception e) {
            // Fallback to database search if search service fails
            logger.warn("Search service failed, falling back to database search: {}", e.getMessage());
            List<Product> products = productRepository.findByNameContainingIgnoreCase(searchTerm);
            return productMapper.toDTOList(products);
        }
    }
}