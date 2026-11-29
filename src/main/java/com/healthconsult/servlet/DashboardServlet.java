package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.DashboardData;
import com.healthconsult.service.DashboardService;
import com.healthconsult.service.VerificationService;
import com.healthconsult.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The three dashboards. RoleFilter has already checked the role by URL prefix. Each page gets a
 * {@code dash} attribute with real counts and lists (the professional page also gets {@code verification}); if the database is down the page still opens, with an error box.
 */
@WebServlet(urlPatterns = {"/patient/dashboard", "/pro/dashboard", "/admin/dashboard"})
public class DashboardServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(DashboardServlet.class.getName());

    private final DashboardService service;
    private final VerificationService verification;

    public DashboardServlet() {
        this(new DashboardService(), new VerificationService());
    }

    DashboardServlet(DashboardService service) {
        this(service, new VerificationService());
    }

    DashboardServlet(DashboardService service, VerificationService verification) {
        this.service = service;
        this.verification = verification;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        int userId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        try {
            DashboardData data;
            if ("/patient/dashboard".equals(path)) {
                data = service.forPatient(userId);
            } else if ("/pro/dashboard".equals(path)) {
                data = service.forProfessional(userId);
            } else {
                data = service.forAdmin();
            }
            req.setAttribute("dash", data);
            if ("/pro/dashboard".equals(path)) {
                req.setAttribute("verification", verification.infoFor(userId));
            }
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load the dashboard", e);
            req.setAttribute("errors", Map.of("general", "Could not load your dashboard numbers. Please try again."));
        }
        req.getRequestDispatcher("/WEB-INF/views" + path + ".jsp").forward(req, resp);
    }
}
