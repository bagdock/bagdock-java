package com.bagdock.sdk;

import com.bagdock.sdk.oauth.TokenManager;
import com.bagdock.sdk.resources.OperatorResource;
import com.bagdock.sdk.resources.MarketplaceResource;
import com.bagdock.sdk.resources.LoyaltyResource;

public class Bagdock {

    private final HttpClient httpClient;
    private final OperatorResource operator;
    private final MarketplaceResource marketplace;
    private final LoyaltyResource loyalty;

    /** Create with an API key. */
    public Bagdock(String apiKey) {
        this(apiKey, "https://api.bagdock.com/api/v1");
    }

    /** Create with an API key and custom base URL. */
    public Bagdock(String apiKey, String baseUrl) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new BagdockException("Missing API key");
        }
        this.httpClient = new HttpClient(apiKey, null, baseUrl);
        this.operator = new OperatorResource(httpClient);
        this.marketplace = new MarketplaceResource(httpClient);
        this.loyalty = new LoyaltyResource(httpClient);
    }

    private Bagdock(HttpClient httpClient) {
        this.httpClient = httpClient;
        this.operator = new OperatorResource(httpClient);
        this.marketplace = new MarketplaceResource(httpClient);
        this.loyalty = new LoyaltyResource(httpClient);
    }

    /** Create with an existing OAuth access token. */
    public static Bagdock withAccessToken(String accessToken) {
        return withAccessToken(accessToken, "https://api.bagdock.com/api/v1");
    }

    public static Bagdock withAccessToken(String accessToken, String baseUrl) {
        if (accessToken == null || accessToken.isEmpty()) {
            throw new BagdockException("Missing access token");
        }
        return new Bagdock(new HttpClient(accessToken, null, baseUrl));
    }

    /** Create with OAuth2 client credentials (auto-fetches tokens). */
    public static Bagdock withClientCredentials(String clientId, String clientSecret, String[] scopes) {
        return withClientCredentials(clientId, clientSecret, scopes, null, "https://api.bagdock.com/api/v1");
    }

    public static Bagdock withClientCredentials(String clientId, String clientSecret, String[] scopes,
                                                 String issuer, String baseUrl) {
        if (clientId == null || clientSecret == null) {
            throw new BagdockException("Missing clientId or clientSecret");
        }
        TokenManager tm = new TokenManager(clientId, clientSecret, scopes, issuer);
        return new Bagdock(new HttpClient(null, tm, baseUrl));
    }

    public OperatorResource operator() { return operator; }
    public MarketplaceResource marketplace() { return marketplace; }
    public LoyaltyResource loyalty() { return loyalty; }
}
