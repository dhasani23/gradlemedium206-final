package com.gradlemedium206.orderprocessing.service.impl;

import com.gradlemedium206.orderprocessing.enums.OrderEvent;
import com.gradlemedium206.orderprocessing.enums.OrderStatus;
import com.gradlemedium206.orderprocessing.model.Order;
import com.gradlemedium206.orderprocessing.repository.OrderRepository;
import com.gradlemedium206.orderprocessing.service.OrderStateMachineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of OrderStateMachineService providing order state machine functionality.
 * 
 * This service implements a state machine pattern to manage order status transitions
 * throughout the order lifecycle. It ensures that order state transitions follow
 * valid paths based on business rules and maintains a consistent record of order status.
 *
 * @author GradleMedium206
 * @version 1.0
 */
@Service
public class OrderStateMachineServiceImpl implements OrderStateMachineService {

    private static final Logger logger = LoggerFactory.getLogger(OrderStateMachineServiceImpl.class);

    private final OrderRepository orderRepository;
    
    /**
     * In-memory state machine cache to track active state machines
     * Key: Order ID, Value: Current Status
     */
    private final Map<Long, OrderStatus> stateMachineCache = new ConcurrentHashMap<>();
    
    /**
     * Maps defining valid state transitions for each OrderStatus
     */
    private final Map<OrderStatus, Map<OrderEvent, OrderStatus>> transitionMap = new HashMap<>();
    
