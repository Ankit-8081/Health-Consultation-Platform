package com.healthconsult.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** One professional on the admin verification page, with the latest decision (if any). Plain getters for JSP EL. */
public final class VerificationRecord {

    private final int professionalId;
    private final String fullName;
    private final String email;
    private final String specialization;
    private final String licenseNo;
    private final String qualification;
    private final int experienceYears;
    private final LocalDate registeredDate;
    private final VerificationStatus status;
    private final String reason;
    private final LocalDateTime decidedAt;
    private final String decidedByName;

    public VerificationRecord(int professionalId, String fullName, String email, String specialization, String licenseNo,
                              String qualification, int experienceYears, LocalDate registeredDate,
                              VerificationStatus status, String reason, LocalDateTime decidedAt, String decidedByName) {
        this.professionalId = professionalId;
        this.fullName = fullName;
        this.email = email;
        this.specialization = specialization;
        this.licenseNo = licenseNo;
        this.qualification = qualification;
        this.experienceYears = experienceYears;
        this.registeredDate = registeredDate;
        this.status = status;
        this.reason = reason;
        this.decidedAt = decidedAt;
        this.decidedByName = decidedByName;
    }

    public int getProfessionalId() { return professionalId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getSpecialization() { return specialization; }
    public String getLicenseNo() { return licenseNo; }
    /** Null when not provided. */
    public String getQualification() { return qualification; }
    public int getExperienceYears() { return experienceYears; }
    public LocalDate getRegisteredDate() { return registeredDate; }
    public VerificationStatus getStatus() { return status; }
    /** Null unless rejected. */
    public String getReason() { return reason; }
    /** Null while PENDING. */
    public LocalDateTime getDecidedAt() { return decidedAt; }
    /** Null while PENDING or when decided by the migration script. */
    public String getDecidedByName() { return decidedByName; }
    public String getDecidedDate() { return decidedAt == null ? "" : decidedAt.toLocalDate().toString(); }
}
