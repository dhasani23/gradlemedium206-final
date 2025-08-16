package com.ecommerce.productcatalog.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data transfer object for product search requests and responses.
 * This class handles both the search criteria parameters and the results returned from searches.
 * 
 * It serves two purposes:
 * 1. Encapsulates search filter parameters when sent from clients to the backend
 * 2. Contains the search results and pagination metadata when returned to clients
 *
 * @author gradlemedium206
 * @version 1.0
 */
public class ProductSearchDTO {

    // Search criteria fields
    private String query;             // Search query string
    private Long categoryId;          // Category ID to filter search results
    private BigDecimal minPrice;      // Minimum price filter
    private BigDecimal maxPrice;      // Maximum price filter
    private String sortBy;            // Field to sort results by
    private String sortOrder;         // Sort order (ASC/DESC)
    private int page;                 // Page number for pagination
    private int size;                 // Number of results per page
    
    // Search results fields
    private List<ProductDTO> results; // List of search results
    private long totalResults;        // Total number of results found

    /**
     * Default constructor
     */
    public ProductSearchDTO() {
        this.results = new ArrayList<>();
        this.page = 0;  // Default to first page
        this.size = 10; // Default page size
    }

    /**
     * Get the search query
     *
     * @return the search query string
     */
    public String getQuery() {
        return query;
    }

    /**
     * Set the search query
     *
     * @param query the search query string to set
     */
    public void setQuery(String query) {
        this.query = query;
    }

    /**
     * Get the category ID filter
     *
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Set the category ID filter
     *
     * @param categoryId the category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Get the minimum price filter
     *
     * @return the minimum price
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * Set the minimum price filter
     *
     * @param minPrice the minimum price to set
     */
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    /**
     * Get the maximum price filter
     *
     * @return the maximum price
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    /**
     * Set the maximum price filter
     *
     * @param maxPrice the maximum price to set
     */
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    /**
     * Get the field to sort results by
     *
     * @return the sort field
     */
    public String getSortBy() {
        return sortBy;
    }

    /**
     * Set the field to sort results by
     *
     * @param sortBy the sort field to set
     */
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    /**
     * Get the sort order
     *
     * @return the sort order (ASC/DESC)
     */
    public String getSortOrder() {
        return sortOrder;
    }

    /**
     * Set the sort order
     *
     * @param sortOrder the sort order to set (ASC/DESC)
     */
    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Get the page number
     *
     * @return the page number
     */
    public int getPage() {
        return page;
    }

    /**
     * Set the page number
     *
     * @param page the page number to set
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * Get the number of results per page
     *
     * @return the page size
     */
    public int getSize() {
        return size;
    }

    /**
     * Set the number of results per page
     *
     * @param size the page size to set
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Get the list of search results
     *
     * @return the list of ProductDTO results
     */
    public List<ProductDTO> getResults() {
        return results;
    }

    /**
     * Set the list of search results
     *
     * @param results the list of ProductDTO results to set
     */
    public void setResults(List<ProductDTO> results) {
        this.results = results != null ? results : new ArrayList<>();
    }

    /**
     * Get the total number of results found
     *
     * @return the total results count
     */
    public long getTotalResults() {
        return totalResults;
    }

    /**
     * Set the total number of results found
     *
     * @param totalResults the total results count to set
     */
    public void setTotalResults(long totalResults) {
        this.totalResults = totalResults;
    }
    
    /**
     * Calculate the total number of pages based on total results and page size
     * 
     * @return the total number of pages
     */
    public int getTotalPages() {
        return size > 0 ? (int) Math.ceil((double) totalResults / (double) size) : 0;
    }
    
    /**
     * Check if there is a next page
     * 
     * @return true if there is a next page, false otherwise
     */
    public boolean hasNextPage() {
        return page < getTotalPages() - 1;
    }
    
    /**
     * Check if there is a previous page
     * 
     * @return true if there is a previous page, false otherwise
     */
    public boolean hasPreviousPage() {
        return page > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductSearchDTO that = (ProductSearchDTO) o;
        return page == that.page &&
               size == that.size &&
               Objects.equals(query, that.query) &&
               Objects.equals(categoryId, that.categoryId) &&
               Objects.equals(minPrice, that.minPrice) &&
               Objects.equals(maxPrice, that.maxPrice) &&
               Objects.equals(sortBy, that.sortBy) &&
               Objects.equals(sortOrder, that.sortOrder);
    }

    @Override
    public int hashCode() {
        return Objects.hash(query, categoryId, minPrice, maxPrice, sortBy, sortOrder, page, size);
    }

    @Override
    public String toString() {
        return "ProductSearchDTO{" +
                "query='" + query + '\'' +
                ", categoryId=" + categoryId +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", sortBy='" + sortBy + '\'' +
                ", sortOrder='" + sortOrder + '\'' +
                ", page=" + page +
                ", size=" + size +
                ", resultsCount=" + (results != null ? results.size() : 0) +
                ", totalResults=" + totalResults +
                '}';
    }

    /**
     * Builder class for creating ProductSearchDTO instances with a fluent API
     */
    public static class Builder {
        private String query;
        private Long categoryId;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private String sortBy;
        private String sortOrder;
        private int page = 0;
        private int size = 10;
        private List<ProductDTO> results = new ArrayList<>();
        private long totalResults;

        public Builder query(String query) {
            this.query = query;
            return this;
        }

        public Builder categoryId(Long categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public Builder minPrice(BigDecimal minPrice) {
            this.minPrice = minPrice;
            return this;
        }

        public Builder maxPrice(BigDecimal maxPrice) {
            this.maxPrice = maxPrice;
            return this;
        }

        public Builder sortBy(String sortBy) {
            this.sortBy = sortBy;
            return this;
        }

        public Builder sortOrder(String sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }

        public Builder page(int page) {
            this.page = page;
            return this;
        }

        public Builder size(int size) {
            this.size = size;
            return this;
        }

        public Builder results(List<ProductDTO> results) {
            this.results = results;
            return this;
        }

        public Builder totalResults(long totalResults) {
            this.totalResults = totalResults;
            return this;
        }

        public ProductSearchDTO build() {
            ProductSearchDTO searchDTO = new ProductSearchDTO();
            searchDTO.query = this.query;
            searchDTO.categoryId = this.categoryId;
            searchDTO.minPrice = this.minPrice;
            searchDTO.maxPrice = this.maxPrice;
            searchDTO.sortBy = this.sortBy;
            searchDTO.sortOrder = this.sortOrder;
            searchDTO.page = this.page;
            searchDTO.size = this.size;
            searchDTO.results = this.results;
            searchDTO.totalResults = this.totalResults;
            return searchDTO;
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

    /**
     * TODO: Add validation logic to ensure the search parameters are valid
     * (e.g., minPrice <= maxPrice, sortOrder is either ASC or DESC)
     */

    /**
     * FIXME: Consider caching search results to improve performance for
     * repetitive search queries
     */
}