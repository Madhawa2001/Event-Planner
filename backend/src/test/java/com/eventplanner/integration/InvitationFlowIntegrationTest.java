package com.eventplanner.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class InvitationFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void hostCreatesInviteAndGuestJoinsEvent() throws Exception {
        String hostToken = "host-it-user";
        String guestToken = "guest-it-user";

        syncUser(hostToken);

        JsonNode event = postJson(
                "/api/events",
                hostToken,
                """
                        {
                          "title": "Integration Test Event",
                          "type": "PARTY",
                          "startTime": "2026-08-03T12:00:00Z",
                          "visibility": "INVITE_ONLY"
                        }
                        """,
                201
        );

        String eventId = event.get("id").asText();

        JsonNode invitation = postJson(
                "/api/events/" + eventId + "/invitations",
                hostToken,
                """
                        {
                          "inviteType": "GENERAL",
                          "maxUses": 10
                        }
                        """,
                201
        );

        String inviteCode = invitation.get("inviteCode").asText();
        assertThat(inviteCode).hasSize(8);

        syncUser(guestToken);

        mockMvc.perform(post("/api/invitations/{inviteCode}/join", inviteCode)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("GUEST"))
                .andExpect(jsonPath("$.alreadyJoined").value(false))
                .andExpect(jsonPath("$.event.id").value(eventId));

        mockMvc.perform(get("/api/events/my")
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(eventId));

        mockMvc.perform(post("/api/invitations/{inviteCode}/join", inviteCode)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadyJoined").value(true));
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value(token));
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
