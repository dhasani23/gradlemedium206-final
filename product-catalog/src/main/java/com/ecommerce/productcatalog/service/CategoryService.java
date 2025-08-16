package com.ecommerce.productcatalog.service;

import com.ecommerce.productcatalog.dto.CategoryDTO;
import com.ecommerce.productcatalog.model.Category;
import com.ecommerce.productcatalog.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

/**
 * Category service providing business logic for category management operations.
 * This service handles all the category-related operations including creation,
 * retrieval, updating and deletion of categories in the product catalog.
 * 
 * @author eCommerce Platform Team
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Constructor for CategoryService.
     * 
     * @param categoryRepository Repository for category data access
     * @param categoryMapper Mapper for category entity-DTO conversion
     */
    @Autowired
    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /**
     * Get all categories.
     * 
     * @return List of all categories as DTOs
     */
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categoryMapper.toDTOList(categories);
    }

    /**
     * Get all active categories.
     * 
     * @return List of active categories as DTOs
     */
    public List<CategoryDTO> getActiveCategories() {
        List<Category> activeCategories = categoryRepository.findByActiveTrue();
        return categoryMapper.toDTOList(activeCategories);
    }

    /**
     * Get category by ID.
     * 
     * @param id Category ID
     * @return CategoryDTO if found
     * @throws EntityNotFoundException if category is not found
     */
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + id));
        return categoryMapper.toDTO(category);
    }

    /**
     * Create a new category.
     * 
     * @param categoryDTO Data transfer object containing category information
     * @return Created category as DTO with generated ID
     */
    @Transactional
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        // Check if parent category exists if parentCategoryId is provided
        Category newCategory = categoryMapper.toEntity(categoryDTO);
        
        if (categoryDTO.getParentCategoryId() != null) {
            Category parentCategory = categoryRepository.findById(categoryDTO.getParentCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent category not found with ID: " + 
                            categoryDTO.getParentCategoryId()));
            newCategory.setParentCategory(parentCategory);
        }
        
        // Save the new category
        Category savedCategory = categoryRepository.save(newCategory);
        return categoryMapper.toDTO(savedCategory);
    }

    /**
     * Update an existing category.
     * 
     * @param id Category ID to update
     * @param categoryDTO Updated category data
     * @return Updated category as DTO
     * @throws EntityNotFoundException if category is not found
     */
    @Transactional
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        // Check if category exists
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + id));
        
        // Update fields
        existingCategory.setName(categoryDTO.getName());
        existingCategory.setDescription(categoryDTO.getDescription());
        existingCategory.setActive(categoryDTO.isActive());
        existingCategory.setSortOrder(categoryDTO.getSortOrder());
        
        // Handle parent category update if provided
        if (categoryDTO.getParentCategoryId() != null) {
            // FIXME: Need to handle circular reference checks to prevent category loops
            
            // Check if the parent category is different from current
            if (!isParentCategorySame(existingCategory, categoryDTO.getParentCategoryId())) {
                // Get new parent category
                Category parentCategory = categoryRepository.findById(categoryDTO.getParentCategoryId())
                        .orElseThrow(() -> new EntityNotFoundException("Parent category not found with ID: " + 
                                categoryDTO.getParentCategoryId()));
                
                // Check if setting parent would create a cycle
                if (wouldCreateCycle(existingCategory.getId(), parentCategory)) {
                    throw new IllegalArgumentException("Cannot set parent: would create a category hierarchy cycle");
                }
                
                existingCategory.setParentCategory(parentCategory);
            }
        } else {
            // If parent ID is null, remove the parent reference
            existingCategory.setParentCategory(null);
        }
        
        Category updatedCategory = categoryRepository.save(existingCategory);
        return categoryMapper.toDTO(updatedCategory);
    }

    /**
     * Delete a category.
     * 
     * @param id Category ID to delete
     * @throws EntityNotFoundException if category is not found
     */
    @Transactional
    public void deleteCategory(Long id) {
        // Check if category exists
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + id));
        
        // Check if the category has child categories
        List<Category> childCategories = categoryRepository.findByParentCategoryId(id);
        
        // TODO: Implement policy for handling child categories when deleting parent
        if (!childCategories.isEmpty()) {
            // Option 1: Prevent deletion if there are children
            throw new IllegalStateException("Cannot delete category with child categories. Move or delete children first.");
            
            // Option 2: Set children's parent to null (uncommment if using this approach)
            // childCategories.forEach(child -> child.setParentCategory(null));
            // categoryRepository.saveAll(childCategories);
        }
        
        categoryRepository.delete(category);
    }

    /**
     * Get all root categories (categories without parent).
     * 
     * @return List of root categories as DTOs
     */
    public List<CategoryDTO> getRootCategories() {
        List<Category> rootCategories = categoryRepository.findByParentCategoryIsNull();
        return categoryMapper.toDTOList(rootCategories);
    }

    /**
     * Get all child categories for a specific parent category.
     * 
     * @param parentCategoryId Parent category ID
     * @return List of child categories as DTOs
     */
    public List<CategoryDTO> getChildCategories(Long parentCategoryId) {
        // Verify parent category exists
        if (!categoryRepository.existsById(parentCategoryId)) {
            throw new EntityNotFoundException("Parent category not found with ID: " + parentCategoryId);
        }
        
        List<Category> childCategories = categoryRepository.findByParentCategoryId(parentCategoryId);
        return categoryMapper.toDTOList(childCategories);
    }
    
    /**
     * Helper method to check if the parent category is the same as the current parent.
     * 
     * @param category The existing category
     * @param parentCategoryId The new parent category ID
     * @return true if parent is the same, false otherwise
     */
    private boolean isParentCategorySame(Category category, Long parentCategoryId) {
        if (category.getParentCategory() == null) {
            return parentCategoryId == null;
        }
        
        return category.getParentCategory().getId().equals(parentCategoryId);
    }
    
    /**
     * Helper method to check if setting a parent would create a cycle in the category hierarchy.
     * 
     * @param categoryId The category being modified
     * @param potentialParent The potential parent category to check
     * @return true if a cycle would be created, false otherwise
     */
    private boolean wouldCreateCycle(Long categoryId, Category potentialParent) {
        // If the potential parent is the same as the category, it would create a cycle
        if (potentialParent.getId().equals(categoryId)) {
            return true;
        }
        
        // Check up the hierarchy to see if the category is already a parent somewhere
        Category currentParent = potentialParent.getParentCategory();
        while (currentParent != null) {
            if (currentParent.getId().equals(categoryId)) {
                return true;
            }
            currentParent = currentParent.getParentCategory();
        }
        
        return false;
    }
}