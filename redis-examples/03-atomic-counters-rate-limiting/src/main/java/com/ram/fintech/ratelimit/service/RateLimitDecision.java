package com.ram.fintech.ratelimit.service;
public record RateLimitDecision(boolean allowed, long limit, long remaining, long retryAfterSeconds) {}
