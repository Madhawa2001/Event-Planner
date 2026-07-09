package com.eventplanner.media.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateMediaUploadRequest(
        @Size(max = 255)
        String originalFilename,

        @NotBlank
        @Size(max = 100)
        String contentType,

        @NotNull
        @Positive
        Long fileSizeBytes,

        @Size(max = 500)
        String caption
) {
}
