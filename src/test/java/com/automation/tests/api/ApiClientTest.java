package com.automation.tests.api;

import com.automation.api.ApiClient;
import com.automation.utils.errors.AutomationException;
import com.sun.net.httpserver.HttpServer;

import io.restassured.http.Method;

import org.testng.Assert;
import org.testng.annotations.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Exercise request replay against an isolated loopback service with a real HTTP transport. */
public class ApiClientTest {
    private HttpServer server;
    private ApiClient client;
    private final AtomicInteger calls = new AtomicInteger();

    @BeforeMethod
    public void start() throws IOException {
        calls.set(0);
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(
                "/",
                exchange -> {
                    try (exchange) {
                        int current = calls.incrementAndGet();
                        String uri = exchange.getRequestURI().toString();
                        int code =
                                switch (uri) {
                                    case "/items/42?view=full" -> current == 1 ? 503 : 200;
                                    case "/missing" -> 404;
                                    case "/busy" -> 503;
                                    default -> 400;
                                };
                        exchange.sendResponseHeaders(code, -1);
                    }
                });
        server.start();
        client = new ApiClient("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterMethod(alwaysRun = true)
    public void stop() {
        if (server != null) server.stop(0);
    }

    @Test
    public void getPreservesParametersOnRetry() {
        if (Integer.getInteger("api.retry.attempts", 3) == 1) {
            Assert.expectThrows(
                    AutomationException.class,
                    () ->
                            client.send(
                                    Method.GET,
                                    "/items/{id}",
                                    Map.of(),
                                    Map.of("view", "full"),
                                    Map.of("id", 42),
                                    null));
            Assert.assertEquals(calls.get(), 1);
            return;
        }
        var response =
                client.send(
                        Method.GET,
                        "/items/{id}",
                        Map.of(),
                        Map.of("view", "full"),
                        Map.of("id", 42),
                        null);
        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(calls.get(), 2);
    }

    @Test
    public void exhaustedGetPreservesStatus() {
        var error =
                Assert.expectThrows(AutomationException.class, () -> client.get("/busy", Map.of()));
        Assert.assertTrue(error.getCause().getMessage().contains("503"));
        Assert.assertEquals(calls.get(), Integer.getInteger("api.retry.attempts", 3).intValue());
    }

    @Test
    public void missingItemIsNotRetried() {
        Assert.assertEquals(client.get("/missing", Map.of()).statusCode(), 404);
        Assert.assertEquals(calls.get(), 1);
    }

    @DataProvider
    public Object[][] mutations() {
        return new Object[][] {{Method.POST}, {Method.PUT}, {Method.PATCH}};
    }

    @Test(dataProvider = "mutations")
    public void transientStatusDoesNotReplayWrites(Method method) {
        var response = client.send(method, "/busy", Map.of(), Map.of(), Map.of(), "{}");
        Assert.assertEquals(response.statusCode(), 503);
        Assert.assertEquals(calls.get(), 1);
    }
}
