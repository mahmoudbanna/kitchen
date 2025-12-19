package com.cloudkitchens.repository;

import com.cloudkitchens.entity.OrderEntity;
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
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    private OrderEntity testOrder;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        entityManager.flush();
        testOrder = new OrderEntity("test1", "Pizza", OrderEntity.Temperature.hot, 120, 15.99);
        testOrder.setLocation("heater");
    }

    @Test
    void shouldSaveAndFindOrder() {
        OrderEntity saved = orderRepository.save(testOrder);
        entityManager.flush();
        
        Optional<OrderEntity> found = orderRepository.findById("test1");
        
        assertTrue(found.isPresent());
        assertEquals("Pizza", found.get().getName());
        assertEquals(OrderEntity.Temperature.hot, found.get().getTemperature());
        assertEquals(15.99, found.get().getPrice());
    }

    @Test
    void shouldFindByName() {
        orderRepository.save(testOrder);
        entityManager.flush();
        
        List<OrderEntity> orders = orderRepository.findByName("Pizza");
        
        assertEquals(1, orders.size());
        assertEquals("test1", orders.get(0).getId());
    }

    @Test
    void shouldFindByFreshness() {
        orderRepository.save(testOrder);
        entityManager.flush();
        
        List<OrderEntity> orders = orderRepository.findByFreshness(120);
        
        assertEquals(1, orders.size());
        assertEquals("test1", orders.get(0).getId());
    }

    @Test
    void shouldDeleteById() {
        orderRepository.save(testOrder);
        entityManager.flush();
        entityManager.clear();
        
        orderRepository.deleteById("test1");
        entityManager.flush();
        entityManager.clear();
        
        Optional<OrderEntity> found = orderRepository.findById("test1");
        assertFalse(found.isPresent());
    }

    @Test
    void shouldDeleteAll() {
        orderRepository.save(testOrder);
        entityManager.flush();
        entityManager.clear();
        
        orderRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
        
        Optional<OrderEntity> found = orderRepository.findById("test1");
        assertFalse(found.isPresent());
    }
}
