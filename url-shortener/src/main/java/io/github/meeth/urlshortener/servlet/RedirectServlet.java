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
 * Resolves a short code and redirects the browser to the original URL.
 *
 * Endpoint: GET /r/{code}
 * Response: 302 redirect to the original URL, 404 if code not found
 */
@WebServlet(name = "RedirectServlet", urlPatterns = "/r/*")
public class RedirectServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(RedirectServlet.class.getName());

    private UrlShortenerService urlShortenerService;

    @Override
    public void init() throws ServletException {
        urlShortenerService = new UrlShortenerService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Step 1 — extract the short code from the path  e.g. /r/aB3xYz → "aB3xYz"
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing short code");
            return;
        }
        String code = pathInfo.substring(1); // strip the leading "/"

        // Step 2 — look up the original URL (also increments hit count)
        String originalUrl;
        try {
            originalUrl = urlShortenerService.getOriginalUrl(code);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error while resolving code: " + code, e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
            return;
        }

        // Step 3 — 404 if the code doesn't exist
        if (originalUrl == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Short code not found: " + code);
            return;
        }

        // Step 4 — redirect to the original URL
        resp.sendRedirect(originalUrl);
    }
}
