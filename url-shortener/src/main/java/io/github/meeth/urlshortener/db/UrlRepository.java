package io.github.meeth.urlshortener.db;

/*
 * ============================================================
 * PostgreSQL schema — run this once before starting the app:
 * ============================================================
 *
 *   CREATE TABLE IF NOT EXISTS urls (
 *       id          SERIAL PRIMARY KEY,
 *       code        VARCHAR(10)  NOT NULL UNIQUE,
 *       original_url TEXT        NOT NULL,
 *       hit_count   INTEGER      NOT NULL DEFAULT 0,
 *       created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
 *   );
 *
 * ============================================================
 */

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Handles all database operations for the URL shortener.
 * Uses plain JDBC — no ORM.
 */
public class UrlRepository {

    private final String dbUrl;
    private final String dbUsername;
    private final String dbPassword;

    public UrlRepository() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new RuntimeException("db.properties not found on classpath");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load db.properties", e);
        }

        this.dbUrl      = props.getProperty("db.url");
        this.dbUsername = props.getProperty("db.username");
        this.dbPassword = props.getProperty("db.password");

        // Load the PostgreSQL JDBC driver explicitly (required for some containers)
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC driver not found", e);
        }
    }

    /** Opens and returns a new JDBC connection. Caller is responsible for closing it. */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }

    // ------------------------------------------------------------------
    // save
    // ------------------------------------------------------------------

    /**
     * Persists a new short-code → original-URL mapping.
     *
     * TODO: Step 1 — open a connection via getConnection()
     * TODO: Step 2 — prepare the SQL:
     *                  INSERT INTO urls (code, original_url) VALUES (?, ?)
     * TODO: Step 3 — bind parameter 1 to `code` and parameter 2 to `originalUrl`
     * TODO: Step 4 — call executeUpdate() to run the insert
     * TODO: Step 5 — close the PreparedStatement and Connection in a finally block
     *                (or use try-with-resources)
     */
    public void save(String code, String originalUrl) throws SQLException {
        // TODO: implement as described above
        String sql = "INSERT INTO urls (code, original_url) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // TODO: ps.setString(1, code);
            // TODO: ps.setString(2, originalUrl);
            // TODO: ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    // findByCode
    // ------------------------------------------------------------------

    /**
     * Looks up the original URL for a given short code.
     * Returns null if no matching record is found.
     *
     * TODO: Step 1 — open a connection via getConnection()
     * TODO: Step 2 — prepare the SQL:
     *                  SELECT original_url FROM urls WHERE code = ?
     * TODO: Step 3 — bind parameter 1 to `code`
     * TODO: Step 4 — call executeQuery() and advance the ResultSet with rs.next()
     * TODO: Step 5 — if a row exists, return rs.getString("original_url")
     * TODO: Step 6 — if no row exists, return null
     * TODO: Step 7 — close resources in a finally block (or try-with-resources)
     */
    public String findByCode(String code) throws SQLException {
        // TODO: implement as described above
        String sql = "SELECT original_url FROM urls WHERE code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // TODO: ps.setString(1, code);
            // TODO: try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getString("original_url"); }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // incrementHitCount
    // ------------------------------------------------------------------

    /**
     * Increments the hit_count for the given short code by 1.
     *
     * TODO: Step 1 — open a connection via getConnection()
     * TODO: Step 2 — prepare the SQL:
     *                  UPDATE urls SET hit_count = hit_count + 1 WHERE code = ?
     * TODO: Step 3 — bind parameter 1 to `code`
     * TODO: Step 4 — call executeUpdate()
     * TODO: Step 5 — close resources in a finally block (or try-with-resources)
     */
    public void incrementHitCount(String code) throws SQLException {
        // TODO: implement as described above
        String sql = "UPDATE urls SET hit_count = hit_count + 1 WHERE code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // TODO: ps.setString(1, code);
            // TODO: ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    // findAll
    // ------------------------------------------------------------------

    /**
     * Returns every row in the urls table as a list of maps.
     * Each map contains keys: "code", "original_url", "hit_count", "created_at".
     *
     * TODO: Step 1 — open a connection via getConnection()
     * TODO: Step 2 — prepare the SQL:
     *                  SELECT code, original_url, hit_count, created_at
     *                  FROM urls ORDER BY created_at DESC
     * TODO: Step 3 — call executeQuery() and iterate the ResultSet with rs.next()
     * TODO: Step 4 — for each row, create a Map<String, Object> and put:
     *                  "code"         → rs.getString("code")
     *                  "original_url" → rs.getString("original_url")
     *                  "hit_count"    → rs.getInt("hit_count")
     *                  "created_at"   → rs.getTimestamp("created_at").toString()
     * TODO: Step 5 — add each map to the list and return the list
     * TODO: Step 6 — close resources in a finally block (or try-with-resources)
     */
    public List<Map<String, Object>> findAll() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        // TODO: implement as described above
        String sql = "SELECT code, original_url, hit_count, created_at FROM urls ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // TODO: while (rs.next()) {
            //           Map<String, Object> row = new HashMap<>();
            //           row.put("code",         rs.getString("code"));
            //           row.put("original_url", rs.getString("original_url"));
            //           row.put("hit_count",    rs.getInt("hit_count"));
            //           row.put("created_at",   rs.getTimestamp("created_at").toString());
            //           results.add(row);
            //       }
        }
        return results;
    }
}
