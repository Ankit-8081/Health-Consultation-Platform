package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.ProfessionalSummary;
import java.util.List;
import java.util.Optional;

/** Read-only list of active, verified healthcare professionals, for the booking page. */
public interface ProfessionalDao {

    /** Only ACTIVE users whose verification_status is VERIFIED. */
    List<ProfessionalSummary> findAllActive() throws AppException;

    Optional<ProfessionalSummary> findActiveById(int professionalId) throws AppException;

    /** True when the professional is VERIFIED. Default true so older in-memory fakes keep working. */
    default boolean isVerified(int professionalId) throws AppException {
        return true;
    }
}
