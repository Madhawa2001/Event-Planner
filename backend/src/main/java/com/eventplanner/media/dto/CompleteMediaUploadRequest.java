package com.eventplanner.media.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CompleteMediaUploadRequest(
        @NotNull
        UUID mediaId,

        String url,

        String thumbnailUrl,

        @Size(max = 500)
        String caption
) {
}
