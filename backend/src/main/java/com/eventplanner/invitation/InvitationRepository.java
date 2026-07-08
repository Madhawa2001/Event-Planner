package com.eventplanner.invitation;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy"})
    Optional<Invitation> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);
}
