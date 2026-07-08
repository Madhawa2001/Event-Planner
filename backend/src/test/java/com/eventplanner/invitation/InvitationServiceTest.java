package com.eventplanner.invitation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipant;
import com.eventplanner.participant.EventParticipantService;
import com.eventplanner.participant.ParticipantJoinResult;
import com.eventplanner.participant.ParticipantRole;
import com.eventplanner.user.User;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InvitationServiceTest {

    private final InvitationRepository invitationRepository = mock(InvitationRepository.class);
    private final EventRepository eventRepository = mock(EventRepository.class);
    private final EventAccessService eventAccessService = mock(EventAccessService.class);
    private final EventParticipantService eventParticipantService = mock(EventParticipantService.class);
    private final InvitationService invitationService = new InvitationService(
            invitationRepository,
            eventRepository,
            eventAccessService,
            eventParticipantService
    );

    @Test
    void getValidInvitationRejectsExpiredInvite() {
        Invitation invitation = invitation(Instant.now().minusSeconds(60), null);
        when(invitationRepository.findByInviteCode("EXPIRED1")).thenReturn(Optional.of(invitation));

        assertThatThrownBy(() -> invitationService.getValidInvitation("EXPIRED1"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Invitation has expired");
    }

    @Test
    void getValidInvitationRejectsMaxUsedInvite() {
        Invitation invitation = invitation(null, 1);
        invitation.recordUse();
        when(invitationRepository.findByInviteCode("FULL1234")).thenReturn(Optional.of(invitation));

        assertThatThrownBy(() -> invitationService.getValidInvitation("FULL1234"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Invitation has reached its maximum uses");
    }

    @Test
    void joinEventDoesNotConsumeUseForDuplicateParticipant() {
        Event event = mock(Event.class);
        User host = mock(User.class);
        EventParticipant participant = mock(EventParticipant.class);
        Invitation invitation = new Invitation(event, host, "JOIN1234", InvitationType.GENERAL, null, 5);

        when(event.getHost()).thenReturn(host);
        when(participant.getRole()).thenReturn(ParticipantRole.GUEST);
        when(invitationRepository.findByInviteCode("JOIN1234")).thenReturn(Optional.of(invitation));
        when(eventParticipantService.createGuestParticipant(event, "guest-user"))
                .thenReturn(new ParticipantJoinResult(participant, true));

        var response = invitationService.joinEvent("JOIN1234", "guest-user");

        assertThat(response.alreadyJoined()).isTrue();
        assertThat(invitation.getUsedCount()).isZero();
        verify(eventParticipantService).createGuestParticipant(event, "guest-user");
    }

    private Invitation invitation(Instant expiresAt, Integer maxUses) {
        return new Invitation(
                mock(Event.class),
                mock(User.class),
                "CODE1234",
                InvitationType.GENERAL,
                expiresAt,
                maxUses
        );
    }
}
