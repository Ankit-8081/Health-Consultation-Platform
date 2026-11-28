package com.healthconsult.model;

import java.time.LocalDate;

/** Read-only row for the admin user list. Never carries the password hash. */
public final class UserSummary {

    private final int userId;
    private final String fullName;
    private final String email;
    private final Role role;
    private final UserStatus status;
    private final LocalDate createdDate;

    public UserSummary(int userId, String fullName, String email, Role role, UserStatus status, LocalDate createdDate) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.status = status;
        this.createdDate = createdDate;
    }

    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public UserStatus getStatus() { return status; }
    public LocalDate getCreatedDate() { return createdDate; }
}
