package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.HealthRecord;
import java.util.List;
import java.util.Optional;

/** The {@code health_records} table. */
public interface HealthRecordDao {

    /** A patient's records, newest first. */
    List<HealthRecord> findByPatient(int patientId) throws AppException;

    Optional<HealthRecord> findById(int recordId) throws AppException;

    /** Inserts the record and returns it with its generated id. */
    HealthRecord save(HealthRecord record) throws AppException;

    /** Deletes one record, only if it belongs to this patient (second line of defence after the service check). */
    void delete(int patientId, int recordId) throws AppException;
}
