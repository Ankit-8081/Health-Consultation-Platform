package com.healthconsult.model;

import java.time.LocalDate;

/**
 * The outcome a professional writes for an appointment. Matches the {@code consultations} table.
 * Holds {@code privateNotes}, so this class is for the professional's side only. Patients get {@link Advice}.
 */
public class Consultation {

    private int consultationId;
    private final int appointmentId;
    private final String advice;
    private final String prescription;
    private final String privateNotes;
    private final LocalDate followUpDate;

    public Consultation(int consultationId, int appointmentId, String advice, String prescription,
                        String privateNotes, LocalDate followUpDate) {
        this.consultationId = consultationId;
        this.appointmentId = appointmentId;
        this.advice = advice;
        this.prescription = prescription;
        this.privateNotes = privateNotes;
        this.followUpDate = followUpDate;
    }

    public int getConsultationId() { return consultationId; }
    public void setConsultationId(int consultationId) { this.consultationId = consultationId; }
    public int getAppointmentId() { return appointmentId; }
    public String getAdvice() { return advice; }
    public String getPrescription() { return prescription; }
    public String getPrivateNotes() { return privateNotes; }
    public LocalDate getFollowUpDate() { return followUpDate; }
}
