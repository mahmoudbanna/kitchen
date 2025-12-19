package com.cloudkitchens.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    private String id;
    private String name;
    @Enumerated(EnumType.STRING)
    private Temperature temperature;
    private int freshnessDuration;
    private double price;
    private Instant createdAt;
    private String status;
    private String location;

    public enum Temperature { hot, cold, room }

    public OrderEntity() {}

    public OrderEntity(String id, String name, Temperature temperature, int freshnessDuration, double price) {
        this.id = id;
        this.name = name;
        this.temperature = temperature;
        this.freshnessDuration = freshnessDuration;
        this.price = price;
        this.createdAt = Instant.now();
        this.status = "PLACED";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Temperature getTemperature() { return temperature; }
    public void setTemperature(Temperature temperature) { this.temperature = temperature; }
    public int getFreshnessDuration() { return freshnessDuration; }
    public void setFreshnessDuration(int freshnessDuration) { this.freshnessDuration = freshnessDuration; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
