package com.healthconsult.model;

import java.time.LocalDate;

/** One entry in a patient's health history. Matches the {@code health_records} table. */
public class HealthRecord implements RecordHolder {

    private int recordId;
    private final int patientId;
    private final RecordType type;
    private final String title;
    private final String description;
    private final LocalDate recordedOn;

    public HealthRecord(int recordId, int patientId, RecordType type, String title, String description, LocalDate recordedOn) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.type = type;
        this.title = title;
        this.description = description;
        this.recordedOn = recordedOn;
    }

    @Override
    public int getRecordOwnerId() { return patientId; }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }
    public int getPatientId() { return patientId; }
    public RecordType getType() { return type; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getRecordedOn() { return recordedOn; }
}
