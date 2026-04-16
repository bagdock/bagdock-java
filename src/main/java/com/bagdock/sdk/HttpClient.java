package com.bagdock.sdk;

import com.bagdock.sdk.oauth.TokenManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class HttpClient {

    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final int MAX_RETRY_CAP = 5;

    private final java.net.http.HttpClient client;
    private final String staticToken;
    private final TokenManager tokenManager;
    private final String baseUrl;
    private final int maxRetries;
    private final ObjectMapper mapper;

    public HttpClient(String staticToken, TokenManager tokenManager, String baseUrl) {
        this(staticToken, tokenManager, baseUrl, DEFAULT_MAX_RETRIES);
    }

    public HttpClient(String staticToken, TokenManager tokenManager, String baseUrl, int maxRetries) {
        this.staticToken = staticToken;
        this.tokenManager = tokenManager;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.maxRetries = Math.min(maxRetries, MAX_RETRY_CAP);
        this.mapper = new ObjectMapper();
        this.client = java.net.http.HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    private String resolveToken() {
        if (staticToken != null) return staticToken;
        return tokenManager.getToken();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> get(String path) {
        try {
            HttpResponse<String> response = doRequest("GET", path, null);
            if (response.statusCode() == 401 && tokenManager != null) {
                tokenManager.invalidate();
                response = doRequest("GET", path, null);
            }
            return handleResponse(response);
        } catch (IOException | InterruptedException e) {
            throw new BagdockException("Request failed: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> post(String path, Map<String, Object> body) {
        try {
            String json = mapper.writeValueAsString(body);
            HttpResponse<String> response = doRequest("POST", path, json);
            if (response.statusCode() == 401 && tokenManager != null) {
                tokenManager.invalidate();
                response = doRequest("POST", path, json);
            }
            return handleResponse(response);
        } catch (IOException | InterruptedException e) {
            throw new BagdockException("Request failed: " + e.getMessage(), e);
        }
    }

    private HttpResponse<String> doRequest(String method, String path, String body) throws IOException, InterruptedException {
        String token = resolveToken();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("User-Agent", "bagdock-java/0.1.0")
                .timeout(Duration.ofSeconds(30));

        if ("POST".equals(method) && body != null) {
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
        } else {
            builder.GET();
        }

        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> handleResponse(HttpResponse<String> response) throws IOException {
        if (response.statusCode() >= 400) {
            Map<String, Object> error = mapper.readValue(response.body(), Map.class);
            throw new BagdockApiException(
                    response.statusCode(),
                    (String) error.getOrDefault("code", "unknown_error"),
                    (String) error.getOrDefault("message", "Request failed")
            );
        }
        if (response.statusCode() == 204) {
            return Map.of();
        }
        return mapper.readValue(response.body(), Map.class);
    }
}
