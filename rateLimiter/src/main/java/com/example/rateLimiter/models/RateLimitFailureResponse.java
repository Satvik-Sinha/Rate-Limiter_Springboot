package com.example.rateLimiter.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitFailureResponse {

    private String failureReason;
    //no of attempts left & reset time in header
}
