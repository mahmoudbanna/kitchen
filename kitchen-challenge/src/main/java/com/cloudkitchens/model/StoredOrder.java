package com.cloudkitchens.model;

public class StoredOrder {
    private Order order;
    private long placedAt;
    private String location;

    public StoredOrder() {}

    public StoredOrder(Order order, long placedAt, String location) {
        this.order = order;
        this.placedAt = placedAt;
        this.location = location;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public long getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(long placedAt) {
        this.placedAt = placedAt;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isIdealStorage() {
        return switch (order.getTemperature()) {
            case hot -> "heater".equals(location);
            case cold -> "cooler".equals(location);
            case room -> "shelf".equals(location);
        };
    }
    
    public boolean isExpired() {
        return order.isExpired(System.currentTimeMillis(), placedAt, isIdealStorage());
    }
    
    public String getIdealLocation() {
        return switch (order.getTemperature()) {
            case hot -> "heater";
            case cold -> "cooler";
            case room -> "shelf";
        };
    }

    @Override
    public String toString() {
        return "StoredOrder{" +
                "order=" + order +
                ", placedAt=" + placedAt +
                ", location='" + location + '\'' +
                '}';
    }
}
