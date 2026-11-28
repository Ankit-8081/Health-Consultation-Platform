package com.healthconsult.servlet;

import com.healthconsult.exception.AppException;
import com.healthconsult.service.AdviceService;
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

/** F6: the patient's medical advice, prescriptions and follow-ups. Read only. */
@WebServlet("/patient/advice")
public class PatientAdviceServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PatientAdviceServlet.class.getName());

    private final AdviceService service;

    public PatientAdviceServlet() {
        this(new AdviceService());
    }

    PatientAdviceServlet(AdviceService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int patientId = (Integer) req.getSession(false).getAttribute(SessionKeys.USER_ID);
        try {
            req.setAttribute("advice", service.adviceOf(patientId));
        } catch (AppException e) {
            LOG.log(Level.SEVERE, "Could not load advice", e);
            req.setAttribute("errors", Map.of("general", "Could not load your medical advice. Please try again."));
        }
        req.getRequestDispatcher("/WEB-INF/views/patient/advice.jsp").forward(req, resp);
    }
}
