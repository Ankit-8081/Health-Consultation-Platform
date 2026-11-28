package com.healthconsult.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One row of activity_log, with the user's name when the user still exists. */
public final class ActivityEntry {

    private static final DateTimeFormatter TEXT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final long logId;
    private final String userName;
    private final String action;
    private final String details;
    private final LocalDateTime createdAt;

    public ActivityEntry(long logId, String userName, String action, String details, LocalDateTime createdAt) {
        this.logId = logId;
        this.userName = userName;
        this.action = action;
        this.details = details;
        this.createdAt = createdAt;
    }

    public long getLogId() { return logId; }
    /** Null for system events or deleted users. */
    public String getUserName() { return userName; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCreatedAtText() { return createdAt == null ? "" : TEXT.format(createdAt); }
}
