package com.automation.api;

import com.automation.models.LoginRequest;
import java.util.Map;

/** Handles Restful Booker authentication independently from the HTTP transport. */
public final class AuthApi {
    private final ApiClient client;

    public AuthApi(ApiClient client) {
        this.client = client;
    }

    public Map<String, String> headers(LoginRequest login) {
        var response = client.post("/auth", Map.of(), login);
        response.then().statusCode(200);
        String token = response.jsonPath().getString("token");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("The booking service did not return a token");
        }
        return Map.of("Cookie", "token=" + token);
    }
}
