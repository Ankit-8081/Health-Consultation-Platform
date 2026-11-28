package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Gender;
import com.healthconsult.model.PatientProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PatientProfileServiceTest {

    private Fakes2.FakePatientProfileDao dao;
    private PatientProfileService service;

    @BeforeEach
    void setUp() {
        dao = new Fakes2.FakePatientProfileDao();
        dao.stored = new PatientProfile(1, "Asha Rao", "asha@example.com", null, null, null, null, null, null);
        service = new PatientProfileService(dao, new Fakes.FakeTransactor(), Fakes2.clock());
    }

    @Test
    void updatesAllFieldsAndKeepsEmail() throws Exception {
        PatientProfile p = service.update(1, " Asha K Rao ", "9876543210", "1990-05-01", "FEMALE", "O+", "12 MG Road", "9123456780");
        assertEquals("Asha K Rao", p.getFullName());
        assertEquals("asha@example.com", p.getEmail());
        assertEquals(Gender.FEMALE, p.getGender());
        assertEquals("O+", dao.stored.getBloodGroup());
        assertEquals(1, dao.updates);
    }

    @Test
    void emptyOptionalFieldsBecomeNull() throws Exception {
        PatientProfile p = service.update(1, "Asha Rao", "", "", "", "", "", "");
        assertNull(p.getPhone());
        assertNull(p.getDateOfBirth());
        assertNull(p.getGender());
        assertNull(p.getBloodGroup());
        assertNull(p.getEmergencyContact());
    }

    @Test
    void rejectsInvalidFieldsAndSavesNothing() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.update(1, "A", "12345", "2999-01-01", "ROBOT", "Z+", "a".repeat(256), "abc"));
        assertTrue(e.getErrors().keySet().containsAll(java.util.List.of(
                "fullName", "phone", "dateOfBirth", "gender", "bloodGroup", "address", "emergencyContact")));
        assertEquals(0, dao.updates);
    }

    @Test
    void dateOfBirthTodayIsNotInThePast() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.update(1, "Asha Rao", "", "2026-11-26", "", "", "", ""));
        assertTrue(e.getErrors().containsKey("dateOfBirth"));
    }

    @Test
    void unknownPatientIsNotFound() {
        assertThrows(com.healthconsult.exception.AppException.class,
                () -> service.update(99, "Asha Rao", "", "", "", "", "", ""));
    }
}
