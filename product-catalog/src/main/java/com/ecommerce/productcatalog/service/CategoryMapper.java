package com.ecommerce.productcatalog.service;

import com.ecommerce.productcatalog.dto.CategoryDTO;
import com.ecommerce.productcatalog.model.Category;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper service for converting between category entities and DTOs.
 * This class provides methods to convert Category entities to CategoryDTOs and vice versa,
 * as well as handling collections of these types.
 *
 * @author gradlemedium206
 * @version 1.0
 */
@Component
public class CategoryMapper {

    /**
     * Converts a Category entity to a CategoryDTO.
     * Includes handling of parent-child relationships by storing parent ID reference.
     *
     * @param category the Category entity to convert
     * @return the corresponding CategoryDTO or null if input is null
     */
    public CategoryDTO toDTO(Category category) {
        if (category == null) {
            return null;
        }

        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setActive(category.isActive());
        dto.setSortOrder(category.getSortOrder());

        // Handle parent category relationship
        if (category.getParentCategory() != null) {
            dto.setParentCategoryId(category.getParentCategory().getId());
        }

        // Note: We intentionally don't map child categories to avoid circular references
        // Child categories would be fetched separately when needed

        return dto;
    }

    /**
     * Converts a CategoryDTO to a Category entity.
     * Note that this doesn't fully populate parent-child relationships
     * as that would typically require additional database operations.
     *
     * @param categoryDTO the CategoryDTO to convert
     * @return the corresponding Category entity or null if input is null
     */
    public Category toEntity(CategoryDTO categoryDTO) {
        if (categoryDTO == null) {
            return null;
        }

        Category category = new Category();
        updateEntityFromDTO(category, categoryDTO);
        
        return category;
    }

    /**
     * Updates a Category entity with data from a CategoryDTO.
     * This is useful for partial updates where the entity already exists.
     * 
     * @param category the Category entity to update
     * @param categoryDTO the CategoryDTO containing the updated data
     */
    private void updateEntityFromDTO(Category category, CategoryDTO categoryDTO) {
        // Set basic properties
        category.setId(categoryDTO.getId());
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setActive(categoryDTO.isActive());
        category.setSortOrder(categoryDTO.getSortOrder());
        
        // Note: parent relationship would typically need to be handled separately
        // since we only have the ID in the DTO, not the full parent object
        
        // FIXME: Consider how to handle parent category relationship efficiently
        // Direct assignment would require fetching the parent entity from database
    }

    /**
     * Converts a list of Category entities to a list of CategoryDTOs.
     * Uses Java 8 streams for efficient processing of collections.
     *
     * @param categories the list of Category entities to convert
     * @return a list of corresponding CategoryDTOs or empty list if input is null
     */
    public List<CategoryDTO> toDTOList(List<Category> categories) {
        if (categories == null) {
            return Collections.emptyList();
        }
        
        return categories.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of CategoryDTOs to a list of Category entities.
     * Uses Java 8 streams for efficient processing of collections.
     *
     * @param categoryDTOs the list of CategoryDTOs to convert
     * @return a list of corresponding Category entities or empty list if input is null
     */
    public List<Category> toEntityList(List<CategoryDTO> categoryDTOs) {
        if (categoryDTOs == null) {
            return Collections.emptyList();
        }
        
        return categoryDTOs.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Creates a hierarchical tree structure of CategoryDTOs.
     * This is a helper method to build proper parent-child relationships.
     * 
     * @param categories list of all categories to process
     * @return list of root categories with properly linked children
     */
    public List<CategoryDTO> buildCategoryTree(List<Category> categories) {
        // TODO: Implement tree building logic that creates a hierarchical structure
        // from a flat list of categories by properly linking parent-child relationships
        
        // This would involve:
        // 1. Converting all categories to DTOs
        // 2. Creating a map of id -> CategoryDTO
        // 3. Linking children to parents
        // 4. Returning only the root categories (those without parents)
        
        throw new UnsupportedOperationException("Category tree building not yet implemented");
    }
    
    /**
     * Recursively maps child categories for a given parent category.
     * Note: This method is not currently used but serves as a template
     * for when full tree mapping is needed.
     * 
     * @param parent the parent category
     * @return the DTO representation with child categories included
     */
    private CategoryDTO mapWithChildren(Category parent) {
        if (parent == null) {
            return null;
        }
        
        // First convert the parent
        CategoryDTO parentDTO = toDTO(parent);
        
        // FIXME: This could lead to infinite recursion with circular references
        // Need to implement a more sophisticated approach for deep hierarchies
        
        return parentDTO;
    }
}