package com.eventplanner.poll.dto;

import com.eventplanner.poll.Poll;
import com.eventplanner.poll.PollOption;
import com.eventplanner.poll.PollStatus;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public record PollResponse(
        UUID id,
        UUID eventId,
        UUID createdBy,
        String question,
        String description,
        PollStatus status,
        boolean allowMultipleChoices,
        boolean anonymousResults,
        Instant closesAt,
        List<PollOptionResponse> options,
        Instant createdAt,
        Instant updatedAt
) {
    public static PollResponse from(Poll poll) {
        return new PollResponse(
                poll.getId(),
                poll.getEvent().getId(),
                poll.getCreatedBy().getId(),
                poll.getQuestion(),
                poll.getDescription(),
                poll.getStatus(),
                poll.isAllowMultipleChoices(),
                poll.isAnonymousResults(),
                poll.getClosesAt(),
                poll.getOptions().stream()
                        .sorted(Comparator.comparingInt(PollOption::getSortOrder)
                                .thenComparing(
                                        PollOption::getCreatedAt,
                                        Comparator.nullsLast(Comparator.naturalOrder())
                                ))
                        .map(PollOptionResponse::from)
                        .toList(),
                poll.getCreatedAt(),
                poll.getUpdatedAt()
        );
    }
}
