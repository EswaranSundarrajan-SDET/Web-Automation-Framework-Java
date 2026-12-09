package com.automation.framework.errors;
import java.util.function.Supplier;
/** Preserves causes while attaching operation context. */
public final class ExceptionHandler {
 private ExceptionHandler(){}
 public static <T>T execute(String operation,Supplier<T> action){try{return action.get();}catch(AutomationException e){throw e;}catch(RuntimeException e){throw new AutomationException(operation,e);}}
}