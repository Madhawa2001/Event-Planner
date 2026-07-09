package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class AgendaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void hostCanManageAgendaAndGuestCanViewInSortedOrder() throws Exception {
        String hostToken = "agenda-host-user";
        String guestToken = "agenda-guest-user";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Agenda Test Event");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestToken, inviteCode);

        postJson(
                "/api/events/" + eventId + "/agenda",
                hostToken,
                """
                        {
                          "title": "Dinner",
                          "startTime": "2026-08-03T19:00:00Z",
                          "sortOrder": 2
                        }
                        """,
                201
        );

        JsonNode arrival = postJson(
                "/api/events/" + eventId + "/agenda",
                hostToken,
                """
                        {
                          "title": "Guest Arrival",
                          "startTime": "2026-08-03T17:00:00Z",
                          "sortOrder": 1
                        }
                        """,
                201
        );

        JsonNode flexibleItem = postJson(
                "/api/events/" + eventId + "/agenda",
                hostToken,
                """
                        {
                          "title": "Open Photo Booth",
                          "sortOrder": 99
                        }
                        """,
                201
        );

        mockMvc.perform(get("/api/events/{eventId}/agenda", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Guest Arrival"))
                .andExpect(jsonPath("$[1].title").value("Dinner"))
                .andExpect(jsonPath("$[2].title").value("Open Photo Booth"));

        mockMvc.perform(get("/api/agenda/{agendaItemId}", arrival.get("id").asText())
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Guest Arrival"));

        mockMvc.perform(put("/api/agenda/{agendaItemId}", flexibleItem.get("id").asText())
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Photo Booth Opens",
                                  "sortOrder": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Photo Booth Opens"))
                .andExpect(jsonPath("$.sortOrder").value(3));

        mockMvc.perform(delete("/api/agenda/{agendaItemId}", flexibleItem.get("id").asText())
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isNoContent());
    }

    @Test
    void guestCannotCreateUpdateOrDeleteAgendaItems() throws Exception {
        String hostToken = "agenda-permission-host";
        String guestToken = "agenda-permission-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Agenda Permission Event");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestToken, inviteCode);

        JsonNode agendaItem = postJson(
                "/api/events/" + eventId + "/agenda",
                hostToken,
                """
                        {
                          "title": "Host-created Agenda",
                          "sortOrder": 1
                        }
                        """,
                201
        );

        mockMvc.perform(post("/api/events/{eventId}/agenda", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Guest-created Agenda",
                                  "sortOrder": 2
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/agenda/{agendaItemId}", agendaItem.get("id").asText())
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Guest Update"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/agenda/{agendaItemId}", agendaItem.get("id").asText())
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void nonParticipantCannotViewAgenda() throws Exception {
        String hostToken = "agenda-private-host";
        String outsiderToken = "agenda-private-outsider";
        syncUser(hostToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Private Agenda Event");

        mockMvc.perform(get("/api/events/{eventId}/agenda", event.get("id").asText())
                        .header("Authorization", bearer(outsiderToken)))
                .andExpect(status().isForbidden());
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value(token));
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
