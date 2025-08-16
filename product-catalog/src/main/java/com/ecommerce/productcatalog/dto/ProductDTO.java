package com.ecommerce.productcatalog.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data transfer object for product information exchange between layers.
 * This DTO encapsulates all essential product data that needs to be transferred
 * between the service layer and controllers or external systems.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class ProductDTO {

    // Fields
    private Long id;                          // Unique identifier for the product
    private String name;                      // Name of the product
    private String description;               // Detailed description of the product
    private String sku;                       // Stock Keeping Unit identifier
    private BigDecimal price;                 // Price of the product
    private String brand;                     // Brand of the product
    private boolean featured;                 // Flag indicating if the product is featured
    private CategoryDTO category;             // Category to which the product belongs
    private List<ProductAttributeDTO> attributes = new ArrayList<>();  // List of product attributes
    private List<ProductImageDTO> images = new ArrayList<>();          // List of product images
    private boolean active;                   // Flag indicating if the product is active

    /**
     * Default constructor
     */
    public ProductDTO() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Constructor with essential fields
     *
     * @param id the product ID
     * @param name the product name
     * @param sku the product SKU
     * @param price the product price
     */
    public ProductDTO(Long id, String name, String sku, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.price = price;
    }

    /**
     * Get the product ID
     *
     * @return the product ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the product ID
     *
     * @param id the product ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the product name
     *
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set the product name
     *
     * @param name the product name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get the product description
     *
     * @return the product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set the product description
     *
     * @param description the product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get the product SKU
     *
     * @return the product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set the product SKU
     *
     * @param sku the product SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get the product price
     *
     * @return the product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set the product price
     *
     * @param price the product price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get the product category
     *
     * @return the product category
     */
    public CategoryDTO getCategory() {
        return category;
    }

    /**
     * Set the product category
     *
     * @param category the product category to set
     */
    public void setCategory(CategoryDTO category) {
        this.category = category;
    }

    /**
     * Get the list of product attributes
     *
     * @return the list of product attributes
     */
    public List<ProductAttributeDTO> getAttributes() {
        return attributes;
    }

    /**
     * Set the list of product attributes
     *
     * @param attributes the list of product attributes to set
     */
    public void setAttributes(List<ProductAttributeDTO> attributes) {
        this.attributes = attributes != null ? attributes : new ArrayList<>();
    }

    /**
     * Get the list of product images
     *
     * @return the list of product images
     */
    public List<ProductImageDTO> getImages() {
        return images;
    }

    /**
     * Set the list of product images
     *
     * @param images the list of product images to set
     */
    public void setImages(List<ProductImageDTO> images) {
        this.images = images != null ? images : new ArrayList<>();
    }

    /**
     * Check if the product is active
     *
     * @return true if the product is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Set whether the product is active
     *
     * @param active the active flag to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Check if the product is featured
     *
     * @return true if the product is featured, false otherwise
     */
    public boolean isFeatured() {
        return featured;
    }

    /**
     * Set whether the product is featured
     *
     * @param featured the featured flag to set
     */
    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
    
    /**
     * Get the product's brand name
     *
     * @return the brand name
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Set the product's brand name
     *
     * @param brand the brand name to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    /**
     * Get the product's category ID
     *
     * @return the category ID
     */
    public Long getCategoryId() {
        return category != null ? category.getId() : null;
    }

    /**
     * Set the product's category ID
     * If the category object doesn't exist, it will be created
     *
     * @param categoryId the category ID to set
     */
    public void setCategoryId(Long categoryId) {
        if (this.category == null) {
            this.category = new CategoryDTO();
        }
        this.category.setId(categoryId);
    }
    
    /**
     * Get the product's category name
     *
     * @return the category name
     */
    public String getCategoryName() {
        return category != null ? category.getName() : null;
    }

    /**
     * Set the product's category name
     * If the category object doesn't exist, it will be created
     *
     * @param categoryName the category name to set
     */
    public void setCategoryName(String categoryName) {
        if (this.category == null) {
            this.category = new CategoryDTO();
        }
        this.category.setName(categoryName);
    }

    /**
     * Add an attribute to the product's attribute list
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(ProductAttributeDTO attribute) {
        if (attribute != null) {
            if (this.attributes == null) {
                this.attributes = new ArrayList<>();
            }
            this.attributes.add(attribute);
        }
    }

    /**
     * Add an image to the product's image list
     *
     * @param image the image to add
     */
    public void addImage(ProductImageDTO image) {
        if (image != null) {
            if (this.images == null) {
                this.images = new ArrayList<>();
            }
            this.images.add(image);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDTO that = (ProductDTO) o;
        return active == that.active &&
                Objects.equals(id, that.id) &&
                Objects.equals(sku, that.sku) &&
                Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, sku, active);
    }

    @Override
    public String toString() {
        return "ProductDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", category=" + (category != null ? category.getName() : null) +
                ", attributes=" + attributes.size() +
                ", images=" + images.size() +
                ", active=" + active +
                '}';
    }

    /**
     * Builder class for creating ProductDTO instances with a fluent API
     */
    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private String sku;
        private BigDecimal price;
        private CategoryDTO category;
        private List<ProductAttributeDTO> attributes = new ArrayList<>();
        private List<ProductImageDTO> images = new ArrayList<>();
        private boolean active = true; // Default to active

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder sku(String sku) {
            this.sku = sku;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Builder category(CategoryDTO category) {
            this.category = category;
            return this;
        }

        public Builder attributes(List<ProductAttributeDTO> attributes) {
            this.attributes = attributes;
            return this;
        }

        public Builder addAttribute(ProductAttributeDTO attribute) {
            this.attributes.add(attribute);
            return this;
        }

        public Builder images(List<ProductImageDTO> images) {
            this.images = images;
            return this;
        }

        public Builder addImage(ProductImageDTO image) {
            this.images.add(image);
            return this;
        }

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public ProductDTO build() {
            ProductDTO product = new ProductDTO();
            product.id = this.id;
            product.name = this.name;
            product.description = this.description;
            product.sku = this.sku;
            product.price = this.price;
            product.category = this.category;
            product.attributes = this.attributes;
            product.images = this.images;
            product.active = this.active;
            return product;
        }
    }

    /**
     * Create a new Builder instance
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * TODO: Add validation methods to ensure required fields are present
     * and their values are in appropriate ranges (e.g., price > 0)
     */

    /**
     * FIXME: Consider adding versioning mechanism for concurrency control
     * when multiple users try to update the same product
     */
}