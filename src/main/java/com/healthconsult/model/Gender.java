package com.healthconsult.model;

/** Matches the {@code patient_profiles.gender} ENUM in schema.sql. */
public enum Gender {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
