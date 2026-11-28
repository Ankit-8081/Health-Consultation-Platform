package com.healthconsult.service;

import com.healthconsult.dao.HealthRecordDao;
import com.healthconsult.dao.HealthRecordDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.model.RecordHolder;
import com.healthconsult.model.RecordType;
import com.healthconsult.util.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** F7: a patient's own health records (SRS FR-P5, rule BR-8: a patient reaches only their own data). */
public class HealthRecordService {

    private final HealthRecordDao dao;
    private final Clock clock;

    public HealthRecordService() {
        this(new HealthRecordDaoImpl(), Clock.system(BookingService.APP_ZONE));
    }

    public HealthRecordService(HealthRecordDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    public List<HealthRecord> list(int patientId) throws AppException {
        return dao.findByPatient(patientId);
    }

    /**
     * @param type       a {@link RecordType} name
     * @param recordedOn "yyyy-MM-dd", today or earlier
     * @throws ValidationException bad type, title not 2 to 120 characters, description over 1000, bad or future date
     */
    public HealthRecord add(int patientId, String type, String title, String description, String recordedOn) throws AppException {
        Map<String, String> errors = new LinkedHashMap<>();
        RecordType recordType = null;
        try {
            recordType = RecordType.valueOf(Validator.trim(type));
        } catch (IllegalArgumentException e) {
            errors.put("type", "Choose a record type.");
        }
        String cleanTitle = Validator.trim(title);
        if (!Validator.lengthBetween(cleanTitle, 2, 120)) {
            errors.put("title", "Enter a title of 2 to 120 characters.");
        }
        String cleanDescription = Validator.trim(description);
        if (cleanDescription.length() > 1000) {
            errors.put("description", "The description can be at most 1000 characters.");
        }
        LocalDate date = null;
        try {
            date = LocalDate.parse(Validator.trim(recordedOn));
            if (date.isAfter(LocalDate.now(clock))) {
                errors.put("recordedOn", "The date cannot be in the future.");
            }
        } catch (DateTimeParseException e) {
            errors.put("recordedOn", "Enter the date of the record.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return dao.save(new HealthRecord(0, patientId, recordType, cleanTitle,
                cleanDescription.isEmpty() ? null : cleanDescription, date));
    }

    /** Deletes one record. A patient can only delete their own; anything else is "not found". */
    public void delete(int patientId, int recordId) throws AppException {
        RecordHolder record = dao.findById(recordId).orElse(null);
        if (record == null || record.getRecordOwnerId() != patientId) {
            throw new AppException("Record not found.");
        }
        dao.delete(patientId, recordId);
    }
}
