package com.example.rateLimiter.models;

public record RateLimitRequest(String tier, String ipAddress) {
    //apiKey would be in request header
}
