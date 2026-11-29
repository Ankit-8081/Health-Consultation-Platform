package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.service.MessageService;
import com.healthconsult.util.SessionKeys;
import com.healthconsult.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Secure messaging for both roles. GET lists the conversations, GET with {@code ?with=<userId>} opens a thread,
 * POST sends a message and redirects back to the thread (PRG). The side (patient or professional) comes from the
 * servlet path, which RoleFilter already guards, never from a request parameter.
 */
@WebServlet({"/patient/messages", "/pro/messages"})
public class MessagesServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(MessagesServlet.class.getName());

    private final MessageService service;

    public MessagesServlet() {
        this(new MessageService());
    }

    MessagesServlet(MessageService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        int userId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        String base = basePath(req);
        req.setAttribute("messagesBase", base);
        String with = req.getParameter("with");
        if (with == null || with.isBlank()) {
            showList(req, userId, base);
            req.getRequestDispatcher(view(base)).forward(req, resp);
            return;
        }
        try {
            int partnerId = Integer.parseInt(Validator.trim(with));
            req.setAttribute("thread", service.openThread(userId, partnerId));
            req.getRequestDispatcher(view(base)).forward(req, resp);
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            resp.sendRedirect(req.getContextPath() + base);
        } catch (AppException e) {
            LOG.log(Level.INFO, "Conversation refused: " + e.getMessage());
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
            resp.sendRedirect(req.getContextPath() + base);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        int userId = (Integer) session.getAttribute(SessionKeys.USER_ID);
        String base = basePath(req);
        int partnerId;
        try {
            partnerId = Integer.parseInt(Validator.trim(req.getParameter("with")));
        } catch (NumberFormatException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, "That request was not valid.");
            resp.sendRedirect(req.getContextPath() + base);
            return;
        }
        String thread = req.getContextPath() + base + "?with=" + partnerId;
        try {
            service.send(userId, partnerId, req.getParameter("body"));
            session.setAttribute(SessionKeys.FLASH_SUCCESS, "Message sent.");
            resp.sendRedirect(thread);
        } catch (ValidationException e) {
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getErrors().getOrDefault("body", e.getMessage()));
            resp.sendRedirect(thread);
        } catch (AppException e) {
            LOG.log(Level.WARNING, "Message refused: " + e.getMessage());
            session.setAttribute(SessionKeys.FLASH_ERROR, e.getMessage());
            // a stranger must not learn the thread exists, so a refused request goes to the inbox
            resp.sendRedirect(req.getContextPath() + base);
        }
    }

    private void showList(HttpServletRequest req, int userId, String base) {
        try {
            req.setAttribute("conversations", service.conversationsOf(userId));
            if ("/patient/messages".equals(base)) {
                req.setAttribute("partners", service.partnersOf(userId));
            }
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load conversations", e);
            req.setAttribute("errors", Map.of("general", "Could not load your messages. Please try again."));
        }
    }

    private static String view(String base) {
        return "/WEB-INF/views" + base + ".jsp";
    }

    /** "/pro/messages" or "/patient/messages", taken from the servlet path. */
    static String basePath(HttpServletRequest req) {
        String path = req.getServletPath();
        return path != null && path.startsWith("/pro/") ? "/pro/messages" : "/patient/messages";
    }
}
