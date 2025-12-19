package com.cloudkitchens.model;

import java.util.List;

public class SimulationResult {
    private final String submissionResult;
    private final List<OrderWithStatus> orders;
    private final List<Action> actions;

    public SimulationResult(String submissionResult, List<OrderWithStatus> orders, List<Action> actions) {
        this.submissionResult = submissionResult;
        this.orders = orders;
        this.actions = actions;
    }

    public String getSubmissionResult() { return submissionResult; }
    public List<OrderWithStatus> getOrders() { return orders; }
    public List<Action> getActions() { return actions; }
}
