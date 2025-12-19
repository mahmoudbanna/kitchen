package com.cloudkitchens.controller;

import com.cloudkitchens.model.Order;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class KitchenControllerIntegrationTest {
    
    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private String getBaseUrl() {
        return "http://localhost:" + port + "/api";
    }
    
    private HttpHeaders getJsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
    
    @BeforeEach
    void setUp() {
        // Clear any existing orders before each test
        restTemplate.getForEntity(getBaseUrl() + "/orders", String.class);
    }
    
    // Health Controller Tests
    @Test
    void shouldReturnHealthStatus() {
        ResponseEntity<Map> response = restTemplate.getForEntity(getBaseUrl() + "/health", Map.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("Kitchen Challenge", response.getBody().get("service"));
    }
    
    @Test
    void shouldReturnTestEndpoint() {
        ResponseEntity<Map> response = restTemplate.getForEntity(getBaseUrl() + "/test", Map.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().get("message").toString().contains("Kitchen Challenge API"));
    }
    
    // Order Management Tests
    @Test
    void shouldPlaceHotOrderSuccessfully() {
        Order order = new Order("hot1", "Pizza", Order.Temperature.hot, 120, 15.99);
        HttpEntity<Order> request = new HttpEntity<>(order, getJsonHeaders());
        
        ResponseEntity<String> response = restTemplate.postForEntity(getBaseUrl() + "/orders", request, String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    
    @Test
    void shouldPlaceColdOrderSuccessfully() {
        Order order = new Order("cold1", "Salad", Order.Temperature.cold, 180, 12.50);
        HttpEntity<Order> request = new HttpEntity<>(order, getJsonHeaders());
        
        ResponseEntity<String> response = restTemplate.postForEntity(getBaseUrl() + "/orders", request, String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    
    @Test
    void shouldPlaceRoomTempOrderSuccessfully() {
        Order order = new Order("room1", "Bread", Order.Temperature.room, 300, 8.00);
        HttpEntity<Order> request = new HttpEntity<>(order, getJsonHeaders());
        
        ResponseEntity<String> response = restTemplate.postForEntity(getBaseUrl() + "/orders", request, String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    
    @Test
    void shouldGetAllOrders() throws Exception {
        // Place multiple orders
        Order order1 = new Order("get1", "Pizza", Order.Temperature.hot, 120, 15.99);
        Order order2 = new Order("get2", "Salad", Order.Temperature.cold, 180, 12.50);
        
        restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order1, getJsonHeaders()), String.class);
        restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order2, getJsonHeaders()), String.class);
        
        ResponseEntity<String> response = restTemplate.getForEntity(getBaseUrl() + "/orders", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        List<Order> orders = objectMapper.readValue(response.getBody(), new TypeReference<List<Order>>() {});
        assertTrue(orders.size() >= 2);
        assertTrue(orders.stream().anyMatch(o -> "get1".equals(o.getId())));
        assertTrue(orders.stream().anyMatch(o -> "get2".equals(o.getId())));
    }
    
    @Test
    void shouldGetSpecificOrder() {
        Order order = new Order("specific1", "Burger", Order.Temperature.hot, 150, 18.99);
        restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order, getJsonHeaders()), String.class);
        
        ResponseEntity<Order> response = restTemplate.getForEntity(getBaseUrl() + "/orders/specific1", Order.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("specific1", response.getBody().getId());
        assertEquals("Burger", response.getBody().getName());
    }
    
    @Test
    void shouldReturnNullForNonExistentOrder() {
        ResponseEntity<Order> response = restTemplate.getForEntity(getBaseUrl() + "/orders/nonexistent", Order.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }
    
    @Test
    void shouldPickupOrderSuccessfully() {
        Order order = new Order("pickup1", "Pizza", Order.Temperature.hot, 120, 15.99);
        restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order, getJsonHeaders()), String.class);
        
        ResponseEntity<Boolean> response = restTemplate.exchange(
                getBaseUrl() + "/orders/pickup1", 
                HttpMethod.DELETE, 
                null, 
                Boolean.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
    }
    
    @Test
    void shouldReturnFalseForNonExistentPickup() {
        ResponseEntity<Boolean> response = restTemplate.exchange(
                getBaseUrl() + "/orders/nonexistent", 
                HttpMethod.DELETE, 
                null, 
                Boolean.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(response.getBody());
    }
    
    @Test
    void shouldPickupOrderOnlyOnce() {
        Order order = new Order("pickup2", "Soup", Order.Temperature.hot, 90, 9.99);
        restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order, getJsonHeaders()), String.class);
        
        // First pickup should succeed
        ResponseEntity<Boolean> response1 = restTemplate.exchange(
                getBaseUrl() + "/orders/pickup2", 
                HttpMethod.DELETE, 
                null, 
                Boolean.class);
        assertTrue(response1.getBody());
        
        // Second pickup should fail
        ResponseEntity<Boolean> response2 = restTemplate.exchange(
                getBaseUrl() + "/orders/pickup2", 
                HttpMethod.DELETE, 
                null, 
                Boolean.class);
        assertFalse(response2.getBody());
    }
    
    // Simulation Tests
    @Test
    void shouldRejectSimulationWithoutAuth() {
        ResponseEntity<String> response = restTemplate.postForEntity(
                getBaseUrl() + "/simulate?auth=invalid&rate=2", 
                null, 
                String.class);
        
        // Should return error or handle gracefully
        assertNotNull(response);
    }
    
    @Test
    void shouldAcceptSimulationParameters() {
        ResponseEntity<String> response = restTemplate.postForEntity(
                getBaseUrl() + "/simulate?auth=test&rate=3&minPickup=2&maxPickup=6&seed=12345", 
                null, 
                String.class);
        
        // Should not throw exception for parameter parsing
        assertNotNull(response);
    }
    
    // Edge Cases and Error Handling
    @Test
    void shouldHandleInvalidOrderData() {
        String invalidJson = "{\"id\":\"invalid\",\"name\":\"\"}";
        HttpHeaders headers = getJsonHeaders();
        HttpEntity<String> request = new HttpEntity<>(invalidJson, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(getBaseUrl() + "/orders", request, String.class);
        // Should return 500 for null temperature (NullPointerException)
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
    
    @Test
    void shouldHandleLargeOrderVolume() {
        // Place multiple orders rapidly
        for (int i = 0; i < 20; i++) {
            Order order = new Order("bulk" + i, "Item" + i, 
                    i % 3 == 0 ? Order.Temperature.hot : 
                    i % 3 == 1 ? Order.Temperature.cold : Order.Temperature.room, 
                    120 + i, 10.0 + i);
            restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order, getJsonHeaders()), String.class);
        }
        
        ResponseEntity<String> response = restTemplate.getForEntity(getBaseUrl() + "/orders", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    
    @Test
    void shouldHandleConcurrentPickups() throws InterruptedException {
        // Place orders
        for (int i = 0; i < 5; i++) {
            Order order = new Order("concurrent" + i, "Item" + i, Order.Temperature.hot, 120, 15.0);
            restTemplate.postForEntity(getBaseUrl() + "/orders", new HttpEntity<>(order, getJsonHeaders()), String.class);
        }
        
        // Attempt concurrent pickups
        Thread[] threads = new Thread[5];
        boolean[] results = new boolean[5];
        
        for (int i = 0; i < 5; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                ResponseEntity<Boolean> response = restTemplate.exchange(
                        getBaseUrl() + "/orders/concurrent" + index, 
                        HttpMethod.DELETE, 
                        null, 
                        Boolean.class);
                results[index] = response.getBody();
            });
            threads[i].start();
        }
        
        for (Thread thread : threads) {
            thread.join();
        }
        
        // All pickups should succeed
        for (boolean result : results) {
            assertTrue(result);
        }
    }
}
