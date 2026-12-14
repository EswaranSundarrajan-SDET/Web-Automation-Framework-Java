package com.automation.utils.errors;

/** Preserves the original cause and identifies the failed operation. */
public class AutomationException extends RuntimeException {
    public AutomationException(String message, Throwable cause) {
        super(message, cause);
    }
}
