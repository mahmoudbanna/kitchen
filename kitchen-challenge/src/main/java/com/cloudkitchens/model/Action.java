package com.cloudkitchens.model;

/**
 * Represents a kitchen action with timestamp, order ID, action type, and target location.
 * Forms a ledger of all kitchen operations for tracking and validation.
 */
public class Action {
    private long timestamp;  // Microsecond timestamp
    private String id;       // Order identifier
    private String action;   // place, move, pickup, discard
    private String target;   // heater, cooler, shelf

    public Action() {}

    public Action(long timestamp, String id, String action, String target) {
        this.timestamp = timestamp;
        this.id = id;
        this.action = action;
        this.target = target;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    @Override
    public String toString() {
        return "Action{" +
                "timestamp=" + timestamp +
                ", id='" + id + '\'' +
                ", action='" + action + '\'' +
                ", target='" + target + '\'' +
                '}';
    }

    public static Action place(String orderId, String target) {
        return new Action(System.currentTimeMillis() * 1000, orderId, "place", target);
    }
    
    public static Action move(String orderId, String target) {
        return new Action(System.currentTimeMillis() * 1000, orderId, "move", target);
    }
    
    public static Action pickup(String orderId, String target) {
        return new Action(System.currentTimeMillis() * 1000, orderId, "pickup", target);
    }
    
    public static Action discard(String orderId, String target) {
        return new Action(System.currentTimeMillis() * 1000, orderId, "discard", target);
    }
}
