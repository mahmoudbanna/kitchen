package com.cloudkitchens.repository;

import com.cloudkitchens.entity.ActionEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@Transactional
class ActionRepositoryTest {

    @Autowired
    private ActionRepository actionRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    private ActionEntity testAction;

    @BeforeEach
    void setUp() {
        actionRepository.deleteAll();
        entityManager.flush();
        testAction = new ActionEntity(System.currentTimeMillis(), "order1", "PLACE", "heater");
    }

    @Test
    void shouldSaveAndFindAction() {
        ActionEntity saved = actionRepository.save(testAction);
        entityManager.flush();
        
        List<ActionEntity> actions = actionRepository.findAll();
        
        assertEquals(1, actions.size());
        assertEquals("order1", actions.get(0).getId());
        assertEquals("PLACE", actions.get(0).getAction());
        assertEquals("heater", actions.get(0).getTarget());
    }

    @Test
    void shouldFindByOrderId() {
        actionRepository.save(testAction);
        entityManager.flush();
        
        List<ActionEntity> actions = actionRepository.findByOrderId("order1");
        
        assertEquals(1, actions.size());
        assertEquals("order1", actions.get(0).getId());
    }

    @Test
    void shouldDeleteAll() {
        actionRepository.save(testAction);
        entityManager.flush();
        
        actionRepository.deleteAll();
        entityManager.flush();
        
        List<ActionEntity> actions = actionRepository.findAll();
        assertTrue(actions.isEmpty());
    }
}
