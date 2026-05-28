package io.github.meeth.urlshortener.servlet;

import io.github.meeth.urlshortener.service.UrlShortenerService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Accepts a long URL via POST and returns a short code.
 *
 * Endpoint: POST /shorten
 * Request parameter: "url" — the long URL to shorten
 * Response: plain-text short code (e.g. "aB3xYz")
 */
@WebServlet(name = "ShortenServlet", urlPatterns = "/shorten")
public class ShortenServlet extends HttpServlet {

    private UrlShortenerService urlShortenerService;

    @Override
    public void init() throws ServletException {
        urlShortenerService = new UrlShortenerService();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // TODO: Step 1 — get the "url" parameter from the request:
        //                  String longUrl = req.getParameter("url");

        // TODO: Step 2 — validate the parameter is not null and not blank;
        //                  if invalid, send HTTP 400:
        //                  resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing or empty 'url' parameter");
        //                  return;

        // TODO: Step 3 — call the service to generate a short code:
        //                  String code = urlShortenerService.shorten(longUrl);
        //                  (wrap in try/catch SQLException and send 500 on error)

        // TODO: Step 4 — build the full short URL using the request's scheme + host + port:
        //                  String base = req.getScheme() + "://" + req.getServerName()
        //                                + (req.getServerPort() != 80 && req.getServerPort() != 443
        //                                   ? ":" + req.getServerPort() : "");
        //                  String shortUrl = base + req.getContextPath() + "/r/" + code;

        // TODO: Step 5 — write the short URL as a plain-text response:
        //                  resp.setContentType("text/plain;charset=UTF-8");
        //                  resp.getWriter().write(shortUrl);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // GET is not supported on this endpoint; redirect to the index page
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
