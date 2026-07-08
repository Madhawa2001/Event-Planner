package com.eventplanner.auth;

import java.util.Set;

public record TokenResult(
        String uid,
        String email,
        String name,
        String pictureUrl,
        String phone,
        Set<String> roles
) {
}
