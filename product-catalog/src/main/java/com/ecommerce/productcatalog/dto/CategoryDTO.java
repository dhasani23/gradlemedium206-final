package com.ecommerce.productcatalog.dto;

/**
 * Data transfer object for category information exchange between layers.
 * This DTO represents category data that can be sent to and from the client.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
public class CategoryDTO {
    
    // Fields
    private Long id;
    private String name;
    private String description;
    private Long parentCategoryId;
    private boolean active;
    private Integer sortOrder;
    
    /**
     * Default constructor
     */
    public CategoryDTO() {
        // Default constructor required for JSON/XML serialization
    }
    
    /**
     * Parameterized constructor with essential fields
     * 
     * @param id the category ID
     * @param name the category name
     * @param description the category description
     */
    public CategoryDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
    
    /**
     * Full parameterized constructor
     * 
     * @param id the category ID
     * @param name the category name
     * @param description the category description
     * @param parentCategoryId the parent category ID
     * @param active whether the category is active
     * @param sortOrder the sort order
     */
    public CategoryDTO(Long id, String name, String description, Long parentCategoryId, 
                      boolean active, Integer sortOrder) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parentCategoryId = parentCategoryId;
        this.active = active;
        this.sortOrder = sortOrder;
    }
    
    /**
     * Get the category ID
     * 
     * @return the category ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the category ID
     * 
     * @param id the category ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the category name
     * 
     * @return the category name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set the category name
     * 
     * @param name the category name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get the category description
     * 
     * @return the category description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Set the category description
     * 
     * @param description the category description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Get the parent category ID
     * 
     * @return the parent category ID
     */
    public Long getParentCategoryId() {
        return parentCategoryId;
    }
    
    /**
     * Set the parent category ID
     * 
     * @param parentCategoryId the parent category ID to set
     */
    public void setParentCategoryId(Long parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }
    
    /**
     * Check if the category is active
     * 
     * @return true if the category is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }
    
    /**
     * Set whether the category is active
     * 
     * @param active the active flag to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Get the sort order
     * 
     * @return the sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * Set the sort order
     * 
     * @param sortOrder the sort order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    /**
     * Returns a string representation of the category
     * 
     * @return String representation of this CategoryDTO
     */
    @Override
    public String toString() {
        return "CategoryDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", parentCategoryId=" + parentCategoryId +
                ", active=" + active +
                ", sortOrder=" + sortOrder +
                '}';
    }
    
    /**
     * TODO: Add method for validating category data
     * This would include checks for required fields like name
     * and valid ranges for sortOrder
     */
    
    /**
     * FIXME: Consider adding equals() and hashCode() methods for proper comparison
     * and collection handling
     */
}