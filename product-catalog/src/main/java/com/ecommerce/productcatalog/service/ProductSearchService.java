package com.ecommerce.productcatalog.service;

import com.ecommerce.productcatalog.dto.ProductDTO;
import com.ecommerce.productcatalog.dto.ProductSearchDTO;
import com.ecommerce.productcatalog.model.Product;
import com.ecommerce.productcatalog.repository.ProductRepository;

import org.elasticsearch.action.DocWriteResponse.Result;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.Fuzziness;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.XContentFactory;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.index.reindex.DeleteByQueryRequest;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.suggest.Suggest;
import org.elasticsearch.search.suggest.SuggestBuilder;
import org.elasticsearch.search.suggest.SuggestBuilders;
import org.elasticsearch.search.suggest.completion.CompletionSuggestion;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Product search service providing Elasticsearch-based search functionality.
 * This service handles indexing, searching, and suggesting products using Elasticsearch.
 */
@Service
public class ProductSearchService {

    private static final Logger logger = LoggerFactory.getLogger(ProductSearchService.class);
    
    private final RestHighLevelClient elasticsearchClient;
    private final ProductRepository productRepository;
    private final String productIndex;
    
    // Default values for search
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int DEFAULT_PAGE = 0;
    private static final int MAX_SUGGESTION_COUNT = 10;
    
    /**
     * Constructor to initialize the ProductSearchService with required dependencies.
     *
     * @param elasticsearchClient client for Elasticsearch operations
     * @param productRepository repository for product data access
     * @param productIndex name of the Elasticsearch index for products
     */
    @Autowired
    public ProductSearchService(
            RestHighLevelClient elasticsearchClient,
            ProductRepository productRepository,
            @Value("${elasticsearch.index.product:products}") String productIndex) {
        this.elasticsearchClient = elasticsearchClient;
        this.productRepository = productRepository;
        this.productIndex = productIndex;
    }

    /**
     * Initialize the service after construction.
     * Checks if the product index exists, creates it if needed.
     */
    @PostConstruct
    public void init() {
        try {
            // Check if index exists, create if it doesn't
            if (!indexExists()) {
                createProductIndex();
                logger.info("Product index created successfully");
            } else {
                logger.info("Product index already exists");
            }
        } catch (IOException e) {
            logger.error("Error initializing product search service", e);
        }
    }

