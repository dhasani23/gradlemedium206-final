package com.gradlemedium206.inventory.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for publishing stock-related events to Kafka for real-time inventory updates and notifications.
 * This service provides methods to publish different types of inventory events such as stock updates,
 * stock reservations, and reorder notifications.
 */
@Service
public class StockEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(StockEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String inventoryTopicName;

    /**
     * Constructor for StockEventPublisher.
     *
     * @param kafkaTemplate Kafka template for publishing messages
     * @param inventoryTopicName Topic name for inventory events (injected from configuration)
     */
    @Autowired
    public StockEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                              @Value("${kafka.topics.inventory}") String inventoryTopicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.inventoryTopicName = inventoryTopicName;
    }

    /**
     * Publishes a stock update event to Kafka when product stock quantity changes.
     *
     * @param productId The ID of the product whose stock has changed
     * @param previousQuantity The previous stock quantity
     * @param newQuantity The new stock quantity
     */
    public void publishStockUpdateEvent(Long productId, Integer previousQuantity, Integer newQuantity) {
        Map<String, Object> event = new HashMap<>();
        String eventId = UUID.randomUUID().toString();
        
        event.put("eventId", eventId);
        event.put("eventType", "STOCK_UPDATE");
        event.put("timestamp", LocalDateTime.now().toString());
        event.put("productId", productId);
        event.put("previousQuantity", previousQuantity);
        event.put("newQuantity", newQuantity);
        event.put("delta", newQuantity - previousQuantity);

        sendEventToKafka(eventId, event);
        
        logger.info("Published stock update event: productId={}, prev={}, new={}", 
                    productId, previousQuantity, newQuantity);
    }

    /**
     * Publishes a stock reservation event to Kafka when inventory is reserved for an order.
     *
     * @param reservationId The ID of the reservation
     * @param productId The ID of the product being reserved
     * @param quantity The quantity of product reserved
     */
    public void publishStockReservationEvent(Long reservationId, Long productId, Integer quantity) {
        Map<String, Object> event = new HashMap<>();
        String eventId = UUID.randomUUID().toString();
        
        event.put("eventId", eventId);
        event.put("eventType", "STOCK_RESERVATION");
        event.put("timestamp", LocalDateTime.now().toString());
        event.put("reservationId", reservationId);
        event.put("productId", productId);
        event.put("quantity", quantity);
        
        sendEventToKafka(eventId, event);
        
        logger.info("Published stock reservation event: reservationId={}, productId={}, quantity={}", 
                    reservationId, productId, quantity);
    }

    /**
     * Publishes a stock transfer event to Kafka when inventory is transferred between warehouses.
     *
     * @param fromWarehouseId Source warehouse ID
     * @param toWarehouseId Destination warehouse ID
     * @param productId Product ID being transferred
     * @param quantity Quantity transferred
     * @param sourceRemainingQuantity Quantity remaining in source warehouse
     * @param destinationNewQuantity New quantity in destination warehouse
     */
    public void publishStockTransferEvent(
            Long fromWarehouseId, 
            Long toWarehouseId, 
            Long productId, 
            Integer quantity,
            Integer sourceRemainingQuantity,
            Integer destinationNewQuantity) {
        
        Map<String, Object> event = new HashMap<>();
        String eventId = UUID.randomUUID().toString();
        
        event.put("eventId", eventId);
        event.put("eventType", "STOCK_TRANSFER");
        event.put("timestamp", LocalDateTime.now().toString());
        event.put("sourceWarehouseId", fromWarehouseId);
        event.put("destinationWarehouseId", toWarehouseId);
        event.put("productId", productId);
        event.put("transferQuantity", quantity);
        event.put("sourceRemainingQuantity", sourceRemainingQuantity);
        event.put("destinationNewQuantity", destinationNewQuantity);
        
        sendEventToKafka(eventId, event);
        
        logger.info("Published stock transfer event: from={}, to={}, product={}, qty={}", 
                    fromWarehouseId, toWarehouseId, productId, quantity);
    }

    /**
     * Publishes a reorder event to Kafka when product stock falls below reorder point.
     *
     * @param productId The ID of the product that needs reordering
     * @param currentStock The current stock level
     * @param reorderPoint The reorder point threshold
     */
    public void publishReorderEvent(Long productId, Integer currentStock, Integer reorderPoint) {
        Map<String, Object> event = new HashMap<>();
        String eventId = UUID.randomUUID().toString();
        
        event.put("eventId", eventId);
        event.put("eventType", "REORDER_REQUIRED");
        event.put("timestamp", LocalDateTime.now().toString());
        event.put("productId", productId);
        event.put("currentStock", currentStock);
        event.put("reorderPoint", reorderPoint);
        event.put("suggestedOrderQuantity", calculateSuggestedOrderQuantity(currentStock, reorderPoint));
        
        sendEventToKafka(eventId, event);
        
        logger.info("Published reorder event: productId={}, currentStock={}, reorderPoint={}", 
                    productId, currentStock, reorderPoint);
    }
    
    /**
     * Helper method to send event to Kafka topic and handle success/failure callbacks.
     * 
     * @param key The key for the Kafka message
     * @param event The event data to be sent
     */
    private void sendEventToKafka(String key, Map<String, Object> event) {
        try {
            ListenableFuture<SendResult<String, Object>> future = 
                kafkaTemplate.send(inventoryTopicName, key, event);
                
            future.addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {
                @Override
                public void onSuccess(SendResult<String, Object> result) {
                    logger.debug("Event successfully sent to topic: {}, partition: {}, offset: {}", 
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                }
                
                @Override
                public void onFailure(Throwable ex) {
                    logger.error("Failed to send event to Kafka topic: {}", inventoryTopicName, ex);
                    
                    // TODO: Implement retry mechanism or fallback strategy for failed messages
                    // FIXME: Consider using a message queue for storing failed messages
                }
            });
        } catch (Exception e) {
            logger.error("Error publishing event to Kafka", e);
        }
    }
    
    /**
     * Calculates the suggested order quantity based on current stock and reorder point.
     * This is a simple implementation that could be enhanced with more complex logic.
     *
     * @param currentStock The current stock level
     * @param reorderPoint The reorder point threshold
     * @return The suggested order quantity
     */
    private Integer calculateSuggestedOrderQuantity(Integer currentStock, Integer reorderPoint) {
        // Simple calculation: order enough to get back to twice the reorder point
        // TODO: Enhance with more sophisticated calculation based on sales history and lead time
        Integer targetStock = reorderPoint * 2;
        return Math.max(targetStock - currentStock, 0);
    }
}