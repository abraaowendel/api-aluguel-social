package com.api.aluguelsocial.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.security.rate-limit")
public record RateLimitProperties(
        Integer maxAttempts,
        Integer maxAttemptsPerIp,
        Duration window
) {
}