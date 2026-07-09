package com.eventplanner.media;

import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class LocalStorageService implements StorageService {

    @Override
    public StorageUploadTarget createUploadTarget(
            UUID eventId,
            UUID mediaId,
            String originalFilename,
            String contentType
    ) {
        String safeFilename = sanitizeFilename(originalFilename);
        String storageKey = "events/%s/media/%s/%s".formatted(eventId, mediaId, safeFilename);
        return new StorageUploadTarget(storageKey, "/dev-storage/" + storageKey);
    }

    private String sanitizeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "upload";
        }
        return originalFilename.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
