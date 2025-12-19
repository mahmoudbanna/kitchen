package com.cloudkitchens.repository;

import com.cloudkitchens.entity.OrderEntity;
import com.cloudkitchens.entity.StoredOrderEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@Transactional
class StoredOrderRepositoryTest {

    @Autowired
    private StoredOrderRepository storedOrderRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    private OrderEntity testOrder;
    private StoredOrderEntity testStoredOrder;

    @BeforeEach
    void setUp() {
        storedOrderRepository.deleteAll();
        orderRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
        
        testOrder = new OrderEntity("stored1", "Pizza", OrderEntity.Temperature.hot, 120, 15.99);
        testOrder.setLocation("heater");
        orderRepository.save(testOrder);
        entityManager.flush();
        
        testStoredOrder = new StoredOrderEntity("stored1", System.currentTimeMillis(), "heater");
    }

    @Test
    void shouldSaveAndFindStoredOrder() {
        StoredOrderEntity saved = storedOrderRepository.save(testStoredOrder);
        entityManager.flush();
        entityManager.clear();
        
        Optional<StoredOrderEntity> found = storedOrderRepository.findById("stored1");
        
        assertTrue(found.isPresent());
        assertEquals("stored1", found.get().getOrderId());
        assertEquals("heater", found.get().getLocation());
        assertNotNull(found.get().getOrder());
        assertEquals("Pizza", found.get().getOrder().getName());
    }

    @Test
    void shouldFindByLocation() {
        storedOrderRepository.save(testStoredOrder);
        entityManager.flush();
        
        List<StoredOrderEntity> orders = storedOrderRepository.findByLocation("heater");
        
        assertEquals(1, orders.size());
        assertEquals("stored1", orders.get(0).getOrderId());
    }

    @Test
    void shouldDeleteById() {
        storedOrderRepository.save(testStoredOrder);
        entityManager.flush();
        entityManager.clear();
        
        storedOrderRepository.deleteById("stored1");
        entityManager.flush();
        entityManager.clear();
        
        Optional<StoredOrderEntity> found = storedOrderRepository.findById("stored1");
        assertFalse(found.isPresent());
    }

    @Test
    void shouldDeleteAll() {
        storedOrderRepository.save(testStoredOrder);
        entityManager.flush();
        entityManager.clear();
        
        storedOrderRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
        
        Optional<StoredOrderEntity> found = storedOrderRepository.findById("stored1");
        assertFalse(found.isPresent());
    }
}
