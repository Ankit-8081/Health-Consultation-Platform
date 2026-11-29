package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.ActivityLogDaoImpl;
import com.healthconsult.dao.VerificationDao;
import com.healthconsult.dao.VerificationDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.VerificationInfo;
import com.healthconsult.model.VerificationRecord;
import com.healthconsult.model.VerificationStatus;
import com.healthconsult.util.Validator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Doctor verification. No HTTP types here. Approve is allowed for PENDING or REJECTED, reject for PENDING or VERIFIED;
 * a decision that would not change the status is refused. Every decision is written to activity_log.
 */
public class VerificationService {

    private static final Logger LOG = Logger.getLogger(VerificationService.class.getName());
    static final int RECENT_LIMIT = 10;
    static final String VERIFY = "VERIFY_DOCTOR";
    static final String REJECT = "REJECT_DOCTOR";

    private final VerificationDao dao;
    private final ActivityLogDao activityLog;

    public VerificationService() {
        this(new VerificationDaoImpl(), new ActivityLogDaoImpl());
    }

    public VerificationService(VerificationDao dao, ActivityLogDao activityLog) {
        this.dao = dao;
        this.activityLog = activityLog;
    }

    public List<VerificationRecord> pending() throws AppException {
        return dao.findPending();
    }

    public List<VerificationRecord> recentDecisions() throws AppException {
        return dao.findRecentDecisions(RECENT_LIMIT);
    }

    public int pendingCount() throws AppException {
        return dao.countPending();
    }

    /** What the professional's own dashboard shows. Unknown ids count as VERIFIED so no banner appears. */
    public VerificationInfo infoFor(int professionalId) throws AppException {
        return dao.findInfo(professionalId).orElse(new VerificationInfo(VerificationStatus.VERIFIED, null));
    }

    /** @throws AppException unknown professional ("Professional not found.") or already verified ("Already verified.") */
    public void approve(int adminId, int professionalId) throws AppException {
        VerificationRecord pro = decide(adminId, professionalId, VerificationStatus.VERIFIED, null);
        activityLog.log(adminId, VERIFY, "professionalId=" + professionalId);
        notifyProfessional(pro, "your account was verified");
    }

    /**
     * @param reason required, 5 to 255 characters; shown to the professional on their dashboard
     * @throws ValidationException bad reason (field "reason")
     * @throws AppException        unknown professional or already rejected ("Already rejected.")
     */
    public void reject(int adminId, int professionalId, String reason) throws AppException {
        String clean = Validator.trim(reason);
        if (!Validator.lengthBetween(clean, 5, 255)) {
            throw new ValidationException("reason", "Enter a reason of 5 to 255 characters.");
        }
        VerificationRecord pro = decide(adminId, professionalId, VerificationStatus.REJECTED, clean);
        activityLog.log(adminId, REJECT, "professionalId=" + professionalId + ", reason=" + clean);
        notifyProfessional(pro, "your account was rejected: " + clean);
    }

    private VerificationRecord decide(int adminId, int professionalId, VerificationStatus target, String reason)
            throws AppException {
        VerificationRecord pro = dao.findById(professionalId).orElseThrow(() -> new AppException("Professional not found."));
        if (pro.getStatus() == target || !dao.updateStatus(professionalId, target, adminId, reason)) {
            throw new AppException("Already " + target.label() + ".");
        }
        return pro;
    }

    /**
     * Tells the professional about the decision. Like ConsultationService.notifyPatient this only writes a log line
     * (no mail server in this project) and never fails the decision.
     */
    private static void notifyProfessional(VerificationRecord pro, String message) {
        try {
            String name = pro.getFullName() == null || pro.getFullName().isBlank()
                    ? "professional #" + pro.getProfessionalId() : pro.getFullName().trim();
            String shown = name.regionMatches(true, 0, "Dr", 0, 2) ? name : "Dr. " + name;
            LOG.info("Notification: " + shown + ", " + message);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Could not write the verification notification", e);
        }
    }
}
