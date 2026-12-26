package com.example.rateLimiter.service;

import com.example.rateLimiter.configuration.RateLimiterProperties;
import com.example.rateLimiter.configuration.RateLimiterProperties.TierConfig;
import com.example.rateLimiter.models.RateLimitRequest;
import com.example.rateLimiter.models.RateLimitResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TokenBucketStrategy implements RateLimitStrategyService {

    private final RateLimiterProperties rateLimiterProperties;
    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    @Override
    public RateLimitResult calculateLimit(RateLimitRequest request, String apiKey) {
        String key = resolveKey(request, apiKey);
        TierConfig config = rateLimiterProperties.getTier(request.tier());

        TokenBucket bucket = buckets.computeIfAbsent(
                key,
                k -> new TokenBucket(config.getCapacity(), System.currentTimeMillis())
        );

        return bucket.tryConsume(config);
    }

    private String resolveKey(RateLimitRequest request, String apiKey) {
        if (apiKey != null && !apiKey.isBlank()) {
            return "key:" + apiKey;
        }
        return "ip:" + request.ipAddress();
    }

    private static class TokenBucket {
        private double tokens;
        private long lastRefillTimestampMs;

        TokenBucket(int capacity, long nowMs) {
            this.tokens = capacity;
            this.lastRefillTimestampMs = nowMs;
        }

        synchronized RateLimitResult tryConsume(TierConfig config) {
            long nowMs = System.currentTimeMillis();
            refill(nowMs, config);

            if (tokens >= 1.0) {
                tokens -= 1.0;
                return new RateLimitResult((int) tokens, Duration.ZERO, true);
            }

            double tokensNeeded = 1.0 - tokens;
            double refillRatePerMs = (double) config.getRefillTokens() / (config.getRefillDurationSeconds() * 1000.0);
            long retryAfterMs = (long) Math.ceil(tokensNeeded / refillRatePerMs);

            return new RateLimitResult(0, Duration.ofMillis(retryAfterMs), false);
        }

        private void refill(long nowMs, TierConfig config) {
            long elapsedMs = nowMs - lastRefillTimestampMs;
            if (elapsedMs <= 0) {
                return;
            }

            double refillRatePerMs = (double) config.getRefillTokens() / (config.getRefillDurationSeconds() * 1000.0);
            double tokensToAdd = elapsedMs * refillRatePerMs;

            tokens = Math.min(config.getCapacity(), tokens + tokensToAdd);
            lastRefillTimestampMs = nowMs;
        }
    }
}