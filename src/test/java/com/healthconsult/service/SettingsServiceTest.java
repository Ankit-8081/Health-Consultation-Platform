package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Settings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SettingsServiceTest {

    private Fakes3.FakeSettingsDao3 dao;
    private Fakes3.FakeActivityLogDao log;
    private SettingsService service;

    @BeforeEach
    void setUp() {
        dao = new Fakes3.FakeSettingsDao3();
        log = new Fakes3.FakeActivityLogDao();
        service = new SettingsService(dao, log);
    }

    private ValidationException invalid(String slot, String max, String window, String cancel) {
        return assertThrows(ValidationException.class, () -> service.save(1, slot, max, window, cancel));
    }

    @Test
    void validValuesAreSavedWithAdminIdAndLogged() throws Exception {
        Settings s = service.save(7, "45", "20", "60", "12");
        assertEquals(45, dao.load().getSlotMinutes());
        assertEquals(20, s.getMaxBookingsPerDay());
        assertEquals(60, dao.load().getBookingWindowDays());
        assertEquals(12, dao.load().getCancelBeforeHours());
        assertEquals(7, dao.lastAdmin);
        assertTrue(log.has("SETTINGS_UPDATE"));
    }

    @Test
    void boundaryValuesAreAccepted() throws Exception {
        service.save(1, "15", "1", "1", "0");
        service.save(1, "60", "50", "90", "72");
        assertEquals(2, dao.saves);
    }

    @Test
    void slotMinutesMustBeOneOfTheAllowedChoices() {
        assertTrue(invalid("25", "10", "30", "2").getErrors().containsKey("slotMinutes"));
        assertTrue(invalid("0", "10", "30", "2").getErrors().containsKey("slotMinutes"));
        assertEquals(0, dao.saves);
    }

    @Test
    void maxBookingsOutOfRangeIsRejected() {
        assertTrue(invalid("30", "0", "30", "2").getErrors().containsKey("maxBookingsPerDay"));
        assertTrue(invalid("30", "51", "30", "2").getErrors().containsKey("maxBookingsPerDay"));
    }

    @Test
    void bookingWindowOutOfRangeIsRejected() {
        assertTrue(invalid("30", "10", "0", "2").getErrors().containsKey("bookingWindowDays"));
        assertTrue(invalid("30", "10", "91", "2").getErrors().containsKey("bookingWindowDays"));
    }

    @Test
    void cancelHoursOutOfRangeIsRejected() {
        assertTrue(invalid("30", "10", "30", "-1").getErrors().containsKey("cancelBeforeHours"));
        assertTrue(invalid("30", "10", "30", "73").getErrors().containsKey("cancelBeforeHours"));
    }

    @Test
    void nonNumericAndBlankValuesAreRejectedTogetherAndNothingIsSaved() {
        ValidationException e = invalid("abc", "", null, "1.5");
        assertEquals(4, e.getErrors().size());
        assertEquals(0, dao.saves);
        assertEquals(Settings.defaults().getSlotMinutes(), dao.load().getSlotMinutes());
    }
}
