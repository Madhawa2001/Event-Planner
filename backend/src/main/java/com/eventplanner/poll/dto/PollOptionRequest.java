package com.eventplanner.poll.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PollOptionRequest(
        @NotBlank
        @Size(max = 200)
        String optionText,

        @PositiveOrZero
        Integer sortOrder
) {
}
