package com.cloudkitchens.service;

import com.cloudkitchens.model.Action;
import com.cloudkitchens.model.Order;
import com.cloudkitchens.model.OrderWithStatus;
import com.cloudkitchens.model.StoredOrder;
import com.cloudkitchens.entity.ActionEntity;
import com.cloudkitchens.entity.OrderEntity;
import com.cloudkitchens.entity.StoredOrderEntity;
import com.cloudkitchens.repository.ActionRepository;
import com.cloudkitchens.repository.OrderRepository;
import com.cloudkitchens.repository.StoredOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Kitchen service managing food order storage and fulfillment.
 * Implements placement logic, capacity management, and order lifecycle tracking.
 */
@Service
public class KitchenService {
    private static final Logger log = LoggerFactory.getLogger(KitchenService.class);
    
    // In-memory storage for fast access
    private final Map<String, StoredOrder> orders = new ConcurrentHashMap<>();
    private final Map<String, List<String>> storage = new ConcurrentHashMap<>();
    private final List<Action> actions = Collections.synchronizedList(new ArrayList<>());
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    
    // Database repositories for persistence
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private StoredOrderRepository storedOrderRepository;
    
    @Autowired
    private ActionRepository actionRepository;
    
    public KitchenService() {
        // Initialize storage locations with capacity limits
        storage.put("heater", Collections.synchronizedList(new ArrayList<>()));   // 6 hot orders
        storage.put("cooler", Collections.synchronizedList(new ArrayList<>()));   // 6 cold orders  
        storage.put("shelf", Collections.synchronizedList(new ArrayList<>()));    // 12 room temp orders
    }
    
