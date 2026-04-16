package com.bagdock.sdk.oauth;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public class OAuthHelper {

    private static final String DEFAULT_ISSUER = "https://api.bagdock.com";
    private static final String DEVICE_CODE_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:device_code";
    private static final java.net.http.HttpClient HTTP = java.net.http.HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static class PKCEPair {
        public final String codeVerifier;
        public final String codeChallenge;
        public PKCEPair(String codeVerifier, String codeChallenge) {
            this.codeVerifier = codeVerifier;
            this.codeChallenge = codeChallenge;
        }
    }

    public static class OAuthException extends RuntimeException {
        public final String errorCode;
        public final int statusCode;
        public OAuthException(String message, String errorCode, int statusCode) {
            super(message);
            this.errorCode = errorCode;
            this.statusCode = statusCode;
        }
    }

    public static PKCEPair generatePKCE() {
        try {
            byte[] bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            String codeVerifier = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            String codeChallenge = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            return new PKCEPair(codeVerifier, codeChallenge);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PKCE", e);
        }
    }

    public static String buildAuthorizeUrl(String clientId, String redirectUri, String codeChallenge,
                                           String scope, String state, String issuer) {
        if (issuer == null) issuer = DEFAULT_ISSUER;
        Map<String, String> params = new LinkedHashMap<>();
        params.put("client_id", clientId);
        params.put("redirect_uri", redirectUri);
        params.put("response_type", "code");
        params.put("code_challenge", codeChallenge);
        params.put("code_challenge_method", "S256");
        if (scope != null) params.put("scope", scope);
        if (state != null) params.put("state", state);
        String query = params.entrySet().stream()
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
        return issuer.replaceAll("/+$", "") + "/oauth2/authorize?" + query;
    }

    public static Map<String, Object> exchangeCode(String clientId, String code, String redirectUri,
                                                     String codeVerifier, String clientSecret, String issuer) {
        if (issuer == null) issuer = DEFAULT_ISSUER;
        Map<String, String> data = new LinkedHashMap<>();
        data.put("grant_type", "authorization_code");
        data.put("client_id", clientId);
        data.put("code", code);
        data.put("redirect_uri", redirectUri);
        data.put("code_verifier", codeVerifier);
        if (clientSecret != null) data.put("client_secret", clientSecret);
        return postForm(issuer.replaceAll("/+$", "") + "/oauth2/token", data);
    }

    public static Map<String, Object> refreshToken(String clientId, String refreshToken,
                                                     String clientSecret, String issuer) {
        if (issuer == null) issuer = DEFAULT_ISSUER;
        Map<String, String> data = new LinkedHashMap<>();
        data.put("grant_type", "refresh_token");
        data.put("client_id", clientId);
        data.put("refresh_token", refreshToken);
        if (clientSecret != null) data.put("client_secret", clientSecret);
        return postForm(issuer.replaceAll("/+$", "") + "/oauth2/token", data);
    }

    public static void revokeToken(String token, String tokenTypeHint, String issuer) {
        if (issuer == null) issuer = DEFAULT_ISSUER;
        Map<String, String> data = new LinkedHashMap<>();
        data.put("token", token);
        if (tokenTypeHint != null) data.put("token_type_hint", tokenTypeHint);
        postForm(issuer.replaceAll("/+$", "") + "/oauth2/token/revoke", data);
    }

    public static Map<String, Object> deviceAuthorize(String clientId, String scope, String issuer) {
        if (issuer == null) issuer = DEFAULT_ISSUER;
        Map<String, String> data = new LinkedHashMap<>();
        data.put("client_id", clientId);
        if (scope != null) data.put("scope", scope);
        return postForm(issuer.replaceAll("/+$", "") + "/oauth2/device/authorize", data);
    }

    public static Map<String, Object> pollDeviceToken(String clientId, String deviceCode,
                                                       int interval, int timeout, String issuer) {
        if (issuer == null) issuer = DEFAULT_ISSUER;
        long deadline = System.currentTimeMillis() + (long) timeout * 1000;
        int pollInterval = interval > 0 ? interval : 5;

        while (System.currentTimeMillis() < deadline) {
            try { Thread.sleep(pollInterval * 1000L); } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new RuntimeException(e); }
            Map<String, String> data = new LinkedHashMap<>();
            data.put("grant_type", DEVICE_CODE_GRANT_TYPE);
            data.put("client_id", clientId);
            data.put("device_code", deviceCode);
            try {
                return postForm(issuer.replaceAll("/+$", "") + "/oauth2/token", data);
            } catch (OAuthException e) {
                if ("authorization_pending".equals(e.errorCode)) continue;
                if ("slow_down".equals(e.errorCode)) { pollInterval += 5; continue; }
                throw e;
            }
        }
        throw new OAuthException("Device authorization timed out", "expired_token", 408);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> postForm(String url, Map<String, String> data) {
        try {
            String body = data.entrySet().stream()
                    .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                    .collect(Collectors.joining("&"));

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            Map<String, Object> result = MAPPER.readValue(resp.body(), Map.class);

            if (resp.statusCode() >= 400) {
                String errCode = (String) result.getOrDefault("error", "oauth_error");
                String errDesc = (String) result.getOrDefault("error_description", "HTTP " + resp.statusCode());
                throw new OAuthException(errDesc, errCode, resp.statusCode());
            }
            return result;
        } catch (OAuthException e) {
            throw e;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("OAuth request failed: " + e.getMessage(), e);
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
