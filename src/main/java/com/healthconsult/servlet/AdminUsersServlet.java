package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Role;
import com.healthconsult.service.AdminUserService;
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
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F4: user management. GET lists users (query params role, q). POST action is one of
 * deactivate, activate (param userId) or createProfessional (the form fields). RoleFilter guards /admin/*.
 */
@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminUsersServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/admin/users.jsp";
    private static final List<String> FORM_FIELDS = List.of(
            "fullName", "email", "phone", "specialization", "licenseNo", "qualification", "experienceYears");

    private final AdminUserService service;

    public AdminUsersServlet() {
        this(new AdminUserService());
    }

    AdminUsersServlet(AdminUserService service) {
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
        int adminId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        String action = Validator.trim(req.getParameter("action"));
        try {
            switch (action) {
                case "deactivate" -> {
                    service.setActive(adminId, Integer.parseInt(Validator.trim(req.getParameter("userId"))), false);
                    session.setAttribute(SessionKeys.FLASH_SUCCESS, "User deactivated.");
                }
                case "activate" -> {
                    service.setActive(adminId, Integer.parseInt(Validator.trim(req.getParameter("userId"))), true);
                    session.setAttribute(SessionKeys.FLASH_SUCCESS, "User activated.");
                }
                case "createProfessional" -> {
                    service.createProfessional(adminId, req.getParameter("fullName"), req.getParameter("email"),
                            req.getParameter("phone"), req.getParameter("specialization"), req.getParameter("licenseNo"),
                            req.getParameter("qualification"), req.getParameter("experienceYears"),
                            req.getParameter("password"));
                    session.setAttribute(SessionKeys.FLASH_SUCCESS, "Professional account created. It must be verified before patients can book.");
                }
                default -> session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/users");
        } catch (ValidationException e) {
            show(req, resp, e.getErrors(), formValues(req));
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            resp.sendRedirect(req.getContextPath() + "/admin/users");
        } catch (AppException e) {
            LOG.log(Level.INFO, "User action refused: " + e.getMessage());
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/users");
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors, Map<String, String> form)
            throws ServletException, IOException {
        String role = Validator.trim(req.getParameter("role"));
        String q = Validator.trim(req.getParameter("q"));
        // after a failed POST the filters are not in the request, so the full list is shown
        try {
            com.healthconsult.model.Page<com.healthconsult.model.UserSummary> pager = com.healthconsult.model.Page.of(
                    service.list(role, q), com.healthconsult.model.Page.parse(req.getParameter("page")),
                    com.healthconsult.model.Page.DEFAULT_SIZE);
            req.setAttribute("users", pager.getItems());
            req.setAttribute("pager", pager);
            req.setAttribute("pagerPath", "/admin/users");
            req.setAttribute("pagerQuery", query("role", role, "q", q));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load users", e);
            errors = Map.of("general", "Could not load the users. Please try again.");
        }
        req.setAttribute("roles", Role.values());
        req.setAttribute("filterRole", Role.fromName(role.toUpperCase()).map(Role::name).orElse(""));
        req.setAttribute("filterQuery", q);
        if (errors != null) {
            req.setAttribute("errors", errors);
        }
        if (form != null) {
            req.setAttribute("form", form);
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    /** The create form's values for redisplay. The password is never sent back. */
    private static Map<String, String> formValues(HttpServletRequest req) {
        Map<String, String> values = new HashMap<>();
        for (String f : FORM_FIELDS) {
            values.put(f, Validator.trim(req.getParameter(f)));
        }
        return values;
    }

    /** Filters as an encoded query string that ends with "&" (or is empty), so the pager can append page=N. */
    static String query(String... namesAndValues) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < namesAndValues.length; i += 2) {
            if (!namesAndValues[i + 1].isEmpty()) {
                sb.append(namesAndValues[i]).append('=')
                        .append(java.net.URLEncoder.encode(namesAndValues[i + 1], java.nio.charset.StandardCharsets.UTF_8))
                        .append('&');
            }
        }
        return sb.toString();
    }
}
