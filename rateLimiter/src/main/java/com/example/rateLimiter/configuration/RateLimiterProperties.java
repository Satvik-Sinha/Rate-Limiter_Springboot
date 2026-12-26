package com.example.rateLimiter.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "rate-limiter")
@Getter
@Setter
public class RateLimiterProperties {

    private Map<String, TierConfig> tiers = new HashMap<>();

    public TierConfig getTier(String tierName) {
        if (tierName == null) {
            return tiers.get("normal");
        }
        return tiers.getOrDefault(tierName.toLowerCase(), tiers.get("normal"));
    }

    @Getter
    @Setter
    public static class TierConfig {
        private int capacity;
        private int refillTokens;
        private long refillDurationSeconds;
    }
}