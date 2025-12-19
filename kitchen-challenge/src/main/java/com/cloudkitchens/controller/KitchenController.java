package com.cloudkitchens.controller;

import com.cloudkitchens.model.Action;
import com.cloudkitchens.model.Order;
import com.cloudkitchens.model.SimulationResult;
import com.cloudkitchens.service.ChallengeService;
import com.cloudkitchens.service.KitchenService;
import com.cloudkitchens.service.SimulationService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
public class KitchenController {
    private static final Logger log = LoggerFactory.getLogger(KitchenController.class);
    private final KitchenService kitchenService;
    private final ChallengeService challengeService;
    private final SimulationService simulationService;
    
    public KitchenController(KitchenService kitchenService, ChallengeService challengeService, 
                           SimulationService simulationService) {
        this.kitchenService = kitchenService;
        this.challengeService = challengeService;
        this.simulationService = simulationService;
    }
    
    /**
     * Places a new order in the kitchen.
     * 
     * @param order the order to place
     */
    @PostMapping("/orders")
    public void placeOrder(@RequestBody Order order) {
        kitchenService.placeOrder(order);
    }
    
    /**
     * Retrieves all orders.
     * 
     * @return list of all orders
     */
    @GetMapping("/orders")
    public List<Order> getAllOrders() {
        log.debug("GET /orders - retrieving all orders");
        return kitchenService.getAllOrders();
    }
    
    /**
     * Retrieves an order by its ID.
     * 
     * @param orderId the ID of the order to retrieve
     * @return the order if found, null otherwise
     */
    @GetMapping("/orders/{orderId}")
    public Order getOrder(@PathVariable String orderId) {
        log.debug("GET /orders/{} - retrieving order", orderId);
        return kitchenService.getOrder(orderId);
    }
    
    /**
     * Picks up an order from the kitchen.
     * 
     * @param orderId the ID of the order to pickup
     * @return true if pickup was successful, false otherwise
     */
    @DeleteMapping("/orders/{orderId}")
    public boolean pickupOrder(@PathVariable String orderId) {
        return kitchenService.pickupOrder(orderId);
    }
    
    /**
     * Retrieves all kitchen actions.
     * 
     * @return list of all actions performed in the kitchen
     */
    @GetMapping("/actions")
    public List<Action> getActions() {
        return kitchenService.getActions();
    }
    
    /**
     * Runs a complete kitchen simulation challenge.
     * Fetches orders, runs simulation, and submits results.
     * 
     * @param auth authentication token for API access
     * @param rate order processing rate (orders per second)
     * @param minPickup minimum pickup time in seconds
     * @param maxPickup maximum pickup time in seconds
     * @param seed optional seed for deterministic order generation
     * @return simulation result with orders, actions, and submission response
     */
    @PostMapping("/simulate")
    public CompletableFuture<SimulationResult> runChallenge(
            @RequestParam String auth,
            @RequestParam(defaultValue = "2") int rate,
            @RequestParam(defaultValue = "4") int minPickup,
            @RequestParam(defaultValue = "8") int maxPickup,
            @RequestParam(required = false) Long seed) {
        
        kitchenService.clearActions();
        
        try {
            var problem = challengeService.fetchProblem(auth, seed);
            log.info("Fetched {} orders (test-id: {})", problem.orders().size(), problem.testId());
            
            return simulationService.runSimulation(problem.orders(), rate, minPickup, maxPickup)
                .thenApply(v -> {
                    var actions = kitchenService.getActions();
                    var orders = kitchenService.getAllOrdersWithStatus();
                    log.info("Submitting {} actions", actions.size());
                    
                    try {
                        String submissionResult = challengeService.submitSolution(
                            auth, problem.testId(), actions,
                            1000000 / rate, // Convert to microseconds
                            minPickup * 1000000,
                            maxPickup * 1000000
                        );
                        return new SimulationResult(submissionResult, orders, actions);
                    } catch (Exception e) {
                        log.error("Failed to submit solution: {}", e.getMessage());
                        return new SimulationResult("Submission failed: " + e.getMessage(), orders, actions);
                    }
                });
        } catch (Exception e) {
            log.error("Failed to fetch problem: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                new SimulationResult("Failed to fetch problem: " + e.getMessage(), List.of(), List.of())
            );
        }
    }
}
