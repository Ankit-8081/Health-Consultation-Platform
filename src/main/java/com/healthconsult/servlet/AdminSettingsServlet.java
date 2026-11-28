package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Settings;
import com.healthconsult.service.SettingsService;
import com.healthconsult.util.SessionKeys;
import com.healthconsult.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** F12: system settings. GET shows the form, POST saves (fields slotMinutes, maxBookingsPerDay, bookingWindowDays, cancelBeforeHours). */
@WebServlet("/admin/settings")
public class AdminSettingsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminSettingsServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/admin/settings.jsp";

    private final SettingsService service;

    public AdminSettingsServlet() {
        this(new SettingsService());
    }

    AdminSettingsServlet(SettingsService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        int adminId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        try {
            service.save(adminId, req.getParameter("slotMinutes"), req.getParameter("maxBookingsPerDay"),
                    req.getParameter("bookingWindowDays"), req.getParameter("cancelBeforeHours"));
            req.getSession(false).setAttribute(SessionKeys.FLASH_SUCCESS, "Settings saved.");
            resp.sendRedirect(req.getContextPath() + "/admin/settings");
        } catch (ValidationException e) {
            show(req, resp, e.getErrors(), formValues(req));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Settings change failed", e);
            show(req, resp, Map.of("general", "Could not save the settings. Please try again."), formValues(req));
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors, Map<String, String> form)
            throws ServletException, IOException {
        if (form == null) {
            try {
                Settings s = service.current();
                form = new HashMap<>();
                form.put("slotMinutes", String.valueOf(s.getSlotMinutes()));
                form.put("maxBookingsPerDay", String.valueOf(s.getMaxBookingsPerDay()));
                form.put("bookingWindowDays", String.valueOf(s.getBookingWindowDays()));
                form.put("cancelBeforeHours", String.valueOf(s.getCancelBeforeHours()));
            } catch (AppException e) {
                LOG.log(Level.SEVERE, "Could not load settings", e);
                errors = Map.of("general", "Could not load the settings. Please try again.");
            }
        }
        req.setAttribute("slotChoices", service.slotChoices());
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
        for (String f : new String[] {"slotMinutes", "maxBookingsPerDay", "bookingWindowDays", "cancelBeforeHours"}) {
            values.put(f, Validator.trim(req.getParameter(f)));
        }
        return values;
    }
}
