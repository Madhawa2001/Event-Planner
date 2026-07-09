package com.eventplanner.agenda;

import com.eventplanner.agenda.dto.AgendaItemResponse;
import com.eventplanner.agenda.dto.CreateAgendaItemRequest;
import com.eventplanner.agenda.dto.UpdateAgendaItemRequest;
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
@Tag(name = "Agenda")
public class AgendaController {

    private final AgendaService agendaService;

    public AgendaController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    @PostMapping("/events/{eventId}/agenda")
    @ResponseStatus(HttpStatus.CREATED)
    public AgendaItemResponse createAgendaItem(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreateAgendaItemRequest request
    ) {
        return AgendaItemResponse.from(agendaService.createAgendaItem(eventId, principal.getUsername(), request));
    }

    @GetMapping("/events/{eventId}/agenda")
    public List<AgendaItemResponse> listAgenda(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return agendaService.listAgenda(eventId, principal.getUsername()).stream()
                .map(AgendaItemResponse::from)
                .toList();
    }

    @GetMapping("/agenda/{agendaItemId}")
    public AgendaItemResponse getAgendaItem(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID agendaItemId
    ) {
        return AgendaItemResponse.from(agendaService.getAgendaItem(agendaItemId, principal.getUsername()));
    }

    @PutMapping("/agenda/{agendaItemId}")
    public AgendaItemResponse updateAgendaItem(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID agendaItemId,
            @Valid @RequestBody UpdateAgendaItemRequest request
    ) {
        return AgendaItemResponse.from(agendaService.updateAgendaItem(agendaItemId, principal.getUsername(), request));
    }

    @DeleteMapping("/agenda/{agendaItemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAgendaItem(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID agendaItemId
    ) {
        agendaService.deleteAgendaItem(agendaItemId, principal.getUsername());
    }
}
