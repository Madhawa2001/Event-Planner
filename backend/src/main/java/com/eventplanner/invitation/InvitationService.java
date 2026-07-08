package com.eventplanner.invitation;

import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.invitation.dto.CreateInvitationRequest;
import com.eventplanner.invitation.dto.JoinEventResponse;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipantService;
import com.eventplanner.participant.ParticipantJoinResult;
import com.eventplanner.user.User;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvitationService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;
    private static final int MAX_CODE_ATTEMPTS = 10;

    private final SecureRandom secureRandom = new SecureRandom();

    private final InvitationRepository invitationRepository;
    private final EventRepository eventRepository;
    private final EventAccessService eventAccessService;
    private final EventParticipantService eventParticipantService;

    public InvitationService(
            InvitationRepository invitationRepository,
            EventRepository eventRepository,
            EventAccessService eventAccessService,
            EventParticipantService eventParticipantService
    ) {
        this.invitationRepository = invitationRepository;
        this.eventRepository = eventRepository;
        this.eventAccessService = eventAccessService;
        this.eventParticipantService = eventParticipantService;
    }

    @Transactional
    public Invitation createInvitation(UUID eventId, String firebaseUid, CreateInvitationRequest request) {
        User creator = eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        Event event = getRequiredEvent(eventId);

        Invitation invitation = new Invitation(
                event,
                creator,
                generateUniqueInviteCode(),
                request.inviteType() == null ? InvitationType.GENERAL : request.inviteType(),
                request.expiresAt(),
                request.maxUses()
        );

        return invitationRepository.save(invitation);
    }

    @Transactional(readOnly = true)
    public Invitation getValidInvitation(String inviteCode) {
        Invitation invitation = getRequiredInvitation(inviteCode);
        validateInvitation(invitation);
        return invitation;
    }

    @Transactional
    public JoinEventResponse joinEvent(String inviteCode, String firebaseUid) {
        Invitation invitation = getRequiredInvitation(inviteCode);
        validateInvitation(invitation);

        Event event = invitation.getEvent();
        ParticipantJoinResult joinResult = eventParticipantService.createGuestParticipant(event, firebaseUid);

        if (!joinResult.alreadyParticipant()) {
            invitation.recordUse();
        }

        return new JoinEventResponse(
                com.eventplanner.event.dto.EventResponse.from(event),
                joinResult.participant().getRole(),
                joinResult.alreadyParticipant()
        );
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private Invitation getRequiredInvitation(String inviteCode) {
        return invitationRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new NotFoundException("Invitation not found"));
    }

    private void validateInvitation(Invitation invitation) {
        if (!invitation.isActive()) {
            throw new BadRequestException("Invitation is inactive");
        }
        if (invitation.getExpiresAt() != null && invitation.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Invitation has expired");
        }
        if (invitation.getMaxUses() != null && invitation.getUsedCount() >= invitation.getMaxUses()) {
            throw new BadRequestException("Invitation has reached its maximum uses");
        }
    }

    private String generateUniqueInviteCode() {
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            String code = generateInviteCode();
            if (!invitationRepository.existsByInviteCode(code)) {
                return code;
            }
        }

        throw new IllegalStateException("Could not generate a unique invite code");
    }

    private String generateInviteCode() {
        StringBuilder builder = new StringBuilder(CODE_LENGTH);
        for (int index = 0; index < CODE_LENGTH; index++) {
            builder.append(CODE_ALPHABET.charAt(secureRandom.nextInt(CODE_ALPHABET.length())));
        }
        return builder.toString();
    }
}
