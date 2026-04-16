package com.bagdock.sdk.resources;

import com.bagdock.sdk.HttpClient;

import java.util.Map;

public class MarketplaceResource {

    private final HttpClient http;

    public MarketplaceResource(HttpClient http) {
        this.http = http;
    }

    public Map<String, Object> search() {
        return http.get("/marketplace/search");
    }

    public Map<String, Object> getListing(String id) {
        return http.get("/marketplace/listings/" + id);
    }

    public Map<String, Object> createRental(Map<String, Object> data) {
        return http.post("/marketplace/rentals", data);
    }

    public Map<String, Object> getRental(String id) {
        return http.get("/marketplace/rentals/" + id);
    }
}