    /**
     * Search products using Elasticsearch based on the provided search criteria.
     *
     * @param searchRequest the search request containing search parameters
     * @return search results with matching products
     */
    public ProductSearchDTO searchProducts(ProductSearchDTO searchRequest) {
        try {
            // Prepare search request
            SearchRequest request = new SearchRequest(productIndex);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            
            // Build query from search parameters
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            
            // Add query text search if provided
            if (searchRequest.getQuery() != null && !searchRequest.getQuery().trim().isEmpty()) {
                boolQuery.must(QueryBuilders.multiMatchQuery(searchRequest.getQuery(), 
                        "name", "description", "brand", "sku")
                        .fuzziness(Fuzziness.AUTO));
            }
            
            // Add category filter if provided
            if (searchRequest.getCategoryId() != null) {
                boolQuery.filter(QueryBuilders.termQuery("categoryId", searchRequest.getCategoryId()));
            }
            
            // Add price range filter if provided
            if (searchRequest.getMinPrice() != null && searchRequest.getMaxPrice() != null) {
                boolQuery.filter(QueryBuilders.rangeQuery("price")
                        .gte(searchRequest.getMinPrice().doubleValue())
                        .lte(searchRequest.getMaxPrice().doubleValue()));
            } else if (searchRequest.getMinPrice() != null) {
                boolQuery.filter(QueryBuilders.rangeQuery("price")
                        .gte(searchRequest.getMinPrice().doubleValue()));
            } else if (searchRequest.getMaxPrice() != null) {
                boolQuery.filter(QueryBuilders.rangeQuery("price")
                        .lte(searchRequest.getMaxPrice().doubleValue()));
            }
            
            // Only include active products
            boolQuery.filter(QueryBuilders.termQuery("active", true));
            
            sourceBuilder.query(boolQuery);
            
            // Apply sorting if specified
            if (searchRequest.getSortBy() != null && !searchRequest.getSortBy().isEmpty()) {
                SortOrder sortOrder = SortOrder.ASC;
                if (searchRequest.getSortOrder() != null && 
                    searchRequest.getSortOrder().equalsIgnoreCase("DESC")) {
                    sortOrder = SortOrder.DESC;
                }
                sourceBuilder.sort(new FieldSortBuilder(searchRequest.getSortBy()).order(sortOrder));
            } else {
                // Default sort by relevance score
                sourceBuilder.sort("_score", SortOrder.DESC);
            }
            
            // Apply pagination
            int page = Math.max(0, searchRequest.getPage());
            int size = searchRequest.getSize() > 0 ? searchRequest.getSize() : DEFAULT_PAGE_SIZE;
            sourceBuilder.from(page * size);
            sourceBuilder.size(size);
            
            // Execute search request
            request.source(sourceBuilder);
            SearchResponse searchResponse = elasticsearchClient.search(request, RequestOptions.DEFAULT);
            
            // Process search results
            List<ProductDTO> productResults = new ArrayList<>();
            for (SearchHit hit : searchResponse.getHits().getHits()) {
                Map<String, Object> sourceMap = hit.getSourceAsMap();
                
                // Convert source map to ProductDTO
                ProductDTO productDTO = mapToProductDTO(sourceMap);
                productResults.add(productDTO);
            }
            
            // Create response DTO
            ProductSearchDTO response = new ProductSearchDTO();
            response.setResults(productResults);
            response.setTotalResults(searchResponse.getHits().getTotalHits().value);
            response.setPage(page);
            response.setSize(size);
            
            // Copy search parameters to response for context
            response.setQuery(searchRequest.getQuery());
            response.setCategoryId(searchRequest.getCategoryId());
            response.setMinPrice(searchRequest.getMinPrice());
            response.setMaxPrice(searchRequest.getMaxPrice());
            response.setSortBy(searchRequest.getSortBy());
            response.setSortOrder(searchRequest.getSortOrder());
            
            return response;
            
        } catch (IOException e) {
            logger.error("Error searching products: " + e.getMessage(), e);
            // Return empty result set in case of error
            ProductSearchDTO errorResponse = new ProductSearchDTO();
            errorResponse.setResults(new ArrayList<>());
            errorResponse.setTotalResults(0);
            return errorResponse;
        }
    }

    /**
     * Index a product in Elasticsearch.
     * This makes the product searchable via the search service.
     *
     * @param product the product to index
     */
    public void indexProduct(Product product) {
        try {
            if (product == null) {
                logger.warn("Cannot index null product");
                return;
            }
            
            if (product.getId() == null) {
                logger.warn("Cannot index product without ID: {}", product.getName());
                return;
            }
            
            // Build document using XContentBuilder
            XContentBuilder builder = buildProductDocument(product);
            
            // Create index request
            IndexRequest request = new IndexRequest(productIndex)
                    .id(product.getId().toString())
                    .source(builder);
            
            // Execute request
            IndexResponse response = elasticsearchClient.index(request, RequestOptions.DEFAULT);
            
            logger.info("Product indexed with id {}: {}", product.getId(), response.getResult());
            
        } catch (IOException e) {
            logger.error("Error indexing product with id " + product.getId(), e);
        }
    }

    /**
     * Remove a product from the Elasticsearch index.
     * This makes the product no longer searchable via the search service.
     *
     * @param productId ID of the product to remove from the index
     */
    public void removeProductFromIndex(Long productId) {
        try {
            if (productId == null) {
                logger.warn("Cannot remove null product ID from index");
                return;
            }
            
            DeleteRequest request = new DeleteRequest(productIndex, productId.toString());
            DeleteResponse response = elasticsearchClient.delete(request, RequestOptions.DEFAULT);
            
            if (response.getResult() == Result.NOT_FOUND) {
                logger.info("Product with id {} not found in index", productId);
            } else {
                logger.info("Product with id {} removed from index: {}", productId, response.getResult());
            }
            
        } catch (IOException e) {
            logger.error("Error removing product with id " + productId + " from index", e);
        }
    }

