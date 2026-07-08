package com.eventplanner.user.dto;

import com.eventplanner.user.User;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String firebaseUid,
        String name,
        String email,
        String phone,
        String profileImageUrl,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirebaseUid(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getProfileImageUrl(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
