package com.automation.framework.errors;
/** Preserves the original cause and identifies the failed operation. */
public class AutomationException extends RuntimeException {
 public AutomationException(String message, Throwable cause){super(message,cause);}
}