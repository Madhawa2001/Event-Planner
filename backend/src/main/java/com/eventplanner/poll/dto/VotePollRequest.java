package com.eventplanner.poll.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record VotePollRequest(
        @NotEmpty
        @Size(max = 10)
        List<UUID> optionIds
) {
}
