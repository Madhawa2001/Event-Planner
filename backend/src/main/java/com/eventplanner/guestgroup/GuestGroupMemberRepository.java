package com.eventplanner.guestgroup;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestGroupMemberRepository extends JpaRepository<GuestGroupMember, UUID> {

    boolean existsByGuestGroup_IdAndUser_Id(UUID guestGroupId, UUID userId);

    @EntityGraph(attributePaths = {"guestGroup", "user", "addedBy"})
    Optional<GuestGroupMember> findByGuestGroup_IdAndUser_Id(UUID guestGroupId, UUID userId);

    @EntityGraph(attributePaths = {"guestGroup", "user", "addedBy"})
    List<GuestGroupMember> findByGuestGroup_Id(UUID guestGroupId);
}
