package com.eventplanner.event;

import com.eventplanner.event.dto.CreateEventRequest;
import com.eventplanner.event.dto.EventResponse;
import com.eventplanner.event.dto.UpdateEventRequest;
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
@RequestMapping("/api/events")
@Tag(name = "Events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @Valid @RequestBody CreateEventRequest request
    ) {
        return EventResponse.from(eventService.createEvent(principal.getUsername(), request));
    }

    @GetMapping("/{eventId}")
    public EventResponse getEvent(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return EventResponse.from(eventService.getEventForParticipant(eventId, principal.getUsername()));
    }

    @GetMapping("/my")
    public List<EventResponse> myEvents(@AuthenticationPrincipal CurrentUserPrincipal principal) {
        return eventService.listMyEvents(principal.getUsername()).stream()
                .map(EventResponse::from)
                .toList();
    }

    @PutMapping("/{eventId}")
    public EventResponse updateEvent(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody UpdateEventRequest request
    ) {
        return EventResponse.from(eventService.updateEvent(eventId, principal.getUsername(), request));
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        eventService.deleteEvent(eventId, principal.getUsername());
    }
}
