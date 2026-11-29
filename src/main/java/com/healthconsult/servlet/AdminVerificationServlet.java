package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Page;
import com.healthconsult.model.VerificationRecord;
import com.healthconsult.service.VerificationService;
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

/**
 * Doctor verification. GET shows the pending professionals and the recent decisions. POST action is approve or
 * reject (params professionalId, reason for reject). RoleFilter guards /admin/*.
 */
@WebServlet("/admin/verification")
public class AdminVerificationServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminVerificationServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/admin/verification.jsp";

    private final VerificationService service;

    public AdminVerificationServlet() {
        this(new VerificationService());
    }

    AdminVerificationServlet(VerificationService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Page<VerificationRecord> pager = Page.of(service.pending(), Page.parse(req.getParameter("page")), Page.DEFAULT_SIZE);
            req.setAttribute("pending", pager.getItems());
            req.setAttribute("pager", pager);
            req.setAttribute("pagerPath", "/admin/verification");
            req.setAttribute("pagerQuery", "");
            req.setAttribute("decisions", service.recentDecisions());
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load the verification page", e);
            req.setAttribute("pending", List.of());
            req.setAttribute("decisions", List.of());
            req.setAttribute("errors", Map.of("general", "Could not load the verification page. Please try again."));
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        int adminId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        String action = Validator.trim(req.getParameter("action"));
        try {
            int professionalId = Integer.parseInt(Validator.trim(req.getParameter("professionalId")));
            switch (action) {
                case "approve" -> {
                    service.approve(adminId, professionalId);
                    session.setAttribute(SessionKeys.FLASH_SUCCESS, "Professional verified.");
                }
                case "reject" -> {
                    service.reject(adminId, professionalId, req.getParameter("reason"));
                    session.setAttribute(SessionKeys.FLASH_SUCCESS, "Professional rejected.");
                }
                default -> session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            }
        } catch (ValidationException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getErrors().getOrDefault("reason", e.getMessage()));
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
        } catch (AppException e) {
            LOG.log(Level.INFO, "Verification action refused: " + e.getMessage());
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/verification");
    }
}
