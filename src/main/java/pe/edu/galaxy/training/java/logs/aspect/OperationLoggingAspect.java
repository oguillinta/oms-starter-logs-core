
package pe.edu.galaxy.training.java.logs.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import pe.edu.galaxy.training.java.logs.annotation.LogOperation;
import pe.edu.galaxy.training.java.logs.util.LogConstants;

/**
 * Aspect responsible for logging business operations annotated with
 * {@link LogOperation}.
 *
 * <p>Intercepts annotated methods and logs their execution lifecycle,
 * including the start, successful completion, or failure of the operation.</p>
 *
 * <p>Operation metadata is stored in the SLF4J Mapped Diagnostic Context
 * (MDC) while the intercepted method executes, allowing structured log
 * appenders to associate log entries with their business context.</p>
 *
 * <p>After execution, the MDC entries managed by this aspect are removed,
 * regardless of whether the operation succeeds or fails.</p>
 *
 * <p>This aspect must be registered as a Spring bean and requires
 * Spring AOP to be enabled.</p>
 */
@Slf4j
@Aspect
public class OperationLoggingAspect {

    /**
     * Intercepts and logs the execution of a business operation.
     *
     * <p>Logs the operation start, measures elapsed execution time,
     * and records either successful completion or an exception.</p>
     *
     * <p>Exceptions thrown by the intercepted method are propagated
     * without modification.</p>
     *
     * @param joinPoint the intercepted method invocation
     * @param logOperation the annotation containing operation metadata
     * @return the result returned by the intercepted method
     * @throws Throwable if the intercepted method throws an exception or error
     */
    @Around("@annotation(logOperation)")
    public Object logOperation(
            ProceedingJoinPoint joinPoint,
            LogOperation logOperation
    ) throws Throwable {

        long start = System.currentTimeMillis();

        MDC.put(LogConstants.OPERATION, logOperation.value());
        MDC.put(LogConstants.BUSINESS_KEY, logOperation.businessKey());

        try {
            log.info(
                    "BUSINESS_OPERATION_START operation={} class={} method={} businessKey={}",
                    logOperation.value(),
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName(),
                    logOperation.businessKey()
            );

            Object result = joinPoint.proceed();

            long end = System.currentTimeMillis();

            log.info(
                    "BUSINESS_OPERATION_SUCCESS operation={} elapsedMs={}",
                    logOperation.value(),
                    end - start
            );

            return result;

        } catch (Throwable ex) {

            log.error(
                    "BUSINESS_OPERATION_ERROR operation={} elapsedMs={} error={}",
                    logOperation.value(),
                    System.currentTimeMillis() - start,
                    ex.getMessage(),
                    ex
            );

            throw ex;

        } finally {
            MDC.remove(LogConstants.OPERATION);
            MDC.remove(LogConstants.BUSINESS_KEY);
        }
    }
}
