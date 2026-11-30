
package pe.edu.galaxy.training.java.logs.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import pe.edu.galaxy.training.java.logs.aspect.OperationLoggingAspect;
import pe.edu.galaxy.training.java.logs.filter.TraceFilter;
import pe.edu.galaxy.training.java.logs.properties.LogsProperties;

/**
 * Spring Boot auto-configuration for enterprise logging and request tracing.
 *
 * <p>Registers the HTTP tracing filter and business-operation logging
 * aspect when the {@code oms.logs.enabled} configuration property is
 * {@code true} or is not explicitly configured.</p>
 *
 * <p>Configuration properties are bound to {@link LogsProperties}.</p>
 *
 * <p>Bean definitions use {@link ConditionalOnMissingBean} so consuming
 * applications can provide their own implementations.</p>
 *
 * <p>Example configuration:</p>
 * <pre>{@code
 * oms:
 *   logs:
 *     enabled: true
 *     service-name: credit-card-api
 *     trace-header-name: X-Trace-Id
 *     correlation-header-name: X-Correlation-Id
 * }</pre>
 */
@AutoConfiguration
@EnableConfigurationProperties(LogsProperties.class)
@ConditionalOnProperty(
        prefix = "oms.logs",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class LogsAutoConfiguration {

    /**
     * Creates the HTTP tracing filter unless another {@link TraceFilter}
     * bean has already been registered.
     *
     * @param properties the logging and tracing configuration properties
     * @return the configured HTTP tracing filter
     */
    @Bean
    @ConditionalOnMissingBean
    public TraceFilter traceFilter(LogsProperties properties) {
        return new TraceFilter(properties);
    }

    /**
     * Creates the aspect responsible for business-operation logging.
     *
     * <p>The bean is registered only when no other
     * {@link OperationLoggingAspect} bean exists.</p>
     *
     * @return the business-operation logging aspect
     */
    @Bean
    @ConditionalOnMissingBean
    public OperationLoggingAspect operationLoggingAspect() {
        return new OperationLoggingAspect();
    }
}
