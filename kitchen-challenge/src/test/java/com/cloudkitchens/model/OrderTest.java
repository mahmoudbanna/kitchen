package com.cloudkitchens.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    
    @Test
    void shouldCalculateExpiryTimeCorrectly() {
        Order order = new Order("test", "Pizza", Order.Temperature.hot, 120, 15.99);
        long placedAt = 1000L;
        
        // Ideal storage: 1 second per freshness unit
        assertEquals(121000L, order.getExpiryTime(placedAt, true));
        
        // Non-ideal storage: 2x degradation
        assertEquals(61000L, order.getExpiryTime(placedAt, false));
    }
    
    @Test
    void shouldDetectExpiredOrders() {
        Order order = new Order("test", "Pizza", Order.Temperature.hot, 10, 15.99);
        long placedAt = 1000L;
        
        // Not expired
        assertFalse(order.isExpired(5000L, placedAt, true));
        
        // Expired in ideal storage
        assertTrue(order.isExpired(15000L, placedAt, true));
        
        // Expired faster in non-ideal storage
        assertTrue(order.isExpired(8000L, placedAt, false));
    }
}
