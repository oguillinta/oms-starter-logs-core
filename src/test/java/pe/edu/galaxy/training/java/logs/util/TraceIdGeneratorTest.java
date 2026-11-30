
package pe.edu.galaxy.training.java.logs.util;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TraceIdGeneratorTest {

    @Test
    void shouldGenerateValidUuid() {
        String traceId = TraceIdGenerator.generate();

        assertNotNull(traceId);
        assertEquals(
                traceId,
                UUID.fromString(traceId).toString()
        );
    }

    @Test
    void shouldGenerateUniqueTraceIds() {
        String first = TraceIdGenerator.generate();
        String second = TraceIdGenerator.generate();

        assertNotEquals(first, second);
    }
}
