package com.eventplanner.checkin.dto;

import jakarta.validation.constraints.Size;

public record CheckInRequest(
        @Size(max = 500)
        String note
) {
}
