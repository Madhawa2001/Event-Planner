package com.eventplanner.poll;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollVoteRepository extends JpaRepository<PollVote, UUID> {

    List<PollVote> findByPoll_Id(UUID pollId);

    List<PollVote> findByPoll_IdAndUser_Id(UUID pollId, UUID userId);

    boolean existsByPoll_IdAndOption_IdAndUser_Id(UUID pollId, UUID optionId, UUID userId);

    long countByPoll_Id(UUID pollId);

    long countByOption_Id(UUID optionId);

    void deleteByPoll_IdAndUser_Id(UUID pollId, UUID userId);

    void deleteByPoll_IdAndUser_IdAndOption_IdNotIn(UUID pollId, UUID userId, Collection<UUID> optionIds);
}
