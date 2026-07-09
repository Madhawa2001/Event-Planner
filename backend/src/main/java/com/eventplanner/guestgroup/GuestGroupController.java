package com.eventplanner.guestgroup;

import com.eventplanner.guestgroup.dto.CreateGuestGroupRequest;
import com.eventplanner.guestgroup.dto.AddGroupMemberRequest;
import com.eventplanner.guestgroup.dto.GuestGroupMemberResponse;
import com.eventplanner.guestgroup.dto.GuestGroupResponse;
import com.eventplanner.guestgroup.dto.UpdateGuestGroupRequest;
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
@Tag(name = "Guest Groups")
public class GuestGroupController {

    private final GuestGroupService guestGroupService;

    public GuestGroupController(GuestGroupService guestGroupService) {
        this.guestGroupService = guestGroupService;
    }

    @PostMapping("/events/{eventId}/guest-groups")
    @ResponseStatus(HttpStatus.CREATED)
    public GuestGroupResponse createGroup(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreateGuestGroupRequest request
    ) {
        return GuestGroupResponse.from(
                guestGroupService.createGroup(eventId, principal.getUsername(), request.name(), request.description())
        );
    }

    @GetMapping("/events/{eventId}/guest-groups")
    public List<GuestGroupResponse> listGroups(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return guestGroupService.listGroups(eventId, principal.getUsername()).stream()
                .map(GuestGroupResponse::from)
                .toList();
    }

    @GetMapping("/guest-groups/{groupId}")
    public GuestGroupResponse getGroup(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID groupId
    ) {
        return GuestGroupResponse.from(guestGroupService.getGroup(groupId, principal.getUsername()));
    }

    @PutMapping("/guest-groups/{groupId}")
    public GuestGroupResponse updateGroup(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID groupId,
            @Valid @RequestBody UpdateGuestGroupRequest request
    ) {
        return GuestGroupResponse.from(
                guestGroupService.updateGroup(groupId, principal.getUsername(), request.name(), request.description())
        );
    }

    @DeleteMapping("/guest-groups/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroup(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID groupId
    ) {
        guestGroupService.deleteGroup(groupId, principal.getUsername());
    }

    @PostMapping("/guest-groups/{groupId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public GuestGroupMemberResponse addMember(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID groupId,
            @Valid @RequestBody AddGroupMemberRequest request
    ) {
        return GuestGroupMemberResponse.from(
                guestGroupService.addMember(groupId, request.userId(), principal.getUsername())
        );
    }

    @DeleteMapping("/guest-groups/{groupId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID groupId,
            @PathVariable UUID userId
    ) {
        guestGroupService.removeMember(groupId, userId, principal.getUsername());
    }
}
