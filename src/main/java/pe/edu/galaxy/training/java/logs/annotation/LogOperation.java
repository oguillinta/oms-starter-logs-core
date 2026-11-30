
package pe.edu.galaxy.training.java.logs.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as a business operation whose execution should be logged.
 *
 * <p>When the logs starter is enabled, {@code OperationLoggingAspect}
 * intercepts annotated methods to log their start, successful completion,
 * or failure, including their execution duration.</p>
 *
 * <p>The operation identifier and business key are also added to the
 * SLF4J Mapped Diagnostic Context (MDC) during execution.</p>
 *
 * <p>Example:</p>
 * <pre>{@code
 * @LogOperation(
 *     value = "CUSTOMER_ACTIVATION",
 *     businessKey = "customer"
 * )
 * public void activateCustomer(UUID customerId) {
 *     // Business logic
 * }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {

    /**
     * Returns the identifier of the business operation.
     *
     * @return the operation identifier, such as
     *         {@code CUSTOMER_ACTIVATION}
     */
    String value();

    /**
     * Returns the business context associated with the operation.
     *
     * @return the business key, or an empty string when unspecified
     */
    String businessKey() default "";
}
