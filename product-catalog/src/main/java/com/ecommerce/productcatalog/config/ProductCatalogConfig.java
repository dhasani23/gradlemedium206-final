package com.ecommerce.productcatalog.config;

import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.core.task.TaskExecutor;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Configuration class for product catalog module settings and beans.
 * Provides configuration for caching, task execution, and product index initialization.
 */
@Configuration
@EnableCaching
@EnableAsync
public class ProductCatalogConfig {

    private static final Logger logger = Logger.getLogger(ProductCatalogConfig.class.getName());

    /**
     * Names of caches used in the product catalog module
     */
    private final String[] cacheNames = {
            "products", 
            "categories", 
            "productAttributes", 
            "productImages",
            "productRecommendations"
    };
    
    @Value("${elasticsearch.index.product}")
    private String productIndexName;
    
    @Autowired
    private ElasticsearchConfig elasticsearchConfig;
    
    @Autowired
    private RestHighLevelClient restHighLevelClient;

    /**
     * Configures the cache manager for product catalog.
     * Uses a simple in-memory concurrent map implementation.
     * 
     * @return the configured CacheManager
     */
    @Bean
    public CacheManager cacheManager() {
        logger.info("Initializing cache manager with caches: " + String.join(", ", cacheNames));
        return new ConcurrentMapCacheManager(cacheNames);
        
        // TODO: For production, consider using a more robust caching solution like Redis or Caffeine
        // FIXME: Current implementation doesn't handle cache eviction policies
    }

    /**
     * Configures the product cache with specific settings.
     * This method provides more granular control over the product cache configuration.
     * 
     * @return the product cache configuration
     */
    @Bean
    public CacheConfiguration productCacheConfiguration() {
        // This is a custom cache configuration class that would need to be implemented
        CacheConfiguration cacheConfig = new CacheConfiguration();
        
        // Configure cache properties
        cacheConfig.setName("products");
        cacheConfig.setTimeToLiveSeconds(3600); // 1 hour
        cacheConfig.setMaxEntries(1000);
        
        // Add eviction policy settings
        cacheConfig.setEvictionPolicy("LRU");
        
        logger.info("Configured product cache with TTL: 3600s, max entries: 1000");
        return cacheConfig;
    }

    /**
     * Configures a task executor for asynchronous operations.
     * This executor is used for tasks like updating the search index,
     * processing product images, and other background operations.
     * 
     * @return the configured TaskExecutor
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("product-catalog-");
        executor.initialize();
        
        logger.info("Initialized task executor with core pool size: 5, max pool size: 10");
        return executor;
    }

    /**
     * Initializes the product search index on application startup.
     * This method will be called after the bean is constructed and dependencies injected.
     */
    @PostConstruct
    public void initializeProductIndex() {
        logger.info("Initializing product search index: " + productIndexName);
        
        try {
            // Create the product index if it doesn't exist
            elasticsearchConfig.createIndexIfNotExists(productIndexName);
            
            // Additional index initialization can be performed here
            // For example, we could load initial data or update mappings
            
            logger.info("Product search index initialized successfully");
        } catch (IOException e) {
            // Log the error but don't prevent application startup
            logger.log(Level.SEVERE, "Failed to initialize product search index", e);
            
            // TODO: Implement a retry mechanism for index initialization
        }
    }

    /**
     * Simple cache configuration class.
     * This would typically be a more complex implementation in a real application.
     */
    public static class CacheConfiguration {
        private String name;
        private int timeToLiveSeconds;
        private int maxEntries;
        private String evictionPolicy;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getTimeToLiveSeconds() {
            return timeToLiveSeconds;
        }

        public void setTimeToLiveSeconds(int timeToLiveSeconds) {
            this.timeToLiveSeconds = timeToLiveSeconds;
        }

        public int getMaxEntries() {
            return maxEntries;
        }

        public void setMaxEntries(int maxEntries) {
            this.maxEntries = maxEntries;
        }

        public String getEvictionPolicy() {
            return evictionPolicy;
        }

        public void setEvictionPolicy(String evictionPolicy) {
            this.evictionPolicy = evictionPolicy;
        }
    }
}