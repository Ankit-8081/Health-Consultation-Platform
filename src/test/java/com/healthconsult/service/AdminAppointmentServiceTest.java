package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdminAppointmentServiceTest {

    private Fakes3.FakeAppointmentDao3 dao;
    private Fakes3.FakeActivityLogDao log;
    private AdminAppointmentService service;

    private Appointment add(String date, AppointmentStatus status) throws AppException {
        return dao.save(new Appointment(0, 4, 2, LocalDate.parse(date), LocalTime.of(9, 0), LocalTime.of(9, 30), status, "reason"));
    }

    @BeforeEach
    void setUp() throws Exception {
        dao = new Fakes3.FakeAppointmentDao3();
        log = new Fakes3.FakeActivityLogDao();
        service = new AdminAppointmentService(dao, log);
        add("2026-10-10", AppointmentStatus.COMPLETED);   // id 1
        add("2026-10-20", AppointmentStatus.BOOKED);      // id 2
        add("2026-10-25", AppointmentStatus.CANCELLED);   // id 3
    }

    @Test
    void listWithoutFiltersReturnsEverything() throws Exception {
        assertEquals(3, service.list("", "", "").size());
    }

    @Test
    void listFiltersByStatus() throws Exception {
        assertEquals(1, service.list("booked", "", "").size());
        assertEquals(AppointmentStatus.BOOKED, service.list("BOOKED", null, null).get(0).getStatus());
    }

    @Test
    void listFiltersByInclusiveDateRange() throws Exception {
        assertEquals(2, service.list("", "2026-10-20", "2026-10-25").size());
        assertEquals(1, service.list("", "2026-10-21", "").size());
        assertEquals(1, service.list("", "", "2026-10-10").size());
    }

    @Test
    void badFiltersAreRejected() {
        assertTrue(assertThrows(ValidationException.class, () -> service.list("NOPE", "", "")).getErrors().containsKey("status"));
        assertTrue(assertThrows(ValidationException.class, () -> service.list("", "20/10/2026", "")).getErrors().containsKey("from"));
        assertTrue(assertThrows(ValidationException.class, () -> service.list("", "2026-10-25", "2026-10-20")).getErrors().containsKey("to"));
    }

    @Test
    void adminCancelsBookedAppointmentAndItIsLogged() throws Exception {
        service.cancel(1, 2);
        assertEquals(AppointmentStatus.CANCELLED, dao.findById(2).get().getStatus());
        assertTrue(log.has("ADMIN_CANCEL"));
    }

    @Test
    void completedAppointmentCannotBeCancelled() {
        assertThrows(AppException.class, () -> service.cancel(1, 1));
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void alreadyCancelledAppointmentCannotBeCancelledAgain() throws Exception {
        assertThrows(AppException.class, () -> service.cancel(1, 3));
        assertEquals(AppointmentStatus.CANCELLED, dao.findById(3).get().getStatus());
    }

    @Test
    void unknownAppointmentIsRefused() {
        assertThrows(AppException.class, () -> service.cancel(1, 99));
    }
}
