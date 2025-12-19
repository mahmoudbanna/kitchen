package com.cloudkitchens.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderWithStatusTest {
    
    @Test
    void shouldCreateOrderWithStatus() {
        OrderWithStatus orderStatus = new OrderWithStatus(
            "order1", "Pizza", Order.Temperature.hot, 120, 15.99, "PLACED", "heater"
        );
        
        assertEquals("order1", orderStatus.getId());
        assertEquals("Pizza", orderStatus.getName());
        assertEquals(Order.Temperature.hot, orderStatus.getTemperature());
        assertEquals(120, orderStatus.getFreshnessDuration());
        assertEquals(15.99, orderStatus.getPrice());
        assertEquals("PLACED", orderStatus.getStatus());
        assertEquals("heater", orderStatus.getLocation());
    }
}
