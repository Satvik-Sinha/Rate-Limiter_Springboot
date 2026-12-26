package com.example.rateLimiter.models;

import java.time.Duration;

public record RateLimitResult(int attemptsLeft, Duration timeLeft, boolean isAllowed) {
}
