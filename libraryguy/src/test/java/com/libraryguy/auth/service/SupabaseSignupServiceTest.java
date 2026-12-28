package com.libraryguy.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.libraryguy.auth.exception.SignupException;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class SupabaseSignupServiceTest {

    private HttpServer server;
    private String supabaseUrl;
    private final AtomicReference<Integer> responseStatus = new AtomicReference<>(204);
    private final AtomicReference<String> requestPath = new AtomicReference<>();
    private final AtomicReference<String> requestMethod = new AtomicReference<>();
    private final AtomicReference<String> requestApiKey = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();

    @BeforeEach
    void startStubSupabase() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/auth/v1/signup", exchange -> {
            requestPath.set(exchange.getRequestURI().getPath());
            requestMethod.set(exchange.getRequestMethod());
            requestApiKey.set(exchange.getRequestHeaders().getFirst("apikey"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            int status = responseStatus.get();
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
        });
        server.start();
        supabaseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopStubSupabase() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void sendsExpectedSignupRequest() {
        new SupabaseSignupService(supabaseUrl, "test-publishable-key")
                .signup("owner@example.com", "safe-password");

        assertEquals("POST", requestMethod.get());
        assertEquals("/auth/v1/signup", requestPath.get());
        assertEquals("test-publishable-key", requestApiKey.get());
        org.junit.jupiter.api.Assertions.assertTrue(requestBody.get().contains("\"email\":\"owner@example.com\""));
        org.junit.jupiter.api.Assertions.assertTrue(requestBody.get().contains("\"password\":\"safe-password\""));
    }

    @Test
    void reportsMissingApiKeyAsServiceUnavailableWithoutCallingProvider() {
        SignupException exception = assertThrows(SignupException.class,
                () -> new SupabaseSignupService(supabaseUrl, " ").signup("owner@example.com", "safe-password"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.status());
        assertEquals("AUTH_PROVIDER_NOT_CONFIGURED", exception.code());
        org.junit.jupiter.api.Assertions.assertNull(requestMethod.get());
    }

    @Test
    void mapsBadRequestToGenericSignupRejected() {
        responseStatus.set(400);

        SignupException exception = assertThrows(SignupException.class,
                () -> new SupabaseSignupService(supabaseUrl, "test-key").signup("owner@example.com", "safe-password"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.status());
        assertEquals("SIGNUP_REJECTED", exception.code());
    }

    @Test
    void mapsUnprocessableEntityToGenericSignupRejected() {
        responseStatus.set(422);

        SignupException exception = assertThrows(SignupException.class,
                () -> new SupabaseSignupService(supabaseUrl, "test-key").signup("owner@example.com", "safe-password"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.status());
        assertEquals("SIGNUP_REJECTED", exception.code());
    }

    @Test
    void mapsProviderServerErrorToBadGateway() {
        responseStatus.set(500);

        SignupException exception = assertThrows(SignupException.class,
                () -> new SupabaseSignupService(supabaseUrl, "test-key").signup("owner@example.com", "safe-password"));

        assertEquals(HttpStatus.BAD_GATEWAY, exception.status());
        assertEquals("AUTH_PROVIDER_UNAVAILABLE", exception.code());
    }

    @Test
    void mapsConnectionFailureToBadGateway() {
        server.stop(0);

        SignupException exception = assertThrows(SignupException.class,
                () -> new SupabaseSignupService(supabaseUrl, "test-key").signup("owner@example.com", "safe-password"));

        assertEquals(HttpStatus.BAD_GATEWAY, exception.status());
        assertEquals("AUTH_PROVIDER_UNAVAILABLE", exception.code());
    }
}
