package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.ActivityLogDaoImpl;
import com.healthconsult.dao.ConsultationDao;
import com.healthconsult.dao.ConsultationDaoImpl;
import com.healthconsult.dao.HealthRecordDao;
import com.healthconsult.dao.HealthRecordDaoImpl;
import com.healthconsult.dao.ProAppointmentDao;
import com.healthconsult.dao.ProAppointmentDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.model.Consultation;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.util.DbTransactor;
import com.healthconsult.util.Transactor;
import com.healthconsult.util.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * F5 + F8 (professional side): write the outcome of a consultation and read the patient's health records.
 * Saving the consultation and marking the appointment COMPLETED happen in ONE transaction.
 * A professional only ever reaches their own appointments (BR-8); anything else is "not found".
 */
public class ConsultationService {

    private static final java.util.logging.Logger LOG =
            java.util.logging.Logger.getLogger(ConsultationService.class.getName());

    static final String VIEW_RECORDS = "VIEW_RECORDS";
    static final String ADVICE_SENT = "ADVICE_SENT";
    private static final int ADVICE_MIN = 5;
    private static final int TEXT_MAX = 2000;

    private final ProAppointmentDao appointmentDao;
    private final ConsultationDao consultationDao;
    private final HealthRecordDao recordDao;
    private final ActivityLogDao activityLogDao;
    private final Transactor transactor;
    private final Clock clock;

    public ConsultationService() {
        this(new ProAppointmentDaoImpl(), new ConsultationDaoImpl(), new HealthRecordDaoImpl(),
                new ActivityLogDaoImpl(), new DbTransactor(), Clock.system(BookingService.APP_ZONE));
    }

    public ConsultationService(ProAppointmentDao appointmentDao, ConsultationDao consultationDao,
                               HealthRecordDao recordDao, ActivityLogDao activityLogDao, Transactor transactor, Clock clock) {
        this.appointmentDao = appointmentDao;
        this.consultationDao = consultationDao;
        this.recordDao = recordDao;
        this.activityLogDao = activityLogDao;
        this.transactor = transactor;
        this.clock = clock;
    }

    /** The professional's appointments, newest first. */
    public List<Appointment> appointmentsOf(int professionalId) throws AppException {
        return appointmentDao.findByProfessional(professionalId);
    }

    /** The appointment to write a consultation for. Refused if it is not this professional's or is cancelled. */
    public Appointment openForConsultation(int professionalId, int appointmentId) throws AppException {
        Appointment a = ownAppointment(professionalId, appointmentId);
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new AppException("A cancelled appointment cannot have a consultation.");
        }
        return a;
    }

    /** The saved consultation of this professional's appointment, with private notes (for editing). */
    public Optional<Consultation> existing(int professionalId, int appointmentId) throws AppException {
        ownAppointment(professionalId, appointmentId);
        return consultationDao.findByAppointment(appointmentId);
    }

    /**
     * Saves (or updates) the consultation and marks the appointment COMPLETED, in one transaction.
     *
     * @param followUpDate "yyyy-MM-dd" or empty
     * @throws ValidationException advice missing or too short/long, texts too long, follow-up in the past or malformed
     * @throws AppException        not this professional's appointment ("not found") or it is cancelled
     */
    public Consultation save(int professionalId, int appointmentId, String advice, String prescription,
                             String privateNotes, String followUpDate) throws AppException {
        Appointment appointment = openForConsultation(professionalId, appointmentId);

        Map<String, String> errors = new LinkedHashMap<>();
        String cleanAdvice = Validator.trim(advice);
        String cleanPrescription = Validator.trim(prescription);
        String cleanNotes = Validator.trim(privateNotes);
        if (!Validator.lengthBetween(cleanAdvice, ADVICE_MIN, TEXT_MAX)) {
            errors.put("advice", "Write the advice in 5 to 2000 characters.");
        }
        if (cleanPrescription.length() > TEXT_MAX) {
            errors.put("prescription", "The prescription can be at most 2000 characters.");
        }
        if (cleanNotes.length() > TEXT_MAX) {
            errors.put("privateNotes", "Private notes can be at most 2000 characters.");
        }
        LocalDate followUp = null;
        String rawFollowUp = Validator.trim(followUpDate);
        if (!rawFollowUp.isEmpty()) {
            try {
                followUp = LocalDate.parse(rawFollowUp);
                if (followUp.isBefore(LocalDate.now(clock))) {
                    errors.put("followUpDate", "The follow-up date must be today or later.");
                }
            } catch (DateTimeParseException e) {
                errors.put("followUpDate", "Enter a valid date.");
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        Consultation consultation = new Consultation(0, appointmentId, cleanAdvice,
                cleanPrescription.isEmpty() ? null : cleanPrescription,
                cleanNotes.isEmpty() ? null : cleanNotes, followUp);
        Consultation saved = transactor.run(c -> {
            consultationDao.upsert(c, consultation);
            if (!appointmentDao.updateStatus(c, professionalId, appointmentId, AppointmentStatus.COMPLETED)) {
                // rolls the consultation back too
                throw new AppException("Appointment not found.");
            }
            return consultation;
        });
        notifyPatient(professionalId, appointment, saved);
        return saved;
    }

    /**
     * Tells the patient their advice is ready. Like the appointment reminder this only writes a log line (no mail
     * server in this project), and also adds an ADVICE_SENT row to the activity log. Never fails the save.
     */
    private void notifyPatient(int professionalId, Appointment a, Consultation k) {
        String patient = a.getPatientName() == null || a.getPatientName().isBlank()
                ? "patient #" + a.getPatientId() : a.getPatientName();
        LOG.info("Notification: " + patient + ", your doctor has posted advice for your appointment on "
                + a.getDate() + " (appointment #" + a.getAppointmentId() + ")"
                + (k.getFollowUpDate() == null ? "" : ". Follow-up on " + k.getFollowUpDate()));
        try {
            activityLogDao.log(professionalId, ADVICE_SENT,
                    "patient " + a.getPatientId() + ", appointment " + a.getAppointmentId());
        } catch (AppException e) {
            LOG.log(java.util.logging.Level.WARNING, "Could not write the ADVICE_SENT activity log entry", e);
        }
    }

    /**
     * F8 / BR-8: the health records of the patient of this professional's appointment, read only.
     * Allowed only for a patient the professional has an appointment with. Every call is written to the activity log.
     */
    public List<HealthRecord> patientRecords(int professionalId, int appointmentId) throws AppException {
        Appointment a = ownAppointment(professionalId, appointmentId);
        if (!appointmentDao.hasAppointmentWith(professionalId, a.getPatientId())) {
            throw new AppException("Appointment not found.");
        }
        activityLogDao.log(professionalId, VIEW_RECORDS, "patient " + a.getPatientId() + ", appointment " + appointmentId);
        return recordDao.findByPatient(a.getPatientId());
    }

    private Appointment ownAppointment(int professionalId, int appointmentId) throws AppException {
        Appointment a = appointmentDao.findById(appointmentId).orElse(null);
        if (a == null || a.getProfessionalId() != professionalId) {
            throw new AppException("Appointment not found.");
        }
        return a;
    }
}
