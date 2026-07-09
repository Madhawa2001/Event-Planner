package com.eventplanner.poll.dto;

import java.util.UUID;

public record PollOptionResultResponse(
        UUID optionId,
        String optionText,
        int sortOrder,
        long voteCount,
        double percentage
) {
}
