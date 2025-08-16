package com.ecommerce.productcatalog.controller;

import com.ecommerce.productcatalog.dto.CategoryDTO;
import com.ecommerce.productcatalog.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import java.util.List;

/**
 * REST controller for category-related API endpoints.
 * This controller handles all HTTP requests related to category management
 * in the product catalog system.
 * 
 * @author eCommerce Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    /**
     * Constructor with dependency injection
     * 
     * @param categoryService service for category operations
     */
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    /**
     * Get all categories endpoint
     * 
     * @return ResponseEntity containing list of all categories
     */
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        try {
            List<CategoryDTO> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get active categories endpoint
     * Returns only categories marked as active
     * 
     * @return ResponseEntity containing list of active categories
     */
    @GetMapping("/active")
    public ResponseEntity<List<CategoryDTO>> getActiveCategories() {
        try {
            List<CategoryDTO> activeCategories = categoryService.getActiveCategories();
            return ResponseEntity.ok(activeCategories);
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get category by ID endpoint
     * 
     * @param id the category ID
     * @return ResponseEntity containing the requested category if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long id) {
        try {
            CategoryDTO category = categoryService.getCategoryById(id);
            return ResponseEntity.ok(category);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Create category endpoint
     * 
     * @param categoryDTO the category data to create
     * @return ResponseEntity containing the created category
     */
    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody CategoryDTO categoryDTO) {
        try {
            // Basic validation
            if (categoryDTO.getName() == null || categoryDTO.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
        } catch (EntityNotFoundException e) {
            // This can happen if parent category doesn't exist
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update category endpoint
     * 
     * @param id the category ID to update
     * @param categoryDTO the updated category data
     * @return ResponseEntity containing the updated category
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO categoryDTO) {
        try {
            // Ensure ID consistency between path and body
            if (!id.equals(categoryDTO.getId()) && categoryDTO.getId() != null) {
                // FIXME: Consider whether to reject inconsistent IDs or to prioritize path parameter
                // Currently prioritizing path parameter, but this might need business review
                categoryDTO.setId(id);
            }
            
            // Basic validation
            if (categoryDTO.getName() == null || categoryDTO.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            CategoryDTO updatedCategory = categoryService.updateCategory(id, categoryDTO);
            return ResponseEntity.ok(updatedCategory);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            // This can happen if updating would create a category cycle
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Delete category endpoint
     * 
     * @param id the category ID to delete
     * @return ResponseEntity with no content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            // This can happen if the category has children and deletion policy prevents it
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get root categories endpoint
     * Returns categories that have no parent category
     * 
     * @return ResponseEntity containing list of root categories
     */
    @GetMapping("/roots")
    public ResponseEntity<List<CategoryDTO>> getRootCategories() {
        try {
            List<CategoryDTO> rootCategories = categoryService.getRootCategories();
            return ResponseEntity.ok(rootCategories);
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get child categories for a specific parent category
     * 
     * @param parentId the parent category ID
     * @return ResponseEntity containing list of child categories
     */
    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<CategoryDTO>> getChildCategories(@PathVariable Long parentId) {
        try {
            List<CategoryDTO> childCategories = categoryService.getChildCategories(parentId);
            return ResponseEntity.ok(childCategories);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            // Log the exception
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * TODO: Add endpoint for batch operations on categories
     * This would allow for operations like batch activation/deactivation
     * or batch movement of categories
     */
    
    /**
     * TODO: Add endpoint for retrieving category tree structure
     * This would return a hierarchical representation of categories
     * rather than a flat list
     */
}