package com.eventplanner.poll.dto;

import com.eventplanner.poll.PollOption;
import java.time.Instant;
import java.util.UUID;

public record PollOptionResponse(
        UUID id,
        String optionText,
        int sortOrder,
        Instant createdAt
) {
    public static PollOptionResponse from(PollOption option) {
        return new PollOptionResponse(
                option.getId(),
                option.getOptionText(),
                option.getSortOrder(),
                option.getCreatedAt()
        );
    }
}
