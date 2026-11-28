package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Gender;
import com.healthconsult.model.PatientProfile;
import com.healthconsult.service.PatientProfileService;
import com.healthconsult.util.SessionKeys;
import com.healthconsult.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** F9: the patient's own profile. GET shows it, POST saves it, then redirects (PRG). Email is read only. */
@WebServlet("/patient/profile")
public class PatientProfileServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PatientProfileServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/patient/profile.jsp";

    private final PatientProfileService service;

    public PatientProfileServlet() {
        this(new PatientProfileService());
    }

    PatientProfileServlet(PatientProfileService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        int patientId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        try {
            PatientProfile saved = service.update(patientId, req.getParameter("fullName"), req.getParameter("phone"),
                    req.getParameter("dateOfBirth"), req.getParameter("gender"), req.getParameter("bloodGroup"),
                    req.getParameter("address"), req.getParameter("emergencyContact"));
            session.setAttribute(SessionKeys.USER_NAME, saved.getFullName());
            session.setAttribute(SessionKeys.FLASH_SUCCESS, "Profile updated.");
            resp.sendRedirect(req.getContextPath() + "/patient/profile");
        } catch (ValidationException e) {
            show(req, resp, e.getErrors(), formValues(req));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Profile update failed", e);
            show(req, resp, Map.of("general", e.getMessage()), formValues(req));
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors, Map<String, String> form)
            throws ServletException, IOException {
        int patientId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        try {
            PatientProfile p = service.get(patientId);
            req.setAttribute("email", p.getEmail());
            if (form == null) {
                form = new HashMap<>();
                form.put("fullName", p.getFullName());
                form.put("phone", nullToEmpty(p.getPhone()));
                form.put("dateOfBirth", p.getDateOfBirth() == null ? "" : p.getDateOfBirth().toString());
                form.put("gender", p.getGender() == null ? "" : p.getGender().name());
                form.put("bloodGroup", nullToEmpty(p.getBloodGroup()));
                form.put("address", nullToEmpty(p.getAddress()));
                form.put("emergencyContact", nullToEmpty(p.getEmergencyContact()));
            }
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load the profile", e);
            errors = Map.of("general", "Could not load your profile. Please try again.");
        }
        req.setAttribute("genders", Gender.values());
        req.setAttribute("bloodGroups", PatientProfileService.BLOOD_GROUPS);
        if (errors != null) {
            req.setAttribute("errors", errors);
        }
        if (form != null) {
            req.setAttribute("form", form);
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private static Map<String, String> formValues(HttpServletRequest req) {
        Map<String, String> values = new HashMap<>();
        for (String key : new String[] {"fullName", "phone", "dateOfBirth", "gender", "bloodGroup", "address", "emergencyContact"}) {
            values.put(key, Validator.trim(req.getParameter(key)));
        }
        return values;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
