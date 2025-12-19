package com.cloudkitchens.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "stored_orders")
public class StoredOrderEntity {
    @Id
    private String orderId;
    
    @OneToOne
    @JoinColumn(name = "order_id", referencedColumnName = "id", insertable = false, updatable = false)
    private OrderEntity order;
    
    private long placedAt;
    private String location;
    private Instant createdAt;

    public StoredOrderEntity() {}

    public StoredOrderEntity(String orderId, long placedAt, String location) {
        this.orderId = orderId;
        this.placedAt = placedAt;
        this.location = location;
        this.createdAt = Instant.now();
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public OrderEntity getOrder() { return order; }
    public void setOrder(OrderEntity order) { this.order = order; }
    public long getPlacedAt() { return placedAt; }
    public void setPlacedAt(long placedAt) { this.placedAt = placedAt; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
