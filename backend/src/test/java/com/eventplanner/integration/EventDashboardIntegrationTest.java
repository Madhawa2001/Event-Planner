package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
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
class EventDashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void participantCanLoadEventHomeWithScreenSummary() throws Exception {
        String hostToken = "dashboard-home-host";
        String guestToken = "dashboard-home-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Dashboard Home Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        createAgendaItem(hostToken, eventId, "Welcome");
        createAnnouncement(hostToken, eventId, "Welcome guests");
        submitRsvp(guestToken, eventId);
        JsonNode poll = createPoll(hostToken, eventId);

        mockMvc.perform(get("/api/events/{eventId}/home", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event.id").value(eventId))
                .andExpect(jsonPath("$.settings.enablePolls").value(true))
                .andExpect(jsonPath("$.viewer.role").value("GUEST"))
                .andExpect(jsonPath("$.viewer.host").value(false))
                .andExpect(jsonPath("$.viewer.checkedIn").value(false))
                .andExpect(jsonPath("$.nextAgendaItem.title").value("Welcome"))
                .andExpect(jsonPath("$.latestAnnouncements[0].message").value("Welcome guests"))
                .andExpect(jsonPath("$.myRsvp.status").value("GOING"))
                .andExpect(jsonPath("$.activePoll.id").value(poll.get("id").asText()));
    }

    @Test
    void nonParticipantCannotLoadEventHome() throws Exception {
        String hostToken = "dashboard-home-private-host";
        String outsiderToken = "dashboard-home-private-outsider";
        syncUser(hostToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Private Dashboard Event", "PARTY");

        mockMvc.perform(get("/api/events/{eventId}/home", event.get("id").asText())
                        .header("Authorization", bearer(outsiderToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void hostCanLoadHostDashboardAndGuestCannot() throws Exception {
        String hostToken = "dashboard-host-host";
        String guestToken = "dashboard-host-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Host Dashboard Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        createAnnouncement(hostToken, eventId, "Host summary announcement");
        createPoll(hostToken, eventId);
        submitRsvp(guestToken, eventId);

        mockMvc.perform(get("/api/events/{eventId}/host-dashboard", eventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event.id").value(eventId))
                .andExpect(jsonPath("$.totalParticipants").value(2))
                .andExpect(jsonPath("$.rsvpSummary.goingCount").value(1))
                .andExpect(jsonPath("$.checkInSummary.checkedInCount").value(0))
                .andExpect(jsonPath("$.recentAnnouncements[0].message").value("Host summary announcement"))
                .andExpect(jsonPath("$.activePolls.length()").value(1));

        mockMvc.perform(get("/api/events/{eventId}/host-dashboard", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isForbidden());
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

    private void createAgendaItem(String token, String eventId, String title) throws Exception {
        postJson(
                "/api/events/" + eventId + "/agenda",
                token,
                """
                        {
                          "title": "%s",
                          "startTime": "%s",
                          "sortOrder": 0
                        }
                        """.formatted(title, Instant.now().plusSeconds(3600)),
                201
        );
    }

    private void createAnnouncement(String token, String eventId, String message) throws Exception {
        postJson(
                "/api/events/" + eventId + "/announcements",
                token,
                """
                        {
                          "title": "Dashboard announcement",
                          "message": "%s",
                          "targetType": "ALL"
                        }
                        """.formatted(message),
                201
        );
    }

    private void submitRsvp(String token, String eventId) throws Exception {
        postJson(
                "/api/events/" + eventId + "/rsvp",
                token,
                """
                        {
                          "status": "GOING",
                          "plusOneCount": 0
                        }
                        """,
                200
        );
    }

    private JsonNode createPoll(String token, String eventId) throws Exception {
        return postJson(
                "/api/events/" + eventId + "/polls",
                token,
                """
                        {
                          "question": "Dashboard poll?",
                          "status": "OPEN",
                          "allowMultipleChoices": false,
                          "anonymousResults": true,
                          "closesAt": "%s",
                          "options": [
                            { "optionText": "Yes", "sortOrder": 0 },
                            { "optionText": "No", "sortOrder": 1 }
                          ]
                        }
                        """.formatted(Instant.now().plusSeconds(3600)),
                201
        );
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
