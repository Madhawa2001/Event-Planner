package com.eventplanner.guestgroup.dto;

import jakarta.validation.constraints.Size;

public record UpdateGuestGroupRequest(
        @Size(max = 100)
        String name,

        @Size(max = 1000)
        String description
) {
}
