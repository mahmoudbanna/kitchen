package com.cloudkitchens.model;

public class OrderWithStatus {
    private final String id;
    private final String name;
    private final Order.Temperature temperature;
    private final int freshnessDuration;
    private final double price;
    private final String status;
    private final String location;

    public OrderWithStatus(String id, String name, Order.Temperature temperature, 
                          int freshnessDuration, double price, String status, String location) {
        this.id = id;
        this.name = name;
        this.temperature = temperature;
        this.freshnessDuration = freshnessDuration;
        this.price = price;
        this.status = status;
        this.location = location;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Order.Temperature getTemperature() { return temperature; }
    public int getFreshnessDuration() { return freshnessDuration; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public String getLocation() { return location; }
}
