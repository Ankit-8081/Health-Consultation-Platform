package com.healthconsult.model;

import java.time.LocalDate;

/**
 * What a patient may see of a consultation. It has no private-notes field on purpose (BR-8), and the
 * patient query never selects that column, so the notes cannot leak even by mistake.
 */
public class Advice {

    private final int appointmentId;
    private final LocalDate appointmentDate;
    private final String professionalName;
    private final String advice;
    private final String prescription;
    private final LocalDate followUpDate;

    public Advice(int appointmentId, LocalDate appointmentDate, String professionalName, String advice,
                  String prescription, LocalDate followUpDate) {
        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.professionalName = professionalName;
        this.advice = advice;
        this.prescription = prescription;
        this.followUpDate = followUpDate;
    }

    public int getAppointmentId() { return appointmentId; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public String getProfessionalName() { return professionalName; }
    public String getAdvice() { return advice; }
    public String getPrescription() { return prescription; }
    public LocalDate getFollowUpDate() { return followUpDate; }
}
