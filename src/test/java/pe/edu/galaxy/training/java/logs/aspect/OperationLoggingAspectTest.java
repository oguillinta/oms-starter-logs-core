
package pe.edu.galaxy.training.java.logs.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import pe.edu.galaxy.training.java.logs.annotation.LogOperation;
import pe.edu.galaxy.training.java.logs.util.LogConstants;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class OperationLoggingAspectTest {

    private final OperationLoggingAspect aspect =
            new OperationLoggingAspect();

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void shouldExecuteOperationAndClearMdc() throws Throwable {
        AtomicBoolean executed = new AtomicBoolean(false);

        ProceedingJoinPoint joinPoint = joinPoint(() -> {
            executed.set(true);

            assertEquals(
                    "CUSTOMER_ACTIVATION",
                    MDC.get(LogConstants.OPERATION)
            );

            assertEquals(
                    "customer",
                    MDC.get(LogConstants.BUSINESS_KEY)
            );

            return "completed";
        });

        LogOperation annotation = annotation(
                "CUSTOMER_ACTIVATION",
                "customer"
        );

        Object result = aspect.logOperation(joinPoint, annotation);

        assertEquals("completed", result);
        assertTrue(executed.get());
        assertNull(MDC.get(LogConstants.OPERATION));
        assertNull(MDC.get(LogConstants.BUSINESS_KEY));
    }

    @Test
    void shouldPropagateExceptionAndClearMdc() {
        IllegalStateException expected =
                new IllegalStateException("Invalid capture");

        ProceedingJoinPoint joinPoint = joinPoint(() -> {
            assertEquals(
                    "PURCHASE_CAPTURE",
                    MDC.get(LogConstants.OPERATION)
            );
            throw expected;
        });

        LogOperation annotation = annotation(
                "PURCHASE_CAPTURE",
                "purchase"
        );

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> aspect.logOperation(joinPoint, annotation)
        );

        assertSame(expected, actual);
        assertNull(MDC.get(LogConstants.OPERATION));
        assertNull(MDC.get(LogConstants.BUSINESS_KEY));
    }

    private static LogOperation annotation(
            String operation,
            String businessKey
    ) {
        return new LogOperation() {

            @Override
            public String value() {
                return operation;
            }

            @Override
            public String businessKey() {
                return businessKey;
            }

            @Override
            public Class<LogOperation> annotationType() {
                return LogOperation.class;
            }
        };
    }


    private static ProceedingJoinPoint joinPoint(Action action) {

        Signature signature = (Signature) Proxy.newProxyInstance(
                Signature.class.getClassLoader(),
                new Class<?>[]{Signature.class},
                (proxy, method, args) -> {

                    if (method.getDeclaringClass() == Object.class) {
                        return handleObjectMethod(proxy, method, args);
                    }

                    return switch (method.getName()) {
                        case "getDeclaringTypeName" ->
                                "TestCommandHandler";

                        case "getName" -> "handle";

                        default -> throw new UnsupportedOperationException(
                                "Unexpected Signature method: "
                                        + method.getName()
                        );
                    };
                }
        );

        return (ProceedingJoinPoint) Proxy.newProxyInstance(
                ProceedingJoinPoint.class.getClassLoader(),
                new Class<?>[]{ProceedingJoinPoint.class},
                (proxy, method, args) -> {

                    if (method.getDeclaringClass() == Object.class) {
                        return handleObjectMethod(proxy, method, args);
                    }

                    return switch (method.getName()) {
                        case "proceed" -> action.execute();

                        case "getSignature" -> signature;

                        default -> throw new UnsupportedOperationException(
                                "Unexpected ProceedingJoinPoint method: "
                                        + method.getName()
                        );
                    };
                }
        );
    }


    @FunctionalInterface
    private interface Action {
        Object execute() throws Throwable;
    }

    private static Object handleObjectMethod(
            Object proxy,
            Method method,
            Object[] args
    ) {
        return switch (method.getName()) {
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" ->
                    "TestProxy@" + Integer.toHexString(
                            System.identityHashCode(proxy)
                    );
            default -> throw new UnsupportedOperationException(
                    "Unsupported Object method: " + method.getName()
            );
        };
    }
}
