package com.healthconsult.model;

/** Admin verification state of a professional (column professional_profiles.verification_status). */
public enum VerificationStatus {
    PENDING, VERIFIED, REJECTED;

    /** Lower-case text for messages, e.g. "verified". */
    public String label() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
