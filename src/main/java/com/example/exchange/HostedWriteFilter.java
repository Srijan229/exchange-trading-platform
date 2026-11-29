package com.example.exchange;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Optional protection for state-changing requests in the hosted portfolio. */
@Component
public class HostedWriteFilter extends OncePerRequestFilter {
    private static final Set<String> MUTATING = Set.of("POST", "PUT", "PATCH", "DELETE");
    private final boolean required;
    private final String key;

    public HostedWriteFilter(@Value("${EXCHANGE_HOSTED_REQUIRE_WRITE_KEY:false}") boolean required,
                             @Value("${EXCHANGE_WRITE_KEY:}") String key) {
        this.required = required;
        this.key = key;
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!required || !request.getRequestURI().startsWith("/api/") || !MUTATING.contains(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        String supplied = request.getHeader("X-Exchange-Key");
        if (key.isBlank() || supplied == null || !MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Trading access key required");
            return;
        }
        chain.doFilter(request, response);
    }
}
