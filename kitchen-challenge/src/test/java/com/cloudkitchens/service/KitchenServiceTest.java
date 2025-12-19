package com.cloudkitchens.service;

import com.cloudkitchens.model.Order;
import com.cloudkitchens.model.OrderWithStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class KitchenServiceTest {
    
    @Autowired
    private KitchenService kitchenService;
    
    @BeforeEach
    void setUp() {
        kitchenService.reset();
    }
    
    // Order Placement Tests
    @Test
    void shouldPlaceHotOrderInHeater() {
        Order order = new Order("hot1", "Pizza", Order.Temperature.hot, 120, 15.99);
        
        kitchenService.placeOrder(order);
        
        var actions = kitchenService.getActions();
        assertEquals(1, actions.size());
        assertEquals("place", actions.get(0).getAction());
        assertEquals("heater", actions.get(0).getTarget());
    }
    
    @Test
    void shouldPlaceColdOrderInCooler() {
        Order order = new Order("cold1", "Salad", Order.Temperature.cold, 300, 12.50);
        
        kitchenService.placeOrder(order);
        
        var actions = kitchenService.getActions();
        assertEquals(1, actions.size());
        assertEquals("place", actions.get(0).getAction());
        assertEquals("cooler", actions.get(0).getTarget());
    }
    
    @Test
    void shouldPlaceRoomOrderOnShelf() {
        Order order = new Order("room1", "Bread", Order.Temperature.room, 600, 8.75);
        
        kitchenService.placeOrder(order);
        
        var actions = kitchenService.getActions();
        assertEquals(1, actions.size());
        assertEquals("place", actions.get(0).getAction());
        assertEquals("shelf", actions.get(0).getTarget());
    }
    
    @Test
    void shouldMoveToShelfWhenIdealStorageFull() {
        // Fill heater (6 capacity)
        for (int i = 1; i <= 6; i++) {
            kitchenService.placeOrder(new Order("hot" + i, "Pizza", Order.Temperature.hot, 120, 15.99));
        }
        
        // 7th hot order should go to shelf
        kitchenService.placeOrder(new Order("hot7", "Pizza", Order.Temperature.hot, 120, 15.99));
        
        var actions = kitchenService.getActions();
        assertEquals(7, actions.size());
        assertEquals("shelf", actions.get(6).getTarget());
    }
    
    @Test
    void shouldDiscardWhenShelfFull() {
        // Fill all storage: 6 heater + 6 cooler + 12 shelf = 24 orders
        for (int i = 1; i <= 6; i++) {
            kitchenService.placeOrder(new Order("hot" + i, "Pizza", Order.Temperature.hot, 120, 15.99));
            kitchenService.placeOrder(new Order("cold" + i, "Salad", Order.Temperature.cold, 300, 12.50));
        }
        for (int i = 1; i <= 12; i++) {
            kitchenService.placeOrder(new Order("room" + i, "Bread", Order.Temperature.room, 600, 8.75));
        }
        
        // This should trigger discard
        kitchenService.placeOrder(new Order("overflow", "Soup", Order.Temperature.hot, 60, 9.99));
        
        var actions = kitchenService.getActions();
        assertTrue(actions.stream().anyMatch(a -> "discard".equals(a.getAction())));
    }
    
    @Test
    void shouldMoveOrderFromShelfBeforeDiscard() {
        // Fill heater capacity (6)
        for (int i = 1; i <= 6; i++) {
            kitchenService.placeOrder(new Order("hot" + i, "Pizza", Order.Temperature.hot, 120, 15.99));
        }
        
        // Place hot order on shelf (heater full)
        kitchenService.placeOrder(new Order("hot_shelf", "Hot Soup", Order.Temperature.hot, 120, 15.99));
        
        // Pickup one hot order to free heater space
        kitchenService.pickupOrder("hot1");
        
        // Fill shelf to near capacity
        for (int i = 1; i <= 11; i++) {
            kitchenService.placeOrder(new Order("room" + i, "Bread", Order.Temperature.room, 600, 8.75));
        }
        
        // This should trigger optimization and move hot_shelf to heater
        kitchenService.placeOrder(new Order("room12", "Last Bread", Order.Temperature.room, 600, 8.75));
        
        var actions = kitchenService.getActions();
        assertTrue(actions.stream().anyMatch(a -> "move".equals(a.getAction())), 
                  "Should have moved hot order from shelf to heater");
    }
    
    // Order Pickup Tests
    @Test
    void shouldPickupOrderSuccessfully() {
        Order order = new Order("pickup1", "Pizza", Order.Temperature.hot, 120, 15.99);
        kitchenService.placeOrder(order);
        
        boolean result = kitchenService.pickupOrder("pickup1");
        
        assertTrue(result);
        var actions = kitchenService.getActions();
        assertEquals(2, actions.size());
        assertEquals("pickup", actions.get(1).getAction());
    }
    
    @Test
    void shouldReturnFalseForNonExistentOrder() {
        boolean result = kitchenService.pickupOrder("nonexistent");
        assertFalse(result);
    }
    
    @Test
    void shouldDiscardExpiredOrderOnPickup() throws InterruptedException {
        // Create order with very short freshness (1 second)
        Order order = new Order("expired", "Fast Food", Order.Temperature.hot, 1, 10.00);
        kitchenService.placeOrder(order);
        
        // Wait for order to expire
        Thread.sleep(1100);
        
        boolean result = kitchenService.pickupOrder("expired");
        
        assertFalse(result);
        var actions = kitchenService.getActions();
        assertTrue(actions.stream().anyMatch(a -> "discard".equals(a.getAction())));
    }
    
    // Order Retrieval Tests
    @Test
    void shouldGetOrderById() {
        Order order = new Order("test1", "Pizza", Order.Temperature.hot, 120, 15.99);
        kitchenService.placeOrder(order);
        
        Order retrieved = kitchenService.getOrder("test1");
        
        assertNotNull(retrieved);
        assertEquals("test1", retrieved.getId());
        assertEquals("Pizza", retrieved.getName());
        assertEquals(Order.Temperature.hot, retrieved.getTemperature());
        assertEquals(15.99, retrieved.getPrice());
    }
    
    @Test
    void shouldReturnNullForNonExistentOrder() {
        Order retrieved = kitchenService.getOrder("nonexistent");
        assertNull(retrieved);
    }
    
    @Test
    void shouldGetAllOrders() {
        Order order1 = new Order("test1", "Pizza", Order.Temperature.hot, 120, 15.99);
        Order order2 = new Order("test2", "Salad", Order.Temperature.cold, 60, 8.50);
        
        kitchenService.placeOrder(order1);
        kitchenService.placeOrder(order2);
        
        List<Order> orders = kitchenService.getAllOrders();
        
        assertEquals(2, orders.size());
        assertTrue(orders.stream().anyMatch(o -> "test1".equals(o.getId())));
        assertTrue(orders.stream().anyMatch(o -> "test2".equals(o.getId())));
    }
    
    @Test
    void shouldGetAllOrdersWithStatus() {
        Order order = new Order("status1", "Pizza", Order.Temperature.hot, 120, 15.99);
        kitchenService.placeOrder(order);
        
        List<OrderWithStatus> ordersWithStatus = kitchenService.getAllOrdersWithStatus();
        
        assertEquals(1, ordersWithStatus.size());
        OrderWithStatus status = ordersWithStatus.get(0);
        assertEquals("status1", status.getId());
        assertEquals("PLACED", status.getStatus());
        assertEquals("heater", status.getLocation());
    }
    
    @Test
    void shouldReturnEmptyListWhenNoOrders() {
        List<Order> orders = kitchenService.getAllOrders();
        assertNotNull(orders);
        assertTrue(orders.isEmpty());
        
        List<OrderWithStatus> ordersWithStatus = kitchenService.getAllOrdersWithStatus();
        assertNotNull(ordersWithStatus);
        assertTrue(ordersWithStatus.isEmpty());
    }
    
    // Action Tests
    @Test
    void shouldClearActions() {
        Order order = new Order("clear1", "Pizza", Order.Temperature.hot, 120, 15.99);
        kitchenService.placeOrder(order);
        
        assertEquals(1, kitchenService.getActions().size());
        
        kitchenService.clearActions();
        
        assertEquals(0, kitchenService.getActions().size());
    }
    
    @Test
    void shouldResetKitchenState() {
        Order order = new Order("reset1", "Pizza", Order.Temperature.hot, 120, 15.99);
        kitchenService.placeOrder(order);
        
        assertFalse(kitchenService.getAllOrders().isEmpty());
        assertFalse(kitchenService.getActions().isEmpty());
        
        kitchenService.reset();
        
        assertTrue(kitchenService.getAllOrders().isEmpty());
        assertTrue(kitchenService.getActions().isEmpty());
    }
}
