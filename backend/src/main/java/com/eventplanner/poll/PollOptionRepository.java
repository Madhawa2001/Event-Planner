package com.eventplanner.poll;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollOptionRepository extends JpaRepository<PollOption, UUID> {

    List<PollOption> findByPoll_IdOrderBySortOrderAscCreatedAtAsc(UUID pollId);
}
