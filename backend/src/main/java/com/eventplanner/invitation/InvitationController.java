package com.eventplanner.invitation;

import com.eventplanner.invitation.dto.CreateInvitationRequest;
import com.eventplanner.invitation.dto.InvitationResponse;
import com.eventplanner.invitation.dto.JoinEventResponse;
import com.eventplanner.security.CurrentUserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Invitations")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/events/{eventId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    public InvitationResponse createInvitation(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreateInvitationRequest request
    ) {
        return InvitationResponse.from(invitationService.createInvitation(eventId, principal.getUsername(), request));
    }

    @GetMapping("/invitations/{inviteCode}")
    public InvitationResponse getInvitation(@PathVariable String inviteCode) {
        return InvitationResponse.from(invitationService.getValidInvitation(inviteCode));
    }

    @PostMapping("/invitations/{inviteCode}/join")
    public JoinEventResponse joinEvent(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable String inviteCode
    ) {
        return invitationService.joinEvent(inviteCode, principal.getUsername());
    }
}
