package io.github.meeth.urlshortener.servlet;

import io.github.meeth.urlshortener.service.UrlShortenerService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Resolves a short code and redirects the browser to the original URL.
 *
 * Endpoint: GET /r/{code}
 * Path info: the short code is the last segment of the URL (e.g. /r/aB3xYz → code = "aB3xYz")
 */
@WebServlet(name = "RedirectServlet", urlPatterns = "/r/*")
public class RedirectServlet extends HttpServlet {

    private UrlShortenerService urlShortenerService;

    @Override
    public void init() throws ServletException {
        urlShortenerService = new UrlShortenerService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // TODO: Step 1 — extract the short code from the URL path info:
        //                  String pathInfo = req.getPathInfo();   // e.g. "/aB3xYz"
        //                  if (pathInfo == null || pathInfo.length() <= 1) {
        //                      resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing short code");
        //                      return;
        //                  }
        //                  String code = pathInfo.substring(1);   // strip leading "/"

        // TODO: Step 2 — look up the original URL via the service:
        //                  String originalUrl = urlShortenerService.getOriginalUrl(code);
        //                  (wrap in try/catch SQLException and send 500 on error)

        // TODO: Step 3 — if the original URL is null (code not found), send HTTP 404:
        //                  resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Short code not found: " + code);
        //                  return;

        // TODO: Step 4 — redirect the browser to the original URL with HTTP 302:
        //                  resp.sendRedirect(originalUrl);
    }
}
