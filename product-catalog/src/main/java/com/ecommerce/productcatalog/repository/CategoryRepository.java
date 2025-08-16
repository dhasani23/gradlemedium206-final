package com.ecommerce.productcatalog.repository;

import com.ecommerce.productcatalog.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository interface for category data access operations.
 * Provides methods to perform CRUD operations on Category entities
 * and defines custom query methods for specific category-related queries.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Find category by name ignoring case sensitivity.
     * 
     * @param name the category name to search for (case insensitive)
     * @return an Optional containing the category if found, or empty if not found
     */
    Optional<Category> findByNameIgnoreCase(String name);
    
    /**
     * Find all active categories.
     * 
     * @return a list of all categories with active status set to true
     */
    List<Category> findByActiveTrue();
    
    /**
     * Find all root categories (categories without a parent).
     * 
     * @return a list of all root categories
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Find all child categories of a specific parent category.
     * 
     * @param parentCategoryId the ID of the parent category
     * @return a list of child categories belonging to the specified parent
     */
    List<Category> findByParentCategoryId(Long parentCategoryId);
    
    /**
     * Find active categories ordered by their sort order.
     * This is useful for displaying categories in a specific sequence in UI.
     * 
     * @return a list of active categories sorted by their sort order attribute
     */
    List<Category> findByActiveTrueOrderBySortOrder();
    
    // TODO: Add method to find categories by partial name match for search functionality
    // TODO: Consider adding a method to find categories with products count
    // TODO: Add method to find recently updated categories for admin dashboards
}