    @Autowired
    public OrderStateMachineServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
        initializeTransitionMap();
    }

    /**
     * Initialize the state transition rules for the state machine.
     * This defines which events can cause transitions from each state and what the resulting state will be.
     */
    private void initializeTransitionMap() {
        // CREATED state transitions
        Map<OrderEvent, OrderStatus> createdTransitions = new HashMap<>();
        createdTransitions.put(OrderEvent.VALIDATE, OrderStatus.VALIDATED);
        createdTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        createdTransitions.put(OrderEvent.MODIFY_ORDER, OrderStatus.CREATED);
        createdTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        transitionMap.put(OrderStatus.CREATED, createdTransitions);
        
        // VALIDATED state transitions
        Map<OrderEvent, OrderStatus> validatedTransitions = new HashMap<>();
        validatedTransitions.put(OrderEvent.INITIATE_PAYMENT, OrderStatus.PAYMENT_PENDING);
        validatedTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        validatedTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        validatedTransitions.put(OrderEvent.MODIFY_ORDER, OrderStatus.CREATED);
        transitionMap.put(OrderStatus.VALIDATED, validatedTransitions);
        
        // PAYMENT_PENDING state transitions
        Map<OrderEvent, OrderStatus> paymentPendingTransitions = new HashMap<>();
        paymentPendingTransitions.put(OrderEvent.COMPLETE_PAYMENT, OrderStatus.PAYMENT_COMPLETED);
        paymentPendingTransitions.put(OrderEvent.PAYMENT_FAILED, OrderStatus.CREATED);
        paymentPendingTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        paymentPendingTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        transitionMap.put(OrderStatus.PAYMENT_PENDING, paymentPendingTransitions);
        
        // PAYMENT_COMPLETED state transitions
        Map<OrderEvent, OrderStatus> paymentCompletedTransitions = new HashMap<>();
        paymentCompletedTransitions.put(OrderEvent.CONFIRM_ORDER, OrderStatus.CONFIRMED);
        paymentCompletedTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        paymentCompletedTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        paymentCompletedTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        transitionMap.put(OrderStatus.PAYMENT_COMPLETED, paymentCompletedTransitions);
        
        // CONFIRMED state transitions
        Map<OrderEvent, OrderStatus> confirmedTransitions = new HashMap<>();
        confirmedTransitions.put(OrderEvent.BEGIN_PROCESSING, OrderStatus.PROCESSING);
        confirmedTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        confirmedTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        confirmedTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        transitionMap.put(OrderStatus.CONFIRMED, confirmedTransitions);
        
        // PROCESSING state transitions
        Map<OrderEvent, OrderStatus> processingTransitions = new HashMap<>();
        processingTransitions.put(OrderEvent.PACKAGE_COMPLETE, OrderStatus.READY_FOR_SHIPPING);
        processingTransitions.put(OrderEvent.MARK_PROBLEM, OrderStatus.PROBLEM);
        processingTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        processingTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        processingTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        transitionMap.put(OrderStatus.PROCESSING, processingTransitions);
        
        // READY_FOR_SHIPPING state transitions
        Map<OrderEvent, OrderStatus> readyForShippingTransitions = new HashMap<>();
        readyForShippingTransitions.put(OrderEvent.SHIP_ORDER, OrderStatus.SHIPPED);
        readyForShippingTransitions.put(OrderEvent.MARK_PROBLEM, OrderStatus.PROBLEM);
        readyForShippingTransitions.put(OrderEvent.PLACE_ON_HOLD, OrderStatus.ON_HOLD);
        readyForShippingTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        transitionMap.put(OrderStatus.READY_FOR_SHIPPING, readyForShippingTransitions);
        
        // SHIPPED state transitions
        Map<OrderEvent, OrderStatus> shippedTransitions = new HashMap<>();
        shippedTransitions.put(OrderEvent.DELIVER_ORDER, OrderStatus.DELIVERED);
        shippedTransitions.put(OrderEvent.MARK_PROBLEM, OrderStatus.PROBLEM);
        shippedTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        transitionMap.put(OrderStatus.SHIPPED, shippedTransitions);
        
        // DELIVERED state transitions
        Map<OrderEvent, OrderStatus> deliveredTransitions = new HashMap<>();
        deliveredTransitions.put(OrderEvent.COMPLETE_ORDER, OrderStatus.COMPLETED);
        deliveredTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        deliveredTransitions.put(OrderEvent.INITIATE_RETURN, OrderStatus.RETURN_INITIATED);
        transitionMap.put(OrderStatus.DELIVERED, deliveredTransitions);
        
        // COMPLETED state transitions
        Map<OrderEvent, OrderStatus> completedTransitions = new HashMap<>();
        completedTransitions.put(OrderEvent.REQUEST_REFUND, OrderStatus.REFUND_REQUESTED);
        completedTransitions.put(OrderEvent.INITIATE_RETURN, OrderStatus.RETURN_INITIATED);
        completedTransitions.put(OrderEvent.ARCHIVE_ORDER, OrderStatus.ARCHIVED);
        transitionMap.put(OrderStatus.COMPLETED, completedTransitions);
        
        // ON_HOLD state transitions
        Map<OrderEvent, OrderStatus> onHoldTransitions = new HashMap<>();
        onHoldTransitions.put(OrderEvent.RELEASE_FROM_HOLD, OrderStatus.CREATED); // Default to CREATED, but should be previous state
        onHoldTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        transitionMap.put(OrderStatus.ON_HOLD, onHoldTransitions);
        
        // PROBLEM state transitions
        Map<OrderEvent, OrderStatus> problemTransitions = new HashMap<>();
        problemTransitions.put(OrderEvent.RESOLVE_PROBLEM, OrderStatus.CREATED); // Default to CREATED, but should be previous state
        problemTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        transitionMap.put(OrderStatus.PROBLEM, problemTransitions);
        
        // REFUND_REQUESTED state transitions
        Map<OrderEvent, OrderStatus> refundRequestedTransitions = new HashMap<>();
        refundRequestedTransitions.put(OrderEvent.PROCESS_REFUND, OrderStatus.REFUNDED);
        refundRequestedTransitions.put(OrderEvent.CANCEL_ORDER, OrderStatus.CANCELLED);
        transitionMap.put(OrderStatus.REFUND_REQUESTED, refundRequestedTransitions);
        
        // RETURN_INITIATED state transitions
        Map<OrderEvent, OrderStatus> returnInitiatedTransitions = new HashMap<>();
        returnInitiatedTransitions.put(OrderEvent.RECEIVE_RETURN, OrderStatus.RETURN_RECEIVED);
        transitionMap.put(OrderStatus.RETURN_INITIATED, returnInitiatedTransitions);
        
        // RETURN_RECEIVED state transitions
        Map<OrderEvent, OrderStatus> returnReceivedTransitions = new HashMap<>();
        returnReceivedTransitions.put(OrderEvent.PROCESS_REFUND, OrderStatus.REFUNDED);
        transitionMap.put(OrderStatus.RETURN_RECEIVED, returnReceivedTransitions);
        
        // Terminal states have no transitions
        transitionMap.put(OrderStatus.CANCELLED, Collections.emptyMap());
        transitionMap.put(OrderStatus.REFUNDED, Collections.emptyMap());
        transitionMap.put(OrderStatus.ARCHIVED, Collections.emptyMap());
        
        // TODO: Review and refine these transition rules with business stakeholders
    }

    @Override
    @Transactional
    public OrderStatus processEvent(Long orderId, OrderEvent event) {
        logger.debug("Processing event {} for order {}", event, orderId);
        
        Order order = getOrderById(orderId);
        OrderStatus currentStatus = order.getStatus();
        
        // Check if the event can be processed
        if (!canProcessEvent(currentStatus, event)) {
            logger.warn("Cannot process event {} from current status {} for order {}", event, currentStatus, orderId);
            throw new IllegalStateException("Cannot process event " + event + " from current status " + currentStatus);
        }
        
        // Get the new status
        OrderStatus newStatus = transitionMap.get(currentStatus).get(event);
        
        // Update order status
        order.setStatus(newStatus);
        orderRepository.save(order);
        
        // Update cache
        stateMachineCache.put(orderId, newStatus);
        
        logger.info("Order {} transitioned from {} to {} due to event {}", orderId, currentStatus, newStatus, event);
        
        return newStatus;
    }

    @Override
    public boolean canProcessEvent(OrderStatus currentStatus, OrderEvent event) {
        if (currentStatus == null || event == null) {
            return false;
        }
        
        Map<OrderEvent, OrderStatus> validTransitions = transitionMap.get(currentStatus);
        return validTransitions != null && validTransitions.containsKey(event);
    }

    @Override
    public List<OrderEvent> getValidTransitions(OrderStatus currentStatus) {
        if (currentStatus == null) {
            return Collections.emptyList();
        }
        
        Map<OrderEvent, OrderStatus> validTransitions = transitionMap.get(currentStatus);
        if (validTransitions == null) {
            return Collections.emptyList();
        }
        
        return new ArrayList<>(validTransitions.keySet());
    }

    @Override
    @Transactional
    public void initializeStateMachine(Long orderId) {
        Order order = getOrderById(orderId);
        
        // Initialize with CREATED status if it's a new order
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.CREATED);
            orderRepository.save(order);
        }
        
        // Cache the current status
        stateMachineCache.put(orderId, order.getStatus());
        
        logger.info("State machine initialized for order {} with status {}", orderId, order.getStatus());
    }

    @Override
    public boolean resetStateMachine(Long orderId, OrderStatus status) {
        Order order = getOrderById(orderId);
        OrderStatus oldStatus = order.getStatus();
        
        // Update order status
        order.setStatus(status);
        orderRepository.save(order);
        
        // Update cache
        stateMachineCache.put(orderId, status);
        
        logger.warn("State machine for order {} was manually reset from {} to {}", orderId, oldStatus, status);
        
        return true;
    }

    @Override
    public OrderStatus getCurrentStatus(Long orderId) {
        // Try getting from cache first
        OrderStatus cachedStatus = stateMachineCache.get(orderId);
        if (cachedStatus != null) {
            return cachedStatus;
        }
        
        // If not in cache, get from database
        Order order = getOrderById(orderId);
        OrderStatus currentStatus = order.getStatus();
        
        // Update cache
        stateMachineCache.put(orderId, currentStatus);
        
        return currentStatus;
    }

    @Override
    public List<OrderStatus> getStatusHistory(Long orderId) {
        // TODO: Implement order status history tracking
        // This would typically require a separate table/entity to track status changes over time
        
        logger.warn("getStatusHistory not fully implemented yet, returning empty list");
        return Collections.emptyList();
    }
    
    /**
     * Validate if a transition from one status to another is valid given an event
     * 
     * @param fromStatus The current status
     * @param toStatus The target status
     * @param event The event triggering the transition
     * @return true if the transition is valid, false otherwise
     */
    public boolean validateTransition(OrderStatus fromStatus, OrderStatus toStatus, OrderEvent event) {
        if (fromStatus == null || toStatus == null || event == null) {
            return false;
        }
        
        Map<OrderEvent, OrderStatus> validTransitions = transitionMap.get(fromStatus);
        if (validTransitions == null) {
            return false;
        }
        
        OrderStatus expectedToStatus = validTransitions.get(event);
        return expectedToStatus == toStatus;
    }
    
    /**
     * Retrieves order by ID or throws an exception if not found
     * 
     * @param orderId The order ID to retrieve
     * @return The Order entity
     * @throws IllegalArgumentException if order is not found
     */
    private Order getOrderById(Long orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
    }
    
    // FIXME: The current implementation uses a simple in-memory cache which is not suitable for distributed systems
    // TODO: Consider using a distributed cache like Redis for production environments
    
    // FIXME: Add handling for previous state tracking when releasing from ON_HOLD or PROBLEM states
    // Currently defaults to CREATED which may not be correct in all cases
    
    // TODO: Add event logging for audit purposes
    
    // TODO: Add metrics collection for state machine transitions to monitor system health
}