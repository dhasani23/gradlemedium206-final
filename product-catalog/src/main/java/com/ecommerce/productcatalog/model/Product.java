package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Core product entity representing a product in the catalog with all essential attributes.
 * This class contains the fundamental information about a product including its name,
 * description, price, brand, dimensions and relationships to categories, attributes, and images.
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "sku", nullable = false, unique = true)
    private String sku;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "brand")
    private String brand;
    
    @Column(name = "weight")
    private Double weight;
    
    @Column(name = "dimensions")
    private String dimensions;

    @Column(name = "active", nullable = false)
    private boolean active = true;
    
    @Column(name = "featured", nullable = false)
    private boolean featured = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

    /**
     * Default constructor for JPA
     */
    public Product() {
    }

    /**
     * Creates a product with required fields
     *
     * @param name  product name
     * @param sku   stock keeping unit - unique identifier
     * @param price product price
     */
    public Product(String name, String sku, BigDecimal price) {
        this.name = name;
        this.sku = sku;
        this.price = price;
        this.active = true;
    }

    /**
     * Creates a product with detailed information
     * 
     * @param name product name
     * @param description product description
     * @param sku stock keeping unit
     * @param price product price
     * @param brand product brand
     * @param category product category
     */
    public Product(String name, String description, String sku, BigDecimal price, 
                  String brand, Category category) {
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.price = price;
        this.brand = brand;
        this.category = category;
        this.active = true;
    }

    /**
     * Get the product name
     * 
     * @return the name of the product
     */
    public String getName() {
        return name;
    }

    /**
     * Set the product name
     * 
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get the product description
     * 
     * @return the description of the product
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set the product description
     * 
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get the product SKU (Stock Keeping Unit)
     * 
     * @return the SKU of the product
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set the product SKU (Stock Keeping Unit)
     * 
     * @param sku the SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get the product price
     * 
     * @return the price of the product
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set the product price
     * 
     * @param price the price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get the product brand
     * 
     * @return the brand of the product
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Set the product brand
     * 
     * @param brand the brand to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Get the product weight
     * 
     * @return the weight of the product
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * Set the product weight
     * 
     * @param weight the weight to set
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }

    /**
     * Get the product dimensions
     * 
     * @return the dimensions of the product
     */
    public String getDimensions() {
        return dimensions;
    }

    /**
     * Set the product dimensions
     * 
     * @param dimensions the dimensions to set
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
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
     * Set the product active status
     * 
     * @param active the active status to set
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
     * Set the product featured status
     * 
     * @param featured the featured status to set
     */
    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    /**
     * Get the product category
     * 
     * @return the category of the product
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Set the product category
     * 
     * @param category the category to set
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Get the product attributes
     * 
     * @return list of product attributes
     */
    public List<ProductAttribute> getAttributes() {
        return attributes;
    }

    /**
     * Set the product attributes
     * 
     * @param attributes the list of attributes to set
     */
    public void setAttributes(List<ProductAttribute> attributes) {
        this.attributes = attributes;
    }

    /**
     * Get the product images
     * 
     * @return list of product images
     */
    public List<ProductImage> getImages() {
        return images;
    }

    /**
     * Set the product images
     * 
     * @param images the list of images to set
     */
    public void setImages(List<ProductImage> images) {
        this.images = images;
    }

    /**
     * Adds a product attribute to this product
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(ProductAttribute attribute) {
        if (attribute == null) {
            throw new IllegalArgumentException("Attribute cannot be null");
        }
        
        attributes.add(attribute);
        attribute.setProduct(this);
    }

    /**
     * Removes a product attribute from this product
     *
     * @param attribute the attribute to remove
     */
    public void removeAttribute(ProductAttribute attribute) {
        if (attribute != null && attributes.contains(attribute)) {
            attributes.remove(attribute);
            attribute.setProduct(null);
        }
    }

    /**
     * Adds a product image to this product
     *
     * @param image the image to add
     */
    public void addImage(ProductImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        
        images.add(image);
        image.setProduct(this);
    }

    /**
     * Removes a product image from this product
     *
     * @param image the image to remove
     */
    public void removeImage(ProductImage image) {
        if (image != null && images.contains(image)) {
            images.remove(image);
            image.setProduct(null);
        }
    }
    
    /**
     * Get the primary image URL of the product
     * Returns the URL of the first image marked as primary, or the first image if none are primary
     * 
     * @return the primary image URL or null if no images
     */
    public String getPrimaryImageUrl() {
        if (images == null || images.isEmpty()) {
            return null;
        }
        
        for (ProductImage image : images) {
            if (image.isPrimary()) {
                return image.getUrl();
            }
        }
        
        // If no primary image found, return the first one
        return images.get(0).getUrl();
    }
    
    /**
     * Check if the product belongs to a specific category or any of its subcategories
     * 
     * @param categoryId the category ID to check against
     * @return true if the product belongs to the category or its subcategories
     */
    public boolean belongsToCategory(Long categoryId) {
        if (this.category == null) {
            return false;
        }
        
        // Direct match
        if (this.category.getId().equals(categoryId)) {
            return true;
        }
        
        // Check parent categories
        Category parent = this.category.getParentCategory();
        while (parent != null) {
            if (parent.getId().equals(categoryId)) {
                return true;
            }
            parent = parent.getParentCategory();
        }
        
        return false;
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", brand='" + brand + '\'' +
                ", active=" + active +
                ", featured=" + featured +
                ", categoryId=" + (category != null ? category.getId() : "null") +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        if (!super.equals(o)) return false;
        
        Product product = (Product) o;
        
        // If we have IDs, compare them
        if (this.getId() != null && product.getId() != null) {
            return this.getId().equals(product.getId());
        }
        
        // Otherwise, compare by SKU which should be unique
        return sku != null && sku.equals(product.sku);
    }
    
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (sku != null ? sku.hashCode() : 0);
        return result;
    }
    
    // TODO: Add inventory management integration
    // TODO: Add product pricing history tracking
    // TODO: Implement product variation relationships
    // FIXME: Need to optimize eager loading of product attributes for performance
}