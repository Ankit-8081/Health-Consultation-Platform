package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.RecordType;
import com.healthconsult.service.HealthRecordService;
import com.healthconsult.util.SessionKeys;
import com.healthconsult.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** F7: the patient's health records. GET lists them, POST adds (default) or deletes (action=delete). */
@WebServlet("/patient/records")
public class PatientRecordsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PatientRecordsServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/patient/records.jsp";

    private final HealthRecordService service;

    public PatientRecordsServlet() {
        this(new HealthRecordService());
    }

    PatientRecordsServlet(HealthRecordService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        int patientId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        boolean delete = "delete".equals(req.getParameter("action"));
        try {
            if (delete) {
                service.delete(patientId, Integer.parseInt(Validator.trim(req.getParameter("recordId"))));
                flash(req, "Record deleted.");
            } else {
                service.add(patientId, req.getParameter("type"), req.getParameter("title"),
                        req.getParameter("description"), req.getParameter("recordedOn"));
                flash(req, "Record added.");
            }
            resp.sendRedirect(req.getContextPath() + "/patient/records");
        } catch (ValidationException e) {
            show(req, resp, e.getErrors(), formValues(req));
        } catch (NumberFormatException e) {
            show(req, resp, Map.of("general", "That request was not valid."), null);
        } catch (AppException e) {
            LOG.log(Level.WARNING, "Record change failed: " + e.getMessage());
            show(req, resp, Map.of("general", e.getMessage()), formValues(req));
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors, Map<String, String> form)
            throws ServletException, IOException {
        int patientId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        try {
            req.setAttribute("records", service.list(patientId));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load health records", e);
            errors = Map.of("general", "Could not load your health records. Please try again.");
        }
        req.setAttribute("types", RecordType.values());
        if (errors != null) {
            req.setAttribute("errors", errors);
        }
        if (form != null) {
            req.setAttribute("form", form);
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private static Map<String, String> formValues(HttpServletRequest req) {
        return Map.of("type", Validator.trim(req.getParameter("type")),
                "title", Validator.trim(req.getParameter("title")),
                "description", Validator.trim(req.getParameter("description")),
                "recordedOn", Validator.trim(req.getParameter("recordedOn")));
    }

    private static void flash(HttpServletRequest req, String message) {
        req.getSession(false).setAttribute(SessionKeys.FLASH_SUCCESS, message);
    }
}
