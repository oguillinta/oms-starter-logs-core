
package pe.edu.galaxy.training.java.logs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the enterprise logging starter.
 *
 * <p>Properties are loaded from the {@code oms.logs} configuration
 * namespace and control request tracing, header names, logging options,
 * and excluded paths.</p>
 *
 * <p>Default values allow the starter to operate without requiring
 * consumers to declare every property explicitly.</p>
 *
 * <p>Some properties, such as request and response body logging,
 * are reserved for functionality not currently implemented by
 * {@code TraceFilter}.</p>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "oms.logs")
public class LogsProperties {

    /**
     * Whether the logging starter is enabled.
     *
     * <p>Defaults to {@code true}.</p>
     */
    private boolean enabled = true;

    /**
     * Logical name of the consuming application.
     *
     * <p>Added to the MDC as {@code serviceName}.</p>
     */
    private String serviceName = "unknown-service";

    /**
     * HTTP header used to propagate the trace identifier.
     */
    private String traceHeaderName = "X-Trace-Id";

    /**
     * HTTP header used to propagate the correlation identifier.
     */
    private String correlationHeaderName = "X-Correlation-Id";

    /**
     * Whether HTTP request bodies should be logged.
     *
     * <p>Reserved for future request-body logging support.</p>
     */
    private boolean logRequestBody = false;

    /**
     * Whether HTTP response bodies should be logged.
     *
     * <p>Reserved for future response-body logging support.</p>
     */
    private boolean logResponseBody = false;

    /**
     * Whether HTTP headers should be included in logging.
     *
     * <p>The current {@code TraceFilter} does not use this flag
     * to log arbitrary HTTP headers.</p>
     */
    private boolean includeHeaders = true;

    /**
     * Request URI prefixes excluded from tracing and HTTP logging.
     *
     * <p>Matching uses prefix comparison rather than exact equality.</p>
     */
    private String[] excludedPaths = {
            "/actuator/health",
            "/actuator/prometheus",
            "/swagger-ui",
            "/v3/api-docs"
    };
}
