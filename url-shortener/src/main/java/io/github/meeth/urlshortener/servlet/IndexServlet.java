package io.github.meeth.urlshortener.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Serves the main index page (index.html) for GET requests to "/" and "/index.html".
 */
@WebServlet(name = "IndexServlet", urlPatterns = {"/", "/index.html"})
public class IndexServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Forward the request to the static index.html located in /webapp
        RequestDispatcher dispatcher = req.getServletContext()
                                          .getRequestDispatcher("/index.html");
        dispatcher.forward(req, resp);
    }
}
