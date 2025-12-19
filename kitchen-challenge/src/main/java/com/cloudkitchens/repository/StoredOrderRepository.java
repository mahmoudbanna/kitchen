package com.cloudkitchens.repository;

import com.cloudkitchens.entity.StoredOrderEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class StoredOrderRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public StoredOrderEntity save(StoredOrderEntity entity) {
        return entityManager.merge(entity);
    }
    
    public Optional<StoredOrderEntity> findById(String orderId) {
        StoredOrderEntity entity = entityManager.find(StoredOrderEntity.class, orderId);
        return Optional.ofNullable(entity);
    }
    
    /**
     * Finds all stored orders by location.
     * 
     * @param location the location to search for
     * @return list of stored orders in the specified location
     */
    public List<StoredOrderEntity> findByLocation(String location) {
        return entityManager.createQuery("SELECT s FROM StoredOrderEntity s WHERE s.location = :location", StoredOrderEntity.class)
                .setParameter("location", location)
                .getResultList();
    }
    
    /**
     * Finds all stored orders.
     * 
     * @return list of all stored orders
     */
    public List<StoredOrderEntity> findAll() {
        return entityManager.createQuery("SELECT s FROM StoredOrderEntity s", StoredOrderEntity.class)
                .getResultList();
    }
    
    public void deleteById(String orderId) {
        entityManager.createQuery("DELETE FROM StoredOrderEntity s WHERE s.orderId = :orderId")
                .setParameter("orderId", orderId)
                .executeUpdate();
    }
    
    /**
     * Finds a stored order by order ID.
     * 
     * @param orderId the order ID to search for
     * @return the stored order entity if found, null otherwise
     */
    public StoredOrderEntity findByOrderId(String orderId) {
        return entityManager.createQuery("SELECT s FROM StoredOrderEntity s WHERE s.orderId = :orderId", StoredOrderEntity.class)
                .setParameter("orderId", orderId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Counts stored orders by location.
     * 
     * @param location the location to count
     * @return number of orders in the specified location
     */
    public long countByLocation(String location) {
        return entityManager.createQuery("SELECT COUNT(s) FROM StoredOrderEntity s WHERE s.location = :location", Long.class)
                .setParameter("location", location)
                .getSingleResult();
    }
    
    /**
     * Deletes a stored order by order ID.
     * 
     * @param orderId the order ID to delete
     */
    public void deleteByOrderId(String orderId) {
        entityManager.createQuery("DELETE FROM StoredOrderEntity s WHERE s.orderId = :orderId")
                .setParameter("orderId", orderId)
                .executeUpdate();
    }
    
    /**
     * Deletes all stored orders from the database.
     */
    public void deleteAll() {
        entityManager.createQuery("DELETE FROM StoredOrderEntity").executeUpdate();
    }
}
