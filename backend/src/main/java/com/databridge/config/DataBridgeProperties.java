package com.databridge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "databridge")
public record DataBridgeProperties(
        String jwtSecret,
        long jwtExpirationMinutes,
        String credentialKey,
        String allowedOrigins,
        boolean allowPrivateDatabaseHosts,
        int connectTimeoutSeconds,
        String sqliteRoot) {}

