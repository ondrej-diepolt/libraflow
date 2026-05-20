package cz.cvut.fel.nss.libraflow.common.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.time.Instant;

/**
 * Spring HTTP Interceptor pro audit logging každého requestu (NFR-03).
 * Loguje method, URI, status, userId, durationMs, remoteIp.
 */
public class AuditInterceptor implements HandlerInterceptor {

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");
    private static final String START_TIME_ATTR = "audit.startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, Instant.now());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Instant start = (Instant) request.getAttribute(START_TIME_ATTR);
        long durationMs = start == null ? -1 : Duration.between(start, Instant.now()).toMillis();
        String userId = headerOr(request, "X-User-Id", "anonymous");
        String remoteIp = resolveRemoteIp(request);

        AUDIT.info("method={} uri={} status={} userId={} durationMs={} remoteIp={}",
                request.getMethod(), request.getRequestURI(), response.getStatus(),
                userId, durationMs, remoteIp);
    }

    private String headerOr(HttpServletRequest request, String header, String fallback) {
        String value = request.getHeader(header);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private String resolveRemoteIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
