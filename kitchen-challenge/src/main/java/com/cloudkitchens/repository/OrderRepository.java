package com.cloudkitchens.repository;

import com.cloudkitchens.entity.OrderEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class OrderRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public OrderEntity save(OrderEntity entity) {
        return entityManager.merge(entity);
    }
    
    public Optional<OrderEntity> findById(String id) {
        OrderEntity entity = entityManager.find(OrderEntity.class, id);
        return Optional.ofNullable(entity);
    }
    
    public List<OrderEntity> findAll() {
        return entityManager.createQuery("SELECT o FROM OrderEntity o", OrderEntity.class)
                .getResultList();
    }
    
    public List<OrderEntity> findByName(String name) {
        return entityManager.createQuery("SELECT o FROM OrderEntity o WHERE o.name = :name", OrderEntity.class)
                .setParameter("name", name)
                .getResultList();
    }
    
    public List<OrderEntity> findByFreshness(int freshness) {
        return entityManager.createQuery("SELECT o FROM OrderEntity o WHERE o.freshnessDuration = :freshness", OrderEntity.class)
                .setParameter("freshness", freshness)
                .getResultList();
    }
    
    public List<OrderEntity> findByIsExpired(boolean isExpired) {
        long currentTime = System.currentTimeMillis();
        String query = isExpired ? 
            "SELECT o FROM OrderEntity o WHERE o.createdAt < :expiredBefore" :
            "SELECT o FROM OrderEntity o WHERE o.createdAt >= :expiredBefore";
        
        // Simple approximation: orders older than 2 minutes are considered expired
        long expiredBefore = currentTime - (2 * 60 * 1000);
        
        return entityManager.createQuery(query, OrderEntity.class)
                .setParameter("expiredBefore", Instant.ofEpochMilli(expiredBefore))
                .getResultList();
    }
    
    public void deleteById(String id) {
        entityManager.createQuery("DELETE FROM OrderEntity o WHERE o.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }
    
    public void deleteAll() {
        entityManager.createQuery("DELETE FROM OrderEntity").executeUpdate();
    }
}
