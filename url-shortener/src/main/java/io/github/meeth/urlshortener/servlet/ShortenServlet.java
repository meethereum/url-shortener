package io.github.meeth.urlshortener.servlet;

import io.github.meeth.urlshortener.service.UrlShortenerService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Accepts a long URL via POST and returns the full short URL as plain text.
 *
 * Endpoint : POST /shorten
 * Parameter: url — the long URL to shorten
 * Response : plain-text full short URL, e.g. http://localhost:8080/r/aB3xYz
 */
@WebServlet(name = "ShortenServlet", urlPatterns = "/shorten")
public class ShortenServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ShortenServlet.class.getName());

    private UrlShortenerService urlShortenerService;

    @Override
    public void init() throws ServletException {
        urlShortenerService = new UrlShortenerService();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Step 1 — read the "url" parameter
        String longUrl = req.getParameter("url");

        // Step 2 — validate: must be non-null and non-blank
        if (longUrl == null || longUrl.trim().isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing or empty 'url' parameter");
            return;
        }
        longUrl = longUrl.trim();

        // Step 3 — generate and persist the short code
        String code;
        try {
            code = urlShortenerService.shorten(longUrl);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error while shortening URL", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
            return;
        }

        // Step 4 — build the full short URL
        String scheme = req.getScheme();
        String host   = req.getServerName();
        int    port   = req.getServerPort();
        String base   = scheme + "://" + host
                + ((port == 80 || port == 443) ? "" : ":" + port);
        String contextPath = req.getContextPath(); // "" when deployed at root
        String shortUrl = base + contextPath + "/r/" + code;

        // Step 5 — return the short URL as plain text
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().write(shortUrl);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
