package com.eventplanner.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.firebase")
public record FirebaseProperties(
        boolean enabled,
        String projectId,
        String serviceAccountPath
) {
}
