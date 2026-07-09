package com.eventplanner.media;

import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.ForbiddenException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.media.dto.CompleteMediaUploadRequest;
import com.eventplanner.media.dto.CreateMediaUploadRequest;
import com.eventplanner.media.dto.MediaUploadUrlResponse;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.user.User;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MediaService {

    private final MediaRepository mediaRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventAccessService eventAccessService;
    private final StorageService storageService;

    public MediaService(
            MediaRepository mediaRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventAccessService eventAccessService,
            StorageService storageService
    ) {
        this.mediaRepository = mediaRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventAccessService = eventAccessService;
        this.storageService = storageService;
    }

    @Transactional
    public MediaUploadUrlResponse createUploadUrl(UUID eventId, String firebaseUid, CreateMediaUploadRequest request) {
        User uploader = eventAccessService.requireParticipant(eventId, firebaseUid);
        EventSettings settings = getRequiredSettings(eventId);
        validateUploadAllowed(eventId, uploader.getId(), settings);

        MediaType mediaType = resolveMediaType(request.contentType());
        Event event = getRequiredEvent(eventId);
        UUID mediaId = UUID.randomUUID();
        StorageUploadTarget target = storageService.createUploadTarget(
                eventId,
                mediaId,
                request.originalFilename(),
                request.contentType()
        );

        Media media = new Media(
                mediaId,
                event,
                uploader,
                mediaType,
                target.storageKey(),
                request.originalFilename(),
                request.contentType(),
                request.fileSizeBytes(),
                request.caption()
        );
        mediaRepository.save(media);

        return new MediaUploadUrlResponse(media.getId(), media.getStorageKey(), target.uploadUrl());
    }

    @Transactional
    public Media completeUpload(UUID eventId, String firebaseUid, CompleteMediaUploadRequest request) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        Media media = getRequiredMedia(request.mediaId());
        requireMediaBelongsToEvent(media, eventId);
        if (!media.getUploadedBy().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the uploader can complete this media upload");
        }
        if (media.getStatus() != MediaStatus.PENDING) {
            throw new BadRequestException("Only pending media can be completed");
        }

        media.setUrl(request.url() == null ? media.getStorageKey() : request.url());
        media.setThumbnailUrl(request.thumbnailUrl());
        if (request.caption() != null) {
            media.setCaption(request.caption());
        }
        media.setStatus(MediaStatus.ACTIVE);
        return media;
    }

    @Transactional(readOnly = true)
    public List<Media> listEventMedia(UUID eventId, String firebaseUid) {
        eventAccessService.requireParticipant(eventId, firebaseUid);
        return mediaRepository.findByEvent_IdAndStatusOrderByCreatedAtDesc(eventId, MediaStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Media getMedia(UUID mediaId, String firebaseUid) {
        Media media = getRequiredMedia(mediaId);
        eventAccessService.requireParticipant(media.getEvent().getId(), firebaseUid);
        if (media.getStatus() != MediaStatus.ACTIVE) {
            throw new NotFoundException("Media not found");
        }
        return media;
    }

    @Transactional
    public void deleteMedia(UUID mediaId, String firebaseUid) {
        Media media = getRequiredMedia(mediaId);
        User user = eventAccessService.requireParticipant(media.getEvent().getId(), firebaseUid);
        boolean uploader = media.getUploadedBy().getId().equals(user.getId());
        boolean manager = eventAccessService.isHostOrCoHost(media.getEvent().getId(), user.getId());
        if (!uploader && !manager) {
            throw new ForbiddenException("Only the uploader or event hosts can delete this media");
        }
        media.setStatus(MediaStatus.DELETED);
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private EventSettings getRequiredSettings(UUID eventId) {
        return eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
    }

    private Media getRequiredMedia(UUID mediaId) {
        return mediaRepository.findWithEventById(mediaId)
                .orElseThrow(() -> new NotFoundException("Media not found"));
    }

    private void validateUploadAllowed(UUID eventId, UUID userId, EventSettings settings) {
        if (!settings.isEnablePhotoGallery()) {
            throw new BadRequestException("Photo gallery is disabled for this event");
        }
        if (!settings.isAllowGuestUploads() && !eventAccessService.isHostOrCoHost(eventId, userId)) {
            throw new ForbiddenException("Guest uploads are disabled for this event");
        }
    }

    private MediaType resolveMediaType(String contentType) {
        if (contentType.startsWith("image/")) {
            return MediaType.IMAGE;
        }
        if (contentType.startsWith("video/")) {
            return MediaType.VIDEO;
        }
        throw new BadRequestException("Unsupported media content type");
    }

    private void requireMediaBelongsToEvent(Media media, UUID eventId) {
        if (!media.getEvent().getId().equals(eventId)) {
            throw new NotFoundException("Media not found");
        }
    }
}
