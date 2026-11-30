
package pe.edu.galaxy.training.java.logs.filter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import pe.edu.galaxy.training.java.logs.properties.LogsProperties;
import pe.edu.galaxy.training.java.logs.util.LogConstants;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class TraceFilterTest {

    private final LogsProperties properties = new LogsProperties();
    private final TraceFilter filter = new TraceFilter(properties);

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void shouldPreserveExistingHeaders()
            throws ServletException, IOException {

        Map<String, String> headers = Map.of(
                "X-Trace-Id", "trace-123",
                "X-Correlation-Id", "correlation-456"
        );

        RequestFixture request = request(
                "/api/v1/customers", headers
        );

        ResponseFixture response = response();

        AtomicBoolean executed = new AtomicBoolean();

        FilterChain chain = (req, res) -> {
            executed.set(true);

            assertEquals(
                    "trace-123",
                    MDC.get(LogConstants.TRACE_ID)
            );

            assertEquals(
                    "correlation-456",
                    MDC.get(LogConstants.CORRELATION_ID)
            );
        };

        filter.doFilter(
                request.value(),
                response.value(),
                chain
        );

        assertTrue(executed.get());

        assertEquals(
                "trace-123",
                response.headers().get("X-Trace-Id")
        );

        assertEquals(
                "correlation-456",
                response.headers().get("X-Correlation-Id")
        );

        assertNull(MDC.get(LogConstants.TRACE_ID));
        assertNull(MDC.get(LogConstants.CORRELATION_ID));
    }

    @Test
    void shouldGenerateHeadersWhenMissing()
            throws ServletException, IOException {

        RequestFixture request =
                request("/api/v1/customers", Map.of());

        ResponseFixture response = response();

        filter.doFilter(
                request.value(),
                response.value(),
                (req, res) -> {}
        );

        String traceId =
                response.headers().get("X-Trace-Id");

        String correlationId =
                response.headers().get("X-Correlation-Id");

        assertNotNull(traceId);
        assertNotNull(correlationId);

        assertEquals(
                traceId,
                UUID.fromString(traceId).toString()
        );

        assertEquals(
                correlationId,
                UUID.fromString(correlationId).toString()
        );
    }

    @Test
    void shouldSkipExcludedPaths()
            throws ServletException, IOException {

        RequestFixture request =
                request("/actuator/health", Map.of());

        ResponseFixture response = response();

        AtomicBoolean executed = new AtomicBoolean();

        filter.doFilter(
                request.value(),
                response.value(),
                (req, res) -> executed.set(true)
        );

        assertTrue(executed.get());
        assertTrue(response.headers().isEmpty());
    }

    @Test
    void shouldClearMdcOnException() {

        RequestFixture request =
                request("/api/v1/customers", Map.of());

        ResponseFixture response = response();

        assertThrows(
                ServletException.class,
                () -> filter.doFilter(
                        request.value(),
                        response.value(),
                        (req, res) -> {
                            assertNotNull(
                                    MDC.get(LogConstants.TRACE_ID)
                            );
                            throw new ServletException("Failure");
                        }
                )
        );

        assertNull(MDC.get(LogConstants.TRACE_ID));
        assertNull(MDC.get(LogConstants.CORRELATION_ID));
        assertNull(MDC.get(LogConstants.SERVICE_NAME));
    }

    private static RequestFixture request(
            String uri,
            Map<String, String> headers
    ) {
        Map<String, Object> attributes = new HashMap<>();

        HttpServletRequest proxy = (HttpServletRequest)
                Proxy.newProxyInstance(
                        HttpServletRequest.class.getClassLoader(),
                        new Class<?>[]{HttpServletRequest.class},
                        (instance, method, args) ->
                                switch (method.getName()) {
                                    case "getRequestURI" -> uri;
                                    case "getMethod" -> "GET";
                                    case "getRemoteAddr" -> "127.0.0.1";
                                    case "getQueryString" -> null;
                                    case "getDispatcherType" ->
                                            DispatcherType.REQUEST;
                                    case "getHeader" ->
                                            headers.get((String) args[0]);
                                    case "getAttribute" ->
                                            attributes.get((String) args[0]);
                                    case "setAttribute" -> {
                                        attributes.put(
                                                (String) args[0],
                                                args[1]
                                        );
                                        yield null;
                                    }
                                    case "removeAttribute" -> {
                                        attributes.remove((String) args[0]);
                                        yield null;
                                    }
                                    default -> defaultValue(
                                            method.getReturnType()
                                    );
                                }
                );

        return new RequestFixture(proxy);
    }

    private static ResponseFixture response() {
        Map<String, String> headers = new HashMap<>();

        HttpServletResponse proxy = (HttpServletResponse)
                Proxy.newProxyInstance(
                        HttpServletResponse.class.getClassLoader(),
                        new Class<?>[]{HttpServletResponse.class},
                        (instance, method, args) ->
                                switch (method.getName()) {
                                    case "setHeader" -> {
                                        headers.put(
                                                (String) args[0],
                                                (String) args[1]
                                        );
                                        yield null;
                                    }
                                    case "getStatus" -> 200;
                                    default -> defaultValue(
                                            method.getReturnType()
                                    );
                                }
                );

        return new ResponseFixture(proxy, headers);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == char.class) return '\0';
        return null;
    }

    private record RequestFixture(HttpServletRequest value) {}

    private record ResponseFixture(
            HttpServletResponse value,
            Map<String, String> headers
    ) {}
}
