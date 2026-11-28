package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.model.Advice;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdviceServiceTest {

    private Fakes2.FakeProAppointmentDao appts;
    private ConsultationService consultationService;
    private AdviceService adviceService;

    @BeforeEach
    void setUp() {
        appts = new Fakes2.FakeProAppointmentDao();
        Fakes2.FakeConsultationDao consultations = new Fakes2.FakeConsultationDao(appts);
        consultationService = new ConsultationService(appts, consultations, new Fakes2.FakeHealthRecordDao(),
                new Fakes2.FakeActivityLogDao(), new Fakes.FakeTransactor(), Fakes2.clock());
        adviceService = new AdviceService(consultations);
    }

    @Test
    void patientSeesAdviceOfOwnCompletedAppointment() throws Exception {
        Appointment a = appts.add(1, 10, AppointmentStatus.BOOKED, "Asha");
        consultationService.save(10, a.getAppointmentId(), "Rest well", "Vitamin D", "secret", "2026-12-10");
        List<Advice> list = adviceService.adviceOf(1);
        assertEquals(1, list.size());
        assertEquals("Rest well", list.get(0).getAdvice());
        assertEquals("Vitamin D", list.get(0).getPrescription());
        assertEquals("Dr. Test", list.get(0).getProfessionalName());
    }

    @Test
    void privateNotesAreNeverInPatientOutput() throws Exception {
        Appointment a = appts.add(1, 10, AppointmentStatus.BOOKED, "Asha");
        consultationService.save(10, a.getAppointmentId(), "Rest well", "Vitamin D", "TOP-SECRET-NOTE", "");
        Advice advice = adviceService.adviceOf(1).get(0);
        for (Method m : Advice.class.getMethods()) {
            assertFalse(m.getName().toLowerCase().contains("note"), "Advice must not expose notes: " + m.getName());
            if (m.getParameterCount() == 0 && m.getReturnType() == String.class) {
                assertFalse(String.valueOf(m.invoke(advice)).contains("TOP-SECRET-NOTE"));
            }
        }
    }

    @Test
    void otherPatientsAdviceIsNotVisible() throws Exception {
        Appointment a = appts.add(1, 10, AppointmentStatus.BOOKED, "Asha");
        consultationService.save(10, a.getAppointmentId(), "Rest well", "", "", "");
        assertTrue(adviceService.adviceOf(2).isEmpty());
    }

    @Test
    void newestFirst() throws Exception {
        Appointment older = appts.add(1, 10, AppointmentStatus.BOOKED, "Asha");
        Appointment newer = appts.add(1, 10, AppointmentStatus.BOOKED, "Asha");
        // appts.add uses the same date, so make the second one clearly later
        appts.rows.set(1, new Appointment(newer.getAppointmentId(), 1, 10, Fakes2.TODAY, newer.getStartTime(),
                newer.getEndTime(), AppointmentStatus.BOOKED, "x"));
        consultationService.save(10, older.getAppointmentId(), "Older advice", "", "", "");
        consultationService.save(10, newer.getAppointmentId(), "Newer advice", "", "", "");
        assertEquals("Newer advice", adviceService.adviceOf(1).get(0).getAdvice());
    }
}
