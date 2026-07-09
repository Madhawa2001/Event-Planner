package com.eventplanner.media.dto;

import com.eventplanner.media.Media;
import com.eventplanner.media.MediaStatus;
import com.eventplanner.media.MediaType;
import java.time.Instant;
import java.util.UUID;

public record MediaResponse(
        UUID id,
        UUID eventId,
        UUID uploadedBy,
        MediaType mediaType,
        String storageKey,
        String url,
        String thumbnailUrl,
        String originalFilename,
        String contentType,
        Long fileSizeBytes,
        String caption,
        MediaStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static MediaResponse from(Media media) {
        return new MediaResponse(
                media.getId(),
                media.getEvent().getId(),
                media.getUploadedBy().getId(),
                media.getMediaType(),
                media.getStorageKey(),
                media.getUrl(),
                media.getThumbnailUrl(),
                media.getOriginalFilename(),
                media.getContentType(),
                media.getFileSizeBytes(),
                media.getCaption(),
                media.getStatus(),
                media.getCreatedAt(),
                media.getUpdatedAt()
        );
    }
}
