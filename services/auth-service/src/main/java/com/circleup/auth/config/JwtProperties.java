package com.circleup.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "circleup.security.jwt")
public record JwtProperties(
        String secretBase64,
        long accessTokenMinutes,
        long refreshTokenDays
) {}
