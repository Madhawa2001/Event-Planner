package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class EventSettingsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void eventCreationCreatesSettingsFromWeddingPreset() throws Exception {
        String hostToken = "settings-wedding-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Wedding Settings Event", "WEDDING");

        mockMvc.perform(get("/api/events/{eventId}/settings", event.get("id").asText())
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.joinPolicy").value("LOGIN_REQUIRED"))
                .andExpect(jsonPath("$.approvalPolicy").value("HOST_APPROVAL_REQUIRED"))
                .andExpect(jsonPath("$.enableGuestbook").value(true))
                .andExpect(jsonPath("$.enableDressCode").value(true))
                .andExpect(jsonPath("$.enableGiftRegistry").value(true))
                .andExpect(jsonPath("$.enableMealPreference").value(true))
                .andExpect(jsonPath("$.enablePlusOne").value(true))
                .andExpect(jsonPath("$.enablePhotoContest").value(false));
    }

    @Test
    void eventCreationCreatesSettingsFromPartyPreset() throws Exception {
        String hostToken = "settings-party-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Party Settings Event", "PARTY");

        mockMvc.perform(get("/api/events/{eventId}/settings", event.get("id").asText())
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.joinPolicy").value("GUEST_MODE_ALLOWED"))
                .andExpect(jsonPath("$.approvalPolicy").value("AUTO_APPROVE"))
                .andExpect(jsonPath("$.allowGuestInvites").value(true))
                .andExpect(jsonPath("$.showGuestList").value(true))
                .andExpect(jsonPath("$.enablePhotoContest").value(true))
                .andExpect(jsonPath("$.enablePolls").value(true))
                .andExpect(jsonPath("$.enableSongRequests").value(true))
                .andExpect(jsonPath("$.enableDressCode").value(true));
    }

    @Test
    void participantCanViewButOnlyHostCanUpdateSettings() throws Exception {
        String hostToken = "settings-access-host";
        String guestToken = "settings-access-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Settings Access Event", "CORPORATE");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestToken, inviteCode);

        mockMvc.perform(get("/api/events/{eventId}/settings", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enableFeedbackForm").value(true));

        mockMvc.perform(put("/api/events/{eventId}/settings", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "enablePhotoContest": true
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/events/{eventId}/settings", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "enablePhotoContest": true,
                                  "showGuestList": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enablePhotoContest").value(true))
                .andExpect(jsonPath("$.showGuestList").value(true));
    }

    @Test
    void nonParticipantCannotViewSettings() throws Exception {
        String hostToken = "settings-private-host";
        String outsiderToken = "settings-private-outsider";
        syncUser(hostToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Private Settings Event", "CUSTOM");

        mockMvc.perform(get("/api/events/{eventId}/settings", event.get("id").asText())
                        .header("Authorization", bearer(outsiderToken)))
                .andExpect(status().isForbidden());
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value(token));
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

        return objectMapper.readTree(response);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