    /**
     * Update a product in the Elasticsearch index.
     * This updates the searchable product data when product information changes.
     *
     * @param product the product with updated data
     */
    public void updateProductInIndex(Product product) {
        try {
            if (product == null || product.getId() == null) {
                logger.warn("Cannot update null product or product without ID");
                return;
            }
            
            // Build document using XContentBuilder
            XContentBuilder builder = buildProductDocument(product);
            
            // Create update request
            UpdateRequest request = new UpdateRequest(productIndex, product.getId().toString())
                    .doc(builder);
            
            // Execute request
            UpdateResponse response = elasticsearchClient.update(request, RequestOptions.DEFAULT);
            
            logger.info("Product with id {} updated in index: {}", product.getId(), response.getResult());
            
        } catch (IOException e) {
            logger.error("Error updating product with id " + product.getId() + " in index", e);
            
            // FIXME: Consider implementing a retry mechanism for failed updates
            // This could involve adding a background job that periodically checks for failed updates
        }
    }

    /**
     * Reindex all products in Elasticsearch.
     * This rebuilds the search index from the database for all products.
     * Useful for initial setup or when search index needs to be rebuilt.
     */
    public void reindexAllProducts() {
        try {
            logger.info("Starting full reindex of all products");
            
            // Clear existing index
            DeleteByQueryRequest deleteRequest = new DeleteByQueryRequest(productIndex);
            deleteRequest.setQuery(QueryBuilders.matchAllQuery());
            BulkByScrollResponse deleteResponse = elasticsearchClient.deleteByQuery(deleteRequest, RequestOptions.DEFAULT);
            logger.info("Cleared index: {} documents deleted", deleteResponse.getDeleted());
            
            // Fetch all products from repository
            List<Product> allProducts = productRepository.findAll();
            logger.info("Found {} products to reindex", allProducts.size());
            
            // Index each product
            int successCount = 0;
            int errorCount = 0;
            
            for (Product product : allProducts) {
                try {
                    indexProduct(product);
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                    logger.error("Error indexing product with id " + product.getId(), e);
                }
            }
            
            logger.info("Reindexing completed: {} products indexed successfully, {} errors", 
                    successCount, errorCount);
            
        } catch (IOException e) {
            logger.error("Error during full reindex operation", e);
        }
        
        // TODO: Use bulk indexing to improve performance for large datasets
    }

    /**
     * Get product suggestions for autocomplete functionality.
     * This helps users find products while typing by suggesting product names.
     *
     * @param query the partial query text to get suggestions for
     * @return a list of product name suggestions
     */
    public List<String> suggestProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            // Create suggestion request
            SearchRequest searchRequest = new SearchRequest(productIndex);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            
            // Add completion suggester
            SuggestBuilder suggestBuilder = new SuggestBuilder();
            suggestBuilder.addSuggestion("product_suggestions",
                    SuggestBuilders.completionSuggestion("name.suggest")
                            .prefix(query)
                            .skipDuplicates(true)
                            .size(MAX_SUGGESTION_COUNT));
            
            sourceBuilder.suggest(suggestBuilder);
            searchRequest.source(sourceBuilder);
            
            // Execute request
            SearchResponse response = elasticsearchClient.search(searchRequest, RequestOptions.DEFAULT);
            
            // Process suggestions
            List<String> suggestions = new ArrayList<>();
            
            Suggest suggest = response.getSuggest();
            if (suggest != null) {
                CompletionSuggestion completionSuggestion = suggest.getSuggestion("product_suggestions");
                if (completionSuggestion != null) {
                    for (CompletionSuggestion.Entry.Option option : completionSuggestion.getOptions()) {
                        suggestions.add(option.getText().string());
                    }
                }
            }
            
