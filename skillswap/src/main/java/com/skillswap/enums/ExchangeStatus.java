package com.skillswap.enums;

public enum ExchangeStatus {
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    ExchangeStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
