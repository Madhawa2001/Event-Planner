package com.eventplanner.poll.dto;

import java.util.List;
import java.util.UUID;

public record PollResultsResponse(
        UUID pollId,
        long totalVotes,
        List<PollOptionResultResponse> options
) {
}
