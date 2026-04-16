package com.bagdock.sdk.oauth;

import java.util.LinkedHashMap;
import java.util.Map;

public class TokenManager {

    private final String clientId;
    private final String clientSecret;
    private final String[] scopes;
    private final String tokenUrl;
    private String accessToken;
    private long expiresAt;

    public TokenManager(String clientId, String clientSecret, String[] scopes, String issuer) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.scopes = scopes;
        String base = (issuer != null ? issuer : "https://api.bagdock.com").replaceAll("/+$", "");
        this.tokenUrl = base + "/oauth2/token";
    }

    public synchronized String getToken() {
        if (accessToken != null && System.currentTimeMillis() < expiresAt) {
            return accessToken;
        }
        return fetchToken();
    }

    public synchronized void invalidate() {
        accessToken = null;
        expiresAt = 0;
    }

    @SuppressWarnings("unchecked")
    private String fetchToken() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("grant_type", "client_credentials");
        data.put("client_id", clientId);
        data.put("client_secret", clientSecret);
        if (scopes != null && scopes.length > 0) {
            data.put("scope", String.join(" ", scopes));
        }

        Map<String, Object> result = OAuthHelper.postForm(tokenUrl, data);
        accessToken = (String) result.get("access_token");
        Number expiresIn = (Number) result.getOrDefault("expires_in", 3600);
        expiresAt = System.currentTimeMillis() + (expiresIn.longValue() - 60) * 1000;
        return accessToken;
    }
}
