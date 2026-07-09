package com.eventplanner.poll;

import com.eventplanner.poll.dto.CreatePollRequest;
import com.eventplanner.poll.dto.PollResponse;
import com.eventplanner.poll.dto.PollResultsResponse;
import com.eventplanner.poll.dto.UpdatePollRequest;
import com.eventplanner.poll.dto.VotePollRequest;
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
@Tag(name = "Polls")
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @PostMapping("/events/{eventId}/polls")
    @ResponseStatus(HttpStatus.CREATED)
    public PollResponse createPoll(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreatePollRequest request
    ) {
        return PollResponse.from(pollService.createPoll(eventId, principal.getUsername(), request));
    }

    @GetMapping("/events/{eventId}/polls")
    public List<PollResponse> listPolls(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return pollService.listPolls(eventId, principal.getUsername()).stream()
                .map(PollResponse::from)
                .toList();
    }

    @GetMapping("/polls/{pollId}")
    public PollResponse getPoll(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID pollId
    ) {
        return PollResponse.from(pollService.getPoll(pollId, principal.getUsername()));
    }

    @PutMapping("/polls/{pollId}")
    public PollResponse updatePoll(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID pollId,
            @Valid @RequestBody UpdatePollRequest request
    ) {
        return PollResponse.from(pollService.updatePoll(pollId, principal.getUsername(), request));
    }

    @DeleteMapping("/polls/{pollId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePoll(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID pollId
    ) {
        pollService.deletePoll(pollId, principal.getUsername());
    }

    @PostMapping("/polls/{pollId}/vote")
    public PollResponse vote(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID pollId,
            @Valid @RequestBody VotePollRequest request
    ) {
        return PollResponse.from(pollService.vote(pollId, principal.getUsername(), request));
    }

    @GetMapping("/polls/{pollId}/results")
    public PollResultsResponse getResults(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID pollId
    ) {
        return pollService.getResults(pollId, principal.getUsername());
    }
}
