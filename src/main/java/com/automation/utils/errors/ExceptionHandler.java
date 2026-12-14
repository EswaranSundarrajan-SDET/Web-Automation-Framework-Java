package com.automation.utils.errors;

import java.util.function.Supplier;

/** Preserves causes while attaching operation context. */
public final class ExceptionHandler {
    private ExceptionHandler() {}

    public static <T> T execute(String operation, Supplier<T> action) {
        try {
            return action.get();
        } catch (AutomationException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AutomationException(operation, e);
        }
    }

    /** Adds operation context without discarding the original cause. */
    public static AutomationException wrap(String operation, RuntimeException e) {
        return e instanceof AutomationException a ? a : new AutomationException(operation, e);
    }
}
