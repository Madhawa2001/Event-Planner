package com.eventplanner.media.dto;

import java.util.UUID;

public record MediaUploadUrlResponse(
        UUID mediaId,
        String storageKey,
        String uploadUrl
) {
}