    /**
     * Places order using optimal storage strategy:
     * 1. Try ideal temperature location first
     * 2. Use shelf if ideal location full
     * 3. Move existing orders from shelf to make room
     * 4. Discard oldest shelf order as last resort
     */
    public void placeOrder(Order order) {
        lock.writeLock().lock();
        try {
            String targetLocation = determineLocation(order);
            
            if (!hasCapacity(targetLocation)) {
                if (hasCapacity("shelf")) {
                    targetLocation = "shelf";
                } else {
                    // Shelf is full, try to move existing orders to their ideal locations first
                    if (!tryMoveOrderFromShelf()) {
                        // No orders could be moved, discard oldest order from shelf
                        discardOldestFromShelf();
                    }
                    // After making room, place on shelf
                    targetLocation = "shelf";
                }
            }
            
            long now = System.currentTimeMillis();
            StoredOrder storedOrder = new StoredOrder(order, now, targetLocation);
            orders.put(order.getId(), storedOrder);
            storage.get(targetLocation).add(order.getId());
            
            // Save Order to database
            OrderEntity entity = new OrderEntity(order.getId(), order.getName(), 
                                               convertTemperature(order.getTemperature()), 
                                               order.getFreshness(), order.getPrice());
            orderRepository.save(entity);
            
            // Save StoredOrder to database
            StoredOrderEntity storedEntity = new StoredOrderEntity(order.getId(), now, targetLocation);
            storedOrderRepository.save(storedEntity);
            
            Action action = Action.place(order.getId(), targetLocation);
            actions.add(action);
            actionRepository.save(new ActionEntity(action.getTimestamp(), action.getId(), action.getAction(), action.getTarget()));
            
            log.info("[{}] PLACE {} in {}", now, order.getId(), targetLocation);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Retrieves an order by its ID from the database.
     * 
     * @param orderId the ID of the order to retrieve
     * @return the order if found, null otherwise
     */
    public Order getOrder(String orderId) {
        return orderRepository.findById(orderId)
            .map(entity -> new Order(entity.getId(), entity.getName(), 
                                   convertTemperature(entity.getTemperature()), 
                                   entity.getFreshnessDuration(), entity.getPrice()))
            .orElse(null);
    }
    
    /**
     * Retrieves all orders from the database.
     * 
     * @return list of all orders
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll().stream()
            .map(entity -> new Order(entity.getId(), entity.getName(), 
                                   convertTemperature(entity.getTemperature()), 
                                   entity.getFreshnessDuration(), entity.getPrice()))
            .toList();
    }
    
    /**
     * Retrieves all orders with their current status and location.
     * 
     * @return list of orders with status information
     */
    public List<OrderWithStatus> getAllOrdersWithStatus() {
        lock.readLock().lock();
        try {
            List<OrderWithStatus> result = new ArrayList<>();
            for (StoredOrder storedOrder : orders.values()) {
                String status = storedOrder.isExpired() ? "EXPIRED" : "PLACED";
                result.add(new OrderWithStatus(storedOrder.getOrder().getId(), storedOrder.getOrder().getName(), 
                                             storedOrder.getOrder().getTemperature(), 
                                             storedOrder.getOrder().getFreshness(), storedOrder.getOrder().getPrice(), 
                                             status, storedOrder.getLocation()));
            }
            return result;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Picks up an order from storage if it exists and is not expired.
     * 
     * @param orderId the ID of the order to pickup
     * @return true if pickup was successful, false otherwise
     */
    public boolean pickupOrder(String orderId) {
        lock.writeLock().lock();
        try {
            StoredOrder storedOrder = orders.get(orderId);
            if (storedOrder == null) return false;
            
            if (storedOrder.isExpired()) {
                discardOrder(orderId);
                return false;
            }
            
            orders.remove(orderId);
            storage.get(storedOrder.getLocation()).remove(orderId);
            
            // Remove from database
            storedOrderRepository.deleteByOrderId(orderId);
            
            Action action = Action.pickup(orderId, storedOrder.getLocation());
            actions.add(action);
            actionRepository.save(new ActionEntity(action.getTimestamp(), action.getId(), action.getAction(), action.getTarget()));
            
            long now = System.currentTimeMillis();
            log.info("[{}] PICKUP {} from {}", now, orderId, storedOrder.getLocation());
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Retrieves all kitchen actions from the database.
     * 
     * @return list of all actions performed in the kitchen
     */
    public List<Action> getActions() {
        return new ArrayList<>(actions);
    }
    
    /**
     * Resets the kitchen state by clearing all orders, actions, and storage.
     */
    public void reset() {
        lock.writeLock().lock();
        try {
            orders.clear();
            actions.clear();
            storage.get("heater").clear();
            storage.get("cooler").clear();
            storage.get("shelf").clear();
            
            // Clear database
            orderRepository.deleteAll();
            storedOrderRepository.deleteAll();
            actionRepository.deleteAll();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Clears all actions from memory and database.
     */
    public void clearActions() {
        lock.writeLock().lock();
        try {
            actions.clear();
            actionRepository.deleteAll();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Determines ideal storage location based on order temperature
    private String determineLocation(Order order) {
        return switch (order.getTemperature()) {
            case hot -> "heater";
            case cold -> "cooler";
            default -> "shelf";
        };
    }
    
    // Checks if location has available capacity (heater/cooler: 6, shelf: 12)
    private boolean hasCapacity(String location) {
        return switch (location) {
            case "heater", "cooler" -> storage.get(location).size() < 6;
            case "shelf" -> storage.get(location).size() < 12;
            default -> false;
        };
    }
    
    
    private void moveOrder(String orderId, String newLocation) {
        StoredOrder storedOrder = orders.get(orderId);
        storage.get(storedOrder.getLocation()).remove(orderId);
        storage.get(newLocation).add(orderId);
        
        StoredOrder updatedOrder = new StoredOrder(storedOrder.getOrder(), storedOrder.getPlacedAt(), newLocation);
        orders.put(orderId, updatedOrder);
        
        // Update database
        StoredOrderEntity stored = storedOrderRepository.findByOrderId(orderId);
        if (stored != null) {
            stored.setLocation(newLocation);
            storedOrderRepository.save(stored);
        }
        
        Action action = Action.move(orderId, newLocation);
        actions.add(action);
        actionRepository.save(new ActionEntity(action.getTimestamp(), action.getId(), action.getAction(), action.getTarget()));
        
        long now = System.currentTimeMillis();
        log.info("[{}] MOVE {} to {}", now, orderId, newLocation);
    }
    
    private void discardOrder(String orderId) {
        StoredOrder storedOrder = orders.get(orderId);
        if (storedOrder != null) {
            orders.remove(orderId);
            storage.get(storedOrder.getLocation()).remove(orderId);
            
            // Remove from database
            storedOrderRepository.deleteByOrderId(orderId);
            
            Action action = Action.discard(orderId, storedOrder.getLocation());
            actions.add(action);
            actionRepository.save(new ActionEntity(action.getTimestamp(), action.getId(), action.getAction(), action.getTarget()));
            
            long now = System.currentTimeMillis();
            log.info("[{}] DISCARD {} from {}", now, orderId, storedOrder.getLocation());
        }
    }
    
    private void discardOldestFromShelf() {
        List<String> shelfOrders = storage.get("shelf");
        if (!shelfOrders.isEmpty()) {
            String oldestOrderId = shelfOrders.get(0); // First in, first out
            discardOrder(oldestOrderId);
        }
    }
    
    private boolean tryMoveOrderFromShelf() {
        List<String> shelfOrders = new ArrayList<>(storage.get("shelf"));
        for (String orderId : shelfOrders) {
            StoredOrder storedOrder = orders.get(orderId);
            if (storedOrder != null) {
                String idealLocation = storedOrder.getIdealLocation();
                if (!"shelf".equals(idealLocation) && hasCapacity(idealLocation)) {
                    moveOrder(orderId, idealLocation);
                    return true; // Successfully moved an order
                }
            }
        }
        return false; // No orders could be moved
    }
    
    private Order.Temperature convertTemperature(OrderEntity.Temperature entityTemp) {
        return switch (entityTemp) {
            case hot -> Order.Temperature.hot;
            case cold -> Order.Temperature.cold;
            case room -> Order.Temperature.room;
        };
    }
    
    private OrderEntity.Temperature convertTemperature(Order.Temperature orderTemp) {
        return switch (orderTemp) {
            case hot -> OrderEntity.Temperature.hot;
            case cold -> OrderEntity.Temperature.cold;
            case room -> OrderEntity.Temperature.room;
        };
    }
}
