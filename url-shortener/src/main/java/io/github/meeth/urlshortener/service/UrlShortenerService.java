package io.github.meeth.urlshortener.service;

import io.github.meeth.urlshortener.db.UrlRepository;

import java.security.SecureRandom;
import java.sql.SQLException;

/**
 * Business-logic layer for the URL shortener.
 * Delegates all persistence to {@link UrlRepository}.
 */
public class UrlShortenerService {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;

    private final UrlRepository urlRepository;
    private final SecureRandom  random;

    public UrlShortenerService() {
        this.urlRepository = new UrlRepository();
        this.random        = new SecureRandom();
    }

    /**
     * Generates a unique 6-character alphanumeric short code for the given URL,
     * persists the mapping, and returns the code.
     * Retries automatically on the rare chance of a code collision.
     *
     * @param longUrl the original URL to shorten
     * @return the generated 6-character short code
     * @throws SQLException if a non-collision database error occurs
     */
    public String shorten(String longUrl) throws SQLException {
        while (true) {
            String code = generateCode();
            try {
                urlRepository.save(code, longUrl);
                return code;
            } catch (SQLException e) {
                // PostgreSQL unique-violation state code is "23505"
                if ("23505".equals(e.getSQLState())) {
                    // collision — try again with a new code
                    continue;
                }
                throw e;
            }
        }
    }

    /**
     * Looks up the original URL for the given short code and increments its hit count.
     *
     * @param code the 6-character short code
     * @return the original URL, or null if the code does not exist
     * @throws SQLException if the database operation fails
     */
    public String getOriginalUrl(String code) throws SQLException {
        String originalUrl = urlRepository.findByCode(code);
        if (originalUrl == null) {
            return null;
        }
        urlRepository.incrementHitCount(code);
        return originalUrl;
    }

    /** Generates a random 6-character alphanumeric string. */
    private String generateCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
