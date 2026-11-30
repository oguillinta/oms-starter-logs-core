
package pe.edu.galaxy.training.java.logs.util;

/**
 * Defines the MDC attribute names used by the enterprise logging starter.
 *
 * <p>These constants provide consistent keys across HTTP tracing,
 * business-operation logging, and structured log output.</p>
 *
 * <p>This is a utility class and cannot be instantiated.</p>
 */
public final class LogConstants {

    private LogConstants() {}

    /**
     * MDC key for the distributed trace identifier.
     */
    public static final String TRACE_ID = "traceId";

    /**
     * MDC key for the correlation identifier associated with a request.
     */
    public static final String CORRELATION_ID = "correlationId";

    /**
     * MDC key for the logical service name.
     */
    public static final String SERVICE_NAME = "serviceName";

    /**
     * MDC key for the currently executing business operation.
     */
    public static final String OPERATION = "operation";

    /**
     * MDC key identifying the business context of an operation.
     */
    public static final String BUSINESS_KEY = "businessKey";
}
