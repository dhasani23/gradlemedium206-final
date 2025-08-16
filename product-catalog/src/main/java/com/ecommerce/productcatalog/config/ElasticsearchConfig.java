package com.ecommerce.productcatalog.config;

import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * Configuration class for Elasticsearch client and search settings.
 * Provides beans for RestHighLevelClient and ElasticsearchTemplate.
 */
@Configuration
public class ElasticsearchConfig {

    private static final Logger logger = Logger.getLogger(ElasticsearchConfig.class.getName());

    @Value("${elasticsearch.host:localhost}")
    private String elasticsearchHost;

    @Value("${elasticsearch.port:9200}")
    private int elasticsearchPort;

    /**
     * Creates and configures an Elasticsearch REST client.
     * The client is used for all communications with Elasticsearch.
     *
     * @return configured RestHighLevelClient instance
     */
    @Bean(destroyMethod = "close")
    public RestHighLevelClient restHighLevelClient() {
        logger.info("Configuring Elasticsearch client with host: " + elasticsearchHost + " and port: " + elasticsearchPort);
        
        return new RestHighLevelClient(
            RestClient.builder(
                new HttpHost(elasticsearchHost, elasticsearchPort, "http"))
                .setRequestConfigCallback(requestConfigBuilder -> 
                    requestConfigBuilder
                        .setConnectTimeout(5000)
                        .setSocketTimeout(60000))
            );
    }

    /**
     * Creates an ElasticsearchOperations implementation using the RestHighLevelClient.
     * This provides a template-like interface for Elasticsearch operations.
     *
     * @param client the RestHighLevelClient to be used
     * @return configured ElasticsearchOperations instance
     */
    @Bean
    public ElasticsearchOperations elasticsearchTemplate(RestHighLevelClient client) {
        // Use the proper ElasticsearchOperations implementation based on spring-data-elasticsearch version
        try {
            // First try to load ElasticsearchRestTemplate (for newer Spring Data Elasticsearch)
            Class<?> clazz = Class.forName("org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate");
            return (ElasticsearchOperations) clazz.getConstructor(RestHighLevelClient.class).newInstance(client);
        } catch (Exception e) {
            // Fallback to ElasticsearchTemplate (for older Spring Data Elasticsearch)
            try {
                Class<?> clazz = Class.forName("org.springframework.data.elasticsearch.core.ElasticsearchTemplate");
                return (ElasticsearchOperations) clazz.getConstructor(RestHighLevelClient.class).newInstance(client);
            } catch (Exception ex) {
                throw new IllegalStateException("Could not create ElasticsearchOperations bean", ex);
            }
        }
    }

    /**
     * Creates an Elasticsearch index if it doesn't already exist.
     * This method checks if the specified index exists, and if not, creates it
     * with default settings.
     *
     * @param indexName the name of the index to create
     * @throws IOException if there's an error communicating with Elasticsearch
     */
    public void createIndexIfNotExists(String indexName) throws IOException {
        try {
            RestHighLevelClient client = restHighLevelClient();
            
            // Check if index exists
            GetIndexRequest getIndexRequest = new GetIndexRequest(indexName);
            boolean exists = client.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
            
            if (!exists) {
                logger.info("Creating Elasticsearch index: " + indexName);
                
                // Define index settings
                CreateIndexRequest createIndexRequest = new CreateIndexRequest(indexName);
                createIndexRequest.settings(Settings.builder()
                    .put("index.number_of_shards", 3)
                    .put("index.number_of_replicas", 2)
                    .build());
                
                // Define basic mapping for product documents
                // FIXME: This is a simplified mapping. Consider a more detailed mapping based on product attributes
                String mapping = 
                        "{\n" +
                        "  \"properties\": {\n" +
                        "    \"name\": {\n" +
                        "      \"type\": \"text\",\n" +
                        "      \"analyzer\": \"standard\"\n" +
                        "    },\n" +
                        "    \"description\": {\n" +
                        "      \"type\": \"text\",\n" +
                        "      \"analyzer\": \"standard\"\n" +
                        "    },\n" +
                        "    \"sku\": {\n" +
                        "      \"type\": \"keyword\"\n" +
                        "    },\n" +
                        "    \"price\": {\n" +
                        "      \"type\": \"float\"\n" +
                        "    },\n" +
                        "    \"categoryId\": {\n" +
                        "      \"type\": \"keyword\"\n" +
                        "    },\n" +
                        "    \"active\": {\n" +
                        "      \"type\": \"boolean\"\n" +
                        "    }\n" +
                        "  }\n" +
                        "}";
                
                createIndexRequest.mapping(mapping, XContentType.JSON);
                
                // Execute the create index request
                client.indices().create(createIndexRequest, RequestOptions.DEFAULT);
                logger.info("Index " + indexName + " created successfully");
            } else {
                logger.info("Index " + indexName + " already exists");
            }
        } catch (IOException e) {
            logger.severe("Error creating Elasticsearch index: " + indexName);
            logger.severe(e.getMessage());
            // Re-throw the exception to be handled by the caller
            throw e;
        }
    }

    // TODO: Add methods for index optimization
    // TODO: Add support for custom analyzers and mappings
}