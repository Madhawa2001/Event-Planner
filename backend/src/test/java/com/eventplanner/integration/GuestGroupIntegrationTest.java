package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class GuestGroupIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Test
    void hostCanCreateGuestGroupAndGuestCannotCreateGuestGroup() throws Exception {
        String hostToken = "guest-group-host";
        String guestToken = "guest-group-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Guest Group Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/guest-groups", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Family",
                                  "description": "Close family"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Family"));

        mockMvc.perform(post("/api/events/{eventId}/guest-groups", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Friends"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void hostCanAddParticipantDuplicateMemberIsIdempotentAndNonParticipantIsRejected() throws Exception {
        String hostToken = "guest-group-member-host";
        String guestToken = "guest-group-member-guest";
        String outsiderToken = "guest-group-member-outsider";
        syncUser(hostToken);
        syncUser(guestToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Guest Group Member Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        JsonNode group = createGuestGroup(hostToken, eventId, "VIP");
        User guest = userService.getRequiredUser(guestToken);
        User outsider = userService.getRequiredUser(outsiderToken);

        JsonNode firstMember = addGroupMember(hostToken, group.get("id").asText(), guest.getId().toString(), 201);
        JsonNode duplicateMember = addGroupMember(hostToken, group.get("id").asText(), guest.getId().toString(), 201);

        org.assertj.core.api.Assertions.assertThat(duplicateMember.get("id").asText())
                .isEqualTo(firstMember.get("id").asText());

        addGroupMember(hostToken, group.get("id").asText(), outsider.getId().toString(), 404);
    }

    @Test
    void guestVisibilityRespectsShowGuestListSetting() throws Exception {
        String hostToken = "guest-group-visibility-host";
        String guestToken = "guest-group-visibility-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode visibleEvent = createEvent(hostToken, "Visible Guest Groups", "PARTY");
        String visibleEventId = visibleEvent.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, visibleEventId));
        createGuestGroup(hostToken, visibleEventId, "Visible Group");

        mockMvc.perform(get("/api/events/{eventId}/guest-groups", visibleEventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Visible Group"));

        JsonNode hiddenEvent = createEvent(hostToken, "Hidden Guest Groups", "WEDDING");
        String hiddenEventId = hiddenEvent.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, hiddenEventId));
        createGuestGroup(hostToken, hiddenEventId, "Hidden Group");

        mockMvc.perform(get("/api/events/{eventId}/guest-groups", hiddenEventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/events/{eventId}/guest-groups", hiddenEventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Hidden Group"));
    }

    @Test
    void hostCanUpdateGuestGroupAndDuplicateGroupNameIsRejected() throws Exception {
        String hostToken = "guest-group-update-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Guest Group Update Event", "PARTY");
        String eventId = event.get("id").asText();
        JsonNode group = createGuestGroup(hostToken, eventId, "Family");
        createGuestGroup(hostToken, eventId, "Friends");

        mockMvc.perform(put("/api/guest-groups/{groupId}", group.get("id").asText())
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "VIP Family"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("VIP Family"));

        mockMvc.perform(put("/api/guest-groups/{groupId}", group.get("id").asText())
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Friends"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    private JsonNode createEvent(String token, String title, String type) throws Exception {
        return postJson(
                "/api/events",
                token,
                """
                        {
                          "title": "%s",
                          "type": "%s",
                          "startTime": "2026-08-03T12:00:00Z",
                          "visibility": "PRIVATE_INVITE_ONLY"
                        }
                        """.formatted(title, type),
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

    private JsonNode addGroupMember(String token, String groupId, String userId, int expectedStatus) throws Exception {
        return postJson(
                "/api/guest-groups/" + groupId + "/members",
                token,
                """
                        {
                          "userId": "%s"
                        }
                        """.formatted(userId),
                expectedStatus
        );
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
