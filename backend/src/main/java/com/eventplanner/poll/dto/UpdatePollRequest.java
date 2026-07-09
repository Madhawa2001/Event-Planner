package com.eventplanner.poll.dto;

import com.eventplanner.poll.PollStatus;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record UpdatePollRequest(
        @Size(max = 300)
        String question,

        @Size(max = 1000)
        String description,

        PollStatus status,

        Boolean allowMultipleChoices,

        Boolean anonymousResults,

        Instant closesAt
) {
}
