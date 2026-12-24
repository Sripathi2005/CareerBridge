package com.careerbridge.entity;

public enum EmploymentType {
    FULL_TIME("Full Time"),
    INTERNSHIP("Internship"),
    INTERNSHIP_PPO("Internship + PPO");

    private final String displayName;

    EmploymentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
