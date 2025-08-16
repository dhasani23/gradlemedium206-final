package com.gradlemedium206.common.dto;

import java.util.List;

/**
 * Pagination response DTO that standardizes paginated response format across all modules.
 * This class serves as a wrapper for paginated data returned by service methods.
 * It includes metadata about the pagination state along with the actual content.
 * 
 * @param <T> The type of elements in the content list
 */
public class PageResponse<T> {
    
    private List<T> content;         // The actual content of the current page
    private int page;                // Current page number (0-based)
    private int size;                // Number of items per page
    private long totalElements;      // Total number of elements across all pages
    private int totalPages;          // Total number of pages
    private boolean first;           // Flag indicating if this is the first page
    private boolean last;            // Flag indicating if this is the last page

    /**
     * Default constructor
     */
    public PageResponse() {
        // Default constructor
    }
    
    /**
     * Constructs a PageResponse with all required fields
     * 
     * @param content The list of items in the current page
     * @param page Current page number
     * @param size Page size
     * @param totalElements Total number of elements across all pages
     * @param totalPages Total number of pages
     */
    public PageResponse(List<T> content, int page, int size, long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = page == 0;
        this.last = page == totalPages - 1;
    }
    
    /**
     * Returns the content of the current page
     * 
     * @return List of items in the current page
     */
    public List<T> getContent() {
        return content;
    }

    /**
     * Sets the content of the current page
     * 
     * @param content List of items to set as the current page content
     */
    public void setContent(List<T> content) {
        this.content = content;
    }

    /**
     * Returns the current page number
     * 
     * @return The current page number (0-based)
     */
    public int getPage() {
        return page;
    }

    /**
     * Sets the current page number
     * 
     * @param page The page number to set
     */
    public void setPage(int page) {
        this.page = page;
        // Update first/last flags when page changes
        if (totalPages > 0) {
            this.first = page == 0;
            this.last = page == totalPages - 1;
        }
    }

    /**
     * Returns the page size
     * 
     * @return The number of items per page
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the page size
     * 
     * @param size The number of items per page to set
     */
    public void setSize(int size) {
        this.size = size;
        // FIXME: Recalculate totalPages if totalElements is already set
    }

    /**
     * Returns the total number of elements across all pages
     * 
     * @return Total element count
     */
    public long getTotalElements() {
        return totalElements;
    }

    /**
     * Sets the total number of elements and recalculates totalPages
     * 
     * @param totalElements The total number of elements
     */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
        // Recalculate total pages when total elements changes
        if (size > 0) {
            this.totalPages = (int) Math.ceil((double) totalElements / size);
            // Update last flag
            this.last = page == totalPages - 1;
        }
    }

    /**
     * Returns the total number of pages
     * 
     * @return Total page count
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Sets the total number of pages
     * 
     * @param totalPages The total number of pages
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
        // Update last flag when total pages changes
        this.last = page == totalPages - 1;
    }

    /**
     * Checks if the current page is the first page
     * 
     * @return True if this is the first page
     */
    public boolean isFirst() {
        return first;
    }

    /**
     * Checks if the current page is the last page
     * 
     * @return True if this is the last page
     */
    public boolean isLast() {
        return last;
    }
    
    /**
     * Checks if there is a next page available
     * 
     * @return True if there is a next page
     */
    public boolean hasNext() {
        return !last;
    }
    
    /**
     * Checks if there is a previous page available
     * 
     * @return True if there is a previous page
     */
    public boolean hasPrevious() {
        return !first;
    }
    
    /**
     * Creates a builder for constructing PageResponse objects
     * 
     * @param <T> The type of elements in the content list
     * @return A new builder instance
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }
    
    /**
     * Builder class to help construct PageResponse objects
     * 
     * @param <T> The type of elements in the content list
     */
    public static class Builder<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        
        public Builder<T> content(List<T> content) {
            this.content = content;
            return this;
        }
        
        public Builder<T> page(int page) {
            this.page = page;
            return this;
        }
        
        public Builder<T> size(int size) {
            this.size = size;
            return this;
        }
        
        public Builder<T> totalElements(long totalElements) {
            this.totalElements = totalElements;
            return this;
        }
        
        public Builder<T> totalPages(int totalPages) {
            this.totalPages = totalPages;
            return this;
        }
        
        public PageResponse<T> build() {
            return new PageResponse<>(content, page, size, totalElements, totalPages);
        }
    }
    
    @Override
    public String toString() {
        return "PageResponse{" +
                "content.size=" + (content != null ? content.size() : 0) +
                ", page=" + page +
                ", size=" + size +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                ", first=" + first +
                ", last=" + last +
                '}';
    }
}