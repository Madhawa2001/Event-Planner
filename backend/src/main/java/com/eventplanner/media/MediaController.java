package com.eventplanner.media;

import com.eventplanner.media.dto.CompleteMediaUploadRequest;
import com.eventplanner.media.dto.CreateMediaUploadRequest;
import com.eventplanner.media.dto.MediaResponse;
import com.eventplanner.media.dto.MediaUploadUrlResponse;
import com.eventplanner.security.CurrentUserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/events/{eventId}/media/upload-url")
    @ResponseStatus(HttpStatus.CREATED)
    public MediaUploadUrlResponse createUploadUrl(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreateMediaUploadRequest request
    ) {
        return mediaService.createUploadUrl(eventId, principal.getUsername(), request);
    }

    @PostMapping("/events/{eventId}/media/complete")
    public MediaResponse completeUpload(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CompleteMediaUploadRequest request
    ) {
        return MediaResponse.from(mediaService.completeUpload(eventId, principal.getUsername(), request));
    }

    @GetMapping("/events/{eventId}/media")
    public List<MediaResponse> listEventMedia(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return mediaService.listEventMedia(eventId, principal.getUsername()).stream()
                .map(MediaResponse::from)
                .toList();
    }

    @GetMapping("/media/{mediaId}")
    public MediaResponse getMedia(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID mediaId
    ) {
        return MediaResponse.from(mediaService.getMedia(mediaId, principal.getUsername()));
    }

    @DeleteMapping("/media/{mediaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMedia(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID mediaId
    ) {
        mediaService.deleteMedia(mediaId, principal.getUsername());
    }
}
