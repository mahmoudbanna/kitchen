package com.cloudkitchens.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StoredOrderTest {
    
    @Test
    void shouldIdentifyIdealStorage() {
        Order hotOrder = new Order("hot1", "Pizza", Order.Temperature.hot, 120, 15.99);
        Order coldOrder = new Order("cold1", "Salad", Order.Temperature.cold, 300, 12.50);
        Order roomOrder = new Order("room1", "Bread", Order.Temperature.room, 600, 8.75);
        
        StoredOrder hotInHeater = new StoredOrder(hotOrder, 1000L, "heater");
        StoredOrder hotOnShelf = new StoredOrder(hotOrder, 1000L, "shelf");
        StoredOrder coldInCooler = new StoredOrder(coldOrder, 1000L, "cooler");
        StoredOrder roomOnShelf = new StoredOrder(roomOrder, 1000L, "shelf");
        
        assertTrue(hotInHeater.isIdealStorage());
        assertFalse(hotOnShelf.isIdealStorage());
        assertTrue(coldInCooler.isIdealStorage());
        assertTrue(roomOnShelf.isIdealStorage());
    }
    
    @Test
    void shouldGetCorrectIdealLocation() {
        Order hotOrder = new Order("hot1", "Pizza", Order.Temperature.hot, 120, 15.99);
        Order coldOrder = new Order("cold1", "Salad", Order.Temperature.cold, 300, 12.50);
        Order roomOrder = new Order("room1", "Bread", Order.Temperature.room, 600, 8.75);
        
        StoredOrder hotStored = new StoredOrder(hotOrder, 1000L, "shelf");
        StoredOrder coldStored = new StoredOrder(coldOrder, 1000L, "shelf");
        StoredOrder roomStored = new StoredOrder(roomOrder, 1000L, "heater");
        
        assertEquals("heater", hotStored.getIdealLocation());
        assertEquals("cooler", coldStored.getIdealLocation());
        assertEquals("shelf", roomStored.getIdealLocation());
    }
}
