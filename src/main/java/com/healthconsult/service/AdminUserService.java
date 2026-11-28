package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.ActivityLogDaoImpl;
import com.healthconsult.dao.AdminUserDao;
import com.healthconsult.dao.AdminUserDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.NewProfessional;
import com.healthconsult.model.Role;
import com.healthconsult.model.UserStatus;
import com.healthconsult.model.UserSummary;
import com.healthconsult.util.DbTransactor;
import com.healthconsult.util.PasswordUtil;
import com.healthconsult.util.Transactor;
import com.healthconsult.util.Validator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** F4: admin user management. No HTTP types here. Every change is written to activity_log. */
public class AdminUserService {

    private static final Pattern LICENSE = Pattern.compile("^[A-Za-z0-9/-]{3,40}$");
    private static final int MAX_SEARCH = 100;

    private final AdminUserDao userDao;
    private final ActivityLogDao activityLog;
    private final Transactor transactor;

    public AdminUserService() {
        this(new AdminUserDaoImpl(), new ActivityLogDaoImpl(), new DbTransactor());
    }

    public AdminUserService(AdminUserDao userDao, ActivityLogDao activityLog, Transactor transactor) {
        this.userDao = userDao;
        this.activityLog = activityLog;
        this.transactor = transactor;
    }

    /** @param roleName optional role filter (unknown text means no filter); @param term optional name or email search */
    public List<UserSummary> list(String roleName, String term) throws AppException {
        Role role = Role.fromName(Validator.trim(roleName).toUpperCase(Locale.ROOT)).orElse(null);
        String clean = Validator.trim(term);
        if (clean.length() > MAX_SEARCH) {
            clean = clean.substring(0, MAX_SEARCH);
        }
        return userDao.search(role, clean);
    }

    /**
     * Activates or deactivates an account.
     *
     * @throws AppException the target is the admin themselves, is any admin, or does not exist
     */
    public void setActive(int adminId, int targetId, boolean active) throws AppException {
        UserSummary target = userDao.findSummary(targetId).orElseThrow(() -> new AppException("User not found."));
        if (target.getUserId() == adminId) {
            throw new AppException("You cannot change your own account.");
        }
        if (target.getRole() == Role.ADMIN) {
            throw new AppException("Administrator accounts cannot be activated or deactivated here.");
        }
        UserStatus status = active ? UserStatus.ACTIVE : UserStatus.INACTIVE;
        userDao.updateStatus(targetId, status);
        activityLog.log(adminId, active ? "USER_ACTIVATE" : "USER_DEACTIVATE", "userId=" + targetId);
    }

    /**
     * Creates a professional (users row + professional_profiles row in ONE transaction).
     *
     * @throws ValidationException invalid fields, duplicate email (field "email") or license (field "licenseNo")
     */
    public int createProfessional(int adminId, String fullName, String email, String phone, String specialization,
                                  String licenseNo, String qualification, String experienceYears,
                                  String password) throws AppException {
        String name = Validator.trim(fullName);
        String cleanEmail = Validator.trim(email).toLowerCase(Locale.ROOT);
        String cleanPhone = Validator.trim(phone);
        String spec = Validator.trim(specialization);
        String license = Validator.trim(licenseNo);
        String qual = Validator.trim(qualification);

        Map<String, String> errors = new LinkedHashMap<>();
        if (!Validator.lengthBetween(name, 2, 100)) {
            errors.put("fullName", "Enter the full name (2 to 100 characters).");
        }
        if (cleanEmail.isEmpty()) {
            errors.put("email", "Enter an email address.");
        } else if (!Validator.isValidEmail(cleanEmail)) {
            errors.put("email", "Enter a valid email address.");
        }
        if (!cleanPhone.isEmpty() && !Validator.isValidPhone(cleanPhone)) {
            errors.put("phone", "Enter a 10 digit phone number, or leave it empty.");
        }
        if (!Validator.lengthBetween(spec, 2, 80)) {
            errors.put("specialization", "Enter the specialization (2 to 80 characters).");
        }
        if (!LICENSE.matcher(license).matches()) {
            errors.put("licenseNo", "Enter the license number (3 to 40 letters, digits, - or /).");
        }
        if (qual.length() > 120) {
            errors.put("qualification", "Qualification can have at most 120 characters.");
        }
        int years = parseYears(experienceYears);
        if (years < 0) {
            errors.put("experienceYears", "Enter the years of experience as a whole number from 0 to 60.");
        }
        if (!Validator.isStrongPassword(password)) {
            errors.put("password", "Use 8 to 64 characters with at least one letter and one number.");
        }
        if (!errors.containsKey("email") && userDao.emailExists(cleanEmail)) {
            errors.put("email", "This email is already registered.");
        }
        if (!errors.containsKey("licenseNo") && userDao.licenseExists(license)) {
            errors.put("licenseNo", "This license number is already registered.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        NewProfessional pro = new NewProfessional(name, cleanEmail, cleanPhone.isEmpty() ? null : cleanPhone,
                PasswordUtil.hash(password), spec, license, qual.isEmpty() ? null : qual, years);
        int id = transactor.run(c -> userDao.insertProfessional(c, pro));
        activityLog.log(adminId, "PROFESSIONAL_CREATE", "userId=" + id + ", license=" + license);
        return id;
    }

    /** 0 to 60, or -1 when it is not a valid number. */
    private static int parseYears(String text) {
        try {
            int v = Integer.parseInt(Validator.trim(text));
            return v >= 0 && v <= 60 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
