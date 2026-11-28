package com.healthconsult.dao;

import com.healthconsult.exception.AppException;

/** Writes the audit trail (table activity_log). */
public interface ActivityLogDao {

    /** Appends one row. {@code userId} may be null for system events. */
    void log(Integer userId, String action, String details) throws AppException;
}
