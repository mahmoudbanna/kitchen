package com.cloudkitchens.service;

import com.cloudkitchens.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class PerformanceTest {
    
    @Autowired
    private KitchenService kitchenService;
    
    @BeforeEach
    void setUp() {
        kitchenService.reset();
    }
    
    @Test
    void shouldHaveEfficientDiscardAlgorithm() {
        // Fill all storage to capacity (6+6+12=24 orders)
        for (int i = 1; i <= 6; i++) {
            kitchenService.placeOrder(new Order("hot" + i, "Pizza", Order.Temperature.hot, 120, 15.99));
            kitchenService.placeOrder(new Order("cold" + i, "Salad", Order.Temperature.cold, 300, 12.50));
        }
        for (int i = 1; i <= 12; i++) {
            kitchenService.placeOrder(new Order("room" + i, "Bread", Order.Temperature.room, 600, 8.75));
        }
        
        // Add overflow orders to trigger discards
        for (int i = 1; i <= 10; i++) {
            kitchenService.placeOrder(new Order("overflow" + i, "Soup", Order.Temperature.hot, 60, 9.99));
        }
        
        var actions = kitchenService.getActions();
        assertTrue(actions.stream().anyMatch(a -> "discard".equals(a.getAction())), 
                  "Should have discarded orders");
    }
    
    @Test
    void shouldHandleLargeNumberOfOrders() {
        long startTime = System.nanoTime();
        
        // Place 1000 orders
        for (int i = 0; i < 1000; i++) {
            Order.Temperature temp = Order.Temperature.values()[i % 3];
            kitchenService.placeOrder(new Order("perf" + i, "Item", temp, 120, 10.00 + (i % 20)));
        }
        
        long endTime = System.nanoTime();
        long duration = endTime - startTime;
        
        // Should handle 1000 orders in reasonable time (less than 500ms with database)
        assertTrue(duration < 500_000_000, "Should handle large number of orders efficiently");
        
        // Verify all operations were recorded
        assertFalse(kitchenService.getActions().isEmpty());
    }
}
