package com.bank.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiRequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiRequestLoggingFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long startedAt = System.currentTimeMillis();
        String method = request.getMethod();
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String ipAddress = request.getRemoteAddr();

        try {
            filterChain.doFilter(request, response);
            logRequest(method, path, query, response.getStatus(), startedAt, ipAddress, null);
        } catch (Exception ex) {
            logRequest(method, path, query, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, startedAt, ipAddress, ex);
            throw ex;
        }
    }

    private void logRequest(
            String method,
            String path,
            String query,
            int status,
            long startedAt,
            String ipAddress,
            Exception ex
    ) {
        long durationMs = System.currentTimeMillis() - startedAt;
        String actor = currentActor();
        String requestPath = query == null || query.isBlank() ? path : path + "?" + query;

        if (ex != null || status >= 500) {
            log.error(
                    "Request failed method={} path={} status={} durationMs={} user={} ip={} message={}",
                    method,
                    requestPath,
                    status,
                    durationMs,
                    actor,
                    ipAddress,
                    ex != null ? ex.getMessage() : "server-error",
                    ex
            );
            return;
        }
        if (status >= 400) {
            log.warn(
                    "Request completed method={} path={} status={} durationMs={} user={} ip={}",
                    method,
                    requestPath,
                    status,
                    durationMs,
                    actor,
                    ipAddress
            );
            return;
        }
        log.info(
                "Request completed method={} path={} status={} durationMs={} user={} ip={}",
                method,
                requestPath,
                status,
                durationMs,
                actor,
                ipAddress
        );
    }

    private String currentActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        return authentication.getName();
    }
}
