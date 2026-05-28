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

    /**
     * Persists a new short-code → original-URL mapping.
     */
    public void save(String code, String originalUrl) throws SQLException {
        String sql = "INSERT INTO urls (code, original_url) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, originalUrl);
            ps.executeUpdate();
        }
    }

    /**
     * Looks up the original URL for a given short code.
     * Returns null if no matching record is found.
     */
    public String findByCode(String code) throws SQLException {
        String sql = "SELECT original_url FROM urls WHERE code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("original_url");
                }
            }
        }
        return null;
    }

    /**
     * Increments the hit_count for the given short code by 1.
     */
    public void incrementHitCount(String code) throws SQLException {
        String sql = "UPDATE urls SET hit_count = hit_count + 1 WHERE code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.executeUpdate();
        }
    }

    /**
     * Returns every row in the urls table as a list of maps.
     * Each map contains keys: "code", "original_url", "hit_count", "created_at".
     */
    public List<Map<String, Object>> findAll() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT code, original_url, hit_count, created_at FROM urls ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("code",         rs.getString("code"));
                row.put("original_url", rs.getString("original_url"));
                row.put("hit_count",    rs.getInt("hit_count"));
                row.put("created_at",   rs.getTimestamp("created_at").toString());
                results.add(row);
            }
        }
        return results;
    }
}
