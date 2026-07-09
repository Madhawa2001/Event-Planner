package com.eventplanner.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 160)
        String name,

        @Email
        @Size(max = 254)
        String email,

        @Size(max = 32)
        String phone,

        @Size(max = 1000)
        String profileImageUrl
) {
}
