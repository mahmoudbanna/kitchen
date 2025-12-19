package com.cloudkitchens.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActionTest {
    
    @Test
    void shouldCreatePlaceAction() {
        Action action = Action.place("order1", "heater");
        
        assertEquals("order1", action.getId());
        assertEquals("place", action.getAction());
        assertEquals("heater", action.getTarget());
        assertTrue(action.getTimestamp() > 0);
    }
    
    @Test
    void shouldCreateMoveAction() {
        Action action = Action.move("order1", "shelf");
        
        assertEquals("order1", action.getId());
        assertEquals("move", action.getAction());
        assertEquals("shelf", action.getTarget());
        assertTrue(action.getTimestamp() > 0);
    }
    
    @Test
    void shouldCreatePickupAction() {
        Action action = Action.pickup("order1", "cooler");
        
        assertEquals("order1", action.getId());
        assertEquals("pickup", action.getAction());
        assertEquals("cooler", action.getTarget());
        assertTrue(action.getTimestamp() > 0);
    }
    
    @Test
    void shouldCreateDiscardAction() {
        Action action = Action.discard("order1", "shelf");
        
        assertEquals("order1", action.getId());
        assertEquals("discard", action.getAction());
        assertEquals("shelf", action.getTarget());
        assertTrue(action.getTimestamp() > 0);
    }
}
