package com.soccerai.predictor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Security security, Ai ai) {

    public record Security(String jwtSecret, long jwtExpirationMinutes, String aesSecretKey) {
    }

    public record Ai(String geminiApiKey, String modelName) {
    }
}
