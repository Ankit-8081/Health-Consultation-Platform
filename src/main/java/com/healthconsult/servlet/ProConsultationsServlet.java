package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.Consultation;
import com.healthconsult.service.ConsultationService;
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

/**
 * F5 + F8: the professional's consultations. GET lists the appointments, GET with {@code ?id=} opens the
 * consultation form and the patient's health records (read only). POST saves, then redirects (PRG).
 */
@WebServlet("/pro/consultations")
public class ProConsultationsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ProConsultationsServlet.class.getName());
    private static final String LIST_VIEW = "/WEB-INF/views/pro/consultations.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/pro/consultation-form.jsp";

    private final ConsultationService service;

    public ProConsultationsServlet() {
        this(new ConsultationService());
    }

    ProConsultationsServlet(ConsultationService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String id = req.getParameter("id");
        if (id == null || id.isBlank()) {
            showList(req, resp, null);
            return;
        }
        HttpSession session = req.getSession(false);
        int professionalId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        try {
            int appointmentId = Integer.parseInt(Validator.trim(id));
            showForm(req, resp, professionalId, appointmentId, null, null);
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            resp.sendRedirect(req.getContextPath() + "/pro/consultations");
        } catch (AppException e) {
            LOG.log(Level.INFO, "Consultation form refused: " + e.getMessage());
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/pro/consultations");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        int professionalId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        int appointmentId;
        try {
            appointmentId = Integer.parseInt(Validator.trim(req.getParameter("appointmentId")));
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            resp.sendRedirect(req.getContextPath() + "/pro/consultations");
            return;
        }
        try {
            service.save(professionalId, appointmentId, req.getParameter("advice"), req.getParameter("prescription"),
                    req.getParameter("privateNotes"), req.getParameter("followUpDate"));
            session.setAttribute(SessionKeys.FLASH_SUCCESS, "Consultation saved and the appointment marked completed.");
            resp.sendRedirect(req.getContextPath() + "/pro/consultations");
        } catch (ValidationException e) {
            try {
                showForm(req, resp, professionalId, appointmentId, e.getErrors(), formValues(req));
            } catch (AppException inner) {
                refuse(req, resp, inner);
            }
        } catch (AppException e) {
            refuse(req, resp, e);
        }
    }

    private void refuse(HttpServletRequest req, HttpServletResponse resp, AppException e) throws IOException {
        LOG.log(Level.WARNING, "Consultation save refused: " + e.getMessage());
        req.getSession(false).setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
        resp.sendRedirect(req.getContextPath() + "/pro/consultations");
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors)
            throws ServletException, IOException {
        int professionalId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        try {
            req.setAttribute("appointments", service.appointmentsOf(professionalId));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load consultations", e);
            errors = Map.of("general", "Could not load your appointments. Please try again.");
        }
        if (errors != null) {
            req.setAttribute("errors", errors);
        }
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    /** Loads the appointment, the saved consultation (if any) and the patient's records, then shows the form. */
    private void showForm(HttpServletRequest req, HttpServletResponse resp, int professionalId, int appointmentId,
                          Map<String, String> errors, Map<String, String> form) throws AppException, ServletException, IOException {
        Appointment appointment = service.openForConsultation(professionalId, appointmentId);
        req.setAttribute("appointment", appointment);
        if (form == null) {
            Consultation saved = service.existing(professionalId, appointmentId).orElse(null);
            if (saved != null) {
                Map<String, String> values = new HashMap<>();
                values.put("advice", saved.getAdvice());
                values.put("prescription", saved.getPrescription() == null ? "" : saved.getPrescription());
                values.put("privateNotes", saved.getPrivateNotes() == null ? "" : saved.getPrivateNotes());
                values.put("followUpDate", saved.getFollowUpDate() == null ? "" : saved.getFollowUpDate().toString());
                form = values;
            }
        }
        try {
            req.setAttribute("records", service.patientRecords(professionalId, appointmentId));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load the patient's records", e);
            errors = errors == null ? Map.of("records", "Could not load the health records.") : errors;
        }
        if (errors != null) {
            req.setAttribute("errors", errors);
        }
        if (form != null) {
            req.setAttribute("form", form);
        }
        req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
    }

    private static Map<String, String> formValues(HttpServletRequest req) {
        Map<String, String> values = new HashMap<>();
        values.put("advice", Validator.trim(req.getParameter("advice")));
        values.put("prescription", Validator.trim(req.getParameter("prescription")));
        values.put("privateNotes", Validator.trim(req.getParameter("privateNotes")));
        values.put("followUpDate", Validator.trim(req.getParameter("followUpDate")));
        return values;
    }
}
