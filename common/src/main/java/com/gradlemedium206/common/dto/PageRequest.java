package com.gradlemedium206.common.dto;

import java.util.Objects;

/**
 * Pagination request DTO that standardizes pagination parameters across all modules.
 * This class serves as a unified way to handle pagination in API requests throughout
 * the application, ensuring consistency across different modules and services.
 */
public class PageRequest {
    /**
     * Page number (0-based). Default value is 0 (first page).
     */
    private int page = 0;
    
    /**
     * Number of items per page. Default value is 10.
     */
    private int size = 10;
    
    /**
     * Sort field name. Optional parameter that specifies which field to use for sorting.
     */
    private String sort;
    
    /**
     * Sort direction (ASC or DESC). Default is "ASC" if not specified.
     */
    private String direction = "ASC";

    /**
     * Default constructor.
     */
    public PageRequest() {
        // Default constructor with default values
    }

    /**
     * Constructor with page and size.
     * 
     * @param page The page number (0-based)
     * @param size The number of items per page
     */
    public PageRequest(int page, int size) {
        this.page = Math.max(0, page); // Ensure page is not negative
        this.size = Math.max(1, size); // Ensure size is at least 1
    }

    /**
     * Constructor with all parameters.
     * 
     * @param page The page number (0-based)
     * @param size The number of items per page
     * @param sort The sort field name
     * @param direction The sort direction (ASC or DESC)
     */
    public PageRequest(int page, int size, String sort, String direction) {
        this(page, size);
        this.sort = sort;
        this.direction = direction != null ? direction.toUpperCase() : "ASC";
    }

    /**
     * Gets the page number.
     * 
     * @return The page number (0-based)
     */
    public int getPage() {
        return page;
    }

    /**
     * Sets the page number.
     * 
     * @param page The page number (0-based)
     */
    public void setPage(int page) {
        this.page = Math.max(0, page); // Ensure page is not negative
    }

    /**
     * Gets the page size.
     * 
     * @return The number of items per page
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the page size.
     * 
     * @param size The number of items per page
     */
    public void setSize(int size) {
        this.size = Math.max(1, size); // Ensure size is at least 1
    }

    /**
     * Gets the sort field.
     * 
     * @return The sort field name
     */
    public String getSort() {
        return sort;
    }

    /**
     * Sets the sort field.
     * 
     * @param sort The sort field name
     */
    public void setSort(String sort) {
        this.sort = sort;
    }

    /**
     * Gets the sort direction.
     * 
     * @return The sort direction (ASC or DESC)
     */
    public String getDirection() {
        return direction;
    }

    /**
     * Sets the sort direction.
     * 
     * @param direction The sort direction (ASC or DESC)
     */
    public void setDirection(String direction) {
        this.direction = direction != null ? direction.toUpperCase() : "ASC";
    }

    /**
     * Calculates the offset based on page and size.
     * This is useful for SQL queries that use LIMIT and OFFSET clauses.
     * 
     * @return The calculated offset value
     */
    public int getOffset() {
        return page * size;
    }

    /**
     * Validates if the sort direction is valid.
     * Valid directions are "ASC" and "DESC".
     * 
     * @return True if the direction is valid, false otherwise
     */
    public boolean isValidDirection() {
        return direction != null && 
               (direction.equalsIgnoreCase("ASC") || direction.equalsIgnoreCase("DESC"));
    }
    
    /**
     * Creates a new PageRequest with default values (page=0, size=10).
     * 
     * @return A new PageRequest instance with default values
     */
    public static PageRequest of() {
        return new PageRequest();
    }
    
    /**
     * Creates a new PageRequest with the specified page and size.
     * 
     * @param page The page number (0-based)
     * @param size The number of items per page
     * @return A new PageRequest instance
     */
    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size);
    }
    
    /**
     * Creates a new PageRequest with all parameters.
     * 
     * @param page The page number (0-based)
     * @param size The number of items per page
     * @param sort The sort field name
     * @param direction The sort direction (ASC or DESC)
     * @return A new PageRequest instance
     */
    public static PageRequest of(int page, int size, String sort, String direction) {
        return new PageRequest(page, size, sort, direction);
    }
    
    @Override
    public String toString() {
        return "PageRequest{" +
                "page=" + page +
                ", size=" + size +
                ", sort='" + sort + '\'' +
                ", direction='" + direction + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PageRequest that = (PageRequest) o;
        return page == that.page &&
               size == that.size &&
               Objects.equals(sort, that.sort) &&
               Objects.equals(direction, that.direction);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(page, size, sort, direction);
    }
}