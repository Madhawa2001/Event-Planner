package com.eventplanner.announcement;

import com.eventplanner.announcement.dto.AnnouncementResponse;
import com.eventplanner.announcement.dto.CreateAnnouncementRequest;
import com.eventplanner.announcement.dto.UpdateAnnouncementRequest;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PostMapping("/events/{eventId}/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public AnnouncementResponse createAnnouncement(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreateAnnouncementRequest request
    ) {
        return AnnouncementResponse.from(
                announcementService.createAnnouncement(eventId, principal.getUsername(), request)
        );
    }

    @GetMapping("/events/{eventId}/announcements")
    public List<AnnouncementResponse> listAnnouncements(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return announcementService.listAnnouncements(eventId, principal.getUsername()).stream()
                .map(AnnouncementResponse::from)
                .toList();
    }

    @GetMapping("/announcements/{announcementId}")
    public AnnouncementResponse getAnnouncement(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID announcementId
    ) {
        return AnnouncementResponse.from(
                announcementService.getAnnouncement(announcementId, principal.getUsername())
        );
    }

    @PutMapping("/announcements/{announcementId}")
    public AnnouncementResponse updateAnnouncement(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID announcementId,
            @Valid @RequestBody UpdateAnnouncementRequest request
    ) {
        return AnnouncementResponse.from(
                announcementService.updateAnnouncement(announcementId, principal.getUsername(), request)
        );
    }

    @DeleteMapping("/announcements/{announcementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnnouncement(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID announcementId
    ) {
        announcementService.deleteAnnouncement(announcementId, principal.getUsername());
    }
}
