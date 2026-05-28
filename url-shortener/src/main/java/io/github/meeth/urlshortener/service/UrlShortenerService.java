package io.github.meeth.urlshortener.service;

import io.github.meeth.urlshortener.db.UrlRepository;

import java.sql.SQLException;

/**
 * Business-logic layer for the URL shortener.
 * Delegates all persistence to {@link UrlRepository}.
 */
public class UrlShortenerService {

    private final UrlRepository urlRepository;

    public UrlShortenerService() {
        this.urlRepository = new UrlRepository();
    }

    // ------------------------------------------------------------------
    // shorten
    // ------------------------------------------------------------------

    /**
     * Generates a unique 6-character alphanumeric short code for the given URL,
     * persists the mapping, and returns the code.
     *
     * TODO: Step 1 — define the alphabet string:
     *                  "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
     * TODO: Step 2 — create a java.util.Random (or SecureRandom) instance
     * TODO: Step 3 — loop 6 times, each iteration pick a random index into the alphabet
     *                and append that character to a StringBuilder
     * TODO: Step 4 — convert the StringBuilder to a String — that is the short code
     * TODO: Step 5 — call urlRepository.save(code, longUrl) to persist the mapping
     * TODO: Step 6 — return the short code string
     * TODO: (Optional) Step 7 — if you want guaranteed uniqueness, wrap steps 3-5 in a
     *                loop that retries with a new code whenever save() throws a
     *                unique-constraint SQLException
     *
     * @param longUrl the original URL to shorten
     * @return the generated 6-character short code
     * @throws SQLException if the database operation fails
     */
    public String shorten(String longUrl) throws SQLException {
        // TODO: implement as described above
        throw new UnsupportedOperationException("shorten() not yet implemented");
    }

    // ------------------------------------------------------------------
    // getOriginalUrl
    // ------------------------------------------------------------------

    /**
     * Looks up the original URL for the given short code and increments its hit count.
     *
     * TODO: Step 1 — call urlRepository.findByCode(code) to retrieve the original URL
     * TODO: Step 2 — if the result is null, return null (caller should send 404)
     * TODO: Step 3 — call urlRepository.incrementHitCount(code) to record the visit
     * TODO: Step 4 — return the original URL string
     *
     * @param code the 6-character short code
     * @return the original URL, or null if the code does not exist
     * @throws SQLException if the database operation fails
     */
    public String getOriginalUrl(String code) throws SQLException {
        // TODO: implement as described above
        throw new UnsupportedOperationException("getOriginalUrl() not yet implemented");
    }
}
