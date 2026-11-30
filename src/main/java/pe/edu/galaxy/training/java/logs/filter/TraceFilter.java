
package pe.edu.galaxy.training.java.logs.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.edu.galaxy.training.java.logs.properties.LogsProperties;
import pe.edu.galaxy.training.java.logs.util.LogConstants;
import pe.edu.galaxy.training.java.logs.util.TraceIdGenerator;

import java.io.IOException;
import java.util.Arrays;

/**
 * Servlet filter that provides HTTP request tracing and correlation.
 *
 * <p>Reads trace and correlation identifiers from incoming HTTP headers.
 * If an identifier is missing or blank, a new UUID is generated.</p>
 *
 * <p>The identifiers and configured service name are stored in the
 * SLF4J Mapped Diagnostic Context (MDC) for the duration of request
 * processing.</p>
 *
 * <p>The identifiers are also added to the HTTP response headers,
 * allowing clients to correlate requests with application logs.</p>
 *
 * <p>Requests whose paths match configured exclusions bypass this filter.</p>
 *
 * <p>The current implementation clears the MDC after request processing,
 * including when downstream processing throws an exception.</p>
 *
 * @see LogsProperties
 * @see TraceIdGenerator
 */
@Slf4j
@RequiredArgsConstructor
public class TraceFilter extends OncePerRequestFilter {

    private final LogsProperties properties;

    /**
     * Determines whether the current request should bypass tracing.
     *
     * <p>A request is excluded when its URI starts with any path configured
     * in {@link LogsProperties#getExcludedPaths()}.</p>
     *
     * @param request the incoming HTTP request
     * @return {@code true} if the request should bypass the filter;
     *         {@code false} otherwise
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String uri = request.getRequestURI();

        return Arrays.stream(properties.getExcludedPaths())
                .anyMatch(uri::startsWith);
    }

    /**
     * Processes an HTTP request while maintaining tracing information.
     *
     * <p>Propagates or generates trace and correlation identifiers,
     * adds them to the MDC and HTTP response headers, and logs request
     * and response metadata.</p>
     *
     * <p>After the downstream filter chain completes, the MDC is cleared
     * in a {@code finally} block.</p>
     *
     * @param request the incoming HTTP request
     * @param response the outgoing HTTP response
     * @param filterChain the remaining servlet filter chain
     * @throws ServletException if downstream servlet processing fails
     * @throws IOException if an I/O error occurs during request processing
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String traceId = this.getOrCreateTraceId(
                request.getHeader(properties.getTraceHeaderName())
        );

        String correlationId = this.getOrCreateTraceId(
                request.getHeader(properties.getCorrelationHeaderName())
        );

        long start = System.currentTimeMillis();

        try {
            MDC.put(LogConstants.TRACE_ID, traceId);
            MDC.put(LogConstants.CORRELATION_ID, correlationId);
            MDC.put(LogConstants.SERVICE_NAME, properties.getServiceName());

            response.setHeader(
                    properties.getTraceHeaderName(),
                    traceId
            );

            response.setHeader(
                    properties.getCorrelationHeaderName(),
                    correlationId
            );

            log.info(
                    "HTTP_REQUEST:: method={} uri={} query={} remoteAddress={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getQueryString(),
                    request.getRemoteAddr()
            );

            filterChain.doFilter(request, response);

            log.info(
                    "HTTP_RESPONSE:: method={} uri={} status={} elapsedMs={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    System.currentTimeMillis() - start
            );

        } finally {
            MDC.clear();
        }
    }

    /**
     * Returns an existing trace identifier or generates a new one.
     *
     * <p>Existing nonblank values are preserved without modification.</p>
     *
     * @param value the incoming identifier, which may be {@code null}
     * @return the existing identifier or a newly generated UUID
     */
    private String getOrCreateTraceId(String value) {
        return value == null || value.isBlank()
                ? TraceIdGenerator.generate()
                : value;
    }
}
