package com.automation.framework.config;
public final class Config {
 private Config() {}
 /** Reads a runtime setting with a safe default. */
 public static String get(String key,String fallback){return System.getProperty(key,fallback);}
}