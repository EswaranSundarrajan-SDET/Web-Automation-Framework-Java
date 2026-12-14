package com.automation.models;

/** Credential payload for the demo token endpoint. */
public record LoginRequest(String username, String password) {
    @Override
    public String toString() {
        return "LoginRequest[redacted]";
    }
}
