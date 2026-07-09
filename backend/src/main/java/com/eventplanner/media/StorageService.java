package com.eventplanner.media;

import java.util.UUID;

public interface StorageService {

    StorageUploadTarget createUploadTarget(UUID eventId, UUID mediaId, String originalFilename, String contentType);
}
