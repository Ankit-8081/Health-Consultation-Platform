package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.ActivityLogDaoImpl;
import com.healthconsult.dao.SettingsDao;
import com.healthconsult.dao.SettingsDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Settings;
import com.healthconsult.util.Validator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** F12: admin system settings. BookingService reads them through SettingsDao.load() on every booking. */
public class SettingsService {

    static final List<Integer> SLOT_CHOICES = List.of(15, 20, 30, 45, 60);

    private final SettingsDao settingsDao;
    private final ActivityLogDao activityLog;

    public SettingsService() {
        this(new SettingsDaoImpl(), new ActivityLogDaoImpl());
    }

    public SettingsService(SettingsDao settingsDao, ActivityLogDao activityLog) {
        this.settingsDao = settingsDao;
        this.activityLog = activityLog;
    }

    public Settings current() throws AppException {
        return settingsDao.load();
    }

    public List<Integer> slotChoices() {
        return SLOT_CHOICES;
    }

    /**
     * Validates the four form values and saves them in one transaction.
     *
     * @throws ValidationException fields slotMinutes, maxBookingsPerDay, bookingWindowDays, cancelBeforeHours
     */
    public Settings save(int adminId, String slotMinutes, String maxBookingsPerDay, String bookingWindowDays,
                         String cancelBeforeHours) throws AppException {
        Map<String, String> errors = new LinkedHashMap<>();
        Integer slot = number(slotMinutes, "slotMinutes", errors);
        Integer max = number(maxBookingsPerDay, "maxBookingsPerDay", errors);
        Integer window = number(bookingWindowDays, "bookingWindowDays", errors);
        Integer cancel = number(cancelBeforeHours, "cancelBeforeHours", errors);
        if (slot != null && !SLOT_CHOICES.contains(slot)) {
            errors.put("slotMinutes", "Choose 15, 20, 30, 45 or 60 minutes.");
        }
        if (max != null && (max < 1 || max > 50)) {
            errors.put("maxBookingsPerDay", "Enter a number from 1 to 50.");
        }
        if (window != null && (window < 1 || window > 90)) {
            errors.put("bookingWindowDays", "Enter a number from 1 to 90.");
        }
        if (cancel != null && (cancel < 0 || cancel > 72)) {
            errors.put("cancelBeforeHours", "Enter a number from 0 to 72.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        Settings s = new Settings(slot, max, window, cancel);
        settingsDao.save(s, adminId);
        activityLog.log(adminId, "SETTINGS_UPDATE", "slot=" + slot + ", maxPerDay=" + max + ", window=" + window
                + ", cancelHours=" + cancel);
        return s;
    }

    private static Integer number(String text, String field, Map<String, String> errors) {
        try {
            return Integer.valueOf(Validator.trim(text));
        } catch (NumberFormatException e) {
            errors.put(field, "Enter a whole number.");
            return null;
        }
    }
}
