package com.cloudkitchens.service;

import com.cloudkitchens.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ConcurrencyTest {
    
    @Autowired
    private KitchenService kitchenService;
    
    @BeforeEach
    void setUp() {
        kitchenService.reset();
    }
    
    @Test
    void shouldHandleConcurrentOrderPlacement() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(20);
        AtomicInteger successCount = new AtomicInteger(0);
        
        // Place 20 orders concurrently
        for (int i = 0; i < 20; i++) {
            final int orderId = i;
            executor.submit(() -> {
                try {
                    Order order = new Order("concurrent" + orderId, "Item", Order.Temperature.hot, 120, 10.99);
                    kitchenService.placeOrder(order);
                    successCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        
        assertEquals(20, successCount.get());
        // 20 hot orders: 6 in heater + 12 on shelf + 2 discarded = 20 PLACE + 2 DISCARD = 22 actions
        assertEquals(22, kitchenService.getActions().size());
    }
    
    @Test
    void shouldHandleConcurrentPickups() throws InterruptedException {
        
        // Place orders first
        for (int i = 0; i < 10; i++) {
            Order order = new Order("pickup" + i, "Item", Order.Temperature.hot, 120, 10.99);
            kitchenService.placeOrder(order);
        }
        
        ExecutorService executor = Executors.newFixedThreadPool(5);
        CountDownLatch latch = new CountDownLatch(10);
        AtomicInteger successCount = new AtomicInteger(0);
        
        // Pickup orders concurrently
        for (int i = 0; i < 10; i++) {
            final int orderId = i;
            executor.submit(() -> {
                try {
                    if (kitchenService.pickupOrder("pickup" + orderId)) {
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        
        assertEquals(10, successCount.get());
    }
    
    @Test
    void shouldHandleMixedConcurrentOperations() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(30);
        
        // Mix of place and pickup operations
        for (int i = 0; i < 20; i++) {
            final int orderId = i;
            executor.submit(() -> {
                try {
                    Order order = new Order("mixed" + orderId, "Item", Order.Temperature.hot, 120, 10.99);
                    kitchenService.placeOrder(order);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        for (int i = 0; i < 10; i++) {
            final int orderId = i;
            executor.submit(() -> {
                try {
                    // Small delay to ensure some orders are placed first
                    Thread.sleep(10);
                    kitchenService.pickupOrder("mixed" + orderId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Should have actions for all operations without errors
        assertFalse(kitchenService.getActions().isEmpty());
    }
}
