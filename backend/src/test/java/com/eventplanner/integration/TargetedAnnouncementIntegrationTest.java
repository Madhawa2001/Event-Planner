package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventplanner.notification.NotificationRepository;
import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TargetedAnnouncementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void hostCanCreateAllAnnouncementAndNotificationsGoToAllParticipants() throws Exception {
        String hostToken = "target-all-host";
        String guestToken = "target-all-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "All Announcement Event");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        JsonNode announcement = createAnnouncement(
                hostToken,
                eventId,
                """
                        {
                          "title": "All guests",
                          "message": "Everyone can see this.",
                          "targetType": "ALL"
                        }
                        """,
                201
        );

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(announcement.get("id").asText()))
                .andExpect(jsonPath("$[0].targetType").value("ALL"));

        org.assertj.core.api.Assertions.assertThat(notificationRepository.countByEvent_Id(UUID.fromString(eventId)))
                .isEqualTo(2);
    }

    @Test
    void groupAnnouncementVisibleOnlyToGroupMembersAndHosts() throws Exception {
        String hostToken = "target-group-host";
        String insideGuestToken = "target-group-inside";
        String outsideGuestToken = "target-group-outside";
        syncUser(hostToken);
        syncUser(insideGuestToken);
        syncUser(outsideGuestToken);

        JsonNode event = createEvent(hostToken, "Group Announcement Event");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(insideGuestToken, inviteCode);
        joinEvent(outsideGuestToken, inviteCode);
        JsonNode group = createGuestGroup(hostToken, eventId, "Family");
        User insideGuest = userService.getRequiredUser(insideGuestToken);
        addGroupMember(hostToken, group.get("id").asText(), insideGuest.getId().toString());

        JsonNode announcement = createAnnouncement(
                hostToken,
                eventId,
                """
                        {
                          "title": "Family only",
                          "message": "Family photos happen at 5.",
                          "targetType": "GUEST_GROUP",
                          "targetGroupId": "%s"
                        }
                        """.formatted(group.get("id").asText()),
                201
        );

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(insideGuestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(announcement.get("id").asText()));

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(outsideGuestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/announcements/{announcementId}", announcement.get("id").asText())
                        .header("Authorization", bearer(outsideGuestToken)))
                .andExpect(status().isForbidden());

        org.assertj.core.api.Assertions.assertThat(notificationRepository.countByEvent_Id(UUID.fromString(eventId)))
                .isEqualTo(2);
    }

    @Test
    void hostsOnlyAnnouncementHiddenFromGuest() throws Exception {
        String hostToken = "target-hosts-host";
        String guestToken = "target-hosts-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Hosts Only Announcement Event");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        createAnnouncement(
                hostToken,
                eventId,
                """
                        {
                          "title": "Hosts only",
                          "message": "Vendor has arrived.",
                          "targetType": "HOSTS_ONLY"
                        }
                        """,
                201
        );

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        org.assertj.core.api.Assertions.assertThat(notificationRepository.countByEvent_Id(UUID.fromString(eventId)))
                .isEqualTo(1);
    }

    @Test
    void targetGroupMustBelongToSameEvent() throws Exception {
        String hostToken = "target-wrong-group-host";
        syncUser(hostToken);

        JsonNode eventOne = createEvent(hostToken, "First Event");
        JsonNode eventTwo = createEvent(hostToken, "Second Event");
        JsonNode eventTwoGroup = createGuestGroup(hostToken, eventTwo.get("id").asText(), "Other Event Group");

        createAnnouncement(
                hostToken,
                eventOne.get("id").asText(),
                """
                        {
                          "message": "Wrong group",
                          "targetType": "GUEST_GROUP",
                          "targetGroupId": "%s"
                        }
                        """.formatted(eventTwoGroup.get("id").asText()),
                400
        );
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    private JsonNode createEvent(String token, String title) throws Exception {
        return postJson(
                "/api/events",
                token,
                """
                        {
                          "title": "%s",
                          "type": "PARTY",
                          "startTime": "2026-08-03T12:00:00Z",
                          "visibility": "PRIVATE_INVITE_ONLY"
                        }
                        """.formatted(title),
                201
        );
    }

    private JsonNode createGuestGroup(String token, String eventId, String name) throws Exception {
        return postJson(
                "/api/events/" + eventId + "/guest-groups",
                token,
                """
                        {
                          "name": "%s"
                        }
                        """.formatted(name),
                201
        );
    }

    private void addGroupMember(String token, String groupId, String userId) throws Exception {
        postJson(
                "/api/guest-groups/" + groupId + "/members",
                token,
                """
                        {
                          "userId": "%s"
                        }
                        """.formatted(userId),
                201
        );
    }

    private JsonNode createAnnouncement(String token, String eventId, String body, int expectedStatus) throws Exception {
        return postJson("/api/events/" + eventId + "/announcements", token, body, expectedStatus);
    }

    private String createInvitation(String token, String eventId) throws Exception {
        JsonNode invitation = postJson(
                "/api/events/" + eventId + "/invitations",
                token,
                """
                        {
                          "inviteType": "GENERAL",
                          "maxUses": 10
                        }
                        """,
                201
        );
        return invitation.get("inviteCode").asText();
    }

    private void joinEvent(String token, String inviteCode) throws Exception {
        mockMvc.perform(post("/api/invitations/{inviteCode}/join", inviteCode)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    private JsonNode postJson(String path, String token, String body, int expectedStatus) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn()
                .getResponse()
                .getContentAsString();

        if (response == null || response.isBlank()) {
            return objectMapper.createObjectNode();
        }
        return objectMapper.readTree(response);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