            return suggestions;
            
        } catch (IOException e) {
            logger.error("Error getting product suggestions: " + e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    //-------------------------------------------------------------------------
    // Private helper methods
    //-------------------------------------------------------------------------

    /**
     * Check if the product index exists in Elasticsearch.
     *
     * @return true if the index exists, false otherwise
     * @throws IOException if there is an error communicating with Elasticsearch
     */
    private boolean indexExists() throws IOException {
        // FIXME: Implement proper index existence check with IndicesExistsRequest
        // Currently using a simple search to check if index exists
        try {
            SearchRequest searchRequest = new SearchRequest(productIndex);
            searchRequest.source(new SearchSourceBuilder().size(0));
            elasticsearchClient.search(searchRequest, RequestOptions.DEFAULT);
            return true;
        } catch (IOException e) {
            if (e.getMessage().contains("index_not_found_exception")) {
                return false;
            }
            throw e;
        }
    }

    /**
     * Create the product index in Elasticsearch with appropriate mappings.
     *
     * @throws IOException if there is an error communicating with Elasticsearch
     */
    private void createProductIndex() throws IOException {
        // This method would normally create the index with proper mappings
        // For this implementation, we're assuming the ElasticsearchConfig class
        // already handles index creation via its createIndexIfNotExists method
        
        logger.warn("Index creation is typically handled by ElasticsearchConfig");
        
        // TODO: Implement direct index creation if not using ElasticsearchConfig
    }

    /**
     * Build a document for indexing a product in Elasticsearch.
     *
     * @param product the product to convert to a document
     * @return XContentBuilder with the product data
     * @throws IOException if there is an error building the document
     */
    private XContentBuilder buildProductDocument(Product product) throws IOException {
        XContentBuilder builder = XContentFactory.jsonBuilder();
        builder.startObject();
        
        // Add product fields
        builder.field("id", product.getId());
        builder.field("name", product.getName());
        builder.field("description", product.getDescription());
        builder.field("sku", product.getSku());
        builder.field("price", product.getPrice().doubleValue());
        builder.field("brand", product.getBrand());
        builder.field("active", product.isActive());
        builder.field("featured", product.isFeatured());
        
        // Add category info
        if (product.getCategory() != null) {
            builder.field("categoryId", product.getCategory().getId());
            builder.field("categoryName", product.getCategory().getName());
        }
        
        // Add suggestion completion field
        builder.startObject("name.suggest");
        builder.field("input", product.getName());
        builder.endObject();
        
        // Add attributes as nested objects
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            builder.startArray("attributes");
            product.getAttributes().forEach(attr -> {
                try {
                    builder.startObject();
                    builder.field("name", attr.getName());
                    builder.field("value", attr.getValue());
                    builder.endObject();
                } catch (IOException e) {
                    logger.error("Error adding attribute to document", e);
                }
            });
            builder.endArray();
        }
        
        builder.endObject();
        return builder;
    }

    /**
     * Map a source map from Elasticsearch to a ProductDTO.
     *
     * @param sourceMap the source map from Elasticsearch
     * @return a ProductDTO populated with data from the source map
     */
    private ProductDTO mapToProductDTO(Map<String, Object> sourceMap) {
        ProductDTO dto = new ProductDTO();
        
        // Map basic fields
        dto.setId(getLongValue(sourceMap, "id"));
        dto.setName((String) sourceMap.get("name"));
        dto.setDescription((String) sourceMap.get("description"));
        dto.setSku((String) sourceMap.get("sku"));
        
        // Handle numeric values
        Double price = (Double) sourceMap.get("price");
        if (price != null) {
            dto.setPrice(BigDecimal.valueOf(price));
        }
        
        dto.setBrand((String) sourceMap.get("brand"));
        
        // Handle boolean values
        Boolean active = (Boolean) sourceMap.get("active");
        dto.setActive(active != null ? active : true);
        
        Boolean featured = (Boolean) sourceMap.get("featured");
        dto.setFeatured(featured != null ? featured : false);
        
        // Handle category info
        dto.setCategoryId(getLongValue(sourceMap, "categoryId"));
        dto.setCategoryName((String) sourceMap.get("categoryName"));
        
        return dto;
    }

    /**
     * Helper method to extract Long values from a source map.
     *
     * @param sourceMap the source map
     * @param key the key to extract
     * @return the Long value, or null if not present or not a number
     */
    private Long getLongValue(Map<String, Object> sourceMap, String key) {
        Object value = sourceMap.get(key);
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        } else if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}