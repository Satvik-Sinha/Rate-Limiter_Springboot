package com.example.rateLimiter.service;

import com.example.rateLimiter.models.RateLimitRequest;
import com.example.rateLimiter.models.RateLimitResult;

public interface RateLimitStrategyService {

    RateLimitResult calculateLimit(RateLimitRequest rateLimitRequest, String apiKey);
}
