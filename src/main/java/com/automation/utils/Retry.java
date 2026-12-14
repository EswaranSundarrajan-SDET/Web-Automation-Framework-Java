package com.automation.utils;

import com.automation.utils.errors.AutomationException;

import java.util.function.Predicate;
import java.util.function.Supplier;

/** Bounded retry for explicitly classified transient failures. */
public final class Retry {
    private Retry() {}

    public static <T> T run(
            String operation,
            int attempts,
            long delay,
            Predicate<RuntimeException> transientFailure,
            Supplier<T> action) {
        if (attempts < 1 || delay < 0) throw new IllegalArgumentException("Invalid retry settings");
        for (int i = 1; ; i++) {
            try {
                return action.get();
            } catch (RuntimeException e) {
                if (i >= attempts || !transientFailure.test(e))
                    throw new AutomationException(
                            operation + " failed after " + i + " attempt(s)", e);
                org.apache.logging.log4j.LogManager.getLogger(Retry.class)
                        .warn(
                                "Retrying {} after attempt {}: {}",
                                operation,
                                i,
                                e.getClass().getSimpleName());
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new AutomationException(operation + " interrupted", interrupted);
                }
            }
        }
    }
}
