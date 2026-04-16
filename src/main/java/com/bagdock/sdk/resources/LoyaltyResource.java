package com.bagdock.sdk.resources;

import com.bagdock.sdk.HttpClient;

import java.util.Map;

public class LoyaltyResource {

    private final HttpClient http;

    public LoyaltyResource(HttpClient http) {
        this.http = http;
    }

    public Map<String, Object> listMembers() {
        return http.get("/loyalty/members");
    }

    public Map<String, Object> getMember(String id) {
        return http.get("/loyalty/members/" + id);
    }

    public Map<String, Object> awardPoints(Map<String, Object> data) {
        return http.post("/loyalty/points/award", data);
    }

    public Map<String, Object> listRewards() {
        return http.get("/loyalty/rewards");
    }
}
