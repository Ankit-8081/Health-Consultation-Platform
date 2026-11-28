package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.service.AnalyticsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** F13: read-only analytics. GET only. */
@WebServlet("/admin/analytics")
public class AdminAnalyticsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminAnalyticsServlet.class.getName());

    private final AnalyticsService service;

    public AdminAnalyticsServlet() {
        this(new AnalyticsService());
    }

    AdminAnalyticsServlet(AnalyticsService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("report", service.report());
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not build the analytics report", e);
            req.setAttribute("errors", Map.of("general", "Could not load the analytics. Please try again."));
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/analytics.jsp").forward(req, resp);
    }
}
