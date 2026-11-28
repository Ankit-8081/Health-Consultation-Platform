package com.healthconsult.model;

/** Matches the {@code health_records.record_type} ENUM in schema.sql. */
public enum RecordType {
    ALLERGY("Allergy"),
    CONDITION("Condition"),
    MEDICATION("Medication"),
    LAB_RESULT("Lab result"),
    VACCINATION("Vaccination"),
    OTHER("Other");

    private final String label;

    RecordType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
