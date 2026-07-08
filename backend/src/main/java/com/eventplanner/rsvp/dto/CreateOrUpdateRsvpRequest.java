package com.eventplanner.rsvp.dto;

import com.eventplanner.rsvp.RsvpStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateOrUpdateRsvpRequest(
        @NotNull
        RsvpStatus status,

        @Min(0)
        Integer plusOneCount,

        @Size(max = 100)
        String mealPreference,

        @Size(max = 2000)
        String note
) {
}
