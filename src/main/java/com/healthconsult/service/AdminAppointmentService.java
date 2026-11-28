package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.ActivityLogDaoImpl;
import com.healthconsult.dao.AppointmentDao;
import com.healthconsult.dao.AppointmentDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.util.Validator;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** F10: admin view of every appointment, and cancelling a BOOKED one. No HTTP types here. */
public class AdminAppointmentService {

    private final AppointmentDao appointmentDao;
    private final ActivityLogDao activityLog;

    public AdminAppointmentService() {
        this(new AppointmentDaoImpl(), new ActivityLogDaoImpl());
    }

    public AdminAppointmentService(AppointmentDao appointmentDao, ActivityLogDao activityLog) {
        this.appointmentDao = appointmentDao;
        this.activityLog = activityLog;
    }

    /**
     * @param status optional status name; @param from optional yyyy-MM-dd (inclusive); @param to optional yyyy-MM-dd (inclusive)
     * @throws ValidationException unknown status, bad date, or from after to (fields "status", "from", "to")
     */
    public List<Appointment> list(String status, String from, String to) throws AppException {
        Map<String, String> errors = new LinkedHashMap<>();
        AppointmentStatus wanted = null;
        String statusText = Validator.trim(status).toUpperCase(Locale.ROOT);
        if (!statusText.isEmpty()) {
            try {
                wanted = AppointmentStatus.valueOf(statusText);
            } catch (IllegalArgumentException e) {
                errors.put("status", "Choose a status from the list.");
            }
        }
        LocalDate fromDate = parseDate(from, "from", errors);
        LocalDate toDate = parseDate(to, "to", errors);
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            errors.put("to", "The end date must not be before the start date.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        List<Appointment> out = new ArrayList<>();
        for (Appointment a : appointmentDao.findAllDetailed()) {
            if ((wanted == null || a.getStatus() == wanted)
                    && (fromDate == null || !a.getDate().isBefore(fromDate))
                    && (toDate == null || !a.getDate().isAfter(toDate))) {
                out.add(a);
            }
        }
        return out;
    }

    /** Cancels any BOOKED appointment, whatever the cancel-before-hours setting says (admin override). */
    public void cancel(int adminId, int appointmentId) throws AppException {
        Appointment a = appointmentDao.findById(appointmentId).orElseThrow(() -> new AppException("Appointment not found."));
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new AppException("Only booked appointments can be cancelled.");
        }
        appointmentDao.updateStatus(appointmentId, AppointmentStatus.CANCELLED);
        activityLog.log(adminId, "ADMIN_CANCEL", "appointmentId=" + appointmentId);
    }

    private static LocalDate parseDate(String text, String field, Map<String, String> errors) {
        String t = Validator.trim(text);
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            errors.put(field, "Enter a valid date.");
            return null;
        }
    }
}
