
package pe.edu.galaxy.training.java.logs.properties;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogsPropertiesTest {

    @Test
    void shouldInitializeDefaultProperties() {
        LogsProperties properties = new LogsProperties();

        assertAll(
                () -> assertTrue(properties.isEnabled()),
                () -> assertEquals(
                        "unknown-service",
                        properties.getServiceName()
                ),
                () -> assertEquals(
                        "X-Trace-Id",
                        properties.getTraceHeaderName()
                ),
                () -> assertEquals(
                        "X-Correlation-Id",
                        properties.getCorrelationHeaderName()
                ),
                () -> assertFalse(properties.isLogRequestBody()),
                () -> assertFalse(properties.isLogResponseBody()),
                () -> assertTrue(properties.isIncludeHeaders())
        );

        assertArrayEquals(
                new String[]{
                        "/actuator/health",
                        "/actuator/prometheus",
                        "/swagger-ui",
                        "/v3/api-docs"
                },
                properties.getExcludedPaths()
        );
    }

    @Test
    void shouldAllowCustomProperties() {
        LogsProperties properties = new LogsProperties();

        properties.setServiceName("credit-card-api");
        properties.setTraceHeaderName("X-Custom-Trace");
        properties.setCorrelationHeaderName("X-Custom-Correlation");
        properties.setEnabled(false);

        assertEquals(
                "credit-card-api",
                properties.getServiceName()
        );
        assertEquals(
                "X-Custom-Trace",
                properties.getTraceHeaderName()
        );
        assertEquals(
                "X-Custom-Correlation",
                properties.getCorrelationHeaderName()
        );
        assertFalse(properties.isEnabled());
    }
}
