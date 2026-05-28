package io.github.meeth.urlshortener.servlet;

import io.github.meeth.urlshortener.db.UrlRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Returns statistics for all shortened URLs as a JSON array.
 *
 * Endpoint: GET /stats
 * Response: application/json — array of objects with code, original_url, hit_count, created_at
 */
@WebServlet(name = "StatsServlet", urlPatterns = "/stats")
public class StatsServlet extends HttpServlet {

    private UrlRepository urlRepository;

    @Override
    public void init() throws ServletException {
        urlRepository = new UrlRepository();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");

        List<Map<String, Object>> rows;
        try {
            rows = urlRepository.findAll();
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Database error: " + escapeJson(e.getMessage()) + "\"}");
            return;
        }

        PrintWriter out = resp.getWriter();
        out.write("[");
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            out.write("{");
            out.write("\"code\":"         + jsonString((String) row.get("code"))         + ",");
            out.write("\"original_url\":" + jsonString((String) row.get("original_url")) + ",");
            out.write("\"hit_count\":"    + row.get("hit_count")                         + ",");
            out.write("\"created_at\":"   + jsonString(String.valueOf(row.get("created_at"))));
            out.write("}");
            if (i < rows.size() - 1) {
                out.write(",");
            }
        }
        out.write("]");
    }

    /** Wraps a string value in JSON double-quotes and escapes special characters. */
    private String jsonString(String value) {
        if (value == null) return "null";
        return "\"" + escapeJson(value) + "\"";
    }

    /** Escapes characters that are special inside a JSON string. */
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
