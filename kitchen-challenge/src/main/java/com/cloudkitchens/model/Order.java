package com.cloudkitchens.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Food order with ID, name, temperature preference, and freshness duration.
 * Orders degrade 2x faster when not stored at ideal temperature.
 */
public class Order {
    private String id;                    // Short identifier (e.g., e6bc2)
    private String name;                  // Food name (e.g., Cheese Pizza)
    @JsonProperty("temp")
    private Temperature temperature;      // Ideal storage: hot, cold, room
    private int freshness;               // Duration in seconds at ideal temp
    private double price;

    public enum Temperature {
        hot, cold, room
    }

    public Order() {}

    public Order(String id, String name, Temperature temperature, int freshness, double price) {
        this.id = id;
        this.name = name;
        this.temperature = temperature;
        this.freshness = freshness;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Temperature getTemperature() { return temperature; }
    public void setTemperature(Temperature temperature) { this.temperature = temperature; }
    
    public int getFreshness() { return freshness; }
    public void setFreshness(int freshness) { this.freshness = freshness; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    // Calculates expiry time with 2x degradation if not at ideal temperature
    public long getExpiryTime(long placedAt, boolean idealStorage) {
        int degradationFactor = idealStorage ? 1 : 2;
        return placedAt + (freshness * 1000L / degradationFactor);
    }
    
    public boolean isExpired(long currentTime, long placedAt, boolean idealStorage) {
        return currentTime > getExpiryTime(placedAt, idealStorage);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", temperature=" + temperature +
                ", freshness=" + freshness +
                ", price=" + price +
                '}';
    }
}
