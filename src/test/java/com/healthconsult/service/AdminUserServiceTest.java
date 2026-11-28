package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.NewProfessional;
import com.healthconsult.model.Role;
import com.healthconsult.model.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdminUserServiceTest {

    private static final int ADMIN = 1;
    private static final int OTHER_ADMIN = 9;

    private Fakes3.FakeAdminUserDao users;
    private Fakes3.FakeActivityLogDao log;
    private AdminUserService service;

    @BeforeEach
    void setUp() {
        users = new Fakes3.FakeAdminUserDao();
        log = new Fakes3.FakeActivityLogDao();
        service = new AdminUserService(users, log, new Fakes.FakeTransactor());
        users.add(ADMIN, "System Admin", "admin@health.example", Role.ADMIN, UserStatus.ACTIVE);
        users.add(OTHER_ADMIN, "Second Admin", "admin2@health.example", Role.ADMIN, UserStatus.ACTIVE);
        users.add(2, "Dr. Asha Verma", "asha@health.example", Role.PROFESSIONAL, UserStatus.ACTIVE);
        users.addLicense(2, "LIC-DEMO-0001");
        users.add(4, "Priya Sharma", "priya@health.example", Role.PATIENT, UserStatus.ACTIVE);
        users.add(5, "Arjun Singh", "arjun@health.example", Role.PATIENT, UserStatus.INACTIVE);
    }

    private int create(String email, String license, String password) throws AppException {
        return service.createProfessional(ADMIN, "Dr. New Person", email, "9876543210", "Cardiology", license,
                "MBBS, MD", "7", password);
    }

    private ValidationException invalid(String email, String license, String password) {
        return assertThrows(ValidationException.class, () -> create(email, license, password));
    }

    @Test
    void listFiltersByRole() throws Exception {
        assertEquals(2, service.list("PATIENT", "").size());
        assertEquals(1, service.list("professional", null).size());
    }

    @Test
    void unknownRoleMeansNoFilter() throws Exception {
        assertEquals(5, service.list("HACKER", "").size());
    }

    @Test
    void listSearchesNameAndEmail() throws Exception {
        assertEquals(1, service.list("", "  priya ").size());
        assertEquals(1, service.list("", "ARJUN@health").size());
        assertEquals(0, service.list("", "nobody").size());
    }

    @Test
    void createProfessionalStoresHashedPasswordAndLogs() throws Exception {
        int id = create("New.Doc@Health.Example", "LIC-2026-77", "Secret123");
        NewProfessional saved = users.createdProfessionals.get(0);
        assertEquals("new.doc@health.example", saved.getEmail());
        assertFalse(saved.getPasswordHash().contains("Secret123"));
        assertEquals(7, saved.getExperienceYears());
        assertEquals(Role.PROFESSIONAL, users.byId(id).getRole());
        assertTrue(log.has("PROFESSIONAL_CREATE"));
    }

    @Test
    void emptyFormReportsEveryRequiredField() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.createProfessional(ADMIN, "", "", "", "", "", "", "", ""));
        assertTrue(e.getErrors().containsKey("fullName"));
        assertTrue(e.getErrors().containsKey("email"));
        assertTrue(e.getErrors().containsKey("specialization"));
        assertTrue(e.getErrors().containsKey("licenseNo"));
        assertTrue(e.getErrors().containsKey("experienceYears"));
        assertTrue(e.getErrors().containsKey("password"));
        assertTrue(users.createdProfessionals.isEmpty());
    }

    @Test
    void weakPasswordIsRejected() {
        assertTrue(invalid("x@health.example", "LIC-1", "password").getErrors().containsKey("password"));
        assertTrue(invalid("x@health.example", "LIC-1", "short1").getErrors().containsKey("password"));
        assertTrue(users.createdProfessionals.isEmpty());
    }

    @Test
    void invalidEmailPhoneAndExperienceAreRejected() {
        ValidationException e = assertThrows(ValidationException.class, () -> service.createProfessional(
                ADMIN, "Dr. A", "not-an-email", "123", "Cardiology", "LIC-9", "", "61", "Secret123"));
        assertTrue(e.getErrors().containsKey("email"));
        assertTrue(e.getErrors().containsKey("phone"));
        assertTrue(e.getErrors().containsKey("experienceYears"));
    }

    @Test
    void duplicateEmailIsRejectedOnEmailField() {
        ValidationException e = invalid("ASHA@health.example", "LIC-NEW-1", "Secret123");
        assertNotNull(e.getErrors().get("email"));
        assertFalse(e.getErrors().containsKey("licenseNo"));
        assertTrue(users.createdProfessionals.isEmpty());
    }

    @Test
    void duplicateLicenseIsRejectedOnLicenseField() {
        ValidationException e = invalid("fresh@health.example", "lic-demo-0001", "Secret123");
        assertNotNull(e.getErrors().get("licenseNo"));
        assertFalse(e.getErrors().containsKey("email"));
        assertTrue(users.createdProfessionals.isEmpty());
    }

    @Test
    void deactivatePatientWorksAndIsLogged() throws Exception {
        service.setActive(ADMIN, 4, false);
        assertEquals(UserStatus.INACTIVE, users.byId(4).getStatus());
        assertTrue(log.has("USER_DEACTIVATE"));
    }

    @Test
    void activateInactiveUserWorks() throws Exception {
        service.setActive(ADMIN, 5, true);
        assertEquals(UserStatus.ACTIVE, users.byId(5).getStatus());
        assertTrue(log.has("USER_ACTIVATE"));
    }

    @Test
    void adminCannotDeactivateThemselves() {
        assertThrows(AppException.class, () -> service.setActive(ADMIN, ADMIN, false));
        assertEquals(UserStatus.ACTIVE, users.byId(ADMIN).getStatus());
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void otherAdminsCannotBeDeactivated() {
        assertThrows(AppException.class, () -> service.setActive(ADMIN, OTHER_ADMIN, false));
        assertEquals(UserStatus.ACTIVE, users.byId(OTHER_ADMIN).getStatus());
    }

    @Test
    void unknownUserIsRefused() {
        assertThrows(AppException.class, () -> service.setActive(ADMIN, 999, false));
    }
}
