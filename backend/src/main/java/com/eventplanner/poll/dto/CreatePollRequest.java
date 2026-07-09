package com.eventplanner.poll.dto;

import com.eventplanner.poll.PollStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public record CreatePollRequest(
        @NotBlank
        @Size(max = 300)
        String question,

        @Size(max = 1000)
        String description,

        PollStatus status,

        Boolean allowMultipleChoices,

        Boolean anonymousResults,

        Instant closesAt,

        @Valid
        List<PollOptionRequest> options
) {
}
