package com.healthconsult.filter;

import com.healthconsult.util.CsrfToken;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Blocks cross-site request forgery. Every session gets a random token (shown to JSPs as csrfToken);
 * every POST must send it back in the hidden field {@value CsrfToken#PARAM}, otherwise the request is
 * answered with 403 before any servlet runs. Mapped first in web.xml. Static files are skipped.
 */
public class CsrfFilter implements Filter {

    private static final Logger LOG = Logger.getLogger(CsrfFilter.class.getName());
    private static final List<String> SKIPPED_PREFIXES = List.of("/css/", "/js/", "/images/");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI().substring(request.getContextPath().length());
        for (String prefix : SKIPPED_PREFIXES) {
            if (path.startsWith(prefix)) {
                chain.doFilter(req, res);
                return;
            }
        }

        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(CsrfToken.SESSION_ATTR);
        if (token == null) {
            token = CsrfToken.generate();
            session.setAttribute(CsrfToken.SESSION_ATTR, token);
        }

        if (CsrfToken.needsCheck(request.getMethod())
                && !CsrfToken.matches(token, request.getParameter(CsrfToken.PARAM))) {
            LOG.warning("CSRF check failed for " + request.getMethod() + " " + path);
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }
}
