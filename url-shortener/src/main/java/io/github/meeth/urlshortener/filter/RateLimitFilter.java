package io.github.meeth.urlshortener.filter;

import io.github.meeth.ratelimiter.Algorithm;
import io.github.meeth.ratelimiter.InMemoryRegistry;
import io.github.meeth.ratelimiter.RateLimiterConfig;
import io.github.meeth.ratelimiter.RateLimiterRegistry;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Enforces a rate limit of 10 requests per 60 seconds per client IP address.
 * Uses the TOKEN_BUCKET algorithm from the local rate-limiter-java library.
 * Returns HTTP 429 when the limit is exceeded.
 *
 * Applies to all URL patterns.
 */
@WebFilter(filterName = "RateLimitFilter", urlPatterns = "/*")
public class RateLimitFilter implements Filter {

    private static final Logger LOG = Logger.getLogger(RateLimitFilter.class.getName());

    /**
     * Shared registry — one token-bucket per unique IP address.
     * Config: 10 tokens capacity, refill window of 60 seconds.
     */
    private RateLimiterRegistry registry;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        registry = new InMemoryRegistry(new RateLimiterConfig(Algorithm.TOKEN_BUCKET, 10, 60));
        LOG.info("RateLimitFilter initialised — 10 req/60 s per IP (TOKEN_BUCKET)");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String ip = req.getRemoteAddr();

        if (!registry.consume(ip)) {
            LOG.warning("Rate limit exceeded for IP: " + ip);
            resp.setStatus(HttpServletResponse.SC_TOO_MANY_REQUESTS); // 429
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().write("Too many requests");
            return; // do NOT continue the filter chain
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        LOG.info("RateLimitFilter destroyed");
    }
}
