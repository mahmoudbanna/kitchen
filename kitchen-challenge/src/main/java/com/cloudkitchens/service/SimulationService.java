package com.cloudkitchens.service;

import com.cloudkitchens.model.Order;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class SimulationService {
    private final KitchenService kitchenService;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
    
    public SimulationService(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }
    
    public CompletableFuture<Void> runSimulation(List<Order> orders, int ordersPerSecond, 
                                                int minPickupSeconds, int maxPickupSeconds) {
        CompletableFuture<Void> completion = new CompletableFuture<>();
        Random random = new Random();
        int delayMs = 1000 / ordersPerSecond;
        
        scheduleOrders(orders, 0, delayMs, minPickupSeconds, maxPickupSeconds, random, completion);
        return completion;
    }
    
    private void scheduleOrders(List<Order> orders, int index, int delayMs, 
                               int minPickup, int maxPickup, Random random, 
                               CompletableFuture<Void> completion) {
        if (index >= orders.size()) {
            // Wait for all pickups to complete
            scheduler.schedule(() -> completion.complete(null), maxPickup + 1, TimeUnit.SECONDS);
            return;
        }
        
        Order order = orders.get(index);
        kitchenService.placeOrder(order);
        
        // Schedule pickup
        int pickupDelay = minPickup + random.nextInt(maxPickup - minPickup + 1);
        scheduler.schedule(() -> kitchenService.pickupOrder(order.getId()), 
                          pickupDelay, TimeUnit.SECONDS);
        
        // Schedule next order
        scheduler.schedule(() -> scheduleOrders(orders, index + 1, delayMs, minPickup, 
                                              maxPickup, random, completion), 
                          delayMs, TimeUnit.MILLISECONDS);
    }
}
