package com.ecommerce.productcatalog.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * Data Transfer Object for product image information.
 * Used for transferring product image data between layers without exposing
 * the domain model implementation details.
 */
public class ProductImageDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;             // Unique identifier for the product image
    private String url;          // URL of the product image
    private String altText;      // Alternative text for the image
    private boolean isPrimary;   // Flag indicating if this is the primary image
    private Integer sortOrder;   // Sort order for image display
    private String title;        // Title for the image
    
    /**
     * Default constructor
     */
    public ProductImageDTO() {
    }
    
    /**
     * Constructor with all fields
     * 
     * @param id Unique identifier for the product image
     * @param url URL of the product image
     * @param altText Alternative text for the image
     * @param isPrimary Flag indicating if this is the primary image
     * @param sortOrder Sort order for image display
     * @param title Title for the image
     */
    public ProductImageDTO(Long id, String url, String altText, boolean isPrimary, Integer sortOrder, String title) {
        this.id = id;
        this.url = url;
        this.altText = altText;
        this.isPrimary = isPrimary;
        this.sortOrder = sortOrder;
        this.title = title;
    }
    
    /**
     * Get the image ID
     * 
     * @return the image ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the image ID
     * 
     * @param id the image ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the image URL
     * 
     * @return the image URL
     */
    public String getUrl() {
        return url;
    }
    
    /**
     * Set the image URL
     * 
     * @param url the image URL to set
     */
    public void setUrl(String url) {
        this.url = url;
    }
    
    /**
     * Get the alternative text for the image
     * 
     * @return the alternative text
     */
    public String getAltText() {
        return altText;
    }
    
    /**
     * Set the alternative text for the image
     * 
     * @param altText the alternative text to set
     */
    public void setAltText(String altText) {
        this.altText = altText;
    }
    
    /**
     * Check if this is the primary image
     * 
     * @return true if this is the primary image, false otherwise
     */
    public boolean isPrimary() {
        return isPrimary;
    }
    
    /**
     * Set whether this is the primary image
     * 
     * @param isPrimary true if this is the primary image, false otherwise
     */
    public void setPrimary(boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    /**
     * Get the sort order for image display
     * 
     * @return the sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * Set the sort order for image display
     * 
     * @param sortOrder the sort order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    /**
     * Get the title of the image
     * 
     * @return the image title
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * Set the title of the image
     * 
     * @param title the image title to set
     */
    public void setTitle(String title) {
        this.title = title;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductImageDTO that = (ProductImageDTO) o;
        
        return Objects.equals(id, that.id) &&
               Objects.equals(url, that.url) &&
               Objects.equals(altText, that.altText) &&
               isPrimary == that.isPrimary &&
               Objects.equals(sortOrder, that.sortOrder) &&
               Objects.equals(title, that.title);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, url, altText, isPrimary, sortOrder, title);
    }
    
    @Override
    public String toString() {
        return "ProductImageDTO{" +
                "id=" + id +
                ", url='" + url + '\'' +
                ", altText='" + altText + '\'' +
                ", isPrimary=" + isPrimary +
                ", sortOrder=" + sortOrder +
                ", title='" + title + '\'' +
                '}';
    }
    
    /**
     * Builder class for creating ProductImageDTO instances
     */
    public static class Builder {
        private Long id;
        private String url;
        private String altText;
        private boolean isPrimary;
        private Integer sortOrder;
        private String title;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder url(String url) {
            this.url = url;
            return this;
        }
        
        public Builder altText(String altText) {
            this.altText = altText;
            return this;
        }
        
        public Builder isPrimary(boolean isPrimary) {
            this.isPrimary = isPrimary;
            return this;
        }
        
        public Builder sortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }
        
        public Builder title(String title) {
            this.title = title;
            return this;
        }
        
        public ProductImageDTO build() {
            return new ProductImageDTO(id, url, altText, isPrimary, sortOrder, title);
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
    
    // TODO: Add validation methods to ensure URL format is valid
    
    // FIXME: Consider adding image dimension properties for UI optimization
}