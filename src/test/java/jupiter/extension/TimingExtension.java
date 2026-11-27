package jupiter.extension;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Измеряет длительность выполнения отдельных тестов JUnit.
 */
public final class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {
    private final ExtensionContext.Namespace namespace = ExtensionContext.Namespace.create(TimingExtension.class);

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        context.getStore(namespace).put("start", System.nanoTime());
        System.out.println("Thread " + Thread.currentThread().getName() + ": Test started " + name(context));
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long start = Objects.requireNonNull(
                context.getStore(namespace).remove("start", Long.class),
                "Missing test start time for " + name(context)
        );
        long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        System.out.println("Thread " + Thread.currentThread().getName() + ": Test finished "
                + name(context) + ", test duration " + duration + " ms");
    }

    private String name(ExtensionContext context) {
        return context.getRequiredTestClass().getPackageName() + "." + context.getDisplayName();
    }
}
