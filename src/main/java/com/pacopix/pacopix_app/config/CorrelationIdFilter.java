package com.pacopix.pacopix_app.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String correlationId = getOrCreateCorrelationId(request.getHeader(HEADER_NAME));
        MDC.put(MDC_KEY, correlationId);
        response.setHeader(HEADER_NAME, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private String getOrCreateCorrelationId(String candidate) {
        if (candidate == null) {
            return UUID.randomUUID().toString();
        }

        try {
            UUID parsed = UUID.fromString(candidate);
            if (parsed.toString().equalsIgnoreCase(candidate)) {
                return parsed.toString();
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid caller-provided IDs are replaced to keep the value predictable and safe.
        }

        return UUID.randomUUID().toString();
    }
}
