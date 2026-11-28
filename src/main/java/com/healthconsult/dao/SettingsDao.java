package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.Settings;

public interface SettingsDao {

    /** Reads system_settings. Missing or invalid values fall back to {@link Settings#defaults()}. */
    Settings load() throws AppException;

    /**
     * Writes all four settings in one transaction and records who changed them. The default refuses, so
     * read-only implementations (test fakes) still compile.
     */
    default void save(Settings settings, int adminId) throws AppException {
        throw new AppException("Saving settings is not supported by this implementation.");
    }
}
