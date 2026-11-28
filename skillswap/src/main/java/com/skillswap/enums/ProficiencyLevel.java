package com.skillswap.enums;

public enum ProficiencyLevel {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    EXPERT("Expert");

    private final String label;

    ProficiencyLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
