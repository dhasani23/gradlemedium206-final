package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Product category entity representing hierarchical product categorization.
 * Categories can have parent-child relationships, forming a hierarchical tree structure.
 * Each category can have multiple child categories and belongs to at most one parent category.
 */
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private Category parentCategory;

    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Category> childCategories = new ArrayList<>();

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "image_path", length = 255)
    private String imagePath;

    /**
     * Default constructor required by JPA
     */
    public Category() {
    }

    /**
     * Constructor with required fields
     * 
     * @param name the category name
     */
    public Category(String name) {
        this.name = name;
        this.active = true;
    }

    /**
     * Constructor with name and description
     * 
     * @param name the category name
     * @param description the category description
     */
    public Category(String name, String description) {
        this.name = name;
        this.description = description;
        this.active = true;
    }

    /**
     * Gets the category name
     * 
     * @return the name of the category
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the category name
     * 
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the category description
     * 
     * @return the description of the category
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the category description
     * 
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the parent category
     * 
     * @return the parent category, or null if this is a root category
     */
    public Category getParentCategory() {
        return parentCategory;
    }

    /**
     * Sets the parent category
     * 
     * @param parentCategory the parent category to set
     */
    public void setParentCategory(Category parentCategory) {
        this.parentCategory = parentCategory;
    }

    /**
     * Gets the list of child categories
     * 
     * @return list of child categories
     */
    public List<Category> getChildCategories() {
        return childCategories;
    }

    /**
     * Sets the list of child categories
     * 
     * @param childCategories the list of child categories to set
     */
    public void setChildCategories(List<Category> childCategories) {
        this.childCategories = childCategories;
    }

    /**
     * Adds a child category to this category
     * 
     * @param childCategory the child category to add
     */
    public void addChildCategory(Category childCategory) {
        if (childCategory == null) {
            throw new IllegalArgumentException("Child category cannot be null");
        }
        
        // Set this category as the parent of the child category
        childCategory.setParentCategory(this);
        
        // Add to our children list if not already there
        if (!this.childCategories.contains(childCategory)) {
            this.childCategories.add(childCategory);
        }
    }

    /**
     * Removes a child category
     * 
     * @param childCategory the child category to remove
     * @return true if the category was removed, false otherwise
     */
    public boolean removeChildCategory(Category childCategory) {
        if (childCategory != null && this.childCategories.contains(childCategory)) {
            childCategory.setParentCategory(null);
            return this.childCategories.remove(childCategory);
        }
        return false;
    }

    /**
     * Checks if the category is active
     * 
     * @return true if the category is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets the active status of the category
     * 
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Gets the sort order
     * 
     * @return the sort order value
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * Sets the sort order
     * 
     * @param sortOrder the sort order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Gets the image path
     * 
     * @return the path to the category image
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the image path
     * 
     * @param imagePath the image path to set
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    /**
     * Checks if this category is a root category (has no parent)
     * 
     * @return true if this is a root category, false otherwise
     */
    public boolean isRootCategory() {
        return this.parentCategory == null;
    }
    
    /**
     * Checks if this category is a leaf category (has no children)
     * 
     * @return true if this is a leaf category, false otherwise
     */
    public boolean isLeafCategory() {
        return this.childCategories == null || this.childCategories.isEmpty();
    }
    
    /**
     * Returns the category breadcrumb path starting from the root category
     * 
     * @return the breadcrumb path as a string
     */
    public String getBreadcrumbPath() {
        StringBuilder path = new StringBuilder(this.name);
        Category current = this.parentCategory;
        
        // FIXME: This could cause performance issues with deep hierarchies
        // Consider implementing a more efficient solution for deep category trees
        while (current != null) {
            path.insert(0, current.getName() + " > ");
            current = current.getParentCategory();
        }
        
        return path.toString();
    }
    
    /**
     * Returns the depth of this category in the hierarchy
     * 
     * @return the category depth (0 for root categories)
     */
    public int getDepth() {
        int depth = 0;
        Category current = this.parentCategory;
        
        while (current != null) {
            depth++;
            current = current.getParentCategory();
        }
        
        return depth;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", active=" + active +
                ", sortOrder=" + sortOrder +
                ", parentCategory=" + (parentCategory != null ? parentCategory.getId() : "null") +
                ", childCount=" + (childCategories != null ? childCategories.size() : 0) +
                '}';
    }
    
    // TODO: Implement category caching to improve performance for frequently accessed categories
    // TODO: Add category image handling functionality
    // TODO: Add validation to prevent circular references in category hierarchy
}