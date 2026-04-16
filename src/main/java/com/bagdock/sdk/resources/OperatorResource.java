package com.bagdock.sdk.resources;

import com.bagdock.sdk.HttpClient;

import java.util.Map;

public class OperatorResource {

    private final HttpClient http;

    public OperatorResource(HttpClient http) {
        this.http = http;
    }

    public Map<String, Object> listFacilities() {
        return http.get("/operator/facilities");
    }

    public Map<String, Object> getFacility(String id) {
        return http.get("/operator/facilities/" + id);
    }

    public Map<String, Object> listContacts() {
        return http.get("/operator/contacts");
    }

    public Map<String, Object> createContact(Map<String, Object> data) {
        return http.post("/operator/contacts", data);
    }

    public Map<String, Object> listListings() {
        return http.get("/operator/listings");
    }

    public Map<String, Object> listTenancies() {
        return http.get("/operator/tenancies");
    }

    public Map<String, Object> listUnits() {
        return http.get("/operator/units");
    }

    public Map<String, Object> listInvoices() {
        return http.get("/operator/invoices");
    }
}
