package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.service.AdminAppointmentService;
import com.healthconsult.util.SessionKeys;
import com.healthconsult.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** F10: all appointments. GET filters by status, from, to. POST (appointmentId) cancels a BOOKED appointment. */
@WebServlet("/admin/appointments")
public class AdminAppointmentsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminAppointmentsServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/admin/appointments.jsp";

    private final AdminAppointmentService service;

    public AdminAppointmentsServlet() {
        this(new AdminAppointmentService());
    }

    AdminAppointmentsServlet(AdminAppointmentService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String status = Validator.trim(req.getParameter("status"));
        String from = Validator.trim(req.getParameter("from"));
        String to = Validator.trim(req.getParameter("to"));
        try {
            com.healthconsult.model.Page<com.healthconsult.model.Appointment> pager = com.healthconsult.model.Page.of(
                    service.list(status, from, to), com.healthconsult.model.Page.parse(req.getParameter("page")),
                    com.healthconsult.model.Page.DEFAULT_SIZE);
            req.setAttribute("appointments", pager.getItems());
            req.setAttribute("pager", pager);
            req.setAttribute("pagerPath", "/admin/appointments");
            req.setAttribute("pagerQuery", AdminUsersServlet.query("status", status, "from", from, "to", to));
        } catch (ValidationException e) {
            req.setAttribute("appointments", List.of());
            req.setAttribute("errors", e.getErrors());
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load appointments", e);
            req.setAttribute("appointments", List.of());
            req.setAttribute("errors", Map.of("general", "Could not load the appointments. Please try again."));
        }
        req.setAttribute("statuses", AppointmentStatus.values());
        req.setAttribute("filterStatus", status);
        req.setAttribute("filterFrom", from);
        req.setAttribute("filterTo", to);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        int adminId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        try {
            service.cancel(adminId, Integer.parseInt(Validator.trim(req.getParameter("appointmentId"))));
            session.setAttribute(SessionKeys.FLASH_SUCCESS, "Appointment cancelled.");
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
        } catch (AppException e) {
            LOG.log(Level.INFO, "Admin cancel refused: " + e.getMessage());
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/appointments");
    }
}
