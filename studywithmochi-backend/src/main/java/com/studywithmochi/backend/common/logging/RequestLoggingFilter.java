package com.studywithmochi.backend.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // run FIRST, before security
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Give this request a short unique ID
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("requestId", requestId);
        response.setHeader("X-Request-Id", requestId);

        // 2. Note the start time
        long start = System.currentTimeMillis();

        try {
            // 3. Let the request go to your controllers
            filterChain.doFilter(request, response);
        } finally {
            // 4. After it finishes, write ONE summary log line
            log.atInfo()
                    .addKeyValue("event", "HTTP_REQUEST")
                    .addKeyValue("method", request.getMethod())
                    .addKeyValue("path", request.getRequestURI())
                    .addKeyValue("status", response.getStatus())
                    .addKeyValue("durationMs", System.currentTimeMillis() - start)
                    .log("{} {} -> {}",
                            request.getMethod(),
                            request.getRequestURI(),
                            response.getStatus());

            // 5. Clean up so the next request starts fresh
            MDC.clear();
        }
    }
}