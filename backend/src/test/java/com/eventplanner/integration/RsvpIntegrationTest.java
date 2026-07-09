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
class RsvpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void guestCanSubmitAndUpdateRsvp() throws Exception {
        String hostToken = "rsvp-submit-host";
        String guestToken = "rsvp-submit-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "RSVP Submit Event", "WEDDING");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        JsonNode firstRsvp = postJson(
                "/api/events/" + eventId + "/rsvp",
                guestToken,
                """
                        {
                          "status": "GOING",
                          "plusOneCount": 1,
                          "mealPreference": "Vegetarian",
                          "note": "Excited to join"
                        }
                        """,
                200
        );

        mockMvc.perform(get("/api/events/{eventId}/rsvp/me", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("GOING"))
                .andExpect(jsonPath("$.plusOneCount").value(1))
                .andExpect(jsonPath("$.mealPreference").value("Vegetarian"));

        mockMvc.perform(post("/api/events/{eventId}/rsvp", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "MAYBE",
                                  "plusOneCount": 0,
                                  "mealPreference": "No preference",
                                  "note": "Need to confirm"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstRsvp.get("id").asText()))
                .andExpect(jsonPath("$.status").value("MAYBE"))
                .andExpect(jsonPath("$.plusOneCount").value(0))
                .andExpect(jsonPath("$.mealPreference").value("No preference"));
    }

    @Test
    void hostCanViewAllRsvpsAndSummary() throws Exception {
        String hostToken = "rsvp-summary-host";
        String guestOneToken = "rsvp-summary-guest-one";
        String guestTwoToken = "rsvp-summary-guest-two";
        syncUser(hostToken);
        syncUser(guestOneToken);
        syncUser(guestTwoToken);

        JsonNode event = createEvent(hostToken, "RSVP Summary Event", "WEDDING");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestOneToken, inviteCode);
        joinEvent(guestTwoToken, inviteCode);

        postRsvp(eventId, guestOneToken, "GOING", 2);
        postRsvp(eventId, guestTwoToken, "NOT_GOING", 0);

        mockMvc.perform(get("/api/events/{eventId}/rsvps", eventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/events/{eventId}/rsvps/summary", eventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalParticipants").value(3))
                .andExpect(jsonPath("$.goingCount").value(1))
                .andExpect(jsonPath("$.maybeCount").value(0))
                .andExpect(jsonPath("$.notGoingCount").value(1))
                .andExpect(jsonPath("$.noResponseCount").value(1))
                .andExpect(jsonPath("$.totalPlusOnes").value(2));
    }

    @Test
    void guestCannotViewAllRsvps() throws Exception {
        String hostToken = "rsvp-private-host";
        String guestToken = "rsvp-private-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "RSVP Private Event", "WEDDING");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        postRsvp(eventId, guestToken, "GOING", 0);

        mockMvc.perform(get("/api/events/{eventId}/rsvps", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/events/{eventId}/rsvps/summary", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void disabledRsvpBlocksSubmission() throws Exception {
        String hostToken = "rsvp-disabled-host";
        String guestToken = "rsvp-disabled-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "RSVP Disabled Event", "WEDDING");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        updateSettings(hostToken, eventId, """
                {
                  "enableRsvp": false
                }
                """);

        mockMvc.perform(post("/api/events/{eventId}/rsvp", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "GOING"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void plusOneDisabledBlocksPositivePlusOneCount() throws Exception {
        String hostToken = "rsvp-plus-one-host";
        String guestToken = "rsvp-plus-one-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "RSVP Plus One Event", "CORPORATE");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/rsvp", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "GOING",
                                  "plusOneCount": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void mealPreferenceDisabledIgnoresMealPreference() throws Exception {
        String hostToken = "rsvp-meal-host";
        String guestToken = "rsvp-meal-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "RSVP Meal Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/rsvp", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "GOING",
                                  "mealPreference": "Vegan"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mealPreference").doesNotExist());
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

    private void postRsvp(String eventId, String token, String status, int plusOneCount) throws Exception {
        mockMvc.perform(post("/api/events/{eventId}/rsvp", eventId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "%s",
                                  "plusOneCount": %d
                                }
                                """.formatted(status, plusOneCount)))
                .andExpect(status().isOk());
    }

    private void updateSettings(String token, String eventId, String body) throws Exception {
        mockMvc.perform(put("/api/events/{eventId}/settings", eventId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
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
