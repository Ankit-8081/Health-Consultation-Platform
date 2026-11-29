package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.VerificationInfo;
import com.healthconsult.model.VerificationRecord;
import com.healthconsult.model.VerificationStatus;
import java.util.List;
import java.util.Optional;

/** Admin-side access to professional verification (columns on professional_profiles). */
public interface VerificationDao {

    /** PENDING professionals, oldest registration first. */
    List<VerificationRecord> findPending() throws AppException;

    /** The latest VERIFIED / REJECTED decisions, newest first. */
    List<VerificationRecord> findRecentDecisions(int limit) throws AppException;

    int countPending() throws AppException;

    /** Empty when the id is unknown or the user is not a professional. */
    Optional<VerificationRecord> findById(int professionalId) throws AppException;

    /** Empty when the id is unknown or the user is not a professional. */
    Optional<VerificationInfo> findInfo(int professionalId) throws AppException;

    /**
     * Stores a decision (status, decision time, deciding admin, reason) in one statement.
     *
     * @return false when the professional already has that status (nothing was changed)
     */
    boolean updateStatus(int professionalId, VerificationStatus status, int adminId, String reason) throws AppException;
}
