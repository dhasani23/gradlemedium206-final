package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;

/**
 * Product image entity for storing product image information and metadata.
 * This class represents an image associated with a product and contains
 * details such as the image URL, alternate text, file metadata, and display options.
 */
@Entity
@Table(name = "product_images")
public class ProductImage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "alt_text")
    private String altText;

    @Column(name = "title")
    private String title;

    @Column(name = "is_primary", nullable = false)
    private boolean isPrimary = false;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    /**
     * Default constructor for JPA
     */
    public ProductImage() {
    }

    /**
     * Creates a product image with required fields
     *
     * @param product  the product to which this image belongs
     * @param url      URL of the product image
     */
    public ProductImage(Product product, String url) {
        this.product = product;
        this.url = url;
    }

    /**
     * Creates a product image with required fields and primary flag
     *
     * @param product   the product to which this image belongs
     * @param url       URL of the product image
     * @param isPrimary flag indicating if this is the primary image
     */
    public ProductImage(Product product, String url, boolean isPrimary) {
        this.product = product;
        this.url = url;
        this.isPrimary = isPrimary;
    }

    /**
     * Get the associated product
     *
     * @return the product this image belongs to
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Set the associated product
     *
     * @param product the product to which this image belongs
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get the image URL
     *
     * @return the URL of the product image
     */
    public String getUrl() {
        return url;
    }

    /**
     * Set the image URL
     *
     * @param url the URL of the product image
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

    /**
     * Check if this is the primary image
     *
     * @return true if this is the primary image, false otherwise
     */
    public boolean isPrimary() {
        return isPrimary;
    }

    /**
     * Set the primary flag
     *
     * @param primary true to make this the primary image, false otherwise
     */
    public void setPrimary(boolean primary) {
        this.isPrimary = primary;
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
     * Get the original file name of the image
     *
     * @return the file name
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Set the original file name of the image
     *
     * @param fileName the file name to set
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Get the size of the image file in bytes
     *
     * @return the file size
     */
    public Long getFileSize() {
        return fileSize;
    }

    /**
     * Set the size of the image file in bytes
     *
     * @param fileSize the file size to set
     */
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    @Override
    public String toString() {
        return "ProductImage{" +
               "id=" + getId() +
               ", url='" + url + '\'' +
               ", isPrimary=" + isPrimary +
               ", sortOrder=" + sortOrder +
               ", fileName='" + fileName + '\'' +
               '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductImage)) return false;
        if (!super.equals(o)) return false;
        
        ProductImage that = (ProductImage) o;
        
        return getId() != null && getId().equals(that.getId());
    }
    
    @Override
    public int hashCode() {
        return getId() != null ? getId().hashCode() : super.hashCode();
    }
    
    // TODO: Add validation to ensure URL format is valid
    // TODO: Add image optimization functionality
    // FIXME: Need to handle image file storage and retrieval strategy
}