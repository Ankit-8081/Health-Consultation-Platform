package com.healthconsult.model;

/** What a professional sees about their own verification: the status and, when rejected, the reason. */
public final class VerificationInfo {

    private final VerificationStatus status;
    private final String reason;

    public VerificationInfo(VerificationStatus status, String reason) {
        this.status = status;
        this.reason = reason;
    }

    public VerificationStatus getStatus() { return status; }
    /** Null unless the status is REJECTED. */
    public String getReason() { return reason; }
}
