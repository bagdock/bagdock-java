package com.bagdock.sdk;

import com.bagdock.sdk.resources.OperatorResource;
import com.bagdock.sdk.resources.MarketplaceResource;
import com.bagdock.sdk.resources.LoyaltyResource;

public class Bagdock {

    private final HttpClient httpClient;
    private final OperatorResource operator;
    private final MarketplaceResource marketplace;
    private final LoyaltyResource loyalty;

    public Bagdock(String apiKey) {
        this(apiKey, "https://api.bagdock.com/api/v1");
    }

    public Bagdock(String apiKey, String baseUrl) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new BagdockException("Missing API key");
        }
        this.httpClient = new HttpClient(apiKey, baseUrl);
        this.operator = new OperatorResource(httpClient);
        this.marketplace = new MarketplaceResource(httpClient);
        this.loyalty = new LoyaltyResource(httpClient);
    }

    public OperatorResource operator() {
        return operator;
    }

    public MarketplaceResource marketplace() {
        return marketplace;
    }

    public LoyaltyResource loyalty() {
        return loyalty;
    }
}
