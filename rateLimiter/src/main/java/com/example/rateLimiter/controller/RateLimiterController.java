package com.example.rateLimiter.controller;

import com.example.rateLimiter.models.RateLimitFailureResponse;
import com.example.rateLimiter.models.RateLimitRequest;
import com.example.rateLimiter.models.RateLimitResult;
import com.example.rateLimiter.service.RateLimitStrategyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class RateLimiterController {

    private final RateLimitStrategyService rateLimitStrategyService;

    @PostMapping("/checkLimit")
    public ResponseEntity<?> checkLimitUsage(@RequestBody RateLimitRequest rateLimitRequest,
                                        @RequestHeader(value = "X-API-Key", required = false) String apiKey) {

        RateLimitResult rateLimitResult = rateLimitStrategyService.calculateLimit(rateLimitRequest, apiKey);

        if(rateLimitResult.isAllowed()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .header("X-RateLimit-Remaining", String.valueOf(rateLimitResult.attemptsLeft()))
                    .build();
        } else {
            RateLimitFailureResponse rateLimitFailureResponse = new RateLimitFailureResponse();
            rateLimitFailureResponse.setFailureReason("Too many requests, Hold down your Horses");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("X-RateLimit-Remaining", String.valueOf(rateLimitResult.attemptsLeft()))
                    .header("X-Retry-After-Ms", String.valueOf(rateLimitResult.timeLeft().toMillis()))
                    .body(rateLimitFailureResponse);
        }
    }
}
