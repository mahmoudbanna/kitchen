package com.cloudkitchens.repository;

import com.cloudkitchens.entity.ActionEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
@Transactional
public class ActionRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    /**
     * Saves an action entity to the database.
     * 
     * @param entity the action entity to save
     * @return the saved action entity
     */
    public ActionEntity save(ActionEntity entity) {
        return entityManager.merge(entity);
    }
    
    /**
     * Retrieves all actions ordered by timestamp.
     * 
     * @return list of all action entities
     */
    public List<ActionEntity> findAll() {
        return entityManager.createQuery("SELECT a FROM ActionEntity a ORDER BY a.timestamp", ActionEntity.class)
                .getResultList();
    }
    
    /**
     * Retrieves all actions for a specific order ID.
     * 
     * @param orderId the order ID to search for
     * @return list of actions for the specified order
     */
    public List<ActionEntity> findByOrderId(String orderId) {
        return entityManager.createQuery("SELECT a FROM ActionEntity a WHERE a.id = :orderId ORDER BY a.timestamp", ActionEntity.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }
    
    /**
     * Deletes all actions from the database.
     */
    public void deleteAll() {
        entityManager.createQuery("DELETE FROM ActionEntity").executeUpdate();
    }
}
