package com.eventplanner.media.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CompleteMediaUploadRequest(
        @NotNull
        UUID mediaId,

        @Size(max = 1000)
        String url,

        @Size(max = 1000)
        String thumbnailUrl,

        @Size(max = 500)
        String caption
) {
}
