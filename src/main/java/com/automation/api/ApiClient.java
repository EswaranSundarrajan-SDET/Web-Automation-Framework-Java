package com.automation.api;

import com.automation.utils.ConfigReader;
import com.automation.utils.Retry;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.Method;
import io.restassured.response.Response;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;

/** Builds isolated REST Assured requests. Only GET can be retried by the framework. */
public final class ApiClient {
    private final String baseUrl;
    private final Duration timeout;

    public ApiClient(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl);
        timeout = Duration.ofSeconds(Long.parseLong(ConfigReader.get("api.timeout", "20")));
        if (timeout.isZero() || timeout.isNegative())
            throw new IllegalArgumentException("Invalid api.timeout");
    }

    /**
     * Construct a fresh specification on every attempt so REST Assured cannot reuse consumed path
     * parameters.
     */
    public Response send(
            Method method,
            String path,
            Map<String, String> headers,
            Map<String, ?> query,
            Map<String, ?> parameters,
            Object body) {
        int attempts =
                method == Method.GET ? Integer.parseInt(ConfigReader.get("api.retry.attempts", "3")) : 1;
        return Retry.run(
                "API " + method,
                attempts,
                300,
                ApiClient::isTransient,
                () -> {
                    var http =
                            HttpClientConfig.httpClientConfig()
                                    .connectTimeout(timeout)
                                    .readTimeout(timeout)
                                    .connectionRequestTimeout(timeout);
                    var request =
                            RestAssured.given()
                                    .config(RestAssuredConfig.config().httpClient(http))
                                    .baseUri(baseUrl)
                                    .accept("application/json")
                                    .contentType("application/json")
                                    .headers(headers)
                                    .queryParams(query)
                                    .pathParams(parameters);
                    if (body != null) request.body(body);
                    Response response;
                    try {
                        response = request.request(method, path);
                    } catch (Exception error) {
                        // Groovy can propagate a checked transport error through a Java API.
                        if (error instanceof IOException io) throw new UncheckedIOException(io);
                        if (error instanceof RuntimeException runtime) throw runtime;
                        throw new IllegalStateException("Request failed", error);
                    }
                    int status = response.statusCode();
                    if (method == Method.GET && (status == 502 || status == 503 || status == 504)) {
                        throw new TransientResponse(status);
                    }
                    return response;
                });
    }

    private static boolean isTransient(RuntimeException error) {
        if (error instanceof TransientResponse) return true;
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof IOException) return true;
        }
        return false;
    }

    private static final class TransientResponse extends RuntimeException {
        TransientResponse(int status) {
            super("Transient HTTP status " + status);
        }
    }

    public Response get(String path, Map<String, String> headers) {
        return send(Method.GET, path, headers, Map.of(), Map.of(), null);
    }

    public Response post(String path, Map<String, String> headers, Object body) {
        return send(Method.POST, path, headers, Map.of(), Map.of(), body);
    }

    public Response put(String path, Map<String, String> headers, Object body) {
        return send(Method.PUT, path, headers, Map.of(), Map.of(), body);
    }

    public Response patch(String path, Map<String, String> headers, Object body) {
        return send(Method.PATCH, path, headers, Map.of(), Map.of(), body);
    }
}
