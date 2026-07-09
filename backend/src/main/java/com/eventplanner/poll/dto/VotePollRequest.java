package com.eventplanner.poll.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record VotePollRequest(
        @NotEmpty
        List<UUID> optionIds
) {
}
