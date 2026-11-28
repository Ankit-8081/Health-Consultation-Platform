package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.model.RecordType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HealthRecordServiceTest {

    private Fakes2.FakeHealthRecordDao dao;
    private HealthRecordService service;

    @BeforeEach
    void setUp() {
        dao = new Fakes2.FakeHealthRecordDao();
        service = new HealthRecordService(dao, Fakes2.clock());
    }

    @Test
    void addsValidRecord() throws Exception {
        HealthRecord r = service.add(1, "ALLERGY", "  Penicillin ", "Rash", "2026-11-26");
        assertEquals(RecordType.ALLERGY, r.getType());
        assertEquals("Penicillin", r.getTitle());
        assertEquals(1, service.list(1).size());
    }

    @Test
    void rejectsBadTypeShortTitleAndMissingDate() {
        ValidationException e = assertThrows(ValidationException.class, () -> service.add(1, "NOPE", "a", "", ""));
        assertTrue(e.getErrors().containsKey("type"));
        assertTrue(e.getErrors().containsKey("title"));
        assertTrue(e.getErrors().containsKey("recordedOn"));
        assertTrue(dao.rows.isEmpty());
    }

    @Test
    void rejectsFutureDate() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.add(1, "OTHER", "Checkup", "", "2026-11-27"));
        assertTrue(e.getErrors().containsKey("recordedOn"));
    }

    @Test
    void rejectsLongTitleAndDescription() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.add(1, "OTHER", "t".repeat(121), "d".repeat(1001), "2026-01-01"));
        assertTrue(e.getErrors().containsKey("title"));
        assertTrue(e.getErrors().containsKey("description"));
    }

    @Test
    void deletesOwnRecord() throws Exception {
        HealthRecord r = service.add(1, "VACCINATION", "Flu shot", "", "2026-10-01");
        service.delete(1, r.getRecordId());
        assertTrue(service.list(1).isEmpty());
    }

    @Test
    void cannotDeleteSomeoneElsesRecord() throws Exception {
        HealthRecord r = service.add(1, "VACCINATION", "Flu shot", "", "2026-10-01");
        AppException e = assertThrows(AppException.class, () -> service.delete(2, r.getRecordId()));
        assertEquals("Record not found.", e.getMessage());
        assertEquals(1, dao.rows.size());
    }

    @Test
    void deletingUnknownRecordIsNotFound() {
        AppException e = assertThrows(AppException.class, () -> service.delete(1, 404));
        assertEquals("Record not found.", e.getMessage());
    }
}
