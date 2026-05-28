package io.github.meeth.urlshortener.filter;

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
import java.time.Instant;
import java.util.logging.Logger;

/**
 * Logs every incoming HTTP request: method, path, client IP, and total response time.
 * Applies to all URL patterns.
 */
@WebFilter(filterName = "LoggingFilter", urlPatterns = "/*")
public class LoggingFilter implements Filter {

    private static final Logger LOG = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        LOG.info("LoggingFilter initialised");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String method     = req.getMethod();
        String path       = req.getRequestURI();
        String clientIp   = req.getRemoteAddr();
        long   startNanos = System.nanoTime();

        try {
            chain.doFilter(request, response);
        } finally {
            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
            int  status    = resp.getStatus();
            LOG.info(String.format("[%s] %s %s | IP: %s | Status: %d | Time: %d ms",
                    Instant.now(), method, path, clientIp, status, elapsedMs));
        }
    }

    @Override
    public void destroy() {
        LOG.info("LoggingFilter destroyed");
    }
}
