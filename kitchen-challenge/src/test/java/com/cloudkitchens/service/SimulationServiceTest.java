package com.cloudkitchens.service;

import com.cloudkitchens.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class SimulationServiceTest {
    
    @Autowired
    private SimulationService simulationService;
    
    @Autowired
    private KitchenService kitchenService;
    
    @BeforeEach
    void setUp() {
        kitchenService.reset();
    }
    
    @Test
    void shouldRunSimulationWithOrders() throws Exception {
        List<Order> orders = List.of(
            new Order("sim1", "Pizza", Order.Temperature.hot, 120, 15.99),
            new Order("sim2", "Salad", Order.Temperature.cold, 300, 12.50)
        );
        
        CompletableFuture<Void> future = simulationService.runSimulation(orders, 10, 1, 2);
        
        // Wait for simulation to complete
        future.get(5, TimeUnit.SECONDS);
        
        var actions = kitchenService.getActions();
        assertFalse(actions.isEmpty());
        assertTrue(actions.stream().anyMatch(a -> "place".equals(a.getAction())));
    }
}
