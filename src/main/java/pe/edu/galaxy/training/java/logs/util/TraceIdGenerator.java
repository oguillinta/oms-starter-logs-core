
package pe.edu.galaxy.training.java.logs.util;

import java.util.UUID;

/**
 * Utility class for generating trace and correlation identifiers.
 *
 * <p>Identifiers are generated using randomly generated UUIDs and
 * represented as strings in their canonical format.</p>
 *
 * <p>This class is stateless and cannot be instantiated.</p>
 */
public final class TraceIdGenerator {

    private TraceIdGenerator() {}

    /**
     * Generates a new random UUID identifier.
     *
     * @return a UUID string suitable for use as a trace or correlation ID
     */
    public static String generate() {
        return UUID.randomUUID().toString();
    }
}